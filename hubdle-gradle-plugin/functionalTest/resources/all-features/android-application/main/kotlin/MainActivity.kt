@file:Suppress("PackageDirectoryMismatch")

package com.kotlin.jvm.android.application

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.kotlin.jvm.android.library.Greeting

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Greeting(name = "Hubdle") }
    }
}
