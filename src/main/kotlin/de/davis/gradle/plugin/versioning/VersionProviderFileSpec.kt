package de.davis.gradle.plugin.versioning

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.LONG
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import io.github.z4kn4fein.semver.Version

private const val PACKAGE = "de.davis.versioning"
private val PROJECT_VERSION = ClassName(PACKAGE, "ProjectVersion")

internal fun versionProviderFileSpec(version: Version, versionCode: UInt): FileSpec {
    val fields = listOf(
        "name" to STRING,
        "major" to INT,
        "minor" to INT,
        "patch" to INT,
        "preRelease" to STRING.copy(nullable = true),
        "buildMetadata" to STRING.copy(nullable = true),
        "code" to LONG,
    )

    val projectVersion = TypeSpec.classBuilder(PROJECT_VERSION)
        .addModifiers(KModifier.DATA)
        .primaryConstructor(
            FunSpec.constructorBuilder()
                .apply { fields.forEach { (name, type) -> addParameter(name, type) } }
                .build()
        )
        .apply { fields.forEach { (name, type) -> addProperty(field(name, type)) } }
        .addFunction(
            FunSpec.builder("toString")
                .addModifiers(KModifier.OVERRIDE)
                .returns(STRING)
                .addStatement("return name")
                .build()
        )
        .build()

    val current = PropertySpec.builder("projectVersion", PROJECT_VERSION)
        .initializer(
            "%T(name = %S, major = %L, minor = %L, patch = %L, preRelease = %S, buildMetadata = %S, code = %LL)",
            PROJECT_VERSION,
            version.toString(),
            version.major,
            version.minor,
            version.patch,
            version.preRelease,
            version.buildMetadata,
            versionCode.toString(),
        )
        .build()

    return FileSpec.builder(PACKAGE, "VersionProvider")
        .addType(projectVersion)
        .addProperty(current)
        .build()
}

private fun field(name: String, type: TypeName) = PropertySpec.builder(name, type).initializer(name).build()
