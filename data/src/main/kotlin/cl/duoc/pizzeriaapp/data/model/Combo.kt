package cl.duoc.pizzeriaapp.data.model

import cl.duoc.pizzeriaapp.data.annotations.Promotional
import cl.duoc.pizzeriaapp.data.service.COMBO_PROMOTION

/**
 * Combo de varios productos con precio especial, elegible para promociones. Equivale a Combo.
 */
@Promotional(COMBO_PROMOTION)
class Combo(name: String, price: Double, ingredients: Map<String, Int>) :
    Product(name, price, ingredients, ProductCategory.COMBO)
