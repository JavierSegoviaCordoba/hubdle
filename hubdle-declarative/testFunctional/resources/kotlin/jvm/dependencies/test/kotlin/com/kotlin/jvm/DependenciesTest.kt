package com.kotlin.jvm

import kotlin.reflect.full.declaredMemberFunctions
import kotlin.test.Test
import kotlin.test.assertEquals

class DependenciesTest {

    @Test
    fun greeting() {
        assertEquals("Hello", Dependencies.greeting())
    }

    @Test
    fun functions() {
        val functions: List<String> = Dependencies::class.declaredMemberFunctions.map { function -> function.name }
        assertEquals(listOf("greeting"), functions)
    }
}
