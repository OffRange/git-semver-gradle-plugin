plugins {
    `kotlin-dsl`
    alias(libs.plugins.gradle.pluginPublish)
    `maven-publish`
}

group = "io.github.offrange"
version = "0.3.0"

dependencies {
    implementation(libs.semantic.versioning)
    implementation(libs.jGit)
    implementation(libs.kotlinpoet)
    compileClasspath(libs.android.gradleApi)

    testImplementation(kotlin("test"))
    testImplementation(libs.junit.jupiter.params)
}

java {
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
        freeCompilerArgs.add("-Xjdk-release=17")
    }
}

tasks.test {
    useJUnitPlatform()

    providers.gradleProperty("testGradleVersion").orNull?.let { systemProperty("testGradleVersion", it) }
}

gradlePlugin {
    website = "https://github.com/OffRange/git-semver-gradle-plugin"
    vcsUrl = "https://github.com/offrange/git-semver-gradle-plugin.git"
    plugins {
        create("versioning") {
            displayName = "Gradle Git Semantic Versioning Plugin"
            description =
                "A Gradle plugin that automatically versions your project based on Git tags, following the Semantic Versioning 2.0 specification."
            tags = listOf("git", "vcs", "semantic-versioning", "semver", "versioning")
            id = "$group.git-semantic-versioning"
            implementationClass = "de.davis.gradle.plugin.versioning.VersioningPlugin"
        }
    }
}
