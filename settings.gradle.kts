pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        // PICO publishes the Spatial SDK here.
        maven("https://artifact.bytedance.com/repository/Volcengine") {
            content { includeGroupByRegex("com\\.pico.*") }
        }
    }
}
rootProject.name = "orbit-cards"
include(":core", ":app")
