# ComposePWA

[![Publish](https://github.com/yuyuyuyuyu-dev/ComposePWA/actions/workflows/publish.yml/badge.svg)](https://github.com/yuyuyuyuyu-dev/ComposePWA/actions/workflows/publish.yml)
[![CI](https://github.com/yuyuyuyuyu-dev/ComposePWA/actions/workflows/ci.yml/badge.svg)](https://github.com/yuyuyuyuyu-dev/ComposePWA/actions/workflows/ci.yml)
<a href="https://jetc.dev/issues/273.html"><img src="https://img.shields.io/badge/As_Seen_In-jetc.dev_Newsletter_Issue_%23273-blue?logo=Jetpack+Compose&amp;logoColor=white" alt="As Seen In - jetc.dev Newsletter Issue #273"></a>

Compose Multiplatform製のWebアプリを、プログレッシブウェブアプリ（PWA）としてビルドするGradleプラグインです。

## 目次

- [なぜ作ったのか](#なぜ作ったのか)
- [できること](#できること)
- [使い方](#使い方)
- [依存関係と謝辞](#依存関係と謝辞)
- [ライセンス](#ライセンス)

## なぜ作ったのか

初めて作ったCompose Multiplatform製WebアプリをPWAにしたとき、ビルドのたびに `workbox` コマンドを実行したくなかったので、それを自動化するGradleタスクを書きました。しかし2つ目のアプリを作ったとき、新しいWebアプリを作るたびにそのタスクをコピー＆ペーストして、それぞれを別々にメンテナンスするのは避けたいと思いました。そこで、このプラグインを作りました。

## できること

`wasmJsBrowserDistribution`、`jsBrowserDistribution`、`composeCompatibilityBrowserDistribution` のいずれかのタスクを実行すると、WebアプリをPWAにするのに必要なことを、このプラグインがすべて行います。ビルドの前には、PWAに必要なのにプロジェクトに足りないもの（Webアプリマニフェスト、アイコン、サービスワーカーを登録するスクリプト、Workboxの設定ファイル）を追加します。また、マニフェストとそのスクリプトを読み込むタグを `index.html` に追加します。ビルドの後には、ビルドの出力先にサービスワーカーを作ります。

## 使い方

### 必要なもの

- Node.js（作者は [Volta](https://volta.sh/) を使ってNode.jsをインストールしています）

### インストール

gradle/libs.versions.toml

```toml
[versions]
composePwa = "x.x.x" # 最新のバージョンに置き換えてください。

[plugins]
composePwa = { id = "dev.yuyuyuyuyu.composepwa", version.ref = "composePwa" }
```

webApp/build.gradle.kts

```kotlin
plugins {
    alias(libs.plugins.composePwa)
}
```

### 実行方法

プラグインを適用して、いつもどおり `wasmJsBrowserDistribution`、`jsBrowserDistribution`、`composeCompatibilityBrowserDistribution` のいずれかのタスクを実行するだけです。

```bash
./gradlew :webApp:wasmJsBrowserDistribution
```

または

```bash
./gradlew :webApp:jsBrowserDistribution
```

または

```bash
./gradlew :webApp:composeCompatibilityBrowserDistribution
```

PWAは `webApp/build/dist/wasmJs/productionExecutable`、`webApp/build/dist/js/productionExecutable`、`webApp/build/dist/composeWebCompatibility/productionExecutable` のいずれかに生成されます。

### カスタマイズ方法

プロジェクトに次のファイルがない場合、プラグインが作ります:

- `manifest.json`、`registerServiceWorker.js`、`icons/*`（デフォルトでは `index.html` と同じ場所）
- `workbox-config.cjs`（プロジェクトのディレクトリ直下）

PWAをカスタマイズするには、`workbox-config.cjs`、`manifest.json`、`icons/*` を編集してください。

サービスワーカーを `generateSW` ではなく Workbox の `injectManifest` モードでビルドするには、`build.gradle.kts` に次を追加します:

```kotlin
import dev.yuyuyuyuyu.composepwa.WorkboxMode

composePwa {
    workboxMode = WorkboxMode.InjectManifest
}
```

するとプラグインは、プロジェクトのディレクトリに `serviceWorker.js` と `workbox-inject-manifest-config.cjs` を作ります。サービスワーカーは `serviceWorker.js` から、`self.__WB_MANIFEST` をプリキャッシュするファイルの一覧に置き換えてビルドされます。

### ヒント

#### GitHub Pagesにデプロイする

PWAをGitHub PagesにデプロイするGitHub Actionsワークフローのサンプルは、こちらにあります:

[.github/workflows/deploy-to-github-pages-as-pwa.yml](https://github.com/yuyuyuyuyu-dev/ComposePWA/blob/main/.github/workflows/deploy-to-github-pages-as-pwa.yml)

実際に動いている例は、こちらで確認できます:

<https://compose-pwa-example.yuyuyuyuyu.dev>

#### 独自のアイコン

自分のアイコンからPWA用のアイコンを生成したい場合は、次のように [ngx-pwa-icons](https://github.com/pverhaert/ngx-pwa-icons) を使えます。

```bash
npx ngx-pwa-icons
```

## 依存関係と謝辞

このプラグインは、次のオープンソースプロジェクトに依存しています。<br />
これらのプロジェクトに感謝します！

- [Jsoup](https://jsoup.org/)（MIT License）- HTMLファイルの書き換えに使っています。
- [Node Gradle Plugin](https://github.com/node-gradle/gradle-node-plugin)（Apache License 2.0）- `npx` コマンドの呼び出しに使っています。
- [Workbox](https://developer.chrome.com/docs/workbox) / `workbox-cli`（MIT License）- `npx` 経由で、PWAのサービスワーカーの生成に使っています。

## ライセンス

Apache License 2.0

```text
Copyright 2025 yu

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
