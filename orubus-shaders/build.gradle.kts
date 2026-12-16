// orubus-shaders — pure Kotlin module holding the AGSL shader sources shared
// by the Compose and View frontends. No Android dependencies.
plugins {
    kotlin("jvm")
    id("maven-publish")
}

kotlin {
    jvmToolchain(17)
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("maven") {
                from(components["kotlin"])
                groupId = "com.github.orubus-dev.orubus-graphics-ui"
                artifactId = "orubus-shaders"
            }
        }
    }
}
