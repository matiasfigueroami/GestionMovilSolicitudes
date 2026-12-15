package com.example.gestionmovilsolicitudes.ui.cuenta

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestionmovilsolicitudes.GestionApp
import com.example.gestionmovilsolicitudes.domain.ValidadorCuenta
import com.example.gestionmovilsolicitudes.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistroUiState(
    val nombre: String = "",
    val correo: String = "",
    val empresa: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val passwordVisible: Boolean = false,

    val nombreError: String? = null,
    val correoError: String? = null,
    val empresaError: String? = null,
    val passwordError: String? = null,
    val confirmacionError: String? = null,
    val error: String? = null,

    val cargando: Boolean = false
)

class RegistroViewModel(app: Application) : AndroidViewModel(app) {

    private val gestion = app as GestionApp

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    fun onNombreChange(v: String) = _uiState.update { it.copy(nombre = v, nombreError = null, error = null) }
    fun onCorreoChange(v: String) = _uiState.update { it.copy(correo = v, correoError = null, error = null) }
    fun onEmpresaChange(v: String) = _uiState.update { it.copy(empresa = v, empresaError = null) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, passwordError = null, error = null) }
    fun onConfirmacionChange(v: String) = _uiState.update { it.copy(confirmacion = v, confirmacionError = null) }
    fun alternarPassword() = _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }

    fun registrar() {
        val st = _uiState.value
        if (st.cargando) return

        // 1. Validar: los errores se publican en el estado y la pantalla solo los muestra
        val r = ValidadorCuenta.registro(st.nombre, st.correo, st.empresa, st.password, st.confirmacion)
        if (!r.valido) {
            _uiState.update {
                it.copy(
                    nombreError = r.nombre, correoError = r.correo, empresaError = r.empresa,
                    passwordError = r.password, confirmacionError = r.confirmacion
                )
            }
            return
        }

        // 2. Crear la cuenta en el microservicio y entrar con ella
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val usuario = gestion.repository.registrar(st.nombre, st.correo, st.password, st.empresa)
                SessionManager.iniciar(usuario) // la navegación pasa sola al menú
                _uiState.update { it.copy(cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudo crear la cuenta") }
            }
        }
    }
}
