package com.example.pokemontrainer_api.ui.components
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

val REGIONES = listOf("Kanto", "Johto", "Hoenn", "Sinnoh", "Unova", "Kalos", "Alola", "Galar", "Paldea")

@Composable
fun RegionDropdown(region: String, onRegionChange: (String) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        OutlinedTextField(
            value = region,
            onValueChange = {},
            readOnly = true,
            label = { Text("Región") },
            leadingIcon = { Icon(Icons.Filled.Place, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { abierto = true }) {
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = "Elegir región")
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            REGIONES.forEach { r ->
                DropdownMenuItem(
                    text = { Text(r) },
                    onClick = {
                        onRegionChange(r)
                        abierto = false
                    }
                )
            }
        }
    }
}