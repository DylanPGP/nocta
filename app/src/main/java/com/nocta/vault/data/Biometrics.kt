package com.nocta.vault.data

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object Biometrics {
    private const val ALIAS = "nocta_bio_key"
    private const val TRANSFORM = "AES/GCM/NoPadding"
    private const val STRONG = BiometricManager.Authenticators.BIOMETRIC_STRONG

    fun available(context: Context): Boolean =
        BiometricManager.from(context).canAuthenticate(STRONG) == BiometricManager.BIOMETRIC_SUCCESS

    private fun keyStore(): KeyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    private fun newKey(): SecretKey {
        val ks = keyStore()
        if (ks.containsAlias(ALIAS)) ks.deleteEntry(ALIAS)
        val spec = KeyGenParameterSpec.Builder(
            ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setUserAuthenticationRequired(true)
            .setInvalidatedByBiometricEnrollment(true)
        if (Build.VERSION.SDK_INT >= 30) {
            spec.setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG)
        }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gen.init(spec.build())
        return gen.generateKey()
    }

    private fun prompt(
        activity: FragmentActivity,
        title: String,
        cipher: Cipher,
        onSuccess: (Cipher) -> Unit,
        onFail: () -> Unit,
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                val c = result.cryptoObject?.cipher
                if (c == null) onFail() else onSuccess(c)
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                onFail()
            }
        }
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setNegativeButtonText("Cancelar")
            .setAllowedAuthenticators(STRONG)
            .build()
        BiometricPrompt(activity, executor, callback).authenticate(info, BiometricPrompt.CryptoObject(cipher))
    }

    fun enroll(activity: FragmentActivity, store: VaultStore, vaultKey: ByteArray, done: (Boolean) -> Unit) {
        try {
            val cipher = Cipher.getInstance(TRANSFORM)
            cipher.init(Cipher.ENCRYPT_MODE, newKey())
            prompt(
                activity, "Activar huella", cipher,
                onSuccess = { c ->
                    try {
                        store.saveBio(c.iv, c.doFinal(vaultKey))
                        done(true)
                    } catch (e: Exception) {
                        done(false)
                    }
                },
                onFail = { done(false) },
            )
        } catch (e: Exception) {
            done(false)
        }
    }

    fun unlock(activity: FragmentActivity, store: VaultStore, onKey: (ByteArray) -> Unit, onFail: () -> Unit) {
        val data = store.bioData()
        if (data == null) {
            onFail()
            return
        }
        try {
            val key = keyStore().getKey(ALIAS, null) as? SecretKey
            if (key == null) {
                store.clearBio()
                onFail()
                return
            }
            val cipher = Cipher.getInstance(TRANSFORM)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, data.first))
            prompt(
                activity, "Desbloquear Nocta", cipher,
                onSuccess = { c ->
                    try {
                        onKey(c.doFinal(data.second))
                    } catch (e: Exception) {
                        onFail()
                    }
                },
                onFail = onFail,
            )
        } catch (e: Exception) {
            store.clearBio()
            onFail()
        }
    }
}
