package com.example.testkit

import kotlin.reflect.full.declaredMemberFunctions
import kotlin.test.Test
import kotlin.test.assertEquals

class ExampleFunctionalTest {

    @Test
    fun functions() {
        val functions: List<String> =
            ExamplePlugin::class.declaredMemberFunctions.map { function -> function.name }
        assertEquals(listOf("apply"), functions)
    }
}
