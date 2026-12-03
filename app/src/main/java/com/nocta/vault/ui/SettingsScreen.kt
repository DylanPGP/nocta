package com.nocta.vault.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nocta.vault.VaultViewModel
import com.nocta.vault.data.Biometrics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: VaultViewModel) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val bioAvailable = remember { Biometrics.available(context) }
    var confirmWipe by remember { mutableStateOf(false) }

    BackHandler { vm.closeSettings() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajustes") },
                navigationIcon = {
                    IconButton(onClick = { vm.closeSettings() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Volver")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Staggered(0) { SectionTitle("Apariencia") }
            Staggered(1) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeChoice("Sistema", Icons.Rounded.BrightnessAuto, vm.themeMode == 0, { vm.updateThemeMode(0) }, Modifier.weight(1f))
                    ThemeChoice("Claro", Icons.Rounded.LightMode, vm.themeMode == 1, { vm.updateThemeMode(1) }, Modifier.weight(1f))
                    ThemeChoice("Oscuro", Icons.Rounded.DarkMode, vm.themeMode == 2, { vm.updateThemeMode(2) }, Modifier.weight(1f))
                }
            }
            if (Build.VERSION.SDK_INT >= 31) {
                Staggered(2) {
                    SwitchRow(
                        Icons.Rounded.Palette, "Colores dinámicos", "Usa los colores de tu fondo de pantalla",
                        vm.dynamicColor,
                    ) { vm.updateDynamicColor(it) }
                }
            }
            Staggered(3) { SectionTitle("Seguridad") }
            Staggered(4) {
                SwitchRow(
                    Icons.Rounded.Fingerprint,
                    "Desbloqueo con huella",
                    if (bioAvailable) "Entra sin escribir la contraseña" else "No disponible en este dispositivo",
                    vm.biometricOn,
                    enabled = bioAvailable,
                ) { on ->
                    if (!on) {
                        vm.markBiometric(false)
                    } else {
                        val key = vm.currentKey()
                        if (activity != null && key != null) {
                            Biometrics.enroll(activity, vm.store, key) { vm.syncBiometric() }
                        }
                    }
                }
            }
            Staggered(5) {
                OutlinedButton(onClick = { vm.lock() }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Icon(Icons.Rounded.Lock, null, Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Bloquear ahora")
                }
            }
            Staggered(6) {
                Text(
                    "La bóveda se bloquea sola al salir de la app y se cifra con AES-256-GCM. Las capturas de pantalla están desactivadas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Staggered(7) { SectionTitle("Zona de peligro") }
            Staggered(8) {
                Button(
                    onClick = { confirmWipe = true },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                ) {
                    Icon(Icons.Rounded.DeleteForever, null, Modifier.size(20.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Borrar todo y reiniciar")
                }
            }
            Staggered(9) {
                Text(
                    "Nocta 1.0.0",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (confirmWipe) {
        AlertDialog(
            onDismissRequest = { confirmWipe = false },
            icon = { Icon(Icons.Rounded.DeleteForever, null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("¿Borrar todo?") },
            text = { Text("Se eliminarán todas tus contraseñas y la bóveda. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = { confirmWipe = false; vm.wipeAll() }) {
                    Text("Borrar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmWipe = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
}
