import { test as base, type Route } from "@playwright/test";

type ExternalServers = {
	serveReadme: (workName: string, readme: string) => Promise<void>;
	failReadme: (workName: string) => Promise<void>;
	serveImage: (
		url: string | RegExp,
		width: number,
		height: number,
	) => Promise<void>;
	requestedUrls: string[];
};

export const test = base.extend<{ externalServers: ExternalServers }>({
	externalServers: [
		async ({ context, baseURL }, use) => {
			const requestedUrls: string[] = [];
			const appOrigin = new URL(baseURL ?? "http://127.0.0.1").origin;
			await context.route(
				(url) => url.origin !== appOrigin,
				(route: Route) => {
					requestedUrls.push(route.request().url());
					return route.fulfill({ status: 404 });
				},
			);
			const rawReadmeUrl = (workName: string) =>
				`https://raw.githubusercontent.com/yuyuyuyuyu-dev/${workName}/HEAD/README.md`;
			await use({
				serveReadme: (workName, readme) =>
					context.route(rawReadmeUrl(workName), (route) => {
						requestedUrls.push(route.request().url());
						return route.fulfill({
							contentType: "text/plain; charset=utf-8",
							headers: { "access-control-allow-origin": "*" },
							body: readme,
						});
					}),
				failReadme: (workName) =>
					context.route(rawReadmeUrl(workName), (route) => {
						requestedUrls.push(route.request().url());
						return route.fulfill({ status: 500 });
					}),
				serveImage: (url, width, height) =>
					context.route(url, (route) =>
						route.fulfill({
							contentType: "image/svg+xml",
							body: `<svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${height}"></svg>`,
						}),
					),
				requestedUrls,
			});
		},
		{ auto: true },
	],
});

export { expect } from "@playwright/test";
