package com.kotlin.jvm.testing

import kotlin.test.Test
import kotlin.test.assertNotNull

class TestingAndroidLibraryTest {

    @Test
    fun testKitDir() {
        assertNotNull(System.getProperty("org.gradle.testkit.dir"))
    }
}
