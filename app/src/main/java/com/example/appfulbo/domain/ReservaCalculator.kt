package com.example.appfulbo.domain

enum class EstadoReserva {
    Disponible,
    EnProceso,
    Reservada,
    Finalizada
}

class ReservaCalculator {

    fun calcularMontoTotal(horasSeleccionadas: List<Int>, precioHora: Double): Double {
        if (precioHora <= 0.0 || horasSeleccionadas.isEmpty()) return 0.0
        return horasSeleccionadas.size * precioHora
    }

    fun esTransicionValida(estadoActual: EstadoReserva, nuevoEstado: EstadoReserva): Boolean {
        return when (estadoActual) {
            EstadoReserva.Disponible -> nuevoEstado == EstadoReserva.EnProceso
            EstadoReserva.EnProceso -> nuevoEstado == EstadoReserva.Reservada || nuevoEstado == EstadoReserva.Disponible
            EstadoReserva.Reservada -> nuevoEstado == EstadoReserva.Finalizada || nuevoEstado == EstadoReserva.Disponible
            EstadoReserva.Finalizada -> false
        }
    }
}
