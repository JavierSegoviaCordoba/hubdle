package com.javiersc.hubdle.project.extensions.config.binary.compatibility.validator

import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import com.javiersc.hubdle.project.extensions._internal.getHubdleExtension
import com.javiersc.hubdle.project.extensions._internal.withKotlin
import com.javiersc.hubdle.project.extensions.apis.HubdleConfigurableExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleEnableableExtension
import com.javiersc.hubdle.project.extensions.config.hubdleConfig
import com.javiersc.hubdle.project.tasks._internal.lifecycle.FixChecksTask
import javax.inject.Inject
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.provider.Property
import org.gradle.api.tasks.TaskProvider
import org.jetbrains.kotlin.gradle.dsl.abi.AbiValidationExtension
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

@HubdleDslMarker
public open class HubdleConfigBinaryCompatibilityValidatorExtension
@Inject
constructor(project: Project) : HubdleConfigurableExtension(project) {

    override val isEnabled: Property<Boolean> = property { false }

    override val requiredExtensions: Set<HubdleEnableableExtension>
        get() = setOf(hubdleConfig)

    @ExperimentalAbiValidation
    public fun abiValidation(action: Action<AbiValidationExtension>) {
        afterConfigurable { project.withKotlin { abiValidation(action) } }
    }

    @OptIn(ExperimentalAbiValidation::class)
    override fun Project.defaultConfiguration() {
        lazyConfigurable {
            withKotlin {
                val updateKotlinAbi: TaskProvider<Task> = abiValidation.updateTaskProvider
                tasks.named(FixChecksTask.NAME).configure { task: Task ->
                    task.dependsOn(updateKotlinAbi)
                }
            }
        }
    }
}

internal val Project.hubdleBinaryCompatibilityValidator:
    HubdleConfigBinaryCompatibilityValidatorExtension
    get() = getHubdleExtension()

internal val HubdleEnableableExtension.hubdleBinaryCompatibilityValidator:
    HubdleConfigBinaryCompatibilityValidatorExtension
    get() = getHubdleExtension()
