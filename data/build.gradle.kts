// Reglas del negocio de la pizzería: modelos, precios, promociones, inventario, pedidos y reportes.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(11)
}

dependencies {
    // api: la API pública de :data expone tipos de :utils (por ejemplo, OperationResult).
    api(project(":utils"))
    // api: el constructor público de PizzeriaRepository recibe un CoroutineDispatcher.
    api(libs.kotlinx.coroutines.core)
    implementation(libs.kotlin.reflect)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
