package com.nocta.vault.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.nocta.vault.VaultViewModel
import com.nocta.vault.data.Biometrics
import kotlin.math.roundToInt

@Composable
fun LockScreen(vm: VaultViewModel) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val bioReady = remember { Biometrics.available(context) } && vm.biometricOn

    var pass by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    val shake = remember { Animatable(0f) }
    val initialTick = remember { vm.errorTick }

    LaunchedEffect(vm.errorTick) {
        if (vm.errorTick != initialTick) {
            showError = true
            pass = ""
            shake.animateTo(
                0f,
                keyframes {
                    durationMillis = 420
                    -18f at 60
                    18f at 130
                    -12f at 200
                    12f at 270
                    -5f at 340
                    0f at 420
                },
            )
        }
    }

    fun tryBiometric() {
        val a = activity ?: return
        Biometrics.unlock(
            a, vm.store,
            onKey = { vm.unlockWithKey(it) },
            onFail = { vm.syncBiometric() },
        )
    }

    fun submit() {
        if (pass.isNotEmpty() && !vm.busy) {
            showError = false
            vm.unlock(pass.toCharArray())
        }
    }

    LifecycleResumeEffect(bioReady) {
        if (bioReady) tryBiometric()
        onPauseOrDispose { }
    }

    Box(Modifier.fillMaxSize()) {
        AuroraBackground()
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AnimatedLogo(logoSize = 88.dp)
            Staggered(1) { Text("Nocta", style = MaterialTheme.typography.headlineLarge) }
            Spacer(Modifier.height(4.dp))
            Staggered(2) {
                Text(
                    "Tu bóveda está bloqueada",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(28.dp))
            Staggered(3, Modifier.offset { IntOffset(shake.value.roundToInt(), 0) }) {
                PasswordField(
                    value = pass,
                    onValueChange = { pass = it; showError = false },
                    label = "Contraseña maestra",
                    isError = showError,
                    imeAction = ImeAction.Done,
                    onDone = { submit() },
                )
            }
            AnimatedVisibility(
                visible = showError,
                enter = fadeIn(tween(200)) + expandVertically(tween(250)),
                exit = fadeOut(tween(150)) + shrinkVertically(tween(200)),
            ) {
                Text(
                    "Contraseña incorrecta",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            Spacer(Modifier.height(20.dp))
            Staggered(4) {
                Button(
                    onClick = { submit() },
                    enabled = pass.isNotEmpty() && !vm.busy,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                ) {
                    AnimatedContent(
                        targetState = vm.busy,
                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
                        label = "unlockButton",
                    ) { busy ->
                        if (busy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Text("Desbloquear")
                        }
                    }
                }
            }
            if (bioReady) {
                Spacer(Modifier.height(12.dp))
                Staggered(5) {
                    OutlinedButton(
                        onClick = { tryBiometric() },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                    ) {
                        Icon(Icons.Rounded.Fingerprint, null)
                        Spacer(Modifier.size(8.dp))
                        Text("Usar huella")
                    }
                }
            }
        }
    }
}
