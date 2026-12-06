package com.kotlin.multiplatform

import kotlin.test.Test
import kotlin.test.assertEquals

class KotlinWasmJsTest {

    @Test
    fun greeting() {
        assertEquals("Hello Wasm JS", KotlinWasmJs.greeting)
    }
}
