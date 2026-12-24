import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.roborazzi)
}

// Release signing: fill in keystore.properties (see README) to sign for Play Store.
// Without it, release builds are signed with the debug key so they stay installable.
val keystoreProps = Properties()
val keystorePropsFile = rootProject.file("keystore.properties")
if (keystorePropsFile.exists()) {
    keystorePropsFile.inputStream().use { keystoreProps.load(it) }
}

android {
    lint {
        abortOnError = true
        checkReleaseBuilds = false
        textReport = true
        textOutput = file("stdout")
    }

    namespace = "com.hisnulmuslim.amharic"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.hisnulmuslim.amharic"
        minSdk = 24
        targetSdk = 34
        versionCode = 3
        versionName = "1.2.0"

        resourceConfigurations += listOf("am")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (keystorePropsFile.exists()) {
            create("release") {
                storeFile = file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = if (keystorePropsFile.exists()) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug") // preview builds stay installable
            }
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
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = libs.versions.composeCompiler.get()
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    testOptions {
        unitTests {
            // Roborazzi renders the Compose bodies through Robolectric, which
            // needs the merged Android resources on the unit-test classpath.
            isIncludeAndroidResources = true
        }
    }
}

tasks.withType<Test>().configureEach {
    // The screenshot tests read the committed PNGs at runtime, so Gradle has
    // to treat them as inputs: otherwise changing only a baseline leaves the
    // task up-to-date and the comparison is silently skipped.
    inputs.dir("src/test/screenshots")
        .withPathSensitivity(org.gradle.api.tasks.PathSensitivity.RELATIVE)
        .optional()

    // A plain test run skips the screenshots, so without this the later
    // verifyRoborazziDebug would reuse that result and never compare.
    if (gradle.startParameter.taskNames.any { it.contains("verifyRoborazzi", ignoreCase = true) } ||
        project.hasProperty("roborazzi.test.verify")
    ) {
        outputs.upToDateWhen { false }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.animation)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)

    debugImplementation(libs.androidx.ui.tooling)

    testImplementation(libs.junit)
    // Real org.json for JVM unit tests (the android.jar stub throws on every call)
    testImplementation(libs.json)
    // Screenshot regression tests: Roborazzi renders the Compose preview bodies
    // on the JVM (Robolectric), so they need the Compose test rule and no device.
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.ui.test.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    debugImplementation(libs.androidx.ui.test.manifest)
}
