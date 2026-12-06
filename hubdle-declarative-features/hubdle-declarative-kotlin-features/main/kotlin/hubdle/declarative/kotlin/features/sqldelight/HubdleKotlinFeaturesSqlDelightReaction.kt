package hubdle.declarative.kotlin.features.sqldelight

import app.cash.sqldelight.gradle.SqlDelightDatabase as GradleSqlDelightDatabase
import app.cash.sqldelight.gradle.SqlDelightExtension
import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeaturesSqlDelight
import hubdle.declarative.kotlin.features.dsl.SqlDelightDatabase
import hubdle.platform.logLifecycle
import hubdle.platform.withKotlin
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

internal class HubdleKotlinFeaturesSqlDelightReaction :
    Reaction<HubdleKotlinFeaturesSqlDelight, Project> {

    override fun on(data: HubdleKotlinFeaturesSqlDelight, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val databases: List<SqlDelightDatabase> = data.databases().orNull.orEmpty()
            project.withKotlin { _: KotlinProjectExtension ->
                project.pluginManager.apply(SQLDELIGHT_PLUGIN_ID)
            }
            project.pluginManager.withPlugin(SQLDELIGHT_PLUGIN_ID) { _: AppliedPlugin ->
                project.extensions.configure(SqlDelightExtension::class.java) {
                    sqlDelight: SqlDelightExtension ->
                    for (database: SqlDelightDatabase in databases) {
                        sqlDelight.databases.register(database.name().get()) {
                            gradleDatabase: GradleSqlDelightDatabase ->
                            gradleDatabase.configure(database)
                        }
                    }
                }
            }
        }
    }

    private fun GradleSqlDelightDatabase.configure(database: SqlDelightDatabase) {
        val dialect: String? = database.dialect().orNull
        val srcDirs: List<String> = database.srcDirs().orNull ?: listOf(DEFAULT_SRC_DIR)
        packageName.set(database.packageName())
        if (dialect != null) dialect(dialect)
        srcDirs(*srcDirs.toTypedArray())
    }

    companion object {
        const val NAME: String = "sqlDelight"
        const val PATH: String = "hubdle.kotlin.features.sqlDelight"
        private const val SQLDELIGHT_PLUGIN_ID: String = "app.cash.sqldelight"
        private const val DEFAULT_SRC_DIR: String = "main/sqldelight"
    }
}
