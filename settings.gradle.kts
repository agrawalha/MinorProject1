pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        maven { url = uri("https://repo1.maven.org/maven2") }
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
//        maven { url =  uri("https://artifacts.ffmpegkit.org/release") }
//        maven { url =  uri("https://jitpack.io")}
//        maven { url =  uri("https://maven.google.com")}
//        maven { url =  uri("https://maven.arthenica.com/public")}
    }
}
rootProject.name = "videocompression"
include(":app")
 