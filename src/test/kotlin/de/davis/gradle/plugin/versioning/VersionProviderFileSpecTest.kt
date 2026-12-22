package de.davis.gradle.plugin.versioning

import io.github.z4kn4fein.semver.toVersion
import org.junit.jupiter.api.Test
import kotlin.test.assertContains

class VersionProviderFileSpecTest {

    @Test
    fun `writes every part of a prerelease version`() {
        val source = versionProviderFileSpec("1.2.3-rc.1+dev.3.abc1234".toVersion(), 10203001u).toString()

        assertContains(
            source,
            "ProjectVersion(name = \"1.2.3-rc.1+dev.3.abc1234\", major = 1, minor = 2, patch = 3, " +
                "preRelease = \"rc.1\", buildMetadata = \"dev.3.abc1234\", code = 10203001L)",
        )
    }

    @Test
    fun `writes null for the missing parts of a stable version`() {
        val source = versionProviderFileSpec("2.0.0".toVersion(), 20000099u).toString()

        assertContains(source, "preRelease = null, buildMetadata = null")
    }
}
