package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.utils.validation.isWithinRange
import java.time.LocalDate

/** Indica si la fecha está dentro de [PROMOTION_PERIOD]. */
fun isWithinPromotionPeriod(date: LocalDate): Boolean = isWithinRange(date, PROMOTION_PERIOD)
