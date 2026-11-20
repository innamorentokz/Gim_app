plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.gym.tracker"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.gym.tracker"
        minSdk = 26
        targetSdk = 34
        versionCode = 3
        versionName = "1.0.2"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }
}

// [START:TASK-024] Clean 11-module dependency wiring (:app no longer depends on :core:database)
dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:data"))
    implementation(project(":core:ui"))
    implementation(project(":feature:onboarding"))
    implementation(project(":feature:templates"))
    implementation(project(":feature:exercises"))
    implementation(project(":feature:workout"))
    implementation(project(":feature:analytics"))
    implementation(project(":feature:coach"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)

    // Koin
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    // WorkManager (Sprint 17 Reminders)
    implementation(libs.androidx.work.runtime.ktx)
}
// [END:TASK-024]

// [START:TASK-020] Unified root APK deploy automation (untracked for configuration cache)
abstract class CopyApkToRootTask : DefaultTask() {
    init {
        doNotTrackState("Copies APK directly to root without tracking")
    }

    @get:Internal
    abstract val apkFile: RegularFileProperty

    @get:Internal
    abstract val targetApk: RegularFileProperty

    @TaskAction
    fun copyApk() {
        val src = apkFile.get().asFile
        val dest = targetApk.get().asFile
        if (src.exists()) {
            src.copyTo(dest, overwrite = true)
            println("APK successfully copied to root: ${dest.name} (${dest.length()} bytes)")
        }
    }
}

val appVersionName = android.defaultConfig.versionName ?: "1.0.0"
val copyApkTask = tasks.register<CopyApkToRootTask>("copyDebugApkToRoot") {
    apkFile.set(layout.buildDirectory.file("outputs/apk/debug/app-debug.apk"))
    // [AI-TASK:TASK-024] Dynamic versionName resolution instead of hardcoded v1.0.0
    targetApk.set(layout.projectDirectory.file("../TheIronApex-v$appVersionName-debug.apk"))
}

afterEvaluate {
    tasks.findByName("assembleDebug")?.finalizedBy(copyApkTask)
}
// [END:TASK-020]
