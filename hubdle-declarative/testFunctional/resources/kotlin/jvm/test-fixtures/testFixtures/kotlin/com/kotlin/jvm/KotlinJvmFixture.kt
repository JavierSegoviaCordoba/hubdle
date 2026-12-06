package com.kotlin.jvm

import kotlin.reflect.full.declaredMemberFunctions

object KotlinJvmFixture {

    val greeting: String = KotlinJvm.greeting()

    val functions: List<String> =
        KotlinJvm::class.declaredMemberFunctions.map { function -> function.name }
}
