buildscript {
    ext {
        composeBomVersion = "2024.09.00"
        roomVersion = "2.6.1"
        datastoreVersion = "1.1.1"
        navigationVersion = "2.8.3"
        lifecycleVersion = "2.8.4"
        coroutinesVersion = "1.8.0"
        koinVersion = "3.5.6"
        materialVersion = "1.3.1"
        activityVersion = "1.9.0"
    }
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:8.5.0")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.24")
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}