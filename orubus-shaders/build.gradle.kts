// orubus-shaders — pure Kotlin module holding the AGSL shader sources shared
// by the Compose and View frontends. No Android dependencies.
plugins {
    kotlin("jvm")
    id("maven-publish")
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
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
