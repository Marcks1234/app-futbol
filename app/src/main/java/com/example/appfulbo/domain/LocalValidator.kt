package com.example.appfulbo.domain

class LocalValidator {

    fun validarCoordenadas(latitud: Double, longitud: Double): Boolean {
        return latitud in MIN_LATITUD..MAX_LATITUD && longitud in MIN_LONGITUD..MAX_LONGITUD
    }

    fun validarHorariosAtencion(horaApertura: Int, horaCierre: Int): Boolean {
        if (horaApertura < 0 || horaApertura > 23 || horaCierre < 0 || horaCierre > 24) {
            return false
        }
        return horaApertura < horaCierre
    }

    fun validarCorreo(correo: String): Boolean {
        if (correo.isBlank()) return false
        val regex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        return regex.matches(correo)
    }

    fun validarTelefono(telefono: String): Boolean {
        val regex = Regex("^\\d{9}$")
        return regex.matches(telefono)
    }

    fun validarContrasenas(contrasena: String, confirmacion: String): Boolean {
        if (contrasena.isEmpty()) return false
        return contrasena == confirmacion
    }

    fun validarUsuarioYLocal(
        correo: String,
        telefono: String,
        pass: String,
        passConfirm: String,
        latitud: Double,
        longitud: Double,
        horaApertura: Int,
        horaCierre: Int
    ): Boolean {
        return try {
            validarCorreo(correo) &&
                    validarTelefono(telefono) &&
                    validarContrasenas(pass, passConfirm) &&
                    validarCoordenadas(latitud, longitud) &&
                    validarHorariosAtencion(horaApertura, horaCierre)
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        const val MIN_LATITUD = -90.0
        const val MAX_LATITUD = 90.0
        const val MIN_LONGITUD = -180.0
        const val MAX_LONGITUD = 180.0
    }
}
