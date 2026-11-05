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
      val defaultKeystore = rootProject.file("release.jks")
      val resolvedKeystore = when {
        !keystorePathEnv.isNullOrBlank() -> {
          val f = file(keystorePathEnv)
          if (f.exists()) f else rootProject.file(keystorePathEnv)
        }
        defaultKeystore.exists() -> defaultKeystore
        else -> null
      }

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

      if (resolvedKeystore != null) {
        storeFile = resolvedKeystore
      }
      if (!storePasswordVal.isNullOrBlank()) {
        storePassword = storePasswordVal
      }
      if (!keyAliasVal.isNullOrBlank()) {
        keyAlias = keyAliasVal
      }
      if (!keyPasswordVal.isNullOrBlank()) {
        keyPassword = keyPasswordVal
      }
    }
  }

  buildTypes {
    debug {
      signingConfig = signingConfigs.getByName("debug")
    }
    create("perf") {
      initWith(buildTypes.getByName("release"))
      matchingFallbacks += listOf("release")
      isDebuggable = false
      isMinifyEnabled = true
      isShrinkResources = true
      signingConfig = signingConfigs.getByName("debug")
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
    release {
      isMinifyEnabled = false
      signingConfig = signingConfigs.getByName("release")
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
    buildConfig = true
    shaders = false
  }

  testOptions {
    unitTests {
      isIncludeAndroidResources = true
    }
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

  // Local tests: jUnit, coroutines, Android runner, Room testing, Robolectric
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.androidx.room.testing)
  testImplementation(libs.robolectric)
  testImplementation(libs.androidx.test.core)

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

val isReleaseBuildRequested = gradle.startParameter.taskNames.any { taskName ->
  taskName.contains("Release", ignoreCase = true) &&
    !taskName.contains("UnitTest", ignoreCase = true) &&
    !taskName.contains("AndroidTest", ignoreCase = true)
} || gradle.startParameter.taskNames.any { it == "assemble" || it == ":app:assemble" }

if (isReleaseBuildRequested) {
  val releaseSigning = android.signingConfigs.getByName("release")
  val missing = mutableListOf<String>()
  val store = releaseSigning.storeFile
  if (store == null) {
    missing.add("Keystore file path is not configured (set KEYSTORE_PATH in local.properties or environment, or place 'release.jks' at the project root)")
  } else if (!store.exists()) {
    missing.add("Keystore file does not exist at: ${store.absolutePath}")
  }
  if (releaseSigning.storePassword.isNullOrBlank()) {
    missing.add("Keystore password is missing (set KEYSTORE_PASSWORD or RELEASE_KEYSTORE_PASSWORD)")
  }
  if (releaseSigning.keyAlias.isNullOrBlank()) {
    missing.add("Key alias is missing (set KEY_ALIAS or RELEASE_KEY_ALIAS)")
  }
  if (releaseSigning.keyPassword.isNullOrBlank()) {
    missing.add("Key password is missing (set KEY_PASSWORD or RELEASE_KEY_PASSWORD)")
  }

  if (missing.isNotEmpty()) {
    val message = buildString {
      appendLine()
      appendLine("================================================================================")
      appendLine("RELEASE BUILD FAILED: Release keystore signing configuration is missing or incomplete!")
      appendLine("Release APKs MUST be signed with the release key. Fallback to debug key is disabled.")
      appendLine()
      appendLine("Missing configuration items:")
      missing.forEach { appendLine("  - $it") }
      appendLine()
      appendLine("To fix for LOCAL release builds:")
      appendLine("  Add the following to 'local.properties' (this file is ignored by git):")
      appendLine("    KEYSTORE_PATH=release.jks")
      appendLine("    KEYSTORE_PASSWORD=your_keystore_password")
      appendLine("    KEY_ALIAS=myhub-release")
      appendLine("    KEY_PASSWORD=your_key_password")
      appendLine()
      appendLine("To fix for CI / GITHUB ACTIONS release builds:")
      appendLine("  Add the 4 repository secrets in GitHub Repo Settings > Secrets > Actions:")
      appendLine("    RELEASE_KEYSTORE_BASE64, RELEASE_KEYSTORE_PASSWORD, RELEASE_KEY_ALIAS, RELEASE_KEY_PASSWORD")
      appendLine("================================================================================")
    }
    throw org.gradle.api.InvalidUserDataException(message)
  }
}
