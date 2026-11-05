import java.io.FileInputStream
import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.ksp)
  alias(libs.plugins.room)
}

android {
  namespace = "com.gowth.myhub"
  compileSdk = 36
  defaultConfig {
    applicationId = "com.gowth.myhub"
    minSdk = 29
    targetSdk = 36
    versionCode = 1
    versionName = "1.0"
  }

  signingConfigs {
    create("release") {
      val localProps = Properties()
      val localPropFile = rootProject.file("local.properties")
      if (localPropFile.exists()) {
        localPropFile.inputStream().use { stream ->
          localProps.load(stream)
        }
      }
      val keystorePathEnv = System.getenv("KEYSTORE_PATH") ?: localProps.getProperty("KEYSTORE_PATH")
      val keystoreFile = if (!keystorePathEnv.isNullOrBlank()) file(keystorePathEnv) else rootProject.file("release.jks")

      val storePasswordVal = System.getenv("KEYSTORE_PASSWORD")
        ?: System.getenv("RELEASE_KEYSTORE_PASSWORD")
        ?: localProps.getProperty("KEYSTORE_PASSWORD")
        ?: localProps.getProperty("RELEASE_KEYSTORE_PASSWORD")

      val keyAliasVal = System.getenv("KEY_ALIAS")
        ?: System.getenv("RELEASE_KEY_ALIAS")
        ?: localProps.getProperty("KEY_ALIAS")
        ?: localProps.getProperty("RELEASE_KEY_ALIAS")

      val keyPasswordVal = System.getenv("KEY_PASSWORD")
        ?: System.getenv("RELEASE_KEY_PASSWORD")
        ?: localProps.getProperty("KEY_PASSWORD")
        ?: localProps.getProperty("RELEASE_KEY_PASSWORD")

      if (keystoreFile.exists() && !storePasswordVal.isNullOrBlank() && !keyAliasVal.isNullOrBlank() && !keyPasswordVal.isNullOrBlank()) {
        storeFile = keystoreFile
        storePassword = storePasswordVal
        keyAlias = keyAliasVal
        keyPassword = keyPasswordVal
      }
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = false
      val releaseSigning = signingConfigs.getByName("release")
      if (releaseSigning.storeFile != null) {
        signingConfig = releaseSigning
      } else {
        signingConfig = signingConfigs.getByName("debug")
      }
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
    aidl = false
    buildConfig = false
    shaders = false
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
}

room {
  schemaDirectory("$projectDir/schemas")
}

kotlin {
  jvmToolchain(17)
}

dependencies {
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)
  androidTestImplementation(composeBom)

  // Core Android dependencies
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)

  // Arch Components
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)

  // Compose
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.material.icons.extended)

  // Navigation Compose
  implementation(libs.androidx.navigation.compose)

  // DataStore Preferences & Splashscreen
  implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.core.splashscreen)

  // Room
  implementation(libs.androidx.room.runtime)
  implementation(libs.androidx.room.ktx)
  ksp(libs.androidx.room.compiler)

  // Tooling
  debugImplementation(libs.androidx.compose.ui.tooling)
  // Instrumented tests
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  // Local tests: jUnit, coroutines, Android runner
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)

  // Instrumented tests: jUnit rules and runners
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.test.espresso.core)

  // Navigation 3
  implementation(libs.androidx.navigation3.ui)
  implementation(libs.androidx.navigation3.runtime)
  implementation(libs.androidx.lifecycle.viewmodel.navigation3)
}
