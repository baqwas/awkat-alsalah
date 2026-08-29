// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

// =========================================================================
// Semantic Version Bumping Tasks (bumpMinor, bumpPatch, bumpMajor)
// =========================================================================
val versionFile = layout.projectDirectory.file("version.properties").asFile

tasks.register("bumpMinor") {
    group = "versioning"
    description = "Bumps the minor version number (e.g. 1.0.4 -> 1.1.0) and increments versionCode."
    val file = versionFile
    doLast {
        val props = java.util.Properties()
        if (file.exists()) file.inputStream().use { props.load(it) }
        val major = props.getProperty("VERSION_MAJOR", "1").toInt()
        val minor = props.getProperty("VERSION_MINOR", "0").toInt() + 1
        val code = props.getProperty("VERSION_CODE", "1").toInt() + 1
        props.setProperty("VERSION_MINOR", minor.toString())
        props.setProperty("VERSION_PATCH", "0")
        props.setProperty("VERSION_CODE", code.toString())
        file.outputStream().use { props.store(it, "App Versioning Properties") }
        println("==================================================")
        println("BUMPED MINOR -> Version: $major.$minor.0 (versionCode: $code)")
        println("==================================================")
    }
}

tasks.register("bumpPatch") {
    group = "versioning"
    description = "Bumps the patch version number (e.g. 1.0.0 -> 1.0.1) and increments versionCode."
    val file = versionFile
    doLast {
        val props = java.util.Properties()
        if (file.exists()) file.inputStream().use { props.load(it) }
        val major = props.getProperty("VERSION_MAJOR", "1")
        val minor = props.getProperty("VERSION_MINOR", "0")
        val patch = props.getProperty("VERSION_PATCH", "0").toInt() + 1
        val code = props.getProperty("VERSION_CODE", "1").toInt() + 1
        props.setProperty("VERSION_PATCH", patch.toString())
        props.setProperty("VERSION_CODE", code.toString())
        file.outputStream().use { props.store(it, "App Versioning Properties") }
        println("==================================================")
        println("BUMPED PATCH -> Version: $major.$minor.$patch (versionCode: $code)")
        println("==================================================")
    }
}

tasks.register("bumpMajor") {
    group = "versioning"
    description = "Bumps the major version number (e.g. 1.4.2 -> 2.0.0) and increments versionCode."
    val file = versionFile
    doLast {
        val props = java.util.Properties()
        if (file.exists()) file.inputStream().use { props.load(it) }
        val major = props.getProperty("VERSION_MAJOR", "1").toInt() + 1
        val code = props.getProperty("VERSION_CODE", "1").toInt() + 1
        props.setProperty("VERSION_MAJOR", major.toString())
        props.setProperty("VERSION_MINOR", "0")
        props.setProperty("VERSION_PATCH", "0")
        props.setProperty("VERSION_CODE", code.toString())
        file.outputStream().use { props.store(it, "App Versioning Properties") }
        println("==================================================")
        println("BUMPED MAJOR -> Version: $major.0.0 (versionCode: $code)")
        println("==================================================")
    }
}

tasks.register("printVersion") {
    group = "versioning"
    description = "Prints the current version name and version code."
    val file = versionFile
    doLast {
        val props = java.util.Properties()
        if (file.exists()) file.inputStream().use { props.load(it) }
        val major = props.getProperty("VERSION_MAJOR", "1")
        val minor = props.getProperty("VERSION_MINOR", "0")
        val patch = props.getProperty("VERSION_PATCH", "0")
        val code = props.getProperty("VERSION_CODE", "1")
        println("Current App Version: $major.$minor.$patch (versionCode: $code)")
    }
}
