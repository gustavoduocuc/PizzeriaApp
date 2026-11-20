package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.utils.reflection.describeClassStructure

/** Retorna la estructura de las clases principales del dominio, en orden: Order, Product y Customer. */
fun describeDomainClassStructures(): List<String> =
    listOf(Order::class, Product::class, Customer::class).map(::describeClassStructure)
