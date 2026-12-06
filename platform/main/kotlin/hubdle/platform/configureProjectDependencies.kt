package hubdle.platform

import hubdle.platform.dsl.Dependencies
import hubdle.platform.dsl.DependencyDeclaration
import hubdle.platform.dsl.HasDependencies
import hubdle.platform.dsl.ProjectDependencyDeclaration
import org.gradle.api.Project
import org.gradle.api.provider.Provider

public class DependencyConfigurations(
    public val api: String,
    public val implementation: String,
    public val compileOnly: String,
    public val runtimeOnly: String,
)

public fun Project.configureDependencies(
    data: Provider<out HasDependencies>,
    configurations: DependencyConfigurations,
) {
    val dependencies: Dependencies = data.flatMap(HasDependencies::dependencies).orNull ?: return
    addDependencies(configurations.api, dependencies.api())
    addDependencies(configurations.implementation, dependencies.implementation())
    addDependencies(configurations.compileOnly, dependencies.compileOnly())
    addDependencies(configurations.runtimeOnly, dependencies.runtimeOnly())
}

private fun Project.addDependencies(
    configuration: String,
    declarations: Provider<List<DependencyDeclaration>>,
) {
    for (declaration: DependencyDeclaration in declarations.orNull.orEmpty()) {
        dependencies.add(configuration, notation(declaration))
    }
}

private fun Project.notation(declaration: DependencyDeclaration): Any =
    when (declaration) {
        is DependencyDeclaration.StringValue -> declaration.value()
        is ProjectDependencyDeclaration ->
            dependencies.project(mapOf(PATH to declaration.project().get()))
    }

private const val PATH: String = "path"
