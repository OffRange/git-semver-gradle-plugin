package de.davis.gradle.plugin.versioning

import io.github.z4kn4fein.semver.toVersion
import org.eclipse.jgit.api.Git
import org.gradle.testkit.runner.GradleRunner
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GitVersionGeneratorTest {

    @TempDir
    lateinit var tempDir: File

    @Test
    fun `computes minimum version when no commits`() {
        val tempFolder = createTempFolder()
        val git = Git.init().setDirectory(tempFolder.root).call()
        assertEquals(git.computeVersion(), MIN_VERSION)
    }

    @Test
    fun `computes version correctly when commits exist and no tags`() {
        val tempFolder = createTempFolder()
        val git = Git.init().setDirectory(tempFolder.root).call()
        val commitHash = git.commit().setAll(true).setMessage("Test").call().id.abbreviate(7).name()

        assertEquals("0.1.0+dev.1.$commitHash".toVersion(), git.computeVersion())
    }

    @Test
    fun `computes min version when no git initiated`() {
        val tempFolder = createTempFolder()

        val output = gradleRunner(tempFolder.root)
            .withArguments("printVersion")
            .build().output.lines().filter {
                it.contains("^\\|.*\\|".toRegex())
            }

        assertContains(
            output,
            "| Version Name : 0.1.0 |"
        )
        assertContains(
            output,
            "| Version Code : 10096 |"
        )
    }

    @Test
    fun `gets latest valid version tag name`() {
        fun Git.commitAndTag(tagName: String) {
            commit().setMessage("Test").call()
            tag().setName(tagName).call()
        }

        with(createTempFolder()) {
            val git = Git.init().setDirectory(root).call()
            git.commitAndTag("v1.0.0")
            newFile("File.txt")
            git.commitAndTag("1.0.0")
            newFile("File2.txt")
            git.commitAndTag("a.b.c")
            newFile("File3.txt")
            git.commitAndTag("1.2.0")

            assertEquals("1.2.0", git.getLatestVersionTagName())
        }
    }

    @Test
    fun `stable release tag outranks its own prerelease tags`() {
        fun Git.commitAndTag(tagName: String) {
            commit().setMessage("Test").call()
            tag().setName(tagName).call()
        }

        with(createTempFolder()) {
            val git = Git.init().setDirectory(root).call()
            git.commitAndTag("2.0.0-beta.1")
            newFile("File.txt")
            git.commitAndTag("2.0.0-rc.1")
            newFile("File2.txt")
            git.commitAndTag("2.0.0-rc.2")
            newFile("File3.txt")
            git.commitAndTag("2.0.0")

            // "2.0.0" is a prefix of "2.0.0-rc.2", so naive string sorting ranks
            // the prerelease tag above the stable one. Must compare by parsed
            // semver precedence instead.
            assertEquals("2.0.0", git.getLatestVersionTagName())
        }
    }

    @Test
    fun `generated version provider compiles in a kotlin jvm project`() {
        val project = createTempFolder()
        project.root.resolve("build.gradle.kts").writeText(
            """
                plugins {
                    id("io.github.offrange.git-semantic-versioning")
                    kotlin("jvm") version "$KOTLIN_TEST_VERSION"
                }

                repositories {
                    mavenCentral()
                }
            """.trimIndent()
        )

        project.root.resolve("src/main/kotlin").mkdirs()
        project.root.resolve("src/main/kotlin/Usage.kt").writeText(
            """
                import de.davis.versioning.projectVersion

                val stable: Boolean = projectVersion.preRelease == null
                val parts: List<Int> = listOf(projectVersion.major, projectVersion.minor, projectVersion.patch)
                val code: Long = projectVersion.code
            """.trimIndent()
        )

        gradleRunner(project.root)
            .withArguments("compileKotlin", "--configuration-cache")
            .build()

        val provider = project.root.resolve("build/generated/versioning/kotlin/de/davis/versioning/VersionProvider.kt")
        assertTrue(provider.readText().contains("name = \"0.1.0\""))
    }

    private fun gradleRunner(projectDir: File): GradleRunner = GradleRunner.create()
        .withProjectDir(projectDir)
        .withPluginClasspath()
        .apply { System.getProperty("testGradleVersion")?.let(::withGradleVersion) }

    private fun createTempFolder() = TempProject(tempDir).apply {
        newFile("settings.gradle.kts").writeText("rootProject.name = \"testproject\"")
        newFile("build.gradle.kts").writeText(
            """
                plugins{
                   id("io.github.offrange.git-semantic-versioning")
                }
            """.trimIndent()
        )
    }

    private companion object {
        const val KOTLIN_TEST_VERSION = "2.2.20"
    }

    private class TempProject(val root: File) {
        fun newFile(name: String): File = root.resolve(name).apply { createNewFile() }
    }
}
