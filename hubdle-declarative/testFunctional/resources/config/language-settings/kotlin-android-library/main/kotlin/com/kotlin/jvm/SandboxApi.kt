package com.kotlin.jvm

@RequiresOptIn(level = RequiresOptIn.Level.ERROR)
annotation class SandboxApi

@SandboxApi
fun sandboxApi(): Int = 1
