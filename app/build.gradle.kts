plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.10"

}

android {
    namespace = "com.hydroguru.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.alinqapps.hydroguru"
        minSdk = 26
        targetSdk = 35
        versionCode = 3
        versionName = "1.0.3"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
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

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation (libs.androidx.navigation.compose)


    //hilt
    implementation (libs.androidx.hilt.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.googleid)
    implementation(libs.androidx.datastore.core.android)
    implementation(libs.androidx.runtime.livedata)
    implementation(libs.firebase.config.ktx)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.preview)
    implementation(libs.firebase.messaging.ktx)
    implementation(libs.core.ktx)
    ksp (libs.dagger.hilt.compiler)

    implementation(libs.androidx.glance)

    //firebase
    implementation(platform(libs.firebase.bom.v3370))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.storage.ktx)
    implementation(libs.firebase.auth.ktx)

    implementation (libs.firebase.database.ktx)

    implementation(libs.lottie.compose)

    implementation(libs.play.services.ads)

    implementation (libs.user.messaging.platform)

    implementation (libs.androidx.constraintlayout)

    implementation (libs.firebase.auth)
    implementation (libs.androidx.credentials)

    implementation (libs.facebook.android.sdk)

    implementation (libs.androidx.paging.runtime.ktx)
    implementation (libs.androidx.core.splashscreen)

    implementation (libs.appcompat)

    implementation(libs.firebase.crashlytics)
    implementation(libs.google.firebase.analytics)

    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)

    implementation (libs.billing.ktx)

    implementation(libs.coil.compose.v310)

    implementation(libs.coil.network.okhttp)
    implementation(libs.cloudy)


    implementation(libs.skydoves.cloudy.v020)
    implementation (libs.glide)

    implementation (libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    implementation ("com.valentinilk.shimmer:compose-shimmer:1.0.5")
    implementation ("androidx.work:work-runtime:2.10.4")

    implementation ("androidx.hilt:hilt-work:1.2.0")
    ksp ("androidx.hilt:hilt-compiler:1.2.0")

    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.6.2")

    implementation ("pro.userx:UserX:4.2.17.compose@aar")

    implementation("androidx.health.connect:connect-client:1.1.0-alpha07")

}