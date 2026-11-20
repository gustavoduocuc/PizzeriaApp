// Utilidades genéricas que no conocen el negocio de la pizzería: validaciones, formato,
// manejo de errores e inspección de clases por reflection.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(11)
}

dependencies {
    implementation(libs.kotlin.reflect)
    testImplementation(libs.junit)
}
