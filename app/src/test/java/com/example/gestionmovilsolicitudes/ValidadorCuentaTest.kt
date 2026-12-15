package com.example.gestionmovilsolicitudes

import com.example.gestionmovilsolicitudes.domain.ValidadorCuenta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadorCuentaTest {

    @Test
    fun registroVacioMarcaTodosLosCamposObligatorios() {
        val r = ValidadorCuenta.registro("", "", "", "", "")

        assertEquals("Ingresa tu nombre", r.nombre)
        assertEquals("Ingresa tu correo", r.correo)
        assertEquals("Ingresa una contraseña", r.password)
        assertEquals("Repite la contraseña", r.confirmacion)
        assertTrue(!r.valido)
    }

    @Test
    fun registroCorrectoEsValidoYLaEmpresaEsOpcional() {
        val r = ValidadorCuenta.registro("Ana Pérez", "ana@demo.cl", "", "abcd", "abcd")

        assertTrue(r.valido)
    }

    @Test
    fun lasContrasenasDebenCoincidir() {
        assertEquals("Las contraseñas no coinciden", ValidadorCuenta.confirmacion("abcd", "abce"))
        assertNull(ValidadorCuenta.confirmacion("abcd", "abcd"))
    }

    @Test
    fun elCorreoDebeTenerFormatoValido() {
        assertEquals("Ingresa un correo válido (ej: nombre@dominio.cl)", ValidadorCuenta.correo("ana@demo"))
        assertNull(ValidadorCuenta.correo(" ana@demo.cl "))
    }

    @Test
    fun elCodigoDeRecuperacionTieneSeisDigitos() {
        assertEquals("El código tiene 6 dígitos", ValidadorCuenta.codigo("123"))
        assertEquals("El código tiene 6 dígitos", ValidadorCuenta.codigo("12345a"))
        assertNull(ValidadorCuenta.codigo("123456"))
    }

    @Test
    fun alEditarElPerfilLaContrasenaNuevaEsOpcional() {
        val sinCambio = ValidadorCuenta.perfil("Ana", "ana@demo.cl", "1234", "", "")
        assertTrue(sinCambio.valido)

        val conCambio = ValidadorCuenta.perfil("Ana", "ana@demo.cl", "1234", "nueva1", "otra")
        assertEquals("Las contraseñas no coinciden", conCambio.confirmacion)
    }

    @Test
    fun alEditarElPerfilSiempreSePideLaContrasenaActual() {
        val r = ValidadorCuenta.perfil("Ana", "ana@demo.cl", "", "", "")

        assertEquals("Ingresa tu contraseña actual", r.passwordActual)
        assertTrue(!r.valido)
    }
}
