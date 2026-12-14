@file:Suppress("PackageDirectoryMismatch")

package com.kotlin.jvm.sandbox.project.multiplatform.nativ

import kotlin.test.Test

class NTest {

    @Test
    fun nTest() {
        require(n() == "N")
    }
}
