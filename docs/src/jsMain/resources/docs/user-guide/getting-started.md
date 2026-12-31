---
sidebar_position: 2
---

# Getting started

## Depend on the wrapper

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

The published version is `{npm version}-kt.{revision}`, so `8.11.1-kt.1` is `dockview` 8.11.1 with the
first wrapper revision. The npm package itself is declared by the module, so a consumer adds nothing
else to `package.json`.

Building this repository, running the tests and refreshing the lock file are covered in
[Development quick start](../development/quick-start.md).

## The stylesheet is not optional

`dockview` ships its CSS separately, at `dockview/dist/styles/dockview.css`. A page that never loads
it gets a layout with no borders, no tabs and no drag handles — and no error in the console.

```html
<link rel="stylesheet" href="dockview.css">
```

```javascript
import "dockview/dist/styles/dockview.css"; // a bundler that understands CSS imports
```

:::warning Inside a shadow root
Document stylesheets do not cross a shadow boundary. If your page draws the dock inside its own shadow
tree (this demo does), copy the sheet's rules into an adopted stylesheet — the demo's
`DemoPage.addLinkedSheet("dockview.css")` does that, and re-points `:root` at `:host` so the theme's
CSS variables still resolve.
:::

## The first dock

The host has to have a height before the dock is created: upstream measures its container, and a zero
height gives every group a zero size.

```kotlin
val host = document.createElement(HtmlTagName.div).also { element ->
    element.style.width = "100%"
    element.style.height = "420px"
    document.body.append(element)
}

val api = createDockview(
    host,
    dockviewComponentOptions(createComponent = { options ->
        // One renderer per panel; `options.name` is the component name the options registered.
        PanelRenderer(document.createElement(HtmlTagName.div))
    }) {
        theme = themeDark
    },
)

api.addPanel(addPanelOptions { id = "alpha"; component = "text"; title = "Alpha" })
```

`component` in `addPanelOptions` names the renderer: every panel that passes the same name gets a new
object from the factory. The factory is where a page keeps its own state — the demo pushes every
renderer into a list so a language switch can rewrite their copy.

Building this repository, running the tests and refreshing the lock file are covered in
[Development quick start](../development/quick-start.md).
