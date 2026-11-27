package io.github.shijianjs.ktjs.dockview.demo

import io.github.shijianjs.ktjs.dom.attribute.Attribute
import io.github.shijianjs.ktjs.dom.attribute.dataAttribute
import web.html.HTMLElement

/**
 * The `data-*` hooks this demo writes, each declared once.
 *
 * A `dataset["name"]` call site spells the name again, where a typo compiles and silently
 * selects nothing. Here the name exists once and the call site is a typed assignment.
 */

/** Which dockview panel a tab hosts. */
val HTMLElement.dataPanelAttr: Attribute<String>
    get() = dataAttribute("panel")

/** Which renderer a dockview panel uses. */
val HTMLElement.dataRendererAttr: Attribute<String>
    get() = dataAttribute("renderer")
