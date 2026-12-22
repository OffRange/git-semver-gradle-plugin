package de.davis.gradle.plugin.versioning.task

import org.gradle.api.DefaultTask
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "Only prints to the console")
abstract class VersionPrinter : DefaultTask() {

    init {
        description = "Prints the current version of the project"
        group = "versioning"
    }

    @get:Input
    abstract val version: Property<String>

    @get:Input
    abstract val versionCode: Property<Long>

    @TaskAction
    fun execute() {
        val lines = listOf(
            Content("Version Name", version.get()),
            Content("Version Code", versionCode.get()),
        )
        val maxDescription = lines.maxOf { it.description.length }
        val maxContent = lines.maxOf { it.content.toString().length }

        with(logger) {
            lifecycle("+" + "-".repeat(maxDescription + maxContent + 5) + "+")
            lines.forEach {
                lifecycle(
                    "| " + it.description.padEnd(maxDescription) +
                            " : " + it.content.toString().padEnd(maxContent) +
                            " |"
                )
            }
            lifecycle("+" + "-".repeat(maxDescription + maxContent + 5) + "+")
        }
    }
}

private data class Content(val description: String, val content: Any)
