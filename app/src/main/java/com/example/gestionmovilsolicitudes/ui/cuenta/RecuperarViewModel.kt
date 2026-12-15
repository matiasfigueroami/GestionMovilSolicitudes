package com.example.gestionmovilsolicitudes.ui.cuenta

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestionmovilsolicitudes.GestionApp
import com.example.gestionmovilsolicitudes.domain.ValidadorCuenta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecuperarUiState(
    val correo: String = "",
    val codigo: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val passwordVisible: Boolean = false,

    /** Paso 1: pedir el código. Paso 2: escribir el código y la contraseña nueva. */
    val paso: Int = 1,
    /** Código que devolvió el servidor (se muestra porque no se envían correos reales). */
    val codigoRecibido: String? = null,
    val minutosDeValidez: Int = 0,

    val correoError: String? = null,
    val codigoError: String? = null,
    val passwordError: String? = null,
    val confirmacionError: String? = null,
    val error: String? = null,

    val cargando: Boolean = false,
    val listo: Boolean = false
)

class RecuperarViewModel(app: Application) : AndroidViewModel(app) {

    private val gestion = app as GestionApp

    private val _uiState = MutableStateFlow(RecuperarUiState())
    val uiState: StateFlow<RecuperarUiState> = _uiState.asStateFlow()

    fun onCorreoChange(v: String) = _uiState.update { it.copy(correo = v, correoError = null, error = null) }
    fun onCodigoChange(v: String) = _uiState.update { it.copy(codigo = v.take(ValidadorCuenta.CODIGO_LARGO), codigoError = null, error = null) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, passwordError = null) }
    fun onConfirmacionChange(v: String) = _uiState.update { it.copy(confirmacion = v, confirmacionError = null) }
    fun alternarPassword() = _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }

    /** Vuelve al paso 1 para usar otro correo o pedir otro código. */
    fun cambiarCorreo() = _uiState.update { it.copy(paso = 1, codigo = "", codigoRecibido = null, error = null) }

    fun pedirCodigo() {
        val st = _uiState.value
        if (st.cargando) return
        val errorCorreo = ValidadorCuenta.correo(st.correo)
        if (errorCorreo != null) {
            _uiState.update { it.copy(correoError = errorCorreo) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val r = gestion.repository.pedirCodigoRecuperacion(st.correo)
                _uiState.update {
                    it.copy(cargando = false, paso = 2, codigoRecibido = r.codigo, minutosDeValidez = r.minutosDeValidez)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudo generar el código") }
            }
        }
    }

    fun restablecer() {
        val st = _uiState.value
        if (st.cargando) return
        val r = ValidadorCuenta.restablecer(st.codigo, st.password, st.confirmacion)
        if (!r.valido) {
            _uiState.update {
                it.copy(codigoError = r.codigo, passwordError = r.password, confirmacionError = r.confirmacion)
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                gestion.repository.restablecerPassword(st.correo, st.codigo, st.password)
                _uiState.update { it.copy(cargando = false, listo = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudo cambiar la contraseña") }
            }
        }
    }
}
