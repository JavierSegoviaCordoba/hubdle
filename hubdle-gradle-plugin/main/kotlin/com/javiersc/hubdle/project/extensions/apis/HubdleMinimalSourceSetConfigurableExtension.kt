package com.javiersc.hubdle.project.extensions.apis

import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import com.javiersc.kotlin.stdlib.capitalize
import org.gradle.api.Action
import org.gradle.api.NamedDomainObjectProvider
import org.gradle.api.Project

public abstract class HubdleMinimalSourceSetConfigurableExtension<T : Any>(project: Project) :
    HubdleConfigurableExtension(project) {

    override val project: Project
        get() = super.project

    internal open val targetName: String? = null

    public abstract val main: NamedDomainObjectProvider<out T>

    @HubdleDslMarker
    public fun main(action: Action<T>) {
        lazyConfigurable { main.configure(action) }
    }

    public abstract val test: NamedDomainObjectProvider<out T>

    @HubdleDslMarker
    public fun test(action: Action<T>) {
        lazyConfigurable { test.configure(action) }
    }

    @HubdleDslMarker
    public fun sourceSet(name: String, action: Action<T>) {
        lazyConfigurable { namedSourceSet(name).configure(action) }
    }

    internal abstract fun namedSourceSet(name: String): NamedDomainObjectProvider<out T>

    internal fun calculateName(name: String): String =
        if (targetName != null) "${targetName}${name.capitalize()}" else name
}
