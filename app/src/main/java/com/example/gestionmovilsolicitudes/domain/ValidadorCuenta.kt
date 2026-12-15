package com.example.gestionmovilsolicitudes.domain

/**
 * Reglas de validación de las pantallas de cuenta: registro, recuperar contraseña y editar perfil.
 * Es lógica pura (sin Android): las pantallas solo muestran los mensajes que devuelve.
 */
object ValidadorCuenta {

    const val NOMBRE_MAX = 100
    const val EMPRESA_MAX = 120
    const val PASSWORD_MIN = 4
    const val PASSWORD_MAX = 60
    const val CODIGO_LARGO = 6

    private val FORMATO_CORREO = Regex("""^[^@\s]+@[^@\s]+\.[^@\s]+$""")

    // ---------- Reglas por campo ----------

    fun nombre(valor: String): String? = when {
        valor.isBlank() -> "Ingresa tu nombre"
        valor.trim().length > NOMBRE_MAX -> "Máximo $NOMBRE_MAX caracteres"
        else -> null
    }

    fun correo(valor: String): String? = when {
        valor.isBlank() -> "Ingresa tu correo"
        !FORMATO_CORREO.matches(valor.trim()) -> "Ingresa un correo válido (ej: nombre@dominio.cl)"
        else -> null
    }

    fun password(valor: String): String? = when {
        valor.isBlank() -> "Ingresa una contraseña"
        valor.length < PASSWORD_MIN -> "Debe tener al menos $PASSWORD_MIN caracteres"
        valor.length > PASSWORD_MAX -> "Máximo $PASSWORD_MAX caracteres"
        else -> null
    }

    fun confirmacion(password: String, confirmacion: String): String? = when {
        confirmacion.isBlank() -> "Repite la contraseña"
        confirmacion != password -> "Las contraseñas no coinciden"
        else -> null
    }

    fun codigo(valor: String): String? = when {
        valor.isBlank() -> "Ingresa el código"
        !valor.trim().matches(Regex("""\d{$CODIGO_LARGO}""")) -> "El código tiene $CODIGO_LARGO dígitos"
        else -> null
    }

    // ---------- Formularios completos ----------

    data class Registro(
        val nombre: String?, val correo: String?, val empresa: String?,
        val password: String?, val confirmacion: String?
    ) {
        val valido: Boolean
            get() = nombre == null && correo == null && empresa == null && password == null && confirmacion == null
    }

    fun registro(nombre: String, correo: String, empresa: String, password: String, confirmacion: String) = Registro(
        nombre = nombre(nombre),
        correo = correo(correo),
        empresa = if (empresa.trim().length > EMPRESA_MAX) "Máximo $EMPRESA_MAX caracteres" else null,
        password = password(password),
        confirmacion = confirmacion(password, confirmacion)
    )

    data class Restablecer(val codigo: String?, val password: String?, val confirmacion: String?) {
        val valido: Boolean get() = codigo == null && password == null && confirmacion == null
    }

    fun restablecer(codigo: String, password: String, confirmacion: String) = Restablecer(
        codigo = codigo(codigo),
        password = password(password),
        confirmacion = confirmacion(password, confirmacion)
    )

    data class Perfil(
        val nombre: String?, val correo: String?, val passwordActual: String?,
        val passwordNueva: String?, val confirmacion: String?
    ) {
        val valido: Boolean
            get() = nombre == null && correo == null && passwordActual == null &&
                    passwordNueva == null && confirmacion == null
    }

    /** La contraseña nueva es opcional: si se deja vacía no se cambia y no se valida su confirmación. */
    fun perfil(
        nombre: String, correo: String, passwordActual: String, passwordNueva: String, confirmacion: String
    ) = Perfil(
        nombre = nombre(nombre),
        correo = correo(correo),
        passwordActual = if (passwordActual.isBlank()) "Ingresa tu contraseña actual" else null,
        passwordNueva = if (passwordNueva.isBlank()) null else password(passwordNueva),
        confirmacion = if (passwordNueva.isBlank()) null else confirmacion(passwordNueva, confirmacion)
    )
}
