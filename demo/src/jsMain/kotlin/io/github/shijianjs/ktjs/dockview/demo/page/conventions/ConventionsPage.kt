package io.github.shijianjs.ktjs.dockview.demo.page.conventions

import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.page.bullets
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.invoke
import web.dom.TagName
import web.html.HTMLElement
import web.html.HtmlTagName

/**
 * The rules the library and the demo are both written by, as a list.
 *
 * A list of whole lines is the one case where replacing the collection is right: each line comes from
 * one language, the nodes are this page's own, and nothing above them is touched.
 */
internal class ConventionsPage : DemoPage() {

    private val list: HTMLElement = HtmlTagName.ul { bullets(emptyList()) }

    init {
        val section = SectionBlock.NAME { show() }
        conventionsTexts.bind(section.heading) { textContent = it.heading }
        conventionsTexts.bind(section.hint) { textContent = it.hint }
        section.body.append(list)

        body.append(section.root)
        conventionsTexts {
            val copy = it
            setTitle(copy.title)
            setSummary(copy.summary)
            list.replaceChildren(*copy.lines.map { HtmlTagName.li { textContent = it } }.toTypedArray())
        }
    }

    companion object : ConventionsPageDefaultReference() {
        private val english: ConventionsTexts = ConventionsTexts(
            i18nLang = Langs.EN,
            title = "Conventions",
            summary = "The rules this wrapper follows: declarations only, no dynamic, and every type named the " +
                "way upstream names it.",
            heading = "Rules this module follows",
            hint = "The checklist a review of this module looks for.",
            lines = listOf(
                "One npm package, one Gradle module, one Kotlin package: dockview-core is one entry, so one file group.",
                "Declarations only: no dynamic, and every member mirrors the declaration in dist/cjs/index.d.ts.",
                "Callable events are a function type with a listen extension; nothing re-wraps them in a class.",
                "The wrapper never re-implements upstream: no layout maths, no drag code, only declarations.",
                "A page is a set of components; each sheet belongs to the component that owns it.",
            ),
        )
        private val chinese: ConventionsTexts = ConventionsTexts(
            i18nLang = Langs.ZH_HANS,
            title = "约定",
            summary = "这个封装遵守的规矩：只做声明、不用 dynamic，每个类型都沿用上游的命名。",
            heading = "这个模块遵守的规矩",
            hint = "评审这个模块时照这份清单看。",
            lines = listOf(
                "一个 npm 包一个 Gradle 模块、一个 Kotlin 包：dockview-core 只有一个入口，就按一组文件来。",
                "只做声明：不用 dynamic，每个成员都对着 dist/cjs/index.d.ts 里的同名声明。",
                "可调用事件就是函数类型加 listen 扩展，不再用类去包一层。",
                "封装层从不重实现上游：不写布局计算、不写拖拽逻辑，只做声明。",
                "页面是一组组件；每份样式表都属于持有它的那个组件。",
            ),
        )
        private val conventionsTexts: Translations<ConventionsTexts> = Translations(english, chinese)
    }
}
