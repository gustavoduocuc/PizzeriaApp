package cl.duoc.pizzeriaapp.data.model

import cl.duoc.pizzeriaapp.data.annotations.Promotional
import cl.duoc.pizzeriaapp.data.service.FEATURED_PIZZA_PROMOTION

/**
 * Pizza destacada del mes, elegible para promociones.
 */
@Promotional(FEATURED_PIZZA_PROMOTION)
class FeaturedPizza(name: String, price: Double, ingredients: Map<String, Int>) :
    Pizza(name, price, ingredients)
