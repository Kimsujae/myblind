plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

    id("dagger.hilt.android.plugin")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
//    alias(libs.plugins.ksp) // KSP 플러그인 추가
//    alias(libs.plugins.hilt) // Hilt 플러그인 추가
}

android {
    namespace = "com.example.myblind"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.myblind"
        minSdk = 35
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        ksp {
            arg("room.schemaLocation", "$projectDir/schemas")
        }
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
//    kotlinOptions {
//        jvmTarget = "11"
//    }

    buildFeatures {
        compose = true
    }
}
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11) // 또는 다른 버전
        // freeCompilerArgs.addAll( // 필요한 경우 추가 컴파일러 인수
        //     "-Xjvm-default=all"
        // )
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
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    implementation(libs.androidx.appcompat)

    implementation(libs.androidx.navigation.compose) // navigation

// Material 3 (기본적으로 아이콘 코어의 일부를 포함할 수 있음)
    implementation("androidx.compose.material3:material3:1.2.1") // 사용 중인 버전으로 대체

    // Material Icons - Core (필수)
    implementation("androidx.compose.material:material-icons-core:1.6.8") // 최신 버전 확인

    // Material Icons - Extended (다양한 스타일의 아이콘 사용 시 강력히 권장)
    implementation("androidx.compose.material:material-icons-extended:1.6.8") // 최신 버전 확인

    // ... 다른 의존성들 ...


    implementation(libs.kotlinx.coroutines.core) // 코루틴 핵심 라이브러리
    implementation(libs.kotlinx.coroutines.android) // Android 메인 스레드 디스패처 등 Android 지원
    implementation(libs.androidx.lifecycle.viewmodel.ktx) // ViewModelScope
    implementation(libs.androidx.lifecycle.runtime.ktx)


    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx) // Kotlin 코루틴 지원 (선택 사항)
    ksp(libs.androidx.room.compiler) // KSP를 사용한 Room 컴파일러
//    annotationProcessor(libs.androidx.room.compiler)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler) // KSP를 사용한 Hilt 컴파일러
    implementation(libs.androidx.hilt.navigation.compose)
//    implementation(libs.androidx.hilt.lifecycle.viewmodel)

    //retrofit
    implementation(libs.okhttp)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.logging.interceptor)


}