@file:Suppress("PackageDirectoryMismatch")

package com.kotlin.jvm.android.library

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest

class GreetingTest {

    @Test
    fun greeting() {
        assertEquals("Hello, Hubdle!", greeting("Hubdle"))
    }

    @Test
    fun greetings() = runTest {
        assertEquals(listOf("Hello, A!", "Hello, B!"), greetings("A", "B").toList())
    }
}
