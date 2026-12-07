package com.javiersc.hubdle.project.tasks._internal.lifecycle

import com.javiersc.hubdle.project.tasks.HubdleTask
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.provider.Provider
import org.gradle.language.base.plugins.LifecycleBasePlugin.VERIFICATION_GROUP
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault
public open class FixChecksTask : DefaultTask(), HubdleTask {

    init {
        group = VERIFICATION_GROUP
    }

    public companion object {

        public const val NAME: String = "fixChecks"

        public fun register(project: Project) {
            val kotlinUpgradeLockTasks: Provider<List<String>> = project.provider {
                val taskNames: Set<String> = project.tasks.names
                KotlinUpgradeLockTaskNames.mapNotNull { (yarn: String, npm: String) ->
                    listOf(yarn, npm).firstOrNull { name: String -> name in taskNames }
                }
            }
            project.tasks.register(NAME).configure { task: Task ->
                task.dependsOn(kotlinUpgradeLockTasks)
            }
        }

        private val KotlinUpgradeLockTaskNames: List<Pair<String, String>> =
            listOf(
                "kotlinUpgradeYarnLock" to "kotlinUpgradePackageLock",
                "kotlinWasmUpgradeYarnLock" to "kotlinWasmUpgradePackageLock",
            )
    }
}
