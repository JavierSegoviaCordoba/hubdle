@file:Suppress("ConstPropertyName")

package hubdle.platform

public object HubdleProperties {

    public object Logging {
        public const val Enabled: String = "hubdle.logging.enabled"
    }

    public object Project {
        public const val Group: String = "project.group"
    }

    public object Semver {
        public const val TagPrefix: String = "semver.tagPrefix"
    }
}
