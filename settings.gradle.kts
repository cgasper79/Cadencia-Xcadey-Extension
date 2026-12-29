pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositories {
        maven { url = uri(providers.gradleProperty("xcadeySdkRepository").get()) }
        google(); mavenCentral()
    }
}
rootProject.name = "cadencia"
