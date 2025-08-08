plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("com.google.gms.google-services")

}

android {
    namespace = "com.example.videocompression"
    compileSdk = 35

    buildFeatures {
        viewBinding = true
    }

    defaultConfig {
        applicationId = "com.example.videocompression"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/LICENSE.md",
                "META-INF/NOTICE.md",          // ✅ This is the missing one
                "META-INF/LICENSE-notice.md"   // Optional: in case any library adds this variant
            )
        }
    }
}


dependencies {
    // Firebase (using BOM for version management)
    implementation(platform("com.google.firebase:firebase-bom:33.0.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-storage")
    implementation("com.google.firebase:firebase-database")
    implementation("com.google.firebase:firebase-appcheck-debug")

    // Authentication
    implementation("androidx.credentials:credentials:1.5.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.5.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    implementation("com.google.android.gms:play-services-auth:21.3.0")

    // Networking
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Media Processing - CHANGE THIS LINE!
    // OLD: implementation("com.arthenica:mobile-ffmpeg-full:4.4")

    implementation(files(
        "libs/ffmpeg-kit-full-gpl-6.0-2.LTS.aar",
        "libs/smart-exception-java-0.2.1.jar",
        "libs/smart-exception-common-0.2.1.jar"
    ))

    //implementation(files("libs/ffmpeg-kit-full-gpl-6.0-2.LTS.aar"))
   // implementation("com.arthenica:smart-exception-java9:0.2.1")

    implementation("androidx.media3:media3-exoplayer:1.3.1")
    implementation("androidx.media3:media3-ui:1.3.1")

    // UI/Image Loading
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.databinding.compiler.common)

    implementation("com.microsoft.onnxruntime:onnxruntime-mobile:1.16.3")
    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

python {
    buildPython "C:/Path/To/Python/python.exe"
    pip {
        install "numpy"
        install "opencv-python"
        install "torch"
        install "torchvision"
        install "Pillow"
    }
}