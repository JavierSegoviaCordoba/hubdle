package com.kotlin.jvm

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable data class Greeting(val message: String)

object KotlinJvm {

    fun greeting(): String = Json.encodeToString(Greeting.serializer(), Greeting("Hello"))
}
