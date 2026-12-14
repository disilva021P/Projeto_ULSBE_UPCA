plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // KSP gera o código do Room (DAOs e base de dados) e do Hilt durante o build.
    alias(libs.plugins.ksp)
    // Dagger Hilt: injeção de dependências
    alias(libs.plugins.hilt)
    // Lê o app/google-services.json (projeto Firebase)
    alias(libs.plugins.google.services)
}

android {
    namespace = "pt.ipca.cuidas"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "pt.ipca.cuidas"
        // Android 8.0: cobre a grande maioria dos telemóveis antigos e de gama baixa ainda em uso.
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // ViewModel e utilitários do ViewModel para Compose
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Room: base de dados SQLite com entidades e DAOs
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Dagger Hilt: cria os repositórios e entrega-os aos ViewModels (@HiltViewModel + @Inject)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    // hiltViewModel() dentro dos ecrãs Compose
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)

    // Leitura do código QR da receita e dos códigos QR dos artigos
    implementation(libs.zxing.android.embedded)

    // Firebase Auth (BoM: as versões das bibliotecas Firebase vêm daqui)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    // Entrar com a conta Google (Credential Manager)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
}
