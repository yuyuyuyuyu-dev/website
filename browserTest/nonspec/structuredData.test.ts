import { expect, test } from "./site";

test("should tell search engines the GitHub and X accounts belong to the site owner", async ({
	page,
}) => {
	// Arrange
	await page.goto("/");

	// Act
	const structuredData = JSON.parse(
		(await page.locator('script[type="application/ld+json"]').textContent()) ??
			"",
	);

	// Assert
	expect(structuredData).toEqual({
		"@context": "https://schema.org",
		"@type": "ProfilePage",
		mainEntity: {
			"@type": "Person",
			name: "Yu Kobayashi",
			alternateName: "小林 勇",
			url: "https://yuyuyuyuyu.dev/",
			sameAs: [
				"https://github.com/yuyuyuyuyu-dev",
				"https://x.com/yuyuyuyuyu_dev",
			],
		},
	});
});
