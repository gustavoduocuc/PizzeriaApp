package cl.duoc.pizzeriaapp.utils.reflection

import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.KVisibility
import kotlin.reflect.full.declaredMemberFunctions
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.full.memberProperties

// Inspección de la estructura de cualquier clase en tiempo de ejecución (reflection).

/** Marca de los métodos que una clase hereda y no declara. */
const val INHERITED_MARKER: String = "(heredado)"

/** Encabezados del inspector de clases. */
const val CLASS_HEADER: String = "Clase"
const val ANNOTATIONS_HEADER: String = "Anotaciones"
const val PROPERTIES_HEADER: String = "Propiedades"
const val METHODS_HEADER: String = "Métodos"

/** Describe las propiedades públicas de la clase con su tipo, ordenadas por nombre. */
private fun describeProperties(kClass: KClass<*>): List<String> =
    kClass.memberProperties
        .filter { it.visibility == KVisibility.PUBLIC }
        .sortedBy { it.name }
        .map { "  ${it.name}: ${it.returnType}" }

/** Describe un método con sus parámetros, omitiendo el receptor. */
private fun describeFunction(function: KFunction<*>, declaredNames: Set<String?>): String {
    val parameters = function.parameters
        .filter { it.kind == KParameter.Kind.VALUE }
        .joinToString(", ") { "${it.name}: ${it.type}" }
    val inherited = if (function.name in declaredNames) "" else " $INHERITED_MARKER"
    return "  ${function.name}($parameters)$inherited"
}

/** Describe los métodos públicos de la clase, ordenados por nombre y marcando los heredados. */
private fun describeFunctions(kClass: KClass<*>): List<String> {
    val declaredNames = kClass.declaredMemberFunctions.map { it.name }.toSet()
    return kClass.memberFunctions
        .filter { it.visibility == KVisibility.PUBLIC }
        .sortedBy { it.name }
        .map { describeFunction(it, declaredNames) }
}

/** Describe las anotaciones de la clase, ordenadas por texto. */
private fun describeAnnotations(kClass: KClass<*>): List<String> =
    kClass.annotations.map { "  $it" }.sorted()

/** Retorna un texto con las propiedades, métodos y anotaciones de la clase. */
fun describeClassStructure(kClass: KClass<*>): String {
    val lines = mutableListOf("$CLASS_HEADER: ${kClass.simpleName}")
    val annotations = describeAnnotations(kClass)
    if (annotations.isNotEmpty()) {
        lines += "$ANNOTATIONS_HEADER:"
        lines += annotations
    }
    lines += "$PROPERTIES_HEADER:"
    lines += describeProperties(kClass)
    lines += "$METHODS_HEADER:"
    lines += describeFunctions(kClass)
    return lines.joinToString("\n")
}
