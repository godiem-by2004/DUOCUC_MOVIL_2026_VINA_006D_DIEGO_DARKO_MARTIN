package com.example.agrogestion

import com.example.agrogestion.repository.AuthRepository
import com.example.agrogestion.viewmodel.LoginUiState
import com.example.agrogestion.viewmodel.LoginViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var authRepository: AuthRepository
    private lateinit var vm: LoginViewModel

    @Before
    fun setUp() {
        authRepository = mockk(relaxed = true)
        every { authRepository.sesionActiva } returns flowOf(false)
        vm = LoginViewModel(authRepository)
    }

    @Test
    fun `formulario invalido fuerza errores y no llama al repositorio`() = runTest {
        var exito = false
        vm.iniciarSesion { exito = true }
        advanceUntilIdle()

        assertTrue(vm.uiState.value.mostrarErroresForzados)
        assertFalse(vm.uiState.value.valCorreo.esValido)
        assertFalse(exito)
        coVerify(exactly = 0) { authRepository.iniciarSesion(any(), any()) }
    }

    @Test
    fun `credenciales correctas ejecutan onExito y limpian el estado`() = runTest {
        coEvery { authRepository.iniciarSesion("asesor@agrogestion.cl", "Agro2026") } returns true
        vm.onCorreoChange("asesor@agrogestion.cl")
        vm.onClaveChange("Agro2026")
        var exito = false

        vm.iniciarSesion { exito = true }
        advanceUntilIdle()

        assertTrue(exito)
        assertEquals("", vm.uiState.value.correo)
        assertFalse(vm.uiState.value.cargando)
    }

    @Test
    fun `credenciales incorrectas muestran error y no navegan`() = runTest {
        coEvery { authRepository.iniciarSesion(any(), any()) } returns false
        vm.onCorreoChange("otro@agrogestion.cl")
        vm.onClaveChange("Clave123")
        var exito = false

        vm.iniciarSesion { exito = true }
        advanceUntilIdle()

        assertFalse(exito)
        assertEquals("Correo o contraseña incorrectos", vm.uiState.value.errorCredenciales)
        assertFalse(vm.uiState.value.cargando)
    }

    @Test
    fun `editar un campo limpia el error de credenciales`() = runTest {
        coEvery { authRepository.iniciarSesion(any(), any()) } returns false
        vm.onCorreoChange("otro@agrogestion.cl")
        vm.onClaveChange("Clave123")
        vm.iniciarSesion { }
        advanceUntilIdle()

        vm.onClaveChange("Clave1234")
        assertNull(vm.uiState.value.errorCredenciales)
    }

    @Test
    fun `doble click mientras carga solo llama una vez al repositorio`() = runTest {
        coEvery { authRepository.iniciarSesion(any(), any()) } returns true
        vm.onCorreoChange("asesor@agrogestion.cl")
        vm.onClaveChange("Agro2026")

        vm.iniciarSesion { }
        vm.iniciarSesion { }
        advanceUntilIdle()

        coVerify(exactly = 1) { authRepository.iniciarSesion(any(), any()) }
    }

    @Test
    fun `cerrarSesion resetea el estado y llama al repositorio`() = runTest {
        vm.onCorreoChange("asesor@agrogestion.cl")
        vm.cerrarSesion()
        advanceUntilIdle()

        assertEquals(LoginUiState(), vm.uiState.value)
        coVerify { authRepository.cerrarSesion() }
    }
}