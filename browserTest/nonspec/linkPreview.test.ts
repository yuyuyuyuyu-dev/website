import { expect, test } from "./site";

test("should give a shared link a card with the site owner's name, a description and the icon", async ({
	page,
	request,
}) => {
	// Arrange
	await page.goto("/");

	// Act
	const metaContent = (selector: string) =>
		page.locator(`head meta[${selector}]`).getAttribute("content");
	const icon = await request.get("/icon.png");

	// Assert
	expect(await metaContent('property="og:title"')).toBe("Yu Kobayashi");
	expect(await metaContent('property="og:site_name"')).toBe("yuyuyuyuyu.dev");
	expect(await metaContent('property="og:url"')).toBe(
		"https://yuyuyuyuyu.dev/",
	);
	expect(await metaContent('property="og:description"')).toBe(
		await metaContent('name="description"'),
	);
	expect(await metaContent('property="og:image"')).toBe(
		"https://yuyuyuyuyu.dev/icon.png",
	);
	expect(await metaContent('name="twitter:card"')).toBe("summary");
	expect(icon.ok()).toBe(true);
	expect(icon.headers()["content-type"]).toContain("image/png");
});
