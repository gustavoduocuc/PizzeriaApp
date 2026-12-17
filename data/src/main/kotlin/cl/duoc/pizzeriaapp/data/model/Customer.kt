package cl.duoc.pizzeriaapp.data.model

import cl.duoc.pizzeriaapp.utils.format.normalizeText
import java.util.Objects

/**
 * Cliente que realiza un pedido. Equivale a la clase Cliente.
 *
 * Dos clientes son iguales (==) si tienen el mismo nombre normalizado y el mismo correo (sin distinguir
 * mayúsculas; "sin correo" también cuenta como valor). El teléfono y la dirección no participan.
 */
class Customer(
    name: String,
    phone: String,
    email: String?,
    val address: String,
    /** Id en la base de datos; 0 mientras el cliente no se haya guardado. No participa en la igualdad. */
    val id: Long = 0,
    val preferences: CustomerPreferences = CustomerPreferences(),
    /** Un cliente inactivo conserva su historial pero no aparece al crear pedidos nuevos. */
    val isActive: Boolean = true
) : User(name, phone, email) {

    /** Agrega la dirección a la descripción del usuario. */
    override fun describe(): String = "${super.describe()} | Dirección: $address"

    /** Permite desestructurar Cliente: nombre. */
    operator fun component1(): String = name

    /** Permite desestructurar Cliente: correo, o null si no tiene. */
    operator fun component2(): String? = email

    /** Permite desestructurar Cliente: teléfono. */
    operator fun component3(): String = phone

    /**
     * Compara TODOS los datos, a diferencia de [equals] (que solo sirve para detectar duplicados). Úsese cuando
     * importa si algo cambió, por ejemplo para decidir si una lista debe volver a dibujarse.
     */
    fun hasSameDetails(other: Customer): Boolean =
        id == other.id && name == other.name && phone == other.phone && email == other.email &&
            address == other.address && preferences == other.preferences && isActive == other.isActive

    /** Igualdad por nombre normalizado y correo en minúsculas. */
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Customer) return false
        return normalizeText(name) == normalizeText(other.name) && email?.lowercase() == other.email?.lowercase()
    }

    /** Consistente con [equals]: usa los mismos atributos normalizados. */
    override fun hashCode(): Int = Objects.hash(normalizeText(name), email?.lowercase())
}
