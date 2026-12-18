import type { Page } from "@playwright/test";
import { expect, test } from "./site";

type GraphNode = Record<string, unknown> & { "@type": string };

const readGraph = async (page: Page): Promise<GraphNode[]> => {
	const structuredData = JSON.parse(
		(await page.locator('script[type="application/ld+json"]').textContent()) ??
			"",
	);
	expect(structuredData["@context"]).toBe("https://schema.org");
	return structuredData["@graph"];
};

const siteOwner = { "@id": "https://yuyuyuyuyu.dev/#person" };

test.use({ locale: "en-US" });

test("should tell search engines the name of the site", async ({ page }) => {
	// Arrange
	await page.goto("/");

	// Act
	const graph = await readGraph(page);

	// Assert
	expect(graph.filter((node) => node["@type"] === "WebSite")).toEqual([
		{
			"@type": "WebSite",
			name: "yuyuyuyuyu.dev",
			url: "https://yuyuyuyuyu.dev/",
			publisher: siteOwner,
		},
	]);
});

test("should tell search engines who the site owner is and which accounts are theirs", async ({
	page,
}) => {
	// Arrange
	await page.goto("/");

	// Act
	const graph = await readGraph(page);

	// Assert
	expect(graph.filter((node) => node["@type"] === "ProfilePage")).toEqual([
		{
			"@type": "ProfilePage",
			url: "https://yuyuyuyuyu.dev/",
			mainEntity: {
				"@type": "Person",
				...siteOwner,
				name: "Yu Kobayashi",
				alternateName: "小林 勇",
				url: "https://yuyuyuyuyu.dev/",
				image: "https://yuyuyuyuyu.dev/icon.png",
				description:
					"Yu Kobayashi is a developer tools engineer building open source tools with Kotlin, Compose Multiplatform and Android.",
				knowsAbout: ["Kotlin", "Compose Multiplatform for Web", "Android"],
				sameAs: [
					"https://github.com/yuyuyuyuyu-dev",
					"https://x.com/yuyuyuyuyu_dev",
					"https://www.npmjs.com/~yu-ko-ba",
					"https://plugins.gradle.org/u/yu-ko-ba",
				],
			},
		},
	]);
});

test("should tell search engines that every work in the gallery is made by the site owner", async ({
	page,
}) => {
	// Arrange
	await page.goto("/#/gallery");
	await expect(page.getByRole("heading", { name: "Works" })).toBeVisible();

	// Act
	const describedWorks = (await readGraph(page)).filter(
		(node) => node["@type"] === "SoftwareSourceCode",
	);

	// Assert
	await expect(
		page.getByRole("button", { name: "Read the README" }),
	).toHaveCount(describedWorks.length);
	for (const work of describedWorks) {
		const name = work.name as string;
		await expect(
			page.getByRole("heading", { name, exact: true }),
		).toBeVisible();
		expect(work).toMatchObject({
			url: `https://yuyuyuyuyu.dev/#/gallery/${name}`,
			codeRepository: `https://github.com/yuyuyuyuyu-dev/${name}`,
			author: siteOwner,
		});
	}
});
