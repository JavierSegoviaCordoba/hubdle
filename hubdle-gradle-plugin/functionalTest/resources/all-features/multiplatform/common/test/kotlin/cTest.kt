@file:Suppress("PackageDirectoryMismatch")

package com.kotlin.jvm.sandbox.project.multiplatform

import kotlin.test.Test

class CTest {

    @Test
    fun cTest() {
        require(c() == "C")
    }
}
