package com.example.appfulbo

import com.example.appfulbo.domain.CanchaValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CanchaValidatorTest {

    private lateinit var validator: CanchaValidator

    @Before
    fun setUp() {
        validator = CanchaValidator()
    }

    // CP-CB02 & CP-F02: Particiones validas e invalidas de parametros de cancha
    @Test
    fun `validarParametros acepta cancha con datos validos`() {
        val resultado = validator.validarParametros(
            nombre = "Cancha Principal Synthetica",
            precioHora = 50.0,
            maxJugadores = 10,
            largo = 40.0,
            ancho = 20.0,
            arcoAlto = 2.0,
            arcoAncho = 3.0
        )
        assertTrue("Los parametros validos deben ser aceptados", resultado)
    }

    @Test
    fun `validarParametros rechaza nombre vacio o en blanco`() {
        assertFalse("Nombre vacio debe ser invalido", validator.validarParametros("", 50.0, 10, 40.0, 20.0, 2.0, 3.0))
        assertFalse("Nombre con espacios debe ser invalido", validator.validarParametros("   ", 50.0, 10, 40.0, 20.0, 2.0, 3.0))
    }

    @Test
    fun `validarParametros rechaza precio por hora cero o negativo`() {
        assertFalse("Precio cero debe ser invalido", validator.validarParametros("Cancha 1", 0.0, 10, 40.0, 20.0, 2.0, 3.0))
        assertFalse("Precio negativo debe ser invalido", validator.validarParametros("Cancha 1", -25.0, 10, 40.0, 20.0, 2.0, 3.0))
    }

    // CP-F07: Validacion de capacidad limite de jugadores (1 a 22)
    @Test
    fun `validarParametros rechaza capacidad fuera del rango 1 a 22`() {
        assertFalse("Capacidad 0 debe ser invalida", validator.validarParametros("Cancha 1", 50.0, 0, 40.0, 20.0, 2.0, 3.0))
        assertFalse("Capacidad 50 (>22) debe ser invalida", validator.validarParametros("Cancha 1", 50.0, 50, 40.0, 20.0, 2.0, 3.0))
        assertTrue("Capacidad 1 (minima) debe ser valida", validator.validarParametros("Cancha 1", 50.0, 1, 40.0, 20.0, 2.0, 3.0))
        assertTrue("Capacidad 22 (maxima) debe ser valida", validator.validarParametros("Cancha 1", 50.0, 22, 40.0, 20.0, 2.0, 3.0))
    }

    @Test
    fun `validarParametros rechaza dimensiones invalidas o negativas`() {
        assertFalse("Largo negativo debe ser invalido", validator.validarParametros("Cancha 1", 50.0, 10, -40.0, 20.0, 2.0, 3.0))
        assertFalse("Ancho cero debe ser invalido", validator.validarParametros("Cancha 1", 50.0, 10, 40.0, 0.0, 2.0, 3.0))
        assertFalse("Arco alto cero debe ser invalido", validator.validarParametros("Cancha 1", 50.0, 10, 40.0, 20.0, 0.0, 3.0))
        assertFalse("Arco ancho negativo debe ser invalido", validator.validarParametros("Cancha 1", 50.0, 10, 40.0, 20.0, 2.0, -1.0))
    }
}
