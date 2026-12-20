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
		// Act
		await page.goto("/");

		// Assert
		await expect(page.getByRole("heading", { name: "支援" })).toBeAttached();
		await expect(page.getByRole("link", { name: "Ko-fi" })).toBeAttached();
		await expect(
			page.getByRole("link", { name: "GitHub Sponsors" }),
		).toBeAttached();
		expect(
			externalServers.requestedUrls.filter((url) =>
				url.startsWith("https://raw.githubusercontent.com/"),
			),
		).toEqual([]);
	});
});
