@file:Suppress("ConstPropertyName")

package hubdle.platform

public object HubdleProperties {

    public object Analysis {

        public object Qodana {
            public const val ProjectKey: String = "analysis.qodana.projectKey"
        }

        public object Sonar {
            public const val HostUrl: String = "analysis.sonar.host.url"
            public const val Token: String = "analysis.sonar.token"
            public const val Organization: String = "analysis.sonar.organization"
            public const val ProjectKey: String = "analysis.sonar.projectKey"
            public const val ProjectName: String = "analysis.sonar.projectName"
        }
    }

    public object IntelliJ {
        public const val SinceBuild: String = "intellij.sinceBuild"
        public const val Token: String = "intellij.token"
        public const val Version: String = "intellij.version"
    }

    public object JetBrains {
        public const val MarketplaceCertificateChain: String =
            "jetbrains.marketplace.certificateChain"
        public const val MarketplaceKey: String = "jetbrains.marketplace.key"
        public const val MarketplaceKeyPassphrase: String = "jetbrains.marketplace.keyPassphrase"
    }

    public object Logging {
        public const val Enabled: String = "hubdle.logging.enabled"
    }

    public object Pom {
        public const val Description: String = "pom.description"
        public const val DeveloperEmail: String = "pom.developer.email"
        public const val DeveloperId: String = "pom.developer.id"
        public const val DeveloperName: String = "pom.developer.name"
        public const val LicenseName: String = "pom.license.name"
        public const val LicenseUrl: String = "pom.license.url"
        public const val Name: String = "pom.name"
        public const val ScmConnection: String = "pom.scm.connection"
        public const val ScmDeveloperConnection: String = "pom.scm.developerConnection"
        public const val ScmUrl: String = "pom.scm.url"
        public const val Url: String = "pom.url"
    }

    public object Project {
        public const val Group: String = "project.group"
        public const val MainProjectName: String = "main.project.name"
    }

    public object Publishing {
        public const val NonSemver: String = "publishing.nonSemver"
        public const val Sign: String = "publishing.sign"
    }

    public object Signing {
        public const val GnupgKey: String = "signing.gnupg.key"
        public const val GnupgPassphrase: String = "signing.gnupg.passphrase"
    }

    public object Semver {
        public const val TagPrefix: String = "semver.tagPrefix"
    }
}
