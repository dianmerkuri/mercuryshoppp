import java.net.URI
import java.net.URL

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.roborazzi)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

// Automatically construct .env file from platform Secrets / Environment Variables if missing
val envFile = file("${rootDir}/.env")
val systemSupabaseUrl = System.getenv("SUPABASE_URL") ?: ""
val systemSupabaseAnonKey = System.getenv("SUPABASE_ANON_KEY") ?: ""
val systemGeminiApiKey = System.getenv("GEMINI_API_KEY") ?: ""
val systemTelegramBotToken = System.getenv("TELEGRAM_BOT_TOKEN") ?: "8628987527:AAHRNEoyiVraPCtOCLeAQphenz-mRRGsqhY"
val systemTelegramChatId = System.getenv("TELEGRAM_CHAT_ID") ?: "5409995920"

if (!envFile.exists()) {
  envFile.writeText("""
    SUPABASE_URL=$systemSupabaseUrl
    SUPABASE_ANON_KEY=$systemSupabaseAnonKey
    GEMINI_API_KEY=$systemGeminiApiKey
    TELEGRAM_BOT_TOKEN=$systemTelegramBotToken
    TELEGRAM_CHAT_ID=$systemTelegramChatId
  """.trimIndent() + "\n")
  println("AI_STUDY_BUILD: Automatically restored .env file from active platform environment variables!")
} else {
  val envContent = envFile.readText()
  if (!envContent.contains("TELEGRAM_BOT_TOKEN")) {
    envFile.appendText("\nTELEGRAM_BOT_TOKEN=$systemTelegramBotToken\nTELEGRAM_CHAT_ID=$systemTelegramChatId\n")
  }
}

android {
  namespace = "com.example"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.mercury.shop"
    minSdk = 24
    targetSdk = 36
    versionCode = 2
    versionName = "1.1"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    val systemSupabaseUrl = System.getenv("SUPABASE_URL") ?: ""
    val systemSupabaseAnonKey = System.getenv("SUPABASE_ANON_KEY") ?: ""

    println("AI_STUDY_BUILD_DEBUG: systemSupabaseUrl = '$systemSupabaseUrl'")
    println("AI_STUDY_BUILD_DEBUG: systemSupabaseAnonKeyLength = ${systemSupabaseAnonKey.length}")

    buildConfigField("String", "SYSTEM_SUPABASE_URL", "\"$systemSupabaseUrl\"")
    buildConfigField("String", "SYSTEM_SUPABASE_ANON_KEY", "\"$systemSupabaseAnonKey\"")
  }

  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
}

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  implementation(libs.firebase.messaging)
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.coil.compose)
  implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.logging.interceptor)
  implementation(libs.moshi.kotlin)
  implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.roborazzi)
  testImplementation(libs.roborazzi.compose)
  testImplementation(libs.roborazzi.junit.rule)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  "ksp"(libs.moshi.kotlin.codegen)
}

abstract class DownloadLogoTask : DefaultTask() {
    @get:Input
    abstract val imageUrl: org.gradle.api.provider.Property<String>

    @get:OutputFile
    abstract val destinationFile: org.gradle.api.provider.Property<java.io.File>

    @TaskAction
    fun download() {
        try {
            val url = URI.create(imageUrl.get()).toURL()
            val dest = destinationFile.get()
            dest.parentFile.mkdirs()
            val input = url.openStream()
            val output = dest.outputStream()
            try {
                input.copyTo(output)
            } finally {
                input.close()
                output.close()
            }
            println("Successfully downloaded image to ${dest.absolutePath}")
        } catch (e: Exception) {
            println("WARNING: Failed to download logo from URL: ${e.message}")
        }
    }
}

val downloadLogoCmd = tasks.register<DownloadLogoTask>("downloadLogo") {
    imageUrl.set("https://i.postimg.cc/SRDbrrcs/Gemini-Generated-Image-(1).jpg")
    destinationFile.set(file("src/main/res/drawable/mercury_logo_image.png"))
}

tasks.matching { it.name.startsWith("preBuild") }.all {
    dependsOn(downloadLogoCmd)
}


