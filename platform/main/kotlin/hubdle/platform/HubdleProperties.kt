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

    public object Logging {
        public const val Enabled: String = "hubdle.logging.enabled"
    }

    public object Pom {
        public const val ScmUrl: String = "pom.scm.url"
    }

    public object Project {
        public const val Group: String = "project.group"
        public const val MainProjectName: String = "main.project.name"
    }

    public object Semver {
        public const val TagPrefix: String = "semver.tagPrefix"
    }
}
