import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

val dotenv = Properties()
val dotenvFile = project.rootProject.file(".env")
if (dotenvFile.exists()) {
    dotenv.load(dotenvFile.inputStream())
}

android {
    namespace = "com.senacdf.belezamobile"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.senacdf.belezamobile"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "DB_URL", "\"${dotenv.getProperty("URL") ?: ""}\"")
        buildConfigField("String", "DB_USUARIO", "\"${dotenv.getProperty("USUARIO") ?: ""}\"")
        buildConfigField("String", "DB_SENHA", "\"${dotenv.getProperty("SENHA") ?: ""}\"")
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.material)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    implementation(libs.recyclerview)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation ("mysql:mysql-connector-java:5.1.49")
    implementation ("org.mindrot:jbcrypt:0.4")
    implementation ("com.github.prolificinteractive:material-calendarview:1.4.3")
}