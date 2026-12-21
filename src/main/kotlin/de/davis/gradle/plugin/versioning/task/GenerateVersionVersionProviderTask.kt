package de.davis.gradle.plugin.versioning.task

import de.davis.gradle.plugin.versioning.versionProviderFileSpec
import io.github.z4kn4fein.semver.Version
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

@CacheableTask
abstract class GenerateVersionVersionProviderTask : DefaultTask() {

    init {
        description = "Generates a Kotlin file that provides functions to receive the version of the current project"
        group = "versioning"
    }

    @get:Input
    abstract val version: Property<String>

    @get:Input
    abstract val versionCode: Property<Long>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val dir = outputDir.get().asFile.apply { deleteRecursively() }
        versionProviderFileSpec(Version.parse(version.get()), versionCode.get().toUInt()).writeTo(dir)
    }
}
