import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
    alias(libs.plugins.android.kmp.library)
    `maven-publish`
}

group = "dev.ralva"
version = rootProject.version

ktlint {
    version.set(libs.versions.ktlint.get())
    filter {
        exclude("**/build/**")
    }
}

detekt {
    buildUponDefaultConfig.set(true)
    config.setFrom(rootProject.files("config/detekt/detekt.yml"))
    source.setFrom(files("src/commonMain/kotlin", "src/androidMain/kotlin", "src/jvmTest/kotlin"))
}

kotlin {
    explicitApi()
    androidLibrary {
        namespace = "dev.ralva.shared.room"
        compileSdk = 36
        minSdk = 24
        compilerOptions {
            allWarningsAsErrors.set(true)
        }
    }

    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            allWarningsAsErrors.set(true)
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":"))
            api(libs.kotlinx.coroutines.core)
        }
        androidMain.dependencies {
            api(libs.androidx.room.runtime)
            implementation(libs.androidx.room.ktx)
            implementation(libs.androidx.sqlite)
            implementation(libs.sqlcipher.android)
            implementation(libs.kotlinx.coroutines.android)
        }
        jvmTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kotlin.test.junit5)
            implementation(libs.junit.jupiter)
            runtimeOnly(libs.junit.platform.launcher)
        }
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

fun gradleOrEnv(
    property: String,
    env: String,
): String? = providers.gradleProperty(property).orElse(providers.environmentVariable(env)).orNull

publishing {
    publications.withType<MavenPublication>().configureEach {
        pom {
            name.set("shared-room")
            description.set("Optional Room snapshot cache and SQLCipher builder helpers for Ralva apps.")
            url.set("https://github.com/ralvarez-kt/shared")
            licenses {
                license {
                    name.set("UNLICENSED")
                }
            }
        }
    }
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/ralvarez-kt/shared")
            credentials {
                username = gradleOrEnv("gpr.user", "GITHUB_ACTOR")
                password = gradleOrEnv("gpr.token", "GITHUB_TOKEN")
            }
        }
    }
}
