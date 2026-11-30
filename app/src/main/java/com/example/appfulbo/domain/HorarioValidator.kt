package com.example.appfulbo.domain

class HorarioValidator {
    fun esHorarioValido(horaInicio: Int, horaFin: Int, horariosOcupados: List<Int>): Boolean {
        if (horaInicio < HORA_APERTURA || horaFin > HORA_CIERRE || horaInicio >= horaFin) {
            return false
        }
        for (hora in horaInicio until horaFin) {
            if (horariosOcupados.contains(hora)) {
                return false
            }
        }
        return true
    }

    companion object {
        const val HORA_APERTURA = 8
        const val HORA_CIERRE = 23
    }
}
