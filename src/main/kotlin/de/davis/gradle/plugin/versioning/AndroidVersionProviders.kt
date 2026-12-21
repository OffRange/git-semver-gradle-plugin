package de.davis.gradle.plugin.versioning

import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import com.android.build.api.variant.LibraryAndroidComponentsExtension
import com.android.build.api.variant.Variant
import de.davis.gradle.plugin.versioning.task.GenerateVersionVersionProviderTask
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.register

/**
 * Registers one version provider task per Android variant and adds its output as a generated Kotlin source
 * directory, for both the Android application and the Android library plugin.
 *
 * Kept apart from [VersioningPlugin] so that projects without the Android Gradle plugin never load its classes.
 */
internal fun Project.registerAndroidVersionProviders(versionName: Provider<String>, versionCode: Provider<Long>) {
    pluginManager.withPlugin("com.android.application") {
        extensions.getByType<ApplicationAndroidComponentsExtension>().onVariants {
            registerVersionProvider(it, versionName, versionCode)
        }
    }
    pluginManager.withPlugin("com.android.library") {
        extensions.getByType<LibraryAndroidComponentsExtension>().onVariants {
            registerVersionProvider(it, versionName, versionCode)
        }
    }
}

private fun Project.registerVersionProvider(
    variant: Variant,
    versionName: Provider<String>,
    versionCode: Provider<Long>,
) {
    val task = tasks.register<GenerateVersionVersionProviderTask>(
        "generate${variant.name.replaceFirstChar(Char::uppercase)}VersionProviderFile"
    ) {
        version.set(versionName)
        this.versionCode.set(versionCode)
    }
    variant.sources.kotlin?.addGeneratedSourceDirectory(task, GenerateVersionVersionProviderTask::outputDir)
}
