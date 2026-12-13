hubdle {
    config {
        versioning { //
            isEnabled.set(false)
        }
    }

    kotlin {
        multiplatform { //
            jvm()
        }
    }

    gradle { //
        testKit()
    }
}
