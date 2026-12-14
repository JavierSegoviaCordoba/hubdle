package com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot.tasks

import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.PenpotClient
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.PenpotComposeGenerator
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.PenpotGeneratedCode
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.PenpotGenerationException
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.PenpotGeneratorConfig
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.PenpotMaterial3Config
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.PenpotTokens
import java.io.File
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.plugins.BasePlugin
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.language.base.plugins.LifecycleBasePlugin
import org.gradle.work.DisableCachingByDefault

private const val PenpotGroup: String = "penpot"

/** The Penpot file a task talks to, and the access token, which is never a task input. */
public interface PenpotFileTask {

    @get:Input public val server: Property<String>

    @get:Input public val fileId: Property<String>

    @get:Internal public val token: Property<String>
}

private fun PenpotFileTask.client(): PenpotClient {
    val token: String =
        token.orNull
            ?: throw GradleException(
                "Set the PENPOT_ACCESS_TOKEN environment variable or Gradle property with a " +
                    "Penpot access token (Penpot → Your account → Access tokens)"
            )
    return PenpotClient(server = server.get(), token = token)
}

/**
 * Downloads the Penpot tokens into the committed tokens file, with sorted keys so a diff only shows
 * what changed. `fixChecks` runs it.
 */
@DisableCachingByDefault(because = "It downloads the current tokens from Penpot")
public abstract class UpdatePenpotTokensTask : DefaultTask(), PenpotFileTask {

    init {
        group = PenpotGroup
        description = "Downloads the Penpot tokens into the committed tokens file"
        outputs.upToDateWhen { false }
    }

    @get:OutputFile public abstract val tokensFile: RegularFileProperty

    @TaskAction
    public fun run() {
        val tokens: String = PenpotTokens.normalize(client().fileTokens(fileId.get()))
        tokensFile.get().asFile.apply {
            parentFile.mkdirs()
            writeText(tokens)
        }
    }

    public companion object {
        public const val NAME: String = "updatePenpotTokens"
    }
}

/**
 * Fails if the Penpot tokens differ from the committed tokens file. The ETag of the Penpot file is
 * an input, so it comes from the build cache while neither the file nor the tokens change.
 */
@CacheableTask
public abstract class CheckPenpotTokensTask : DefaultTask(), PenpotFileTask {

    init {
        group = LifecycleBasePlugin.VERIFICATION_GROUP
        description = "Checks that the committed tokens file has the current Penpot tokens"
        outputs.cacheIf("the Penpot file ETag is known") { etag.isPresent }
    }

    @get:Inject protected abstract val objects: ObjectFactory

    @get:Input @get:Optional public abstract val etag: Property<String>

    @get:Internal public abstract val tokensFile: RegularFileProperty

    /** The tokens file, which can be missing before the first `updatePenpotTokens`. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    public val tokensFileInput: ConfigurableFileCollection =
        objects.fileCollection().from(tokensFile)

    @get:OutputFile public abstract val result: RegularFileProperty

    @TaskAction
    public fun run() {
        val file: File = tokensFile.get().asFile
        val update = "Run `./gradlew ${UpdatePenpotTokensTask.NAME}` and commit $file"
        if (!file.exists()) throw GradleException("There is no Penpot tokens file. $update")
        val remote: String = PenpotTokens.normalize(client().fileTokens(fileId.get()))
        if (remote != file.readText()) {
            throw GradleException("The Penpot tokens changed. $update")
        }
        result.get().asFile.apply {
            parentFile.mkdirs()
            writeText(etag.orNull.orEmpty())
        }
    }

    public companion object {
        public const val NAME: String = "checkPenpotTokens"
    }
}

/** Generates the Compose theme from the committed tokens file, into the build directory. */
@CacheableTask
public abstract class GeneratePenpotTokensTask : DefaultTask() {

    init {
        group = BasePlugin.BUILD_GROUP
        description = "Generates the Compose theme of the Penpot tokens"
    }

    @get:Inject protected abstract val objects: ObjectFactory

    @get:Internal public abstract val tokensFile: RegularFileProperty

    /** The tokens file, which can be missing before the first `updatePenpotTokens`. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    public val tokensFileInput: ConfigurableFileCollection =
        objects.fileCollection().from(tokensFile)

    @get:Input public abstract val packageName: Property<String>

    @get:Input public abstract val themeName: Property<String>

    @get:Input public abstract val tokenVisibility: Property<String>

    @get:Input public abstract val material3: Property<Boolean>

    @get:Input public abstract val material3Colors: MapProperty<String, String>

    @get:Input public abstract val material3Typography: MapProperty<String, String>

    @get:Input public abstract val material3Shapes: MapProperty<String, String>

    @get:OutputDirectory public abstract val outputDir: DirectoryProperty

    @TaskAction
    public fun run() {
        val file: File = tokensFile.get().asFile
        if (!file.exists()) {
            throw GradleException(
                "There is no Penpot tokens file ($file). Run " +
                    "`./gradlew ${UpdatePenpotTokensTask.NAME}` and commit it"
            )
        }
        val config =
            PenpotGeneratorConfig(
                packageName = packageName.get(),
                name = themeName.get(),
                tokenVisibility = tokenVisibility.get(),
                material3 =
                    PenpotMaterial3Config(
                            colors = material3Colors.get(),
                            typography = material3Typography.get(),
                            shapes = material3Shapes.get(),
                        )
                        .takeIf { material3.get() },
            )
        val code: PenpotGeneratedCode =
            try {
                PenpotComposeGenerator(PenpotTokens.parse(file.readText()), config).generate()
            } catch (exception: PenpotGenerationException) {
                throw GradleException(exception.message.orEmpty(), exception)
            }
        code.warnings.forEach { warning -> logger.warn("w: Penpot: $warning") }

        val outputDir: File = outputDir.get().asFile
        outputDir.deleteRecursively()
        val packageDir: File = outputDir.resolve(packageName.get().replace(".", "/"))
        packageDir.mkdirs()
        packageDir.resolve(code.fileName).writeText(code.content)
    }

    public companion object {
        public const val NAME: String = "generatePenpotTokens"
    }
}
