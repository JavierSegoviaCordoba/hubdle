package com.kotlin.jvm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class KotlinJvmIntegrationTest {

    @Test
    fun greeting() = runTest { assertEquals("Hello", KotlinJvm.greeting()) }
}
