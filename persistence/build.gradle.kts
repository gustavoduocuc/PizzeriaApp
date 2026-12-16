// Adaptadores de datos: base Room con los repositorios que implementan los puertos de :data.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
}

android {
    namespace = "cl.duoc.pizzeriaapp.persistence"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    sourceSets {
        // Las pruebas instrumentadas de las migraciones leen los esquemas exportados.
        getByName("androidTest").assets.directories.add("$projectDir/schemas")
    }
}

ksp {
    // exportSchema = true escribe aquí el JSON de cada versión de la base.
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    api(project(":data"))
    implementation(project(":utils"))
    // api: PizzeriaDatabase extiende RoomDatabase, que quien la crea necesita ver.
    api(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.datastore.preferences)
    ksp(libs.androidx.room.compiler)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.kotlinx.coroutines.test)
}
