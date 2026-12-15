package com.example.gestionmovilsolicitudes.ui.cuenta

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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

/** Recuperar contraseña en dos pasos: 1) pedir el código, 2) escribir el código y la contraseña nueva. */
@Composable
fun RecuperarScreen(onVolver: () -> Unit, vm: RecuperarViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val ocultar = if (state.passwordVisible) VisualTransformation.None else PasswordVisualTransformation()

    // Al cambiar la contraseña se vuelve al inicio de sesión
    LaunchedEffect(state.listo) { if (state.listo) onVolver() }

    Scaffold(topBar = { BarraCuenta("Recuperar contraseña", onVolver) }) { padding ->
        ColumnaFormulario(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            if (state.paso == 1) {
                Text("Paso 1 de 2", style = MaterialTheme.typography.labelLarge)
                Text("Escribe el correo de tu cuenta y te daremos un código de 6 dígitos.")
                Spacer(Modifier.height(12.dp))
                CampoFormulario(
                    value = state.correo, onValueChange = vm::onCorreoChange, label = "Correo",
                    icono = Icons.Default.Email, error = state.correoError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done)
                )
                ErrorAnimado(state.error, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(16.dp))
                BotonCuenta("Obtener código", "Generando...", state.cargando, vm::pedirCodigo)
            } else {
                Text("Paso 2 de 2", style = MaterialTheme.typography.labelLarge)
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)) {
                        Text("Tu código para ${state.correo.trim()}", style = MaterialTheme.typography.titleSmall)
                        Text(state.codigoRecibido.orEmpty(), style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "Vale ${state.minutosDeValidez} minutos. En una app real llegaría a tu correo; " +
                                "aquí se muestra porque el proyecto no envía correos.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                CampoFormulario(
                    value = state.codigo, onValueChange = vm::onCodigoChange, label = "Código de 6 dígitos",
                    icono = Icons.Default.Info, error = state.codigoError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Next)
                )
                CampoFormulario(
                    value = state.password, onValueChange = vm::onPasswordChange, label = "Contraseña nueva",
                    icono = Icons.Default.Lock, error = state.passwordError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                    visualTransformation = ocultar,
                    trailing = { AlternarPassword(state.passwordVisible, vm::alternarPassword) }
                )
                CampoFormulario(
                    value = state.confirmacion, onValueChange = vm::onConfirmacionChange, label = "Repite la contraseña",
                    icono = Icons.Default.Lock, error = state.confirmacionError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    visualTransformation = ocultar
                )
                ErrorAnimado(state.error, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(16.dp))
                BotonCuenta("Cambiar contraseña", "Guardando...", state.cargando, vm::restablecer)
                TextButton(onClick = vm::cambiarCorreo) { Text("Usar otro correo o pedir otro código") }
            }
        }
    }
}
