@file:Suppress("PackageDirectoryMismatch")

package com.kotlin.jvm.android.library

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.map

public fun greeting(name: String): String = "Hello, $name!"

public fun greetings(vararg names: String): Flow<String> = names.asFlow().map(::greeting)

@Composable public fun Greeting(name: String): String = remember(name) { greeting(name) }
