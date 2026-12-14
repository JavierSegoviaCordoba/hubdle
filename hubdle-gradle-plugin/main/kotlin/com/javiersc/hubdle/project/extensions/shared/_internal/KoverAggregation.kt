package com.javiersc.hubdle.project.extensions.shared._internal

/** Names and paths of the tasks and reports of the Kover settings plugin. */
internal object KoverAggregation {

    /** In every project, it collects the classes and the coverage of the project. */
    const val GenerateArtifactTaskName: String = "koverGenerateArtifact"

    const val HtmlReportTaskName: String = "koverHtmlReport"

    const val XmlReportTaskName: String = "koverXmlReport"

    /** Relative to the build directory of the root project. */
    const val XmlReportPath: String = "reports/kover/report.xml"
}
