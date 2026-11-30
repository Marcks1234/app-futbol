package com.example.appfulbo

import com.example.appfulbo.domain.LocalValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LocalYUsuarioValidatorTest {

    private lateinit var validator: LocalValidator

    @Before
    fun setUp() {
        validator = LocalValidator()
    }

    // CP-F01: Validacion de correo electronico
    @Test
    fun `validarCorreo acepta formatos validos y rechaza invalidos`() {
        assertTrue(validator.validarCorreo("usuario@fulbo.com"))
        assertFalse(validator.validarCorreo(""))
        assertFalse(validator.validarCorreo("correo_invalido"))
        assertFalse(validator.validarCorreo("usuario@domain"))
    }

    // CP-F06: Validacion de numero telefonico de exactamente 9 digitos
    @Test
    fun `validarTelefono requiere exactamente 9 digitos`() {
        assertTrue("9 digitos es valido", validator.validarTelefono("987654321"))
        assertFalse("8 digitos debe ser invalido", validator.validarTelefono("98765432"))
        assertFalse("10 digitos debe ser invalido", validator.validarTelefono("9876543210"))
        assertFalse("Letras en telefono debe ser invalido", validator.validarTelefono("98765432A"))
    }

    // CP-F08: Coincidencia de contrasenas
    @Test
    fun `validarContrasenas verifica coincidencia y no vacio`() {
        assertTrue(validator.validarContrasenas("clave123", "clave123"))
        assertFalse(validator.validarContrasenas("clave123", "clave456"))
        assertFalse(validator.validarContrasenas("", ""))
    }

    // CP-NF05 & CP-F01: Validacion de GPS y horarios de atencion
    @Test
    fun `validarCoordenadas valida latitud y longitud en rangos esfericos`() {
        assertTrue(validator.validarCoordenadas(-12.04637, -77.04279))
        assertFalse("Latitud superior a 90 debe ser invalida", validator.validarCoordenadas(95.0, -77.0))
        assertFalse("Latitud menor a -90 debe ser invalida", validator.validarCoordenadas(-91.0, -77.0))
        assertFalse("Longitud mayor a 180 debe ser invalida", validator.validarCoordenadas(-12.0, 185.0))
        assertFalse("Longitud menor a -180 debe ser invalida", validator.validarCoordenadas(-12.0, -181.0))
    }

    @Test
    fun `validarHorariosAtencion valida apertura menor a cierre`() {
        assertTrue(validator.validarHorariosAtencion(8, 22))
        assertFalse("Apertura igual a cierre es invalida", validator.validarHorariosAtencion(18, 18))
        assertFalse("Apertura mayor a cierre es invalida", validator.validarHorariosAtencion(20, 10))
    }

    // Cobertura de 24 vectores invalidos sin excepciones no controladas
    @Test
    fun `validarUsuarioYLocal maneja 24 vectores invalidos de forma segura`() {
        val vectoresInvalidos = listOf(
            // 1-4: Correos invalidos
            Tuple8("", "987654321", "pass123", "pass123", -12.0, -77.0, 8, 22),
            Tuple8("invalido", "987654321", "pass123", "pass123", -12.0, -77.0, 8, 22),
            Tuple8("user@", "987654321", "pass123", "pass123", -12.0, -77.0, 8, 22),
            Tuple8("@domain.com", "987654321", "pass123", "pass123", -12.0, -77.0, 8, 22),

            // 5-8: Telefonos invalidos
            Tuple8("user@test.com", "98765432", "pass123", "pass123", -12.0, -77.0, 8, 22),
            Tuple8("user@test.com", "9876543210", "pass123", "pass123", -12.0, -77.0, 8, 22),
            Tuple8("user@test.com", "ABCDEFGHI", "pass123", "pass123", -12.0, -77.0, 8, 22),
            Tuple8("user@test.com", "", "pass123", "pass123", -12.0, -77.0, 8, 22),

            // 9-12: Contrasenas distintas o vacias
            Tuple8("user@test.com", "987654321", "pass1", "pass2", -12.0, -77.0, 8, 22),
            Tuple8("user@test.com", "987654321", "", "", -12.0, -77.0, 8, 22),
            Tuple8("user@test.com", "987654321", "pass123", "", -12.0, -77.0, 8, 22),
            Tuple8("user@test.com", "987654321", "", "pass123", -12.0, -77.0, 8, 22),

            // 13-18: Coordenadas GPS fuera de rango
            Tuple8("user@test.com", "987654321", "pass123", "pass123", 91.0, -77.0, 8, 22),
            Tuple8("user@test.com", "987654321", "pass123", "pass123", -91.0, -77.0, 8, 22),
            Tuple8("user@test.com", "987654321", "pass123", "pass123", -12.0, 181.0, 8, 22),
            Tuple8("user@test.com", "987654321", "pass123", "pass123", -12.0, -181.0, 8, 22),
            Tuple8("user@test.com", "987654321", "pass123", "pass123", 100.0, 200.0, 8, 22),
            Tuple8("user@test.com", "987654321", "pass123", "pass123", -100.0, -200.0, 8, 22),

            // 19-24: Horarios de atencion invalidos
            Tuple8("user@test.com", "987654321", "pass123", "pass123", -12.0, -77.0, 22, 8),
            Tuple8("user@test.com", "user@test.com", "pass123", "pass123", -12.0, -77.0, 12, 12),
            Tuple8("user@test.com", "987654321", "pass123", "pass123", -12.0, -77.0, -1, 22),
            Tuple8("user@test.com", "987654321", "pass123", "pass123", -12.0, -77.0, 8, 25),
            Tuple8("user@test.com", "987654321", "pass123", "pass123", -12.0, -77.0, 23, 23),
            Tuple8("user@test.com", "987654321", "pass123", "pass123", -12.0, -77.0, 24, 8)
        )

        for ((index, vec) in vectoresInvalidos.withIndex()) {
            val resultado = validator.validarUsuarioYLocal(
                correo = vec.correo,
                telefono = vec.telefono,
                pass = vec.pass,
                passConfirm = vec.passConfirm,
                latitud = vec.latitud,
                longitud = vec.longitud,
                horaApertura = vec.horaApertura,
                horaCierre = vec.horaCierre
            )
            assertFalse("El vector de prueba invalido #${index + 1} debe retornar false", resultado)
        }
    }

    private data class Tuple8(
        val correo: String,
        val telefono: String,
        val pass: String,
        val passConfirm: String,
        val latitud: Double,
        val longitud: Double,
        val horaApertura: Int,
        val horaCierre: Int
    )
}
