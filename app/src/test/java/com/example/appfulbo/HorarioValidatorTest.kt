package com.example.appfulbo

import com.example.appfulbo.domain.HorarioValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class HorarioValidatorTest {

    private lateinit var validator: HorarioValidator

    @Before
    fun setUp() {
        validator = HorarioValidator()
    }

    // CP-CB01: Limites de horario de apertura y cierre (08:00 a 23:00)
    @Test
    fun `esHorarioValido invalido antes de apertura 07 00`() {
        val resultado = validator.esHorarioValido(7, 8, emptyList())
        assertFalse("El horario 07:00 debe ser invalido por estar fuera del horario de apertura (08:00)", resultado)
    }

    @Test
    fun `esHorarioValido valido exactamente en apertura 08 00`() {
        val resultado = validator.esHorarioValido(8, 9, emptyList())
        assertTrue("El horario 08:00-09:00 debe ser valido", resultado)
    }

    @Test
    fun `esHorarioValido valido ultimo bloque 22 00 a 23 00`() {
        val resultado = validator.esHorarioValido(22, 23, emptyList())
        assertTrue("El horario 22:00-23:00 debe ser valido", resultado)
    }

    @Test
    fun `esHorarioValido invalido despues de cierre 23 00 a 00 00`() {
        val resultado = validator.esHorarioValido(23, 24, emptyList())
        assertFalse("El horario 23:00-24:00 debe ser invalido por sobrepasar el cierre", resultado)
    }

    @Test
    fun `esHorarioValido invalido si horaInicio mayor o igual a horaFin`() {
        assertFalse(validator.esHorarioValido(10, 10, emptyList()))
        assertFalse(validator.esHorarioValido(12, 10, emptyList()))
    }

    // CP-F03: Bloqueo de solapamiento de horarios
    @Test
    fun `esHorarioValido detecta solapamiento parcial o total`() {
        val ocupados = listOf(10, 11)
        assertFalse("Debe rechazar reserva que cruce hora ocupada 10", validator.esHorarioValido(9, 11, ocupados))
        assertFalse("Debe rechazar reserva que empiece en hora ocupada 10", validator.esHorarioValido(10, 12, ocupados))
        assertTrue("Debe aceptar reserva en horario libre 12 a 14", validator.esHorarioValido(12, 14, ocupados))
    }
}
