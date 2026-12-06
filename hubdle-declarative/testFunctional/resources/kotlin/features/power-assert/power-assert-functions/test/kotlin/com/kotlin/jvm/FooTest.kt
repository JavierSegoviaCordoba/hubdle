package com.kotlin.jvm

import kotlin.test.Test
import kotlin.test.assertTrue

class FooTest {

    @Test
    fun test() {
        val foo = "FOO"
        val bar = "BAR"
        assertTrue(foo == bar)
    }
}
