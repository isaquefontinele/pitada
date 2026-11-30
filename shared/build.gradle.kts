import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.android.library)
    alias(libs.plugins.sqldelight)
}

/**
 * Embeds each `data/<name>.json` dataset into a generated Kotlin source file, so the shared code can
 * parse the bundled datasets on every platform without platform resource loading.
 */
abstract class EmbedDatasetsTask : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val datasets: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun embed() {
        val packageDir = outputDir.get().asFile.resolve("dev/pitada/shared/datasets").apply {
            deleteRecursively()
            mkdirs()
        }
        val constants = datasets.files.sortedBy { it.name }.joinToString("\n\n") { file ->
            val name = file.nameWithoutExtension.split('-', '_')
                .joinToString("") { part -> part.replaceFirstChar(Char::uppercaseChar) }
                .replaceFirstChar(Char::lowercaseChar)
            val body = file.readText().replace("$", "\${'$'}")
            "internal val ${name}Json: String = \"\"\"\n$body\"\"\""
        }
        packageDir.resolve("BundledDatasets.kt").writeText(
            "// Generated from data/*.json by :shared:embedDatasets. Do not edit.\n" +
                "package dev.pitada.shared.datasets\n\n$constants\n",
        )
    }
}

val embedDatasets by tasks.registering(EmbedDatasetsTask::class) {
    datasets.from(rootProject.fileTree("data") { include("*.json") })
    outputDir.set(layout.buildDirectory.dir("generated/datasets/commonMain/kotlin"))
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain {
            kotlin.srcDir(embedDatasets.map { it.outputDir })
        }
        commonMain.dependencies {
            api(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        androidMain.dependencies {
            implementation(libs.koin.android)
            implementation(libs.sqldelight.android.driver)
        }
        androidUnitTest.dependencies {
            implementation(libs.sqldelight.sqlite.driver)
        }
        iosMain.dependencies {
            implementation(libs.sqldelight.native.driver)
        }
    }
}

android {
    namespace = "dev.pitada.shared"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

sqldelight {
    databases {
        create("PitadaDatabase") {
            packageName.set("dev.pitada.shared.db")
        }
    }
}
