import { expect, test } from "./site";

test.describe("in English", () => {
	test.use({ locale: "en-US" });

	test("should show the README fetched from the repository", async ({
		page,
		externalServers,
	}) => {
		// Arrange
		await externalServers.serveReadme(
			"ComposePWA",
			"# Fetched README\n\nThe body of the fetched README.\n",
		);

		// Act
		await page.goto("/#/gallery/ComposePWA");

		// Assert
		await expect(
			page.getByRole("heading", { name: "Fetched README" }),
		).toBeVisible();
		await expect(
			page.getByText("The body of the fetched README."),
		).toBeVisible();
	});

	test("should say so when the README cannot be fetched", async ({
		page,
		externalServers,
	}) => {
		// Arrange
		await externalServers.failReadme("ComposePWA");

		// Act
		await page.goto("/#/gallery/ComposePWA");

		// Assert
		await expect(
			page.getByText("The README could not be loaded."),
		).toBeVisible();
	});

	test("should show the badge images of the README, linked or not", async ({
		page,
		externalServers,
	}) => {
		// Arrange
		await externalServers.serveReadme(
			"ComposePWA",
			[
				"# ComposePWA",
				"",
				"![Plain](https://badges.example/plain.svg)",
				"[![Linked](https://badges.example/linked.svg)](https://example.com/linked)",
				'<a href="https://example.com/html"><img src="https://badges.example/html.svg" alt="Html"></a>',
				"",
				'<img width="300" alt="Screenshot" src="https://badges.example/screenshot.svg" />',
				"",
			].join("\n"),
		);
		await externalServers.serveImage(
			"https://badges.example/plain.svg",
			90,
			20,
		);
		await externalServers.serveImage(
			"https://badges.example/linked.svg",
			90,
			20,
		);
		await externalServers.serveImage(
			"https://badges.example/html.svg",
			120,
			20,
		);
		await externalServers.serveImage(
			"https://badges.example/screenshot.svg",
			1200,
			600,
		);

		// Act
		await page.goto("/#/gallery/ComposePWA");

		// Assert
		for (const [description, width, height] of [
			["Plain", 90, 20],
			["Linked", 90, 20],
			["Html", 120, 20],
			["Screenshot", 300, 150],
		] as const) {
			const image = page.getByRole("img", { name: description });
			await expect(image).toBeVisible();
			expect(await image.boundingBox()).toMatchObject({ width, height });
		}
	});

	test("should show the badge images in a table of the README", async ({
		page,
		externalServers,
	}) => {
		// Arrange
		await externalServers.serveReadme(
			"ComposePWA",
			[
				"# ComposePWA",
				"",
				"| Plain | Linked |",
				"| --- | --- |",
				"| ![In a cell](https://badges.example/plain.svg) | [![In a linked cell](https://badges.example/linked.svg)](https://example.com/linked) |",
				"",
			].join("\n"),
		);
		await externalServers.serveImage(
			"https://badges.example/plain.svg",
			90,
			20,
		);
		await externalServers.serveImage(
			"https://badges.example/linked.svg",
			120,
			20,
		);

		// Act
		await page.goto("/#/gallery/ComposePWA");

		// Assert
		for (const [description, width, height] of [
			["In a cell", 90, 20],
			["In a linked cell", 120, 20],
		] as const) {
			const image = page.getByRole("img", { name: description });
			await expect(image).toBeVisible();
			expect(await image.boundingBox()).toMatchObject({ width, height });
		}
	});

	test("should show the description of a badge image that cannot be loaded as its link", async ({
		page,
		externalServers,
	}) => {
		// Arrange
		await externalServers.serveReadme(
			"ComposePWA",
			"# ComposePWA\n\n[![Unloadable](https://badges.example/missing.svg)](https://example.com/linked)\n",
		);

		// Act
		await page.goto("/#/gallery/ComposePWA");

		// Assert
		await expect(page.getByRole("link", { name: "Unloadable" })).toBeVisible();
	});

	test("should read the HTML of the README as a browser does", async ({
		page,
		externalServers,
	}) => {
		// Arrange
		await externalServers.serveReadme(
			"ComposePWA",
			[
				"# ComposePWA",
				"",
				"<img width=300 alt='Unquoted &#x26; sized' src=https://badges.example/unquoted.svg>",
				"",
			].join("\n"),
		);
		await externalServers.serveImage(
			"https://badges.example/unquoted.svg",
			1200,
			600,
		);

		// Act
		await page.goto("/#/gallery/ComposePWA");

		// Assert
		const image = page.getByRole("img", { name: "Unquoted & sized" });
		await expect(image).toBeVisible();
		expect(await image.boundingBox()).toMatchObject({
			width: 300,
			height: 150,
		});
	});

	test("should scroll to the heading that a README link points to", async ({
		page,
		externalServers,
	}) => {
		// Arrange
		await externalServers.serveReadme(
			"ComposePWA",
			[
				"# ComposePWA",
				"",
				"- [Far away heading](#far-away-heading)",
				"",
				...Array.from({ length: 80 }, (_, index) => `Filler ${index}\n`),
				"## Far away heading",
				"",
			].join("\n"),
		);
		await page.goto("/#/gallery/ComposePWA");
		const farAwayHeading = page.getByRole("heading", {
			name: "Far away heading",
		});
		await expect(farAwayHeading).toBeAttached();
		await expect(farAwayHeading).not.toBeInViewport();

		// Act
		await page
			.getByRole("link", { name: "Far away heading" })
			.click({ force: true });

		// Assert
		await expect(farAwayHeading).toBeInViewport();
	});
});

test.describe("in Japanese", () => {
	test.use({ locale: "ja-JP" });

	test("should show the translation kept in the site instead of fetching the README", async ({
		page,
		externalServers,
	}) => {
		// Act
		await page.goto("/#/gallery/ComposePWA");

		// Assert
		await expect(page.getByRole("heading", { name: "目次" })).toBeVisible();
		expect(
			externalServers.requestedUrls.filter((url) =>
				url.startsWith("https://raw.githubusercontent.com/"),
			),
		).toEqual([]);
	});

	test("should say that a work has no translation yet", async ({ page }) => {
		// Arrange
		await page.route("**/files/readmes/ja/html2pdf.md", (route) =>
			route.fulfill({ status: 404 }),
		);

		// Act
		await page.goto("/#/gallery/html2pdf");

		// Assert
		await expect(
			page.getByText("このページでは、まだREADMEを表示できません。"),
		).toBeVisible();
	});
});
