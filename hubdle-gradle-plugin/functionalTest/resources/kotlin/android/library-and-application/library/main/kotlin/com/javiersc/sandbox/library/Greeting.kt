package com.javiersc.sandbox.library

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.map

public fun greeting(name: String): String = "Hello, $name!"

public fun greetings(vararg names: String): Flow<String> = names.asFlow().map(::greeting)

@Composable
public fun Greeting(name: String) {
    BasicText(text = greeting(name))
}
