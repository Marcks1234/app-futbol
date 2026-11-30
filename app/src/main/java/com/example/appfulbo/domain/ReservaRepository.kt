package com.example.appfulbo.domain

import com.example.appfulbo.model.Reserve
import com.example.appfulbo.model.SoccerField

interface ReservaRepository {
    suspend fun guardarReserva(reserva: Reserve): Boolean
    suspend fun obtenerReservas(): List<Reserve>
    suspend fun obtenerCanchas(): List<SoccerField>
}
