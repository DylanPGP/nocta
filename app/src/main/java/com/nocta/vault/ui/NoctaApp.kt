package com.nocta.vault.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nocta.vault.Route
import com.nocta.vault.VaultViewModel

@Composable
fun NoctaApp(vm: VaultViewModel) {
    NoctaTheme(themeMode = vm.themeMode, dynamic = vm.dynamicColor) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            AnimatedContent(
                targetState = vm.route,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    when {
                        initialState == Route.Vault && targetState == Route.Settings ->
                            (slideInHorizontally(tween(380)) { it } + fadeIn(tween(380))) togetherWith
                                (slideOutHorizontally(tween(380)) { -it / 4 } + fadeOut(tween(200)))
                        initialState == Route.Settings && targetState == Route.Vault ->
                            (slideInHorizontally(tween(380)) { -it / 4 } + fadeIn(tween(380))) togetherWith
                                (slideOutHorizontally(tween(380)) { it } + fadeOut(tween(200)))
                        else ->
                            (fadeIn(tween(420)) + scaleIn(tween(420), initialScale = 0.94f)) togetherWith
                                fadeOut(tween(200))
                    }
                },
                label = "route",
            ) { route ->
                when (route) {
                    Route.Setup -> SetupScreen(vm)
                    Route.Lock -> LockScreen(vm)
                    Route.Vault -> VaultScreen(vm)
                    Route.Settings -> SettingsScreen(vm)
                }
            }
        }
    }
}
