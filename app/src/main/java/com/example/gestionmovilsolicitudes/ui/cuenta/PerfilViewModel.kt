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

data class PerfilUiState(
    val nombre: String = "",
    val correo: String = "",
    val passwordActual: String = "",
    val passwordNueva: String = "",
    val confirmacion: String = "",
    val passwordVisible: Boolean = false,

    val perfil: String = "",
    val empresa: String? = null,

    val nombreError: String? = null,
    val correoError: String? = null,
    val passwordActualError: String? = null,
    val passwordNuevaError: String? = null,
    val confirmacionError: String? = null,
    val error: String? = null,
    val mensaje: String? = null,

    val cargando: Boolean = false
)

class PerfilViewModel(app: Application) : AndroidViewModel(app) {

    private val gestion = app as GestionApp

    private val _uiState = MutableStateFlow(inicial())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    /** Parte con los datos de la persona que inició sesión. */
    private fun inicial(): PerfilUiState {
        val u = SessionManager.usuario.value
        return PerfilUiState(
            nombre = u?.nombre.orEmpty(),
            correo = u?.correo.orEmpty(),
            perfil = u?.perfil?.name?.lowercase()?.replaceFirstChar { it.uppercase() }.orEmpty(),
            empresa = u?.empresaAsociada
        )
    }

    fun onNombreChange(v: String) = _uiState.update { it.copy(nombre = v, nombreError = null, error = null, mensaje = null) }
    fun onCorreoChange(v: String) = _uiState.update { it.copy(correo = v, correoError = null, error = null, mensaje = null) }
    fun onPasswordActualChange(v: String) = _uiState.update { it.copy(passwordActual = v, passwordActualError = null, error = null) }
    fun onPasswordNuevaChange(v: String) = _uiState.update { it.copy(passwordNueva = v, passwordNuevaError = null, error = null) }
    fun onConfirmacionChange(v: String) = _uiState.update { it.copy(confirmacion = v, confirmacionError = null) }
    fun alternarPassword() = _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }

    fun guardar() {
        val usuario = SessionManager.usuario.value ?: return
        val st = _uiState.value
        if (st.cargando) return

        val r = ValidadorCuenta.perfil(st.nombre, st.correo, st.passwordActual, st.passwordNueva, st.confirmacion)
        if (!r.valido) {
            _uiState.update {
                it.copy(
                    nombreError = r.nombre, correoError = r.correo, passwordActualError = r.passwordActual,
                    passwordNuevaError = r.passwordNueva, confirmacionError = r.confirmacion
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null, mensaje = null) }
            try {
                val nuevo = gestion.repository.actualizarPerfil(
                    usuario, st.nombre, st.correo, st.passwordActual, st.passwordNueva
                )
                SessionManager.iniciar(nuevo) // el menú muestra el nombre nuevo
                _uiState.update {
                    it.copy(
                        cargando = false, mensaje = "Perfil actualizado",
                        passwordActual = "", passwordNueva = "", confirmacion = ""
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudo guardar el perfil") }
            }
        }
    }
}
