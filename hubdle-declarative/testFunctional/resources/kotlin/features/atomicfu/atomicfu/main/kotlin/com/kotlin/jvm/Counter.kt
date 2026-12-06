package com.kotlin.jvm

import kotlinx.atomicfu.atomic

class Counter {

    private val count = atomic(0)

    fun increment(): Int = count.incrementAndGet()
}
