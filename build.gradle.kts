plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "xtr.compound.desktop"
    compileSdk = 37

    defaultConfig {
        minSdk = 31
        consumerProguardFiles("consumer-rules.pro")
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        viewBinding = true
        aidl = true
        buildConfig = false
    }
}

dependencies {
    // ViewRootImpl background blur is hidden in the app process. Keep exemptions scoped.
    implementation("org.lsposed.hiddenapibypass:hiddenapibypass:4.3")

    api("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")

    api("com.github.topjohnwu.libsu:core:5.3.0")
    api("com.github.topjohnwu.libsu:service:5.3.0")

    implementation("androidx.core:core-ktx:1.19.1")
    api("androidx.appcompat:appcompat:1.8.0")
    api("com.google.android.material:material:1.14.0")
    implementation("androidx.activity:activity:1.13.0")
    api("androidx.constraintlayout:constraintlayout:2.2.2")

    implementation(platform("androidx.compose:compose-bom:2026.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")

    testImplementation("junit:junit:4.13.2")

    compileOnly(project("${project.path}:hidden-api"))
}
