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

        fun getEnvProp(vararg keys: String, default: String = ""): String {
            for (k in keys) {
                val value = dotenv.getProperty(k)?.trim()
                if (!value.isNullOrEmpty()) return value
            }
            return default
        }

        buildConfigField("String", "DB_URL", "\"${getEnvProp("URL", "DB_URL", default = "jdbc:mysql://mysql-beleza-db-edu-d579.h.aivencloud.com:21234/beleza_db")}\"")
        buildConfigField("String", "DB_USUARIO", "\"${getEnvProp("USUARIO", "DB_USUARIO", default = "avnadmin")}\"")
        buildConfigField("String", "DB_SENHA", "\"${getEnvProp("SENHA", "DB_SENHA", default = "AVNS_9WemrYkhnTMSn4Io0WM")}\"")
        buildConfigField("String", "GMAIL_USER", "\"${getEnvProp("GMAIL_USER", default = "")}\"")
        buildConfigField("String", "GMAIL_APP_PASSWORD", "\"${getEnvProp("GMAIL_APP_PASSWORD", default = "")}\"")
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
    packaging {
        resources.excludes.add("META-INF/NOTICE.md")
        resources.excludes.add("META-INF/LICENSE.md")
        resources.excludes.add("META-INF/LICENSE.txt")
        resources.excludes.add("META-INF/NOTICE.txt")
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
    implementation(libs.play.services.maps)
    implementation(libs.recyclerview)
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation ("mysql:mysql-connector-java:5.1.49")
    implementation ("org.mindrot:jbcrypt:0.4")
    implementation ("com.github.prolificinteractive:material-calendarview:1.4.3")
    implementation("com.sun.mail:android-mail:1.6.7")
    implementation("com.sun.mail:android-activation:1.6.7")
    implementation("com.github.bumptech.glide:glide:4.16.0")
}