package com.kotlin.jvm.testing

import java.io.File
import kotlin.test.Test
import kotlin.test.fail

class FlakyTest {

    @Test
    fun flaky() {
        val marker: File = File("build/flaky-marker")
        if (!marker.exists()) {
            marker.parentFile.mkdirs()
            marker.writeText("failed once")
            fail("The first run fails")
        }
    }
}
