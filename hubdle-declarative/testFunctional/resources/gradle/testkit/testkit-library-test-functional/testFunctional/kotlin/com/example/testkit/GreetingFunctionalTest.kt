package com.example.testkit

import kotlin.test.Test
import kotlin.test.assertTrue

class GreetingFunctionalTest {

    @Test
    fun `the library is available in the functional tests`() {
        assertTrue(Greeting.MESSAGE.isNotBlank())
    }
}
