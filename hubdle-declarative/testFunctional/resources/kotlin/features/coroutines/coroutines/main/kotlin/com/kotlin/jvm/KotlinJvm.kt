package com.kotlin.jvm

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf

object KotlinJvm {

    suspend fun greeting(): String = flowOf("Hello").first()
}
