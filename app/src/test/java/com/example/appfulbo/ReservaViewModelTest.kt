package com.example.appfulbo

import com.example.appfulbo.domain.EstadoReserva
import com.example.appfulbo.domain.HorarioValidator
import com.example.appfulbo.domain.ReservaCalculator
import com.example.appfulbo.domain.ReservaRepository
import com.example.appfulbo.domain.ReservaViewModel
import com.example.appfulbo.model.Reserve
import com.example.appfulbo.model.SoccerField
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.system.measureTimeMillis

class ReservaViewModelTest {

    private lateinit var repository: ReservaRepository
    private lateinit var horarioValidator: HorarioValidator
    private lateinit var reservaCalculator: ReservaCalculator
    private lateinit var viewModel: ReservaViewModel

    @Before
    fun setUp() {
        repository = mockk()
        horarioValidator = HorarioValidator()
        reservaCalculator = ReservaCalculator()
        viewModel = ReservaViewModel(repository, horarioValidator, reservaCalculator)
    }

    // CP-CB03 & CP-F04: Calculo de monto multiple (2h x S/ 30.00 = S/ 60.00)
    @Test
    fun `confirmarReserva calcula monto total correctamente y guarda reserva`() = runTest {
        val capturedReserves = mutableListOf<Reserve>()
        coEvery { repository.guardarReserva(capture(capturedReserves)) } returns true

        val resultado = viewModel.confirmarReserva(
            soccerFieldId = "FIELD_01",
            userId = "USER_01",
            date = "2026-12-01",
            horas = listOf(14, 15),
            precioHora = 30.0
        )

        assertTrue("La reserva debe confirmarse exitosamente", resultado)
        coVerify(exactly = 1) { repository.guardarReserva(any()) }

        assertEquals(1, capturedReserves.size)
        val reservaGuardada = capturedReserves.first()
        assertEquals(60.0, reservaGuardada.total, 0.001)
        assertEquals(listOf("14:00", "15:00"), reservaGuardada.hours)
    }

    @Test
    fun `confirmarReserva rechaza horas vacias u horario invalido o guardado fallido`() = runTest {
        coEvery { repository.guardarReserva(any()) } returns false

        // Horas vacias
        assertFalse(viewModel.confirmarReserva("F1", "U1", "2026-12-01", emptyList(), 30.0))

        // Horario fuera de rango
        assertFalse(viewModel.confirmarReserva("F1", "U1", "2026-12-01", listOf(7), 30.0))

        // Solapamiento con horario ocupado
        assertFalse(viewModel.confirmarReserva("F1", "U1", "2026-12-01", listOf(10), 30.0, horariosOcupados = listOf(10)))

        // Precio invalido
        assertFalse(viewModel.confirmarReserva("F1", "U1", "2026-12-01", listOf(10), 0.0))

        // Falla repositorio
        assertFalse(viewModel.confirmarReserva("F1", "U1", "2026-12-01", listOf(10), 30.0))
    }

    // CP-F05 & CP-CB04: Transicion de estados de reserva (Disponible -> En proceso -> Reservada -> Finalizada)
    @Test
    fun `transiciones de estado validas e invalidas`() {
        assertTrue(viewModel.transicionarEstado(EstadoReserva.Disponible, EstadoReserva.EnProceso))
        assertTrue(viewModel.transicionarEstado(EstadoReserva.EnProceso, EstadoReserva.Reservada))
        assertTrue(viewModel.transicionarEstado(EstadoReserva.Reservada, EstadoReserva.Finalizada))

        assertFalse(viewModel.transicionarEstado(EstadoReserva.Finalizada, EstadoReserva.Disponible))
        assertFalse(viewModel.transicionarEstado(EstadoReserva.Disponible, EstadoReserva.Finalizada))
    }

    // CP-F09 & CP-F10: Reserva manual (registrado vs presencial)
    @Test
    fun `crearReservaManual usuario registrado registra con ID de usuario`() = runTest {
        val capturedReserves = mutableListOf<Reserve>()
        coEvery { repository.guardarReserva(capture(capturedReserves)) } returns true

        val resultado = viewModel.crearReservaManual(
            soccerFieldId = "FIELD_02",
            date = "2026-12-01",
            horas = listOf(16),
            precioHora = 40.0,
            esUsuarioRegistrado = true,
            userIdOContacto = "USER_REGISTRADO_123"
        )

        assertTrue(resultado)
        assertEquals("USER_REGISTRADO_123", capturedReserves.first().userId)
    }

    @Test
    fun `crearReservaManual presencial registra con prefijo PRESENCIAL`() = runTest {
        val capturedReserves = mutableListOf<Reserve>()
        coEvery { repository.guardarReserva(capture(capturedReserves)) } returns true

        val resultado = viewModel.crearReservaManual(
            soccerFieldId = "FIELD_02",
            date = "2026-12-01",
            horas = listOf(17),
            precioHora = 40.0,
            esUsuarioRegistrado = false,
            userIdOContacto = "Juan Perez"
        )

        assertTrue(resultado)
        assertEquals("PRESENCIAL_Juan Perez", capturedReserves.first().userId)
    }

    @Test
    fun `crearReservaManual rechaza contacto vacio`() = runTest {
        assertFalse(
            viewModel.crearReservaManual(
                soccerFieldId = "FIELD_02",
                date = "2026-12-01",
                horas = listOf(17),
                precioHora = 40.0,
                esUsuarioRegistrado = false,
                userIdOContacto = "   "
            )
        )
    }

    // CP-NF02: Test de escalabilidad en memoria (200 canchas y 5,000 reservas en < 250 ms)
    @Test
    fun `CP-NF02 test de escalabilidad de filtrado en memoria rinde en menos de 250 ms`() {
        val canchas = List(200) { index ->
            SoccerField(
                id = "FIELD_$index",
                name = "Cancha Sintetica #$index",
                priceHour = 30.0 + (index % 50),
                available = index % 2 == 0
            )
        }

        val reservas = List(5000) { index ->
            Reserve(
                soccerFieldId = "FIELD_${index % 200}",
                date = "2026-12-01",
                hours = listOf("10:00", "11:00"),
                total = 60.0,
                status = "Reservada"
            )
        }

        var resultados: List<SoccerField> = emptyList()
        val tiempoEjecucion = measureTimeMillis {
            resultados = viewModel.filtrarCanchasYReservas(canchas, reservas, "Sintetica #1")
        }

        println("CP-NF02 Tiempo de escalabilidad medido: $tiempoEjecucion ms")
        assertTrue("La busqueda de escalabilidad debe ejecutarse en menos de 250 ms (medido: ${tiempoEjecucion}ms)", tiempoEjecucion < 250)
        assertFalse("Debe haber resultados filtrados", resultados.isEmpty())
    }
}
