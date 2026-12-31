---
sidebar_position: 2
---

# 快速开始

## 依赖这个封装

```kotlin
kotlin {
    js {
        browser()
        binaries.library()
    }
    sourceSets {
        jsMain.dependencies {
            implementation("io.github.shijianjs:ktjs-dockview:8.11.1-kt.1")
        }
    }
}
```

发布版本号是 `{npm 版本}-kt.{修订号}`，所以 `8.11.1-kt.1` 是 `dockview` 8.11.1 加上第一个封装修订。
npm 包由模块自己声明，消费方不用再往 `package.json` 里加东西。

仓库的构建、测试与锁文件刷新见[开发快速开始](../development/quick-start.md)。

## 样式表不是可选项

`dockview` 的 CSS 单独发布在 `dockview/dist/styles/dockview.css`。页面不加载它，布局就没有边框、没有
标签页、没有拖拽手柄——而且控制台不会报任何错。

```html
<link rel="stylesheet" href="dockview.css">
```

```javascript
import "dockview/dist/styles/dockview.css"; // 能处理 CSS 导入的打包器
```

:::warning shadow root 内部
文档级样式表不会穿过 shadow 边界。如果你的页面把 dock 画在自己的 shadow 树里（本 demo 就是），
要把样式表的规则拷进一张 adopted stylesheet——demo 的 `DemoPage.addLinkedSheet("dockview.css")`
做的就是这件事，并把 `:root` 重新指向 `:host`，让主题的 CSS 变量仍然能解析。
:::

## 第一个 dock

宿主元素在建 dock 之前必须有高度：上游会量容器，高度为 0 时每个分组都是 0 尺寸。

```kotlin
val host = document.createElement(HtmlTagName.div).also { element ->
    element.style.width = "100%"
    element.style.height = "420px"
    document.body.append(element)
}

val api = createDockview(
    host,
    dockviewComponentOptions(createComponent = { options ->
        // 每个面板一个渲染器；`options.name` 是选项里注册的组件名。
        PanelRenderer(document.createElement(HtmlTagName.div))
    }) {
        theme = themeDark
    },
)

api.addPanel(addPanelOptions { id = "alpha"; component = "text"; title = "Alpha" })
```

`addPanelOptions` 里的 `component` 就是渲染器名：每个传同一个名字的面板都会从工厂拿到一个新对象。
工厂也是页面放自己状态的地方——demo 把每个渲染器收进一个列表，这样切换语言时能改写它们的文案。

仓库的构建、测试与锁文件刷新见[开发快速开始](../development/quick-start.md)。
