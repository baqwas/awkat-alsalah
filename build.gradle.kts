// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

// =========================================================================
// Semantic Version Bumping Tasks (bumpMinor, bumpPatch, bumpMajor)
// =========================================================================
val versionPropsFile = file("version.properties")

fun getVersionProps(): java.util.Properties {
    val props = java.util.Properties()
    if (versionPropsFile.exists()) {
        versionPropsFile.inputStream().use { props.load(it) }
    } else {
        props["VERSION_CODE"] = "1"
        props["VERSION_MAJOR"] = "1"
        props["VERSION_MINOR"] = "0"
        props["VERSION_PATCH"] = "0"
        versionPropsFile.outputStream().use { props.store(it, "Initial App Versioning Properties") }
    }
    return props
}

fun saveVersionProps(props: java.util.Properties) {
    versionPropsFile.outputStream().use { props.store(it, "App Versioning Properties") }
}

tasks.register("bumpMinor") {
    group = "versioning"
    description = "Bumps the minor version number (e.g. 1.0.4 -> 1.1.0) and increments versionCode."
    doLast {
        val props = getVersionProps()
        val major = props["VERSION_MAJOR"].toString().toInt()
        val minor = props["VERSION_MINOR"].toString().toInt() + 1
        val code = props["VERSION_CODE"].toString().toInt() + 1
        props["VERSION_MINOR"] = minor.toString()
        props["VERSION_PATCH"] = "0"
        props["VERSION_CODE"] = code.toString()
        saveVersionProps(props)
        println("==================================================")
        println("BUMPED MINOR -> Version: $major.$minor.0 (versionCode: $code)")
        println("==================================================")
    }
}

tasks.register("bumpPatch") {
    group = "versioning"
    description = "Bumps the patch version number (e.g. 1.0.0 -> 1.0.1) and increments versionCode."
    doLast {
        val props = getVersionProps()
        val major = props["VERSION_MAJOR"].toString()
        val minor = props["VERSION_MINOR"].toString()
        val patch = props["VERSION_PATCH"].toString().toInt() + 1
        val code = props["VERSION_CODE"].toString().toInt() + 1
        props["VERSION_PATCH"] = patch.toString()
        props["VERSION_CODE"] = code.toString()
        saveVersionProps(props)
        println("==================================================")
        println("BUMPED PATCH -> Version: $major.$minor.$patch (versionCode: $code)")
        println("==================================================")
    }
}

tasks.register("bumpMajor") {
    group = "versioning"
    description = "Bumps the major version number (e.g. 1.4.2 -> 2.0.0) and increments versionCode."
    doLast {
        val props = getVersionProps()
        val major = props["VERSION_MAJOR"].toString().toInt() + 1
        val code = props["VERSION_CODE"].toString().toInt() + 1
        props["VERSION_MAJOR"] = major.toString()
        props["VERSION_MINOR"] = "0"
        props["VERSION_PATCH"] = "0"
        props["VERSION_CODE"] = code.toString()
        saveVersionProps(props)
        println("==================================================")
        println("BUMPED MAJOR -> Version: $major.0.0 (versionCode: $code)")
        println("==================================================")
    }
}

tasks.register("printVersion") {
    group = "versioning"
    description = "Prints the current version name and version code."
    doLast {
        val props = getVersionProps()
        val major = props["VERSION_MAJOR"].toString()
        val minor = props["VERSION_MINOR"].toString()
        val patch = props["VERSION_PATCH"].toString()
        val code = props["VERSION_CODE"].toString()
        println("Current App Version: $major.$minor.$patch (versionCode: $code)")
    }
}