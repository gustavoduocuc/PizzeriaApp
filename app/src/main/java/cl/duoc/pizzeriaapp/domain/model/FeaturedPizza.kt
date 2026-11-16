package cl.duoc.pizzeriaapp.domain.model

import cl.duoc.pizzeriaapp.domain.annotations.Promotional
import cl.duoc.pizzeriaapp.domain.service.FEATURED_PIZZA_PROMOTION

/**
 * Pizza destacada del mes, elegible para promociones.
 */
@Promotional(FEATURED_PIZZA_PROMOTION)
class FeaturedPizza(name: String, price: Double, ingredients: Map<String, Int>) :
    Pizza(name, price, ingredients)
