package com.example.mastermartini.viewmodel

import com.example.mastermartini.data.AuthRepository
import com.example.mastermartini.data.ResultadoAuth
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val repository = mockk<AuthRepository>()
    private lateinit var vm: AuthViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        vm = AuthViewModel(repository)
    }

    @After
    fun limpiar() = Dispatchers.resetMain()

    @Test
    fun loginValidaLosCamposYEntraConCredencialesCorrectas() {
        // Campos vacíos: muestra errores y no llama al servidor
        vm.iniciarSesion()
        assertEquals("Ingresa tu correo electrónico.", vm.login.errorCorreo)
        assertEquals("Ingresa tu contraseña.", vm.login.errorPassword)
        coVerify(exactly = 0) { repository.login(any(), any()) }

        // Contraseña incorrecta
        coEvery { repository.login("ana@gmail.com", "mala1") } returns ResultadoAuth.CredencialesInvalidas
        vm.onLoginCorreoChange("ana@gmail.com")
        vm.onLoginPasswordChange("mala1")
        assertNull(vm.login.errorCorreo)
        vm.iniciarSesion()
        assertEquals("Correo o contraseña incorrectos.", vm.login.errorGeneral)
        assertFalse(vm.loginSuccess.value)

        // Contraseña correcta: avisa para navegar al menú
        coEvery { repository.login("ana@gmail.com", "abc123") } returns ResultadoAuth.Ok
        vm.onLoginPasswordChange("abc123")
        vm.iniciarSesion()
        assertTrue(vm.loginSuccess.value)
        assertFalse(vm.isLoading.value)
    }

    @Test
    fun registroDeClienteValidaYEnviaElTelefonoConPrefijo() {
        vm.registrarse()
        with(vm.registro) {
            assertNotNull(errorNombre)
            assertNotNull(errorCorreo)
            assertNotNull(errorTelefono)
            assertNotNull(errorTipoNegocio)
            assertNotNull(errorPassword)
        }
        coVerify(exactly = 0) { repository.register(any(), any(), any(), any(), any()) }

        coEvery { repository.register("Ana Pérez", "ana@gmail.com", "+56 912345678", "Pastelería", "queque1") } returns
            ResultadoAuth.Ok
        vm.onNombreChange("Ana Pérez")
        vm.onRegistroCorreoChange("ana@gmail.com")
        vm.onTelefonoChange("9 1234-5678 0") // solo guarda 9 dígitos
        assertEquals("912345678", vm.registro.telefono)
        vm.onTipoNegocioChange("Pastelería")
        vm.onRegistroPasswordChange("queque1")
        vm.onConfirmarPasswordChange("queque2")
        vm.registrarse()
        assertEquals("Las contraseñas no coinciden.", vm.registro.errorConfirmar)

        vm.onConfirmarPasswordChange("queque1")
        vm.registrarse()
        assertTrue(vm.registerSuccess.value)
        assertEquals("ana@gmail.com", vm.login.correo) // deja listo el login
    }
}
