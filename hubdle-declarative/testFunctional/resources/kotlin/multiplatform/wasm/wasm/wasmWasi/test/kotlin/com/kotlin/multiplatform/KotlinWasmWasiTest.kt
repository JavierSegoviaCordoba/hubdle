package com.kotlin.multiplatform

import kotlin.test.Test
import kotlin.test.assertEquals

class KotlinWasmWasiTest {

    @Test
    fun greeting() {
        assertEquals("Hello Wasm WASI", KotlinWasmWasi.greeting)
    }
}
