plugins {
    id("com.android.application")
}

android {
    namespace = "vn.edu.vhu.ltdd.a13crud"
    compileSdk = 34

    defaultConfig {
        // Giu nguyen applicationId cua Lab A12 de cai de ban A13 len ban A12
        // thi Android coi la ban cap nhat cua cung mot app, du lieu quanlysv.db
        // duoc giu lai va onUpgrade (DB_VERSION 1 -> 2) duoc goi.
        applicationId = "vn.edu.vhu.ltdd.a12sqlite"
        minSdk = 24
        targetSdk = 34
        versionCode = 2
        versionName = "2.0"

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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.activity:activity:1.9.2")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.coordinatorlayout:coordinatorlayout:1.2.0")
    implementation("com.google.android.material:material:1.12.0")
    testImplementation("junit:junit:4.13.2")
}
