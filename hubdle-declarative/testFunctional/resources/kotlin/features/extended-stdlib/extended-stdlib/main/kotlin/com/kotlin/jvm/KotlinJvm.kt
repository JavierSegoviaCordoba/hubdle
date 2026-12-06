package com.kotlin.jvm

import com.javiersc.kotlin.stdlib.isNotNullNorBlank

object KotlinJvm {

    fun hasGreeting(greeting: String?): Boolean = greeting.isNotNullNorBlank()
}
