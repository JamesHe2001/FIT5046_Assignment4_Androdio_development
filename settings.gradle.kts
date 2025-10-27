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
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
//        maven {
//            url = uri("https://api.mapbox.com/downloads/v2/releases/maven")
//            credentials {
//                username = "mapbox"
//                password = "pk.eyJ1IjoiemVoYW8xMTI5IiwiYSI6ImNtOWpsNDEzbTBieXgya29kZW00ZXpndTUifQ.drpDlP5BWk9nzpSRdPkF1A"
//            }
//        }

    }
}

rootProject.name = "A3prototype_zehao"
include(":app")
 