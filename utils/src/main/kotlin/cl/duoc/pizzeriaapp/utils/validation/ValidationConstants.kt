package cl.duoc.pizzeriaapp.utils.validation

// Constantes de validación de datos de entrada, independientes del negocio.

/** Teléfono asignado cuando el ingresado es inválido o está vacío. */
const val DEFAULT_PHONE: String = "+00 (000) 000-0000"

/** Correo asignado cuando el ingresado tiene un formato inválido. */
const val DEFAULT_EMAIL: String = "correo@invalido.com"

/** Formato de correo: nombre@dominio.ext. */
val EMAIL_REGEX = Regex("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$")

/** Teléfono sin separadores: 2 dígitos de código de país y 10 de número. */
val PHONE_REGEX = Regex("^\\d{12}$")

/** Caracteres que se ignoran al leer un teléfono: espacios, guiones, paréntesis y "+". */
val PHONE_SEPARATORS_REGEX = Regex("[\\s\\-()+]")

/** Rango de cantidades permitidas por producto. */
val QUANTITY_RANGE: IntRange = 1..100

/** Mensajes de error de validación. */
const val EMAIL_ERROR_MESSAGE: String = "el correo debe tener el formato nombre@dominio.com"
const val PHONE_ERROR_MESSAGE: String = "el teléfono debe incluir código de país (2 dígitos) y 10 dígitos (ej. +52 555 123 4567)"
const val DATE_ERROR_MESSAGE: String = "usa el formato AAAA-MM-DD"
val QUANTITY_ERROR_MESSAGE: String = "La cantidad debe estar entre ${QUANTITY_RANGE.first} y ${QUANTITY_RANGE.last}"

/** Mensaje cuando un texto no se puede convertir en número. */
const val INVALID_NUMBER_MESSAGE: String = "El valor ingresado no es un número válido"

/** Mensaje cuando una operación falla por una regla sin mensaje propio. */
const val GENERIC_OPERATION_ERROR_MESSAGE: String = "Operación no válida"

/** Textos de resultado de una validación. */
const val VALID_LABEL: String = "válido"
const val INVALID_LABEL: String = "inválido"
