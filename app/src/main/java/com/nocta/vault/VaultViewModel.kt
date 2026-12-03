package com.nocta.vault

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nocta.vault.data.Entry
import com.nocta.vault.data.VaultStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Route { Setup, Lock, Vault, Settings }

class VaultViewModel(app: Application) : AndroidViewModel(app) {
    val store = VaultStore(app)

    var route by mutableStateOf(if (store.setupDone) Route.Lock else Route.Setup)
        private set
    var entries by mutableStateOf<List<Entry>>(emptyList())
        private set
    var themeMode by mutableIntStateOf(store.themeMode)
        private set
    var dynamicColor by mutableStateOf(store.dynamicColor)
        private set
    var biometricOn by mutableStateOf(store.biometric)
        private set
    var busy by mutableStateOf(false)
        private set
    var errorTick by mutableIntStateOf(0)
        private set

    private var key: ByteArray? = null

    fun currentKey(): ByteArray? = key

    fun createVault(password: CharArray, onDone: (ByteArray) -> Unit) {
        if (busy) return
        viewModelScope.launch {
            busy = true
            val k = withContext(Dispatchers.Default) { store.create(password) }
            password.fill('\u0000')
            key = k
            entries = emptyList()
            busy = false
            onDone(k)
        }
    }

    fun enterVault() {
        route = Route.Vault
    }

    fun unlock(password: CharArray) {
        if (busy) return
        viewModelScope.launch {
            busy = true
            val result = withContext(Dispatchers.Default) { store.open(password) }
            password.fill('\u0000')
            busy = false
            if (result == null) {
                errorTick++
            } else {
                key = result.first
                entries = result.second
                route = Route.Vault
            }
        }
    }

    fun unlockWithKey(k: ByteArray) {
        val list = store.openWithKey(k)
        if (list == null) {
            errorTick++
        } else {
            key = k
            entries = list
            route = Route.Vault
        }
    }

    fun syncBiometric() {
        biometricOn = store.biometric
    }

    fun lock() {
        if (route == Route.Vault || route == Route.Settings) {
            key?.fill(0)
            key = null
            entries = emptyList()
            route = Route.Lock
        }
    }

    fun upsert(entry: Entry) {
        val k = key ?: return
        val updated = entry.copy(updatedAt = System.currentTimeMillis())
        entries = if (entries.any { it.id == entry.id }) {
            entries.map { if (it.id == entry.id) updated else it }
        } else {
            listOf(updated) + entries
        }
        store.save(k, entries)
    }

    fun delete(id: String) {
        val k = key ?: return
        entries = entries.filterNot { it.id == id }
        store.save(k, entries)
    }

    fun toggleFavorite(id: String) {
        entries.firstOrNull { it.id == id }?.let { upsert(it.copy(favorite = !it.favorite)) }
    }

    fun updateThemeMode(mode: Int) {
        themeMode = mode
        store.themeMode = mode
    }

    fun updateDynamicColor(on: Boolean) {
        dynamicColor = on
        store.dynamicColor = on
    }

    fun markBiometric(on: Boolean) {
        if (!on) store.clearBio()
        biometricOn = on
    }

    fun openSettings() {
        route = Route.Settings
    }

    fun closeSettings() {
        route = Route.Vault
    }

    fun wipeAll() {
        key?.fill(0)
        key = null
        entries = emptyList()
        store.wipe()
        biometricOn = false
        route = Route.Setup
    }
}
