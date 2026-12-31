---
sidebar_position: 1
---

# 开发快速开始

## 环境要求

- JDK 21 或更新；Gradle wrapper 已随仓库提供（9.4.1）。
- Node 与 npm 由 Kotlin Gradle 插件下载和驱动——没有需要记的 `npm install` 步骤，
  `kotlin.js.yarn=false` 保证包管理器是 npm。
- 第一次跑浏览器测试时，Playwright 会下载 Chromium。

## 构建、测试、发布

```bash
./gradlew build                         # 编译 + Detekt + 浏览器测试
./gradlew :ktjs-dockview:jsBrowserTest          # 只跑封装模块的浏览器测试
./gradlew :demo:e2eTest                 # 用 Playwright 跑打包后的示例页
./gradlew :docs:docusaurusBuild         # 本站
./gradlew pagesSite                     # 文档在 /，示例在 /demo/，Dokka 在 /api/
```

`build` 不会跑示例的端到端测试，也不会组装 Pages 站点：两者都需要浏览器，在 CI 中是单独的步骤。

## 开发

```bash
./gradlew :docs:docusaurusStart          # 本站的开发服务器
./gradlew :demo:jsBrowserDevelopmentRun  # 示例页的开发服务器
```

Docusaurus 会监听站点目录，改 Markdown 会热更新；改 Kotlin 需要先
`./gradlew :docs:docusaurusSite`，因为站点 import 的是编译产物。

### demo 开发服务器起不来时

`jsBrowserDevelopmentRun` 把 webpack 当外部进程跑。它非零退出时，Kotlin Gradle 插件只能报
`Error occurred. See log for details.`——webpack 的输出被当成进度行转发，任务结束时默认控制台又把
进度区擦掉了。换纯文本控制台重跑即可看到：

```bash
./gradlew :demo:jsBrowserDevelopmentRun --console=plain
```

纯文本控制台也是空的，就直接跑 Gradle 跑的那条命令、读它的 stderr；生成的包在
`build/js/packages/<module>-demo` 下：

```bash
cd build/js/packages/ktjs-dockview-demo
node ../../node_modules/webpack/bin/webpack.js serve --config webpack.config.js
```

任何可疑的启动失败，先换一个干净的 daemon：`./gradlew --stop` 再重跑。长活的 daemon 会带着上一轮
构建的残留状态。

## 各目录的职责

| 路径 | 内容 |
| --- | --- |
| `package.json` | 唯一声明 npm 版本的地方（Dependabot 维护） |
| `wrapper-revisions.properties` | 每个模块的 `-kt.N` 修订号 |
| `ktjs-dockview/src/jsMain/kotlin` | 封装声明 |
| `ktjs-dockview/src/jsTest/kotlin` | 驱动真实包的浏览器测试 |
| `demo/src/jsMain` | 示例页与它的 Kotlin 入口 |
| `docs/src/jsMain/kotlin` | 站点配置与侧边栏 |
| `docs/src/jsMain/resources` | `docs/user-guide` 与 `docs/development` 下的 Markdown 页面、MDX 首页、CSS、翻译 |
| `docs/development/` | 本项目的覆盖口径与技术决策记录 |

## lock 文件

整个工作区的 npm 依赖只解析一次，固定在 `kotlin-js-store/package-lock.json`。新增或升级 npm 依赖、
或者改动模块版本之后，要用官方源重新生成（CI 没有镜像）：

```bash
./gradlew --stop
$env:npm_config_registry='https://registry.npmjs.org'
./gradlew kotlinUpgradePackageLock
```

CI 会校验提交的 lock 文件，忘记重新生成会让构建失败，而不是慢慢漂移。
