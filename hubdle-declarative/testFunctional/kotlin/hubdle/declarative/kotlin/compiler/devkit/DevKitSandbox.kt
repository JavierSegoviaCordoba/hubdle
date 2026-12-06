package hubdle.declarative.kotlin.compiler.devkit

import hubdle.platform.xdlSandbox
import java.io.File

internal fun devKitSandbox(sandboxPath: String): File =
    xdlSandbox(sandboxPath, mapOf(DEVKIT_VERSION_PLACEHOLDER to devKitVersion))

private const val DEVKIT_VERSION_PLACEHOLDER: String = "KOTLIN_COMPILER_PLUGIN_DEVKIT_VERSION"

private const val DEVKIT_VERSION_PROPERTY: String =
    "hubdle.catalog.jetbrains.kotlin.compiler.plugin.devkit.version"

private val devKitVersion: String
    get() =
        checkNotNull(System.getProperty(DEVKIT_VERSION_PROPERTY)) {
            "The '$DEVKIT_VERSION_PROPERTY' system property is missing"
        }
