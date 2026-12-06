package hubdle.platform

import hubdle.platform.dsl.Dependencies
import hubdle.platform.dsl.DependencyDeclaration
import hubdle.platform.dsl.HasDependencies
import hubdle.platform.dsl.ProjectDependencyDeclaration
import org.gradle.api.provider.Provider
import org.jetbrains.kotlin.gradle.plugin.KotlinDependencyHandler
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

public fun KotlinSourceSet.configureDependencies(data: Provider<out HasDependencies>) {
    val dependencies: Dependencies = data.flatMap(HasDependencies::dependencies).orNull ?: return
    dependencies { handler: KotlinDependencyHandler ->
        for (declaration: DependencyDeclaration in dependencies.api().orNull.orEmpty()) {
            handler.api(handler.notation(declaration))
        }
        for (declaration: DependencyDeclaration in dependencies.implementation().orNull.orEmpty()) {
            handler.implementation(handler.notation(declaration))
        }
        for (declaration: DependencyDeclaration in dependencies.compileOnly().orNull.orEmpty()) {
            handler.compileOnly(handler.notation(declaration))
        }
        for (declaration: DependencyDeclaration in dependencies.runtimeOnly().orNull.orEmpty()) {
            handler.runtimeOnly(handler.notation(declaration))
        }
    }
}

private fun KotlinDependencyHandler.notation(declaration: DependencyDeclaration): Any =
    when (declaration) {
        is DependencyDeclaration.StringValue -> declaration.value()
        is ProjectDependencyDeclaration -> project(declaration.project().get())
    }
