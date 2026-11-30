package com.example.appfulbo.domain

import com.example.appfulbo.model.Reserve
import com.example.appfulbo.model.SoccerField

class ReservaViewModel(
    private val repository: ReservaRepository,
    private val horarioValidator: HorarioValidator = HorarioValidator(),
    private val reservaCalculator: ReservaCalculator = ReservaCalculator()
) {

    suspend fun confirmarReserva(
        soccerFieldId: String,
        userId: String,
        date: String,
        horas: List<Int>,
        precioHora: Double,
        horariosOcupados: List<Int> = emptyList(),
        dni: String? = null
    ): Boolean {
        if (horas.isEmpty()) return false
        val horaInicio = horas.minOrNull() ?: return false
        val horaFin = (horas.maxOrNull() ?: return false) + 1

        if (!horarioValidator.esHorarioValido(horaInicio, horaFin, horariosOcupados)) {
            return false
        }

        val montoTotal = reservaCalculator.calcularMontoTotal(horas, precioHora)
        if (montoTotal <= 0.0) return false

        val reserva = Reserve(
            soccerFieldId = soccerFieldId,
            userId = userId,
            date = date,
            hours = horas.map { "$it:00" },
            total = montoTotal,
            status = EstadoReserva.Reservada.name,
            dni = dni
        )

        return repository.guardarReserva(reserva)
    }

    suspend fun crearReservaManual(
        soccerFieldId: String,
        date: String,
        horas: List<Int>,
        precioHora: Double,
        esUsuarioRegistrado: Boolean,
        userIdOContacto: String,
        horariosOcupados: List<Int> = emptyList(),
        dni: String? = null
    ): Boolean {
        if (userIdOContacto.isBlank()) return false
        val userIdFinal = if (esUsuarioRegistrado) userIdOContacto else "PRESENCIAL_$userIdOContacto"
        return confirmarReserva(
            soccerFieldId = soccerFieldId,
            userId = userIdFinal,
            date = date,
            horas = horas,
            precioHora = precioHora,
            horariosOcupados = horariosOcupados,
            dni = dni
        )
    }

    fun transicionarEstado(estadoActual: EstadoReserva, nuevoEstado: EstadoReserva): Boolean {
        return reservaCalculator.esTransicionValida(estadoActual, nuevoEstado)
    }

    fun filtrarCanchasYReservas(
        canchas: List<SoccerField>,
        reservas: List<Reserve>,
        query: String
    ): List<SoccerField> {
        val q = query.lowercase().trim()
        val canchasConReservaId = reservas.map { it.soccerFieldId }.toSet()

        return canchas.filter { cancha ->
            val coincideNombre = cancha.name.lowercase().contains(q)
            val coincideId = cancha.id.lowercase().contains(q)
            val estaEnReservas = canchasConReservaId.contains(cancha.id)
            (coincideNombre || coincideId || q.isEmpty()) && (cancha.available || estaEnReservas)
        }
    }
}
