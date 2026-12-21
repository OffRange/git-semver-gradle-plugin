package de.davis.gradle.plugin.versioning

import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.asClassName
import io.github.z4kn4fein.semver.Version

internal fun versionProviderFileSpec(version: Version, versionCode: UInt): FileSpec {
    val funSpec = FunSpec.builder("getVersion")
        .returns(Version::class)
        .addStatement(
            "return %T.parse(%S)",
            Version::class.asClassName(),
            version
        )
        .build()

    val versionExtension = PropertySpec.builder("versionCode", UInt::class)
        .receiver(Version::class.asClassName())
        .getter(FunSpec.getterBuilder().addStatement("return %Lu", versionCode).build())
        .build()

    return FileSpec.builder("de.davis.versioning", "VersionProvider")
        .addFunction(funSpec)
        .addProperty(versionExtension)
        .build()
}
