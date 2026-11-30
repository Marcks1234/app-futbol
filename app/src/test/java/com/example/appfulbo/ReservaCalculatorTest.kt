package com.example.appfulbo

import com.example.appfulbo.domain.EstadoReserva
import com.example.appfulbo.domain.ReservaCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ReservaCalculatorTest {

    private lateinit var calculator: ReservaCalculator

    @Before
    fun setUp() {
        calculator = ReservaCalculator()
    }

    @Test
    fun `calcularMontoTotal maneja casos de calculo validos e invalidos`() {
        assertEquals(60.0, calculator.calcularMontoTotal(listOf(14, 15), 30.0), 0.001)
        assertEquals(0.0, calculator.calcularMontoTotal(emptyList(), 30.0), 0.001)
        assertEquals(0.0, calculator.calcularMontoTotal(listOf(14), 0.0), 0.001)
        assertEquals(0.0, calculator.calcularMontoTotal(listOf(14), -20.0), 0.001)
    }

    @Test
    fun `esTransicionValida cubre todas las combinaciones de estado`() {
        assertTrue(calculator.esTransicionValida(EstadoReserva.Disponible, EstadoReserva.EnProceso))
        assertFalse(calculator.esTransicionValida(EstadoReserva.Disponible, EstadoReserva.Reservada))
        assertFalse(calculator.esTransicionValida(EstadoReserva.Disponible, EstadoReserva.Finalizada))

        assertTrue(calculator.esTransicionValida(EstadoReserva.EnProceso, EstadoReserva.Reservada))
        assertTrue(calculator.esTransicionValida(EstadoReserva.EnProceso, EstadoReserva.Disponible))
        assertFalse(calculator.esTransicionValida(EstadoReserva.EnProceso, EstadoReserva.Finalizada))

        assertTrue(calculator.esTransicionValida(EstadoReserva.Reservada, EstadoReserva.Finalizada))
        assertTrue(calculator.esTransicionValida(EstadoReserva.Reservada, EstadoReserva.Disponible))
        assertFalse(calculator.esTransicionValida(EstadoReserva.Reservada, EstadoReserva.EnProceso))

        assertFalse(calculator.esTransicionValida(EstadoReserva.Finalizada, EstadoReserva.Disponible))
        assertFalse(calculator.esTransicionValida(EstadoReserva.Finalizada, EstadoReserva.EnProceso))
        assertFalse(calculator.esTransicionValida(EstadoReserva.Finalizada, EstadoReserva.Reservada))
        assertFalse(calculator.esTransicionValida(EstadoReserva.Finalizada, EstadoReserva.Finalizada))
    }
}
