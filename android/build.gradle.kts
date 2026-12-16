buildscript {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:8.2.0")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.22")
        classpath("com.google.dagger:hilt-android-gradle-plugin:2.51.1")
    }
}

allprojects {
    // Los repositorios están centralizados en settings.gradle.kts
    // (dependencyResolutionManagement). No se deben redeclarar aquí.
}

tasks.register("clean", Delete::class.java) {
    delete(rootProject.buildDir)
}
