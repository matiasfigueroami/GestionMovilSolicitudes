package com.example.gestionmovilsolicitudes.ui.cuenta

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gestionmovilsolicitudes.ui.componentes.CampoFormulario
import com.example.gestionmovilsolicitudes.ui.componentes.ErrorAnimado

@Composable
fun PerfilScreen(onVolver: () -> Unit, vm: PerfilViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val ocultar = if (state.passwordVisible) VisualTransformation.None else PasswordVisualTransformation()

    Scaffold(topBar = { BarraCuenta("Mi perfil", onVolver) }) { padding ->
        ColumnaFormulario(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            Text("Perfil: ${state.perfil}", style = MaterialTheme.typography.titleMedium)
            state.empresa?.let { Text("Empresa: $it", style = MaterialTheme.typography.bodyMedium) }
            Spacer(Modifier.height(12.dp))

            CampoFormulario(
                value = state.nombre, onValueChange = vm::onNombreChange, label = "Nombre",
                icono = Icons.Default.Person, error = state.nombreError,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            CampoFormulario(
                value = state.correo, onValueChange = vm::onCorreoChange, label = "Correo",
                icono = Icons.Default.Email, error = state.correoError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
            )

            Spacer(Modifier.height(8.dp))
            Text("Para guardar los cambios escribe tu contraseña actual.", style = MaterialTheme.typography.bodyMedium)
            CampoFormulario(
                value = state.passwordActual, onValueChange = vm::onPasswordActualChange, label = "Contraseña actual",
                icono = Icons.Default.Lock, error = state.passwordActualError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                visualTransformation = ocultar,
                trailing = { AlternarPassword(state.passwordVisible, vm::alternarPassword) }
            )
            Text("Si quieres cambiar la contraseña, escribe la nueva (si no, déjala vacía).", style = MaterialTheme.typography.bodySmall)
            CampoFormulario(
                value = state.passwordNueva, onValueChange = vm::onPasswordNuevaChange, label = "Contraseña nueva (opcional)",
                icono = Icons.Default.Lock, error = state.passwordNuevaError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                visualTransformation = ocultar
            )
            CampoFormulario(
                value = state.confirmacion, onValueChange = vm::onConfirmacionChange, label = "Repite la contraseña nueva",
                icono = Icons.Default.Lock, error = state.confirmacionError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                visualTransformation = ocultar
            )

            ErrorAnimado(state.error, color = MaterialTheme.colorScheme.error)
            ErrorAnimado(state.mensaje, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(16.dp))
            BotonCuenta("Guardar cambios", "Guardando...", state.cargando, vm::guardar)
        }
    }
}
