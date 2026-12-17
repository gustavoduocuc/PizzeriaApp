package cl.duoc.pizzeriaapp.data.auth

/** Reglas que debe cumplir una contraseña nueva. */
object PasswordPolicy {
    const val MIN_LENGTH: Int = 8

    /** Reglas incumplidas, con su texto para el usuario; vacía si la contraseña es válida. */
    fun violations(password: String, email: String): List<String> = buildList {
        if (password.length < MIN_LENGTH) add("Usa al menos $MIN_LENGTH caracteres")
        if (password.none(Char::isUpperCase)) add("Incluye una mayúscula")
        if (password.none(Char::isLowerCase)) add("Incluye una minúscula")
        if (password.none(Char::isDigit)) add("Incluye un número")
        if (password.none { !it.isLetterOrDigit() && !it.isWhitespace() }) add("Incluye un símbolo")
        if (containsEmail(password, email)) add("No uses tu correo en la contraseña")
    }

    /** Fortaleza de 0 a 4: una por longitud, mezcla de mayúsculas y minúsculas, número y símbolo. */
    fun strength(password: String): Int = listOf(
        password.length >= MIN_LENGTH,
        password.any(Char::isUpperCase) && password.any(Char::isLowerCase),
        password.any(Char::isDigit),
        password.any { !it.isLetterOrDigit() && !it.isWhitespace() }
    ).count { it }

    /** Indica si la contraseña contiene el correo completo o su parte anterior a la @. */
    private fun containsEmail(password: String, email: String): Boolean {
        val user = email.substringBefore('@').trim()
        return user.length >= 3 && password.contains(user, ignoreCase = true)
    }
}
