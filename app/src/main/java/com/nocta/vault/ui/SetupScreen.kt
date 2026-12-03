package com.nocta.vault.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nocta.vault.VaultViewModel
import com.nocta.vault.data.Biometrics
import com.nocta.vault.data.PasswordTools

@Composable
fun SetupScreen(vm: VaultViewModel) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val bioAvailable = remember { Biometrics.available(context) }

    var step by remember { mutableIntStateOf(0) }
    var pass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var wantBio by remember { mutableStateOf(false) }

    val canContinue = when (step) {
        1 -> pass.length >= 8 && pass == confirm
        else -> true
    }

    BackHandler(enabled = step in 1..2) { step -= 1 }

    Box(Modifier.fillMaxSize()) {
        AuroraBackground()
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            StepDots(current = step, total = 4)
            Spacer(Modifier.height(12.dp))
            AnimatedContent(
                targetState = step,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally(tween(420)) { it / 2 } + fadeIn(tween(420))) togetherWith
                            (slideOutHorizontally(tween(420)) { -it / 3 } + fadeOut(tween(200)))
                    } else {
                        (slideInHorizontally(tween(420)) { -it / 2 } + fadeIn(tween(420))) togetherWith
                            (slideOutHorizontally(tween(420)) { it / 3 } + fadeOut(tween(200)))
                    }
                },
                label = "setupStep",
            ) { s ->
                when (s) {
                    0 -> WelcomeStep()
                    1 -> PasswordStep(pass, { pass = it }, confirm, { confirm = it })
                    2 -> PrefsStep(vm, bioAvailable, wantBio) { wantBio = it }
                    else -> DoneStep()
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (step in 1..2) {
                    TextButton(onClick = { step -= 1 }, enabled = !vm.busy) { Text("Atrás") }
                    Spacer(Modifier.width(8.dp))
                }
                Button(
                    onClick = {
                        when (step) {
                            0 -> step = 1
                            1 -> step = 2
                            2 -> vm.createVault(pass.toCharArray()) { key ->
                                pass = ""
                                confirm = ""
                                if (wantBio && activity != null) {
                                    Biometrics.enroll(activity, vm.store, key) { ok ->
                                        vm.syncBiometric()
                                        step = 3
                                    }
                                } else {
                                    step = 3
                                }
                            }
                            else -> vm.enterVault()
                        }
                    },
                    enabled = canContinue && !vm.busy,
                    modifier = Modifier.weight(1f).height(56.dp),
                ) {
                    AnimatedContent(
                        targetState = if (vm.busy) "busy" else step.toString(),
                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
                        label = "setupButton",
                    ) { s ->
                        when (s) {
                            "busy" -> CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            "0" -> Text("Comenzar")
                            "1" -> Text("Continuar")
                            "2" -> Text("Crear bóveda")
                            else -> Text("Abrir bóveda")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepDots(current: Int, total: Int) {
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(total) { i ->
            val width by animateDpAsState(
                if (i == current) 28.dp else 8.dp,
                spring(dampingRatio = 0.7f),
                label = "dotWidth",
            )
            val color by animateColorAsState(
                if (i <= current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                tween(300),
                label = "dotColor",
            )
            Box(
                Modifier
                    .padding(horizontal = 3.dp)
                    .width(width)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
private fun WelcomeStep() {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AnimatedLogo()
        Staggered(1) {
            Text("Bienvenido a Nocta", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(8.dp))
        Staggered(2) {
            Text(
                "Guarda tus contraseñas en una bóveda cifrada que solo vive en tu teléfono.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(28.dp))
        Staggered(3) { FeatureRow(Icons.Rounded.Shield, "Cifrado AES-256", "Todo se protege con tu contraseña maestra") }
        Staggered(4, Modifier.padding(top = 10.dp)) { FeatureRow(Icons.Rounded.VisibilityOff, "Sin nube ni rastreadores", "Tus datos nunca salen del dispositivo") }
        Staggered(5, Modifier.padding(top = 10.dp)) { FeatureRow(Icons.Rounded.Speed, "Rápida y simple", "Añade, busca y copia en un toque") }
    }
}

@Composable
private fun FeatureRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PasswordStep(
    pass: String,
    onPass: (String) -> Unit,
    confirm: String,
    onConfirm: (String) -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        Staggered(0) { Text("Crea tu contraseña maestra", style = MaterialTheme.typography.headlineMedium) }
        Staggered(1) {
            Text(
                "Es la única que tendrás que recordar.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Staggered(2) { PasswordField(pass, onPass, "Contraseña maestra") }
        Staggered(3) {
            PasswordField(
                confirm, onConfirm, "Repite la contraseña",
                isError = confirm.isNotEmpty() && confirm != pass,
                imeAction = ImeAction.Done,
            )
        }
        Staggered(4) { StrengthMeter(PasswordTools.score(pass)) }
        Staggered(5) {
            Column {
                RequirementRow("Al menos 8 caracteres", pass.length >= 8)
                RequirementRow("Mayúsculas y minúsculas", pass.any { it.isUpperCase() } && pass.any { it.isLowerCase() })
                RequirementRow("Números y símbolos", pass.any { it.isDigit() } && pass.any { !it.isLetterOrDigit() })
                RequirementRow("Las dos contraseñas coinciden", pass.isNotEmpty() && pass == confirm)
            }
        }
        Staggered(6) {
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.secondaryContainer) {
                Text(
                    "Si la olvidas no podrás recuperar tus datos: Nocta no guarda copias ni tiene servidores.",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

@Composable
private fun PrefsStep(vm: VaultViewModel, bioAvailable: Boolean, wantBio: Boolean, onBio: (Boolean) -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        Staggered(0) { Text("Personaliza tu bóveda", style = MaterialTheme.typography.headlineMedium) }
        Staggered(1) { Text("Apariencia", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary) }
        Staggered(2) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ThemeChoice("Sistema", Icons.Rounded.BrightnessAuto, vm.themeMode == 0, { vm.setThemeMode(0) }, Modifier.weight(1f))
                ThemeChoice("Claro", Icons.Rounded.LightMode, vm.themeMode == 1, { vm.setThemeMode(1) }, Modifier.weight(1f))
                ThemeChoice("Oscuro", Icons.Rounded.DarkMode, vm.themeMode == 2, { vm.setThemeMode(2) }, Modifier.weight(1f))
            }
        }
        if (Build.VERSION.SDK_INT >= 31) {
            Staggered(3) {
                SwitchRow(Icons.Rounded.Palette, "Colores dinámicos", "Usa los colores de tu fondo de pantalla", vm.dynamicColor) { vm.setDynamicColor(it) }
            }
        }
        Staggered(4) { Text("Seguridad", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary) }
        Staggered(5) {
            SwitchRow(
                Icons.Rounded.Fingerprint,
                "Desbloqueo con huella",
                if (bioAvailable) "Entra sin escribir la contraseña" else "No disponible en este dispositivo",
                wantBio && bioAvailable,
                enabled = bioAvailable,
                onChange = onBio,
            )
        }
    }
}

@Composable
fun SwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit,
) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
        }
    }
}

@Composable
private fun DoneStep() {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AnimatedCheck()
        Spacer(Modifier.height(24.dp))
        Staggered(6) { Text("Todo listo", style = MaterialTheme.typography.headlineLarge) }
        Spacer(Modifier.height(8.dp))
        Staggered(8) {
            Text(
                "Tu bóveda está cifrada y lista para guardar tus contraseñas.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
