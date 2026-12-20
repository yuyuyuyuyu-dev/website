import { expect, test } from "./site";

test.describe("in English", () => {
	test.use({ locale: "en-US" });

	test("should show the GitHub profile fetched from its repository", async ({
		page,
		externalServers,
	}) => {
		// Arrange
		await externalServers.serveReadme(
			"yuyuyuyuyu-dev",
			"## Fetched profile\n\n- [Support page](https://support.example/)\n",
		);

		// Act
		await page.goto("/");

		// Assert
		await expect(
			page.getByRole("heading", { name: "Fetched profile" }),
		).toBeAttached();
		await expect(
			page.getByRole("link", { name: "Support page" }),
		).toBeAttached();
	});
});

test.describe("in Japanese", () => {
	test.use({ locale: "ja-JP" });

	test("should show the translated GitHub profile kept in the site instead of fetching it", async ({
		page,
		externalServers,
	}) => {
		// Arrange
		await externalServers.serveImage(/^https:\/\/ko-fi\.com\/img\//, 223, 30);
		await externalServers.serveImage(/^https:\/\/img\.shields\.io\//, 172, 28);

		// Act
		await page.goto("/");
		await expect(
			page.getByRole("heading", { name: "支援", exact: true }),
		).toBeAttached();
		await page.mouse.wheel(0, 100_000);

		// Assert
		await expect(
			page.getByRole("img", { name: "Ko-fiで支援する" }),
		).toBeVisible();
		await expect(
			page.getByRole("img", { name: "GitHub Sponsorsで支援する" }),
		).toBeVisible();
		expect(
			externalServers.requestedUrls.filter((url) =>
				url.startsWith("https://raw.githubusercontent.com/"),
			),
		).toEqual([]);
	});
});
