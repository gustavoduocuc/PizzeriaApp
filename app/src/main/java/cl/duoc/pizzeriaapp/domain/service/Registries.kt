package cl.duoc.pizzeriaapp.domain.service

import cl.duoc.pizzeriaapp.domain.model.Customer
import cl.duoc.pizzeriaapp.domain.model.Product

// Registros que evitan duplicados usando la igualdad (==) de clientes y productos.

/** Registro de clientes sin duplicados. */
class CustomerRegistry {
    private val customers = mutableSetOf<Customer>()

    /** Clientes registrados, en orden de registro (vista de solo lectura). */
    val all: Set<Customer> get() = customers

    /**
     * Registra al cliente y lo retorna. Si ya existe uno igual, retorna el existente
     * con sus datos originales, sin agregar otro.
     */
    fun register(customer: Customer): Customer {
        if (customers.add(customer)) {
            return customer
        }
        return customers.first { it == customer }
    }
}

/** Catálogo de productos sin duplicados. */
class ProductCatalog {
    private val products = mutableSetOf<Product>()

    /** Productos del catálogo, en orden de inserción (vista de solo lectura). */
    val all: Set<Product> get() = products

    /** Agrega el producto y retorna true; si ya existe uno igual, retorna false sin agregarlo. */
    fun add(product: Product): Boolean = products.add(product)
}
