import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
    alias(libs.plugins.android.kmp.library)
    `maven-publish`
}

group = "dev.ralva"
version = "0.8.0"

ktlint {
    version.set(libs.versions.ktlint.get())
    filter {
        exclude("**/generated/**")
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
        namespace = "dev.ralva.shared"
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
        androidMain.dependencies {
            implementation(libs.androidx.datastore.preferences)
            implementation(libs.androidx.work.runtime.ktx)
            implementation(libs.kotlinx.coroutines.android)
        }
        commonMain.dependencies {
            api(libs.kotlinx.datetime)
            api(libs.kotlinx.serialization.json)
        }
        jvmTest.dependencies {
            implementation(libs.kotlinx.coroutines.core)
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
            name.set("shared")
            description.set("Kotlin Multiplatform shared primitives for Ralva apps.")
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

configurations
    .matching {
        it.name in
            setOf(
                "jvmCompileClasspath",
                "jvmRuntimeClasspath",
                "jvmTestCompileClasspath",
                "jvmTestRuntimeClasspath",
            )
    }.configureEach {
        resolutionStrategy.activateDependencyLocking()
    }
