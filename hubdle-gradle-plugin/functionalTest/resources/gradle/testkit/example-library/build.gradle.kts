hubdle {
    config {
        versioning { //
            isEnabled.set(false)
        }
    }

    kotlin { //
        jvm()
    }

    gradle { //
        testKit()
    }
}
