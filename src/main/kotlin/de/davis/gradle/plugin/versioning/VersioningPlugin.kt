package de.davis.gradle.plugin.versioning

import de.davis.gradle.plugin.versioning.task.GenerateVersionVersionProviderTask
import de.davis.gradle.plugin.versioning.task.VersionPrinter
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.SourceDirectorySet
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Provider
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
            extensions.create<VersioningExtension>(
                VersioningExtension.EXTENSION_NAME,
                objectFactory,
                providers,
                rootDir
            )

        addDependencies()

        val versionName = providers.provider { ext.computedVersion.toString() }
        val versionCode = providers.provider { ext.computedVersionCode.toLong() }

        tasks.register<VersionPrinter>("printVersion") {
            version = versionName
            this.versionCode = versionCode
        }

        registerAndroidVersionProviders(versionName, versionCode)
        registerKotlinJvmVersionProvider(versionName, versionCode)

        afterEvaluate {
            project.version = ext.computedVersion
        }
    }

    private fun Project.registerKotlinJvmVersionProvider(versionName: Provider<String>, versionCode: Provider<Long>) {
        pluginManager.withPlugin("org.jetbrains.kotlin.jvm") {
            val generatorTask = tasks.register<GenerateVersionVersionProviderTask>("generateVersionProviderFile") {
                version = versionName
                this.versionCode = versionCode
                outputDir = layout.buildDirectory.dir("generated/versioning/kotlin")
            }

            extensions.getByType<SourceSetContainer>().named("main") {
                extensions.findByType<SourceDirectorySet>()?.srcDir(generatorTask.flatMap { it.outputDir })
            }
        }
    }

    private fun Project.addDependencies() {
        dependencies {
            implementation("io.github.z4kn4fein:semver:3.1.0")
        }
    }

    private fun DependencyHandlerScope.implementation(dependencyNotation: Any) {
        runCatching {
            add("implementation", dependencyNotation)
        }
    }
}
