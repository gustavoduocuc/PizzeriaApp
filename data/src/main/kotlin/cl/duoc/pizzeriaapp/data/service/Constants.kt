package cl.duoc.pizzeriaapp.data.service

import java.time.LocalDate

// Constantes del negocio de la pizzería y textos de sus reportes, definidas en un solo lugar.

/** Tasa de impuesto (IVA) aplicada sobre el subtotal con descuento. */
const val TAX_RATE: Double = 0.19

/** Porcentaje de descuento aplicado a pedidos grandes. */
const val DISCOUNT_RATE: Double = 0.10

/** Cantidad de pizzas a partir de la cual (mayor que) se aplica el descuento. */
const val DISCOUNT_THRESHOLD: Int = 3

/** Texto mostrado cuando un producto no consume ingredientes. */
const val NO_INGREDIENTS_LABEL: String = "sin ingredientes"

/** Descripción de la promoción de la pizza destacada. */
const val FEATURED_PIZZA_PROMOTION: String = "Pizza destacada del mes"

/** Descripción de la promoción del combo. */
const val COMBO_PROMOTION: String = "Combo familiar con precio especial"

/** Mensaje cuando el pedido no tiene productos promocionables. */
const val NO_PROMOTIONAL_PRODUCTS_MESSAGE: String = "El pedido no incluye productos promocionables."

/** Periodo de promoción (ambos extremos incluidos). */
val PROMOTION_PERIOD: ClosedRange<LocalDate> = LocalDate.of(2026, 11, 1)..LocalDate.of(2026, 11, 30)

/** Porcentaje de descuento sobre los productos promocionables dentro del periodo de promoción. */
const val PROMOTION_DISCOUNT_RATE: Double = 0.15

/** Textos de las líneas nuevas del resumen del pedido. */
const val WITHIN_PROMOTION_LABEL: String = "dentro del periodo de promoción"
const val OUTSIDE_PROMOTION_LABEL: String = "fuera del periodo de promoción"

/** Separador de las notas al combinar dos pedidos. */
const val NOTES_SEPARATOR: String = " | "

/** Errores al combinar pedidos con el operador +. */
const val DIFFERENT_CUSTOMER_ERROR_MESSAGE: String = "Solo se pueden combinar pedidos del mismo cliente"
const val DIFFERENT_DATE_ERROR_MESSAGE: String = "Solo se pueden combinar pedidos de la misma fecha"
const val NOT_IN_PREPARATION_ERROR_MESSAGE: String = "Solo se pueden combinar pedidos en preparación"

/** Texto que marca en el menú a un producto promocionable; se completa con la descripción de la promoción. */
const val PROMOTIONAL_MENU_LABEL: String = "Promocionable"

/** Encabezados del resumen integrado y de sus secciones. */
const val INTEGRATED_SUMMARY_TITLE: String = "RESUMEN INTEGRADO"
const val COMBINED_ORDERS_HEADER: String = "PEDIDOS COMBINADOS (operador +)"
const val DESTRUCTURING_HEADER: String = "CLIENTE DESESTRUCTURADO"
const val PROMOTIONAL_PRODUCTS_HEADER: String = "PRODUCTOS PROMOCIONABLES (anotaciones + reflection)"
const val CLASS_STRUCTURE_HEADER: String = "ESTRUCTURA DE CLASES (reflection)"
const val EQUALITY_HEADER: String = "VALIDACIÓN DE IGUALDAD"
const val INPUT_VALIDATIONS_HEADER: String = "VALIDACIONES DE ENTRADA"

/** Cantidad de Cuatro Quesos del pedido de ejemplo que reemplaza al ingresado por consola. */
const val SAMPLE_ORDER_QUANTITY: Int = 4

/** Textos de resultado de las demostraciones. */
const val NO_ORDER_REGISTERED_MESSAGE: String = "No se registró el pedido ingresado."
const val NO_EMAIL_LABEL: String = "Sin correo"

/** Mensajes de las operaciones del repositorio. */
const val CUSTOMER_ALREADY_REGISTERED_MESSAGE: String = "Cliente ya registrado"
const val CUSTOMER_NOT_REGISTERED_MESSAGE: String = "Cliente no registrado"
const val PRODUCT_ALREADY_REGISTERED_MESSAGE: String = "Producto ya registrado"
const val PRODUCT_NOT_AVAILABLE_MESSAGE: String = "Producto no disponible"
const val INVALID_PRICE_MESSAGE: String = "el precio debe ser mayor que 0"
const val EMPTY_ORDER_MESSAGE: String = "el pedido debe tener al menos un producto"
const val NOT_ENOUGH_STOCK_MESSAGE: String = "No hay ingredientes suficientes"
const val ORDER_NOT_FOUND_MESSAGE: String = "Pedido no encontrado"
const val NO_DELIVERY_PERSON_MESSAGE: String = "No hay repartidores disponibles"
const val ORDER_ALREADY_ON_THE_WAY_MESSAGE: String = "ya está en camino"
const val ORDER_NOT_ADVANCEABLE_MESSAGE: String = "ya terminó y no puede avanzar"

/** Mensajes de datos obligatorios de un cliente o de un producto. */
const val NAME_REQUIRED_MESSAGE: String = "el nombre es obligatorio"
const val ADDRESS_REQUIRED_MESSAGE: String = "la dirección es obligatoria"
