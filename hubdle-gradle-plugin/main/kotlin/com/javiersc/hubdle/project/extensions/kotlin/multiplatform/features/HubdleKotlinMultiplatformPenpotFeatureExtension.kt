package com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features

import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import com.javiersc.hubdle.project.extensions._internal.COMMON_MAIN
import com.javiersc.hubdle.project.extensions._internal.getHubdleExtension
import com.javiersc.hubdle.project.extensions._internal.library
import com.javiersc.hubdle.project.extensions._internal.prepareKotlinIdeaImport
import com.javiersc.hubdle.project.extensions.apis.BaseHubdleExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleConfigurableExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleEnableableExtension
import com.javiersc.hubdle.project.extensions.apis.enableAndExecute
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.jetbrains_compose_foundation
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.jetbrains_compose_material3
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.jetbrains_compose_runtime
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.jetbrains_compose_ui
import com.javiersc.hubdle.project.extensions.kotlin._internal.forKotlinSetsDependencies
import com.javiersc.hubdle.project.extensions.kotlin.features.shared.hubdleComposeFeature
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.PenpotAccessToken
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.PenpotETagValueSource
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot.tasks.CheckPenpotTokensTask
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot.tasks.GeneratePenpotTokensTask
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot.tasks.PenpotFileTask
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot.tasks.UpdatePenpotTokensTask
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.hubdleKotlinMultiplatform
import com.javiersc.hubdle.project.tasks._internal.lifecycle.FixChecksTask
import com.javiersc.hubdle.project.tasks._internal.lifecycle.GenerateTask
import com.javiersc.kotlin.stdlib.TransformString
import javax.inject.Inject
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.logging.Logging
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.specs.Spec
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.mapProperty
import org.gradle.kotlin.dsl.newInstance
import org.gradle.kotlin.dsl.of
import org.gradle.kotlin.dsl.property
import org.gradle.kotlin.dsl.register
import org.gradle.language.base.plugins.LifecycleBasePlugin
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Generates a Compose theme from the design tokens of a Penpot file.
 *
 * The tokens are committed as DTCG JSON in `common/main/penpot/tokens.json`:
 * - `updatePenpotTokens` downloads them, and `fixChecks` runs it;
 * - `checkPenpotTokens` fails, in `check`, if they differ from Penpot;
 * - `generatePenpotTokens` generates the theme into the build directory before Kotlin compiles.
 *
 * Penpot needs an access token in the `PENPOT_ACCESS_TOKEN` environment variable or Gradle
 * property. Without it, the update and the check are skipped, except in CI, where they fail.
 */
@HubdleDslMarker
public open class HubdleKotlinMultiplatformPenpotFeatureExtension
@Inject
constructor(project: Project) : HubdleConfigurableExtension(project) {

    override val isEnabled: Property<Boolean> = property { false }

    override val requiredExtensions: Set<HubdleEnableableExtension>
        get() = setOf(hubdleKotlinMultiplatform, hubdleComposeFeature)

    /** The id of the Penpot file, as in `…/workspace?file-id=<id>`. */
    public val fileId: Property<String> = propertyOptional()

    @HubdleDslMarker
    public fun fileId(id: String) {
        fileId.set(id)
    }

    /** The Penpot instance, `https://design.penpot.app` by default. */
    public val server: Property<String> = property { "https://design.penpot.app" }

    @HubdleDslMarker
    public fun server(url: String) {
        server.set(url)
    }

    /** The package of the generated theme, `<group>.<project name>` by default. */
    public val packageName: Property<String> = property { "$group.${this.name}".replace("-", ".") }

    @HubdleDslMarker
    public fun packageName(name: String) {
        packageName.set(name)
    }

    /** The name of the theme: `Knorvic` generates `KnorvicTheme`. The project name by default. */
    public val name: Property<String> = property { this.name.TransformString() }

    @HubdleDslMarker
    public fun name(name: String) {
        this.name.set(name)
    }

    /** The committed tokens file, `common/main/penpot/tokens.json` by default. */
    public val tokensFile: RegularFileProperty =
        project.objects
            .fileProperty()
            .convention(project.layout.projectDirectory.file("common/main/penpot/tokens.json"))

    @HubdleDslMarker
    public fun tokensFile(path: String) {
        tokensFile.set(project.layout.projectDirectory.file(path))
    }

    /**
     * The visibility of the token values. They are [Visibility.Private] by default, so other
     * modules read the tokens only through the theme.
     */
    public val tokenVisibility: Property<Visibility> = property { Visibility.Private }

    @HubdleDslMarker
    public fun tokenVisibility(visibility: Visibility) {
        tokenVisibility.set(visibility)
    }

    public val material3: Material3 = project.objects.newInstance()

    /** The theme also provides `MaterialTheme`, from the tokens that match its slots. */
    @HubdleDslMarker
    public fun material3(action: Action<Material3> = Action {}) {
        material3.isEnabled.set(true)
        action.execute(material3)
    }

    public enum class Visibility(internal val keyword: String) {
        Private("private"),
        Internal("internal"),
        Public("public"),
    }

    /**
     * The tokens match Material's slots by name, as `color.on-primary` with `onPrimary` and
     * `type.display-lg` with `displayLarge`. The exceptions map the rest, by full token name.
     */
    @HubdleDslMarker
    public open class Material3 @Inject constructor(objects: ObjectFactory) {

        public val isEnabled: Property<Boolean> = objects.property<Boolean>().convention(false)

        public val colors: MapProperty<String, String> = objects.mapProperty()

        public val typography: MapProperty<String, String> = objects.mapProperty()

        public val shapes: MapProperty<String, String> = objects.mapProperty()

        /** `color("color.danger", slot = "error")` */
        @HubdleDslMarker
        public fun color(token: String, slot: String) {
            colors.put(token, slot)
        }

        /** `typography("type.heading", slot = "headlineMedium")` */
        @HubdleDslMarker
        public fun typography(token: String, slot: String) {
            typography.put(token, slot)
        }

        /** `shape("radius.full", slot = "extraLarge")` */
        @HubdleDslMarker
        public fun shape(token: String, slot: String) {
            shapes.put(token, slot)
        }
    }

    override fun Project.defaultConfiguration() {
        lazyConfigurable {
            registerPenpotTasks()
            addComposeDependencies()
        }
    }

    private fun Project.addComposeDependencies() {
        val aliases: List<String> = penpotComposeLibraries(material3 = material3.isEnabled.get())
        forKotlinSetsDependencies(COMMON_MAIN) {
            aliases.forEach { alias -> implementation(library(alias)) }
        }
    }

    private fun registerPenpotTasks() {
        val token: Provider<String> =
            project.providers
                .environmentVariable(PenpotAccessToken)
                .orElse(project.providers.gradleProperty(PenpotAccessToken))
                .filter(String::isNotBlank)
        val isCi: Provider<Boolean> =
            project.providers
                .environmentVariable("CI")
                .map { it.equals("true", ignoreCase = true) || it == "1" }
                .orElse(false)

        fun PenpotFileTask.configureFile() {
            server.set(this@HubdleKotlinMultiplatformPenpotFeatureExtension.server)
            fileId.set(this@HubdleKotlinMultiplatformPenpotFeatureExtension.fileId)
            this.token.set(token)
        }

        val update: TaskProvider<UpdatePenpotTokensTask> =
            project.tasks.register<UpdatePenpotTokensTask>(UpdatePenpotTokensTask.NAME)
        update.configure { task ->
            task.configureFile()
            task.tokensFile.set(tokensFile)
            task.onlyIf(PenpotTokenSpec, penpotTokenSpec(task.name, token, isCi))
        }

        val etag: Provider<String> =
            project.providers.of(PenpotETagValueSource::class) { source ->
                source.parameters.server.set(server)
                source.parameters.fileId.set(fileId)
                source.parameters.token.set(token)
            }

        val check: TaskProvider<CheckPenpotTokensTask> =
            project.tasks.register<CheckPenpotTokensTask>(CheckPenpotTokensTask.NAME)
        check.configure { task ->
            task.configureFile()
            task.etag.set(etag)
            task.tokensFile.set(tokensFile)
            task.result.set(project.layout.buildDirectory.file("penpot/${task.name}/etag.txt"))
            task.onlyIf(PenpotTokenSpec, penpotTokenSpec(task.name, token, isCi))
            task.mustRunAfter(update)
        }

        val generate: TaskProvider<GeneratePenpotTokensTask> =
            project.tasks.register<GeneratePenpotTokensTask>(GeneratePenpotTokensTask.NAME)
        generate.configure { task ->
            task.tokensFile.set(tokensFile)
            task.packageName.set(packageName)
            task.themeName.set(name)
            task.tokenVisibility.set(tokenVisibility.map { it.keyword })
            task.material3.set(material3.isEnabled)
            task.material3Colors.set(material3.colors)
            task.material3Typography.set(material3.typography)
            task.material3Shapes.set(material3.shapes)
            task.outputDir.set(project.layout.buildDirectory.dir("generated/penpot/kotlin"))
            task.mustRunAfter(update)
        }

        project.tasks.named(LifecycleBasePlugin.CHECK_TASK_NAME).configure { it.dependsOn(check) }
        project.tasks.named(FixChecksTask.NAME).configure { it.dependsOn(update) }
        project.tasks.named(GenerateTask.NAME).configure { it.dependsOn(generate) }
        project.prepareKotlinIdeaImport.configure { it.dependsOn(generate) }
        project.extensions.getByType<KotlinMultiplatformExtension>().sourceSets.named(
            "commonMain"
        ) { sourceSet ->
            sourceSet.kotlin.srcDir(generate)
        }
    }
}

private const val PenpotTokenSpec: String =
    "a Penpot access token is set in PENPOT_ACCESS_TOKEN, or the build runs in CI"

/** The Hubdle catalog aliases of the Compose libraries that the generated theme uses. */
internal fun penpotComposeLibraries(material3: Boolean): List<String> =
    listOfNotNull(
        jetbrains_compose_runtime,
        jetbrains_compose_foundation,
        jetbrains_compose_ui,
        jetbrains_compose_material3.takeIf { material3 },
    )

/** Without a token, the Penpot tasks are skipped locally and fail in CI. */
internal fun penpotTokenSpec(
    taskName: String,
    token: Provider<String>,
    isCi: Provider<Boolean>,
): Spec<Task> = Spec {
    val run: Boolean = token.isPresent || isCi.get()
    if (!run) {
        Logging.getLogger(HubdleKotlinMultiplatformPenpotFeatureExtension::class.java)
            .warn(
                "w: $taskName is skipped: set PENPOT_ACCESS_TOKEN (environment variable or " +
                    "Gradle property) with a Penpot access token to compare the tokens with Penpot"
            )
    }
    run
}

public interface HubdleKotlinMultiplatformPenpotDelegateFeatureExtension : BaseHubdleExtension {

    public val penpot: HubdleKotlinMultiplatformPenpotFeatureExtension
        get() = project.getHubdleExtension()

    @HubdleDslMarker
    public fun penpot(action: Action<HubdleKotlinMultiplatformPenpotFeatureExtension> = Action {}) {
        penpot.enableAndExecute(action)
    }
}
