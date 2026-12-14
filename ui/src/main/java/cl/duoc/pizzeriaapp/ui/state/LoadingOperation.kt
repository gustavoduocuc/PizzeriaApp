package cl.duoc.pizzeriaapp.ui.state

/**
 * Operaciones asíncronas que informan su progreso. Son semánticas: la View las traduce al texto de
 * `strings.xml`. [showsInSummaryCard] indica si el progreso se muestra en la tarjeta de resumen de Inicio
 * (y no en la barra lineal global).
 */
enum class LoadingOperation(val showsInSummaryCard: Boolean = false) {
    LOADING_DATA(showsInSummaryCard = true),
    GENERATING_SUMMARY(showsInSummaryCard = true),
    REGISTERING_CUSTOMER,
    ADDING_PRODUCT,
    PROCESSING_ORDER,
    UPDATING_ORDER_STATUS,
    CANCELLING_ORDER,
    CONFIRMING_DELIVERY
}
