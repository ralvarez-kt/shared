import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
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
    source.setFrom(files("src/commonMain/kotlin", "src/jvmTest/kotlin"))
}

kotlin {
    explicitApi()
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            allWarningsAsErrors.set(true)
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":"))
            api("io.ktor:ktor-client-core:3.6.2")
            api(libs.kotlinx.coroutines.core)
        }
        jvmTest.dependencies {
            implementation("io.ktor:ktor-client-mock:3.6.2")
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
            name.set("shared-ktor")
            description.set("Optional Ktor ApiRunner adapter for Ralva Kotlin Multiplatform apps.")
            url.set("https://github.com/ralvarez-kt/shared")
            licenses {
                license {
                    name.set("MIT")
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
