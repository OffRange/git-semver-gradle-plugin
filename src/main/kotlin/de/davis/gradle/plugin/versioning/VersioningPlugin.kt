package de.davis.gradle.plugin.versioning

import de.davis.gradle.plugin.versioning.task.GenerateVersionVersionProviderTask
import io.github.z4kn4fein.semver.Version
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.SourceDirectorySet
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ProviderFactory
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.kotlin.dsl.*
import javax.inject.Inject

class VersioningPlugin @Inject constructor(
    private val objectFactory: ObjectFactory,
    private val providers: ProviderFactory,
) : Plugin<Project> {

    override fun apply(target: Project): Unit = with(target) {
        val ext =
            extensions.create<VersioningExtension>(VersioningExtension.EXTENSION_NAME, objectFactory, providers, rootDir)


        addDependencies()
        afterEvaluate {
            val nextVersion = ext.computedVersion
            version = nextVersion

            val versionPrinter = tasks.register<VersionPrinter>("printVersion") {
                versionCodeGenerator = ext.versionCodeGenerator
                version = target.version as Version
            }

            val generatorTask = tasks.register<GenerateVersionVersionProviderTask>("generateVersionProviderFile") {
                description =
                    "Generates a Kotlin file that provides functions to receive the version of the current project"
                group = "versioning"

                dependsOn(versionPrinter.get())
                version = nextVersion.toString()
                versionCode = ext.computedVersionCode.toLong()
                outputDir = layout.buildDirectory.dir("generated/versioning/kotlin")
            }

            /* TODO this causes the IDE to warn the user about "Duplicate content roots detected"
            runInAndroidAppExtension {
                sourceSets.getByName("main") {
                    kotlin.srcDir(outputDir)
                }
            }
            */

            extensions.findByType<SourceSetContainer>()
                ?.findByName("main")
                ?.extensions
                ?.findByType<SourceDirectorySet>()
                ?.srcDir(generatorTask.flatMap { it.outputDir })

            project.tasks.matching { it.name.startsWith("process") }.configureEach {
                dependsOn(generatorTask)
            }
        }
    }

    private fun Project.addDependencies() {
        dependencies {
            implementation("io.github.z4kn4fein:semver:2.0.0")
        }
    }

    private fun DependencyHandlerScope.implementation(dependencyNotation: Any) {
        runCatching {
            add("implementation", dependencyNotation)
        }
    }
}
