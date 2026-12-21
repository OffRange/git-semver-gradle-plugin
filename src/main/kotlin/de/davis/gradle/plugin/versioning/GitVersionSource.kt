package de.davis.gradle.plugin.versioning

import io.github.z4kn4fein.semver.Inc
import io.github.z4kn4fein.semver.toVersion
import org.eclipse.jgit.api.Git
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.logging.Logging
import org.gradle.api.provider.Property
import org.gradle.api.provider.ValueSource
import org.gradle.api.provider.ValueSourceParameters

/**
 * Computes the project version from the Git repository.
 *
 * JGit reads the repository and starts processes (`git --version`, `git config --system`, ...) to locate the
 * system Git configuration. Doing that inside a [ValueSource] lets the configuration cache record the result
 * and run it again on every build to check whether the cached configuration is still valid.
 *
 * Returns `null` when the version cannot be computed.
 */
internal abstract class GitVersionSource : ValueSource<String, GitVersionSource.Parameters> {

    interface Parameters : ValueSourceParameters {
        val rootDir: DirectoryProperty
        val channel: Property<Channel>
        val defaultIncrement: Property<Inc>
        val useShortHash: Property<Boolean>
        val minVersion: Property<String>
    }

    override fun obtain(): String? = with(parameters) {
        runCatching {
            Git.open(rootDir.get().asFile).use {
                it.computeVersion(
                    channel.get(),
                    defaultIncrement.get(),
                    useShortHash.get(),
                    minVersion.get().toVersion(),
                ).toString()
            }
        }.onFailure {
            Logging.getLogger(GitVersionSource::class.java)
                .warn("Version could not be computed, falling back to min version ${minVersion.get()}", it)
        }.getOrNull()
    }
}
