package com.example.appfulbo.domain

class CanchaValidator {
    fun validarParametros(
        nombre: String,
        precioHora: Double,
        maxJugadores: Int,
        largo: Double,
        ancho: Double,
        arcoAlto: Double,
        arcoAncho: Double
    ): Boolean {
        if (nombre.trim().isEmpty()) return false
        if (precioHora <= 0.0) return false
        if (maxJugadores !in MIN_JUGADORES..MAX_JUGADORES) return false
        if (largo <= 0.0 || ancho <= 0.0 || arcoAlto <= 0.0 || arcoAncho <= 0.0) return false
        return true
    }

    companion object {
        const val MIN_JUGADORES = 1
        const val MAX_JUGADORES = 22
    }
}
