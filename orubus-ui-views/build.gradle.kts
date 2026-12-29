plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("maven-publish")
}

android {
    namespace = "app.orubus.ui.views"
    compileSdk = 35
    publishing { singleVariant("release") }

    defaultConfig {
        minSdk = 24
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    lint { abortOnError = false }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    implementation(project(":orubus-shaders"))
    implementation("androidx.dynamicanimation:dynamicanimation:1.0.0")
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                groupId = "com.github.orubus-dev.orubus-graphics-ui"
                artifactId = "orubus-ui-views"
            }
        }
    }
}
