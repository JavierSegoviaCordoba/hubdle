package com.kotlin.jvm.testing

import kotlin.test.Test
import kotlin.test.assertNull

class TestingCustomTest {

    @Test
    fun testKitDir() {
        println("Custom testing standard stream")
        assertNull(System.getProperty("org.gradle.testkit.dir"))
    }
}
