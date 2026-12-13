package com.javiersc.hubdle.project.extensions.shared._internal

/** Names and paths of the root project reports of the Kover settings plugin. */
internal object KoverAggregation {

    const val HtmlReportTaskName: String = "koverHtmlReport"

    const val XmlReportTaskName: String = "koverXmlReport"

    /** Relative to the build directory of the root project. */
    const val XmlReportPath: String = "reports/kover/report.xml"
}
