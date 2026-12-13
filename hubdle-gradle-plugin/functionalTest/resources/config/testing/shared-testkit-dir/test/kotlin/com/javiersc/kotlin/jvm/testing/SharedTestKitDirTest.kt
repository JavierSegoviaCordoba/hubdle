@file:Suppress("PackageDirectoryMismatch")

package com.javiersc.kotlin.jvm.testing

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

class SharedTestKitDirTest {

    @Test
    fun testKitDir() {
        val testKitDir = File(checkNotNull(System.getProperty("org.gradle.testkit.dir")))
        assertEquals("testkit", testKitDir.name)
    }
}
