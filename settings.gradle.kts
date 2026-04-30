// Здесь я задаю репозитории для плагинов Gradle.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

// Эти репозитории использую уже для зависимостей самого приложения.
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

// Название проекта, которое будет видно в Android Studio.
rootProject.name = "TodoList"
include(":app")
