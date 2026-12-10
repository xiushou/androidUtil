import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// WebDAV 账号密码不写进源码,统一从本机的 local.properties(已在 .gitignore 中)读取
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

fun localProperty(key: String): String =
    localProperties.getProperty(key).orEmpty()
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")

android {
    namespace = "com.aurxsiu.util"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.aurxsiu.util"
        minSdk = 30
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "WEBDAV_BASE_URL", "\"${localProperty("webdav.baseUrl")}\"")
        buildConfigField("String", "WEBDAV_USERNAME", "\"${localProperty("webdav.username")}\"")
        buildConfigField("String", "WEBDAV_PASSWORD", "\"${localProperty("webdav.password")}\"")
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
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.navigation:navigation-compose:2.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.3")

    //二维码
    implementation("com.google.zxing:core:3.5.3")

    //图标:Icons.Default(import androidx.compose.material.icons.Icons)
    implementation("androidx.compose.material:material-icons-extended")

    // CameraX 与 ML Kit,实现扫码功能
//    implementation("androidx.camera:camera-camera2:1.4.2")
//    implementation("androidx.camera:camera-lifecycle:1.4.2")
//    implementation("androidx.camera:camera-view:1.4.2")
//    implementation("com.google.mlkit:barcode-scanning:17.3.0")

    //扫码
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")
    implementation("com.google.zxing:core:3.5.3")

    //json解析
    implementation("com.google.code.gson:gson:2.9.0")

    //WebDAV(需要发送 MKCOL 等自定义 HTTP 方法)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}