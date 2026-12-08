package com.example.pokemontrainer_api.ui.screens.profile

import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.pokemontrainer_api.ui.components.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pokemontrainer_api.R

// Pantalla principal: tiene el ViewModel
@Composable
fun ProfileScreen(
    onSessionClosed: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var confirmarLogout by remember { mutableStateOf(false) }
    var confirmarEliminar by remember { mutableStateOf(false) }

    // Mensajes (Perfil actualizado, cuenta eliminada...)
    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    // Logout o cuenta eliminada -> la navegacion manda a Login
    LaunchedEffect(state.sessionClosed) {
        if (state.sessionClosed) onSessionClosed()
    }

    if (confirmarLogout) {
        ConfirmDialog(
            titulo = "¿Cerrar sesión?",
            mensaje = "Tendrás que volver a iniciar sesión.",
            textoConfirmar = "Cerrar sesión",
            onConfirm = {
                confirmarLogout = false
                viewModel.logout()
            },
            onDismiss = { confirmarLogout = false }
        )
    }

    if (confirmarEliminar) {
        EliminarCuentaDialog(
            onConfirm = {
                confirmarEliminar = false
                viewModel.deleteAccount()
            },
            onDismiss = { confirmarEliminar = false }
        )
    }

    when {
        state.isLoading -> LoadingView()
        state.trainer == null -> ErrorView(state.errorMessage ?: "No se pudo cargar tu perfil", onRetry = viewModel::load)
        else -> ProfileContent(
            state = state,
            snackbarHostState = snackbarHostState,
            onNameChange = viewModel::onNameChange,
            onEmailChange = viewModel::onEmailChange,
            onRegionChange = viewModel::onRegionChange,
            onSaveClick = viewModel::save,
            onLogoutClick = { confirmarLogout = true },
            onDeleteClick = { confirmarEliminar = true }
        )
    }
}

// Pide escribir ELIMINAR para habilitar el boton (seccion 9.10)
@Composable
fun EliminarCuentaDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    var texto by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("¿Eliminar tu cuenta?") },
        text = {
            Column {
                Text("Se borrarán tu cuenta y todos tus Pokémon. Escribe ELIMINAR para confirmar.")
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = texto, onValueChange = { texto = it }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = texto == "ELIMINAR") {
                Text("Eliminar", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

// Solo diseño: formulario del perfil
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContent(
    state: ProfileUiState,
    snackbarHostState: SnackbarHostState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onRegionChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil") },
                actions = {
                    IconButton(onClick = onLogoutClick) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Encabezado
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(iniciales(state.name), 64.dp, colorResource(R.color.Rojo))
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(state.name, style = MaterialTheme.typography.titleLarge)
                    Text(state.email + " · " + (state.trainer?.pokemon?.size ?: 0) + " Pokémon", style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            // Formulario
            OutlinedTextField(
                value = state.name,
                onValueChange = onNameChange,
                isError = "name" in state.fieldError,
                supportingText = { Text(state.fieldError["name"] ?: "") },
                label = { Text("Nombre") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = state.email,
                onValueChange = onEmailChange,
                isError = "email" in state.fieldError,
                supportingText = { Text(state.fieldError["email"] ?: "") },
                label = { Text("Correo electrónico") },
                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            RegionDropdown(region = state.region, onRegionChange = onRegionChange)
            Spacer(modifier = Modifier.height(20.dp))

            // Error general (422, sin red...)
            if (state.errorMessage != null) {
                Text(state.errorMessage, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Solo se habilita si algo cambio
            Button(
                onClick = onSaveClick,
                enabled = state.hasChanges && !state.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Guardar cambios")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onLogoutClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Cerrar sesión")
            }
            Spacer(modifier = Modifier.height(24.dp))

            // Zona de peligro
            OutlinedCard(
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Zona de peligro",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        "Si eliminas tu cuenta también se borran todos tus Pokémon.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    TextButton(
                        onClick = onDeleteClick,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Eliminar mi cuenta")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ProfileContent(
        state = ProfileUiState(name = "Ash Ketchum", email = "ash@mail.com", region = "Kanto", isLoading = false),
        snackbarHostState = remember { SnackbarHostState() },
        onNameChange = {}, onEmailChange = {}, onRegionChange = {},
        onSaveClick = {}, onLogoutClick = {}, onDeleteClick = {}
    )
}