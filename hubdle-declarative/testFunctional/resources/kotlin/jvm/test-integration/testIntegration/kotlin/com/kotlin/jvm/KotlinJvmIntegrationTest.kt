package com.kotlin.jvm

import kotlin.reflect.full.declaredMemberFunctions
import kotlin.test.Test
import kotlin.test.assertEquals

class KotlinJvmIntegrationTest {

    @Test
    fun greeting() {
        assertEquals(KotlinJvm.greeting(), KotlinJvmFixture.greeting)
    }

    @Test
    fun functions() {
        val functions: List<String> =
            KotlinJvm::class.declaredMemberFunctions.map { function -> function.name }
        assertEquals(listOf("greeting"), functions)
    }
}
