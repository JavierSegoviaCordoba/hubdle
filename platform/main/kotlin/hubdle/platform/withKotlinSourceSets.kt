package hubdle.platform

import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

public fun Project.withKotlinSourceSets(vararg names: String, action: (KotlinSourceSet) -> Unit) {
    withKotlin { kotlin: KotlinProjectExtension ->
        kotlin.sourceSets
            .matching { sourceSet: KotlinSourceSet -> sourceSet.name in names }
            .configureEach { sourceSet: KotlinSourceSet -> action(sourceSet) }
    }
}
