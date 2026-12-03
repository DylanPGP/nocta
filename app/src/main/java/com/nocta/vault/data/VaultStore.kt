package com.nocta.vault.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class VaultStore(context: Context) {
    private val file = File(context.filesDir, "vault.bin")
    private val prefs = context.getSharedPreferences("nocta", Context.MODE_PRIVATE)

    val setupDone: Boolean get() = prefs.getBoolean("setup", false) && file.exists()

    var themeMode: Int
        get() = prefs.getInt("theme", 0)
        set(v) = prefs.edit().putInt("theme", v).apply()

    var dynamicColor: Boolean
        get() = prefs.getBoolean("dynamic", false)
        set(v) = prefs.edit().putBoolean("dynamic", v).apply()

    val biometric: Boolean get() = prefs.getBoolean("bio", false) && prefs.contains("bio_blob")

    fun create(password: CharArray): ByteArray {
        val salt = Crypto.randomBytes(Crypto.SALT_SIZE)
        val key = Crypto.deriveKey(password, salt)
        write(salt, key, emptyList())
        prefs.edit().putBoolean("setup", true).apply()
        return key
    }

    fun open(password: CharArray): Pair<ByteArray, List<Entry>>? {
        val bytes = runCatching { file.readBytes() }.getOrNull() ?: return null
        if (bytes.size <= Crypto.SALT_SIZE + Crypto.NONCE_SIZE) return null
        val salt = bytes.copyOfRange(0, Crypto.SALT_SIZE)
        val key = Crypto.deriveKey(password, salt)
        val list = decode(key, bytes) ?: return null
        return key to list
    }

    fun openWithKey(key: ByteArray): List<Entry>? {
        val bytes = runCatching { file.readBytes() }.getOrNull() ?: return null
        return decode(key, bytes)
    }

    fun save(key: ByteArray, entries: List<Entry>) {
        val bytes = runCatching { file.readBytes() }.getOrNull() ?: return
        write(bytes.copyOfRange(0, Crypto.SALT_SIZE), key, entries)
    }

    fun saveBio(iv: ByteArray, blob: ByteArray) {
        val enc = android.util.Base64.NO_WRAP
        prefs.edit()
            .putString("bio_iv", android.util.Base64.encodeToString(iv, enc))
            .putString("bio_blob", android.util.Base64.encodeToString(blob, enc))
            .putBoolean("bio", true)
            .apply()
    }

    fun bioData(): Pair<ByteArray, ByteArray>? {
        val iv = prefs.getString("bio_iv", null) ?: return null
        val blob = prefs.getString("bio_blob", null) ?: return null
        return android.util.Base64.decode(iv, android.util.Base64.NO_WRAP) to
            android.util.Base64.decode(blob, android.util.Base64.NO_WRAP)
    }

    fun clearBio() {
        prefs.edit().remove("bio_iv").remove("bio_blob").putBoolean("bio", false).apply()
    }

    fun wipe() {
        file.delete()
        prefs.edit().remove("setup").remove("bio_iv").remove("bio_blob").putBoolean("bio", false).apply()
    }

    private fun write(salt: ByteArray, key: ByteArray, entries: List<Entry>) {
        val json = JSONArray()
        entries.forEach { e ->
            json.put(
                JSONObject()
                    .put("id", e.id)
                    .put("title", e.title)
                    .put("username", e.username)
                    .put("password", e.password)
                    .put("url", e.url)
                    .put("notes", e.notes)
                    .put("favorite", e.favorite)
                    .put("updatedAt", e.updatedAt),
            )
        }
        val blob = salt + Crypto.encrypt(key, json.toString().toByteArray(Charsets.UTF_8))
        val tmp = File(file.parentFile, "vault.tmp")
        tmp.writeBytes(blob)
        tmp.renameTo(file)
    }

    private fun decode(key: ByteArray, bytes: ByteArray): List<Entry>? = try {
        val plain = Crypto.decrypt(key, bytes.copyOfRange(Crypto.SALT_SIZE, bytes.size))
        val arr = JSONArray(String(plain, Charsets.UTF_8))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Entry(
                id = o.getString("id"),
                title = o.getString("title"),
                username = o.optString("username"),
                password = o.optString("password"),
                url = o.optString("url"),
                notes = o.optString("notes"),
                favorite = o.optBoolean("favorite"),
                updatedAt = o.optLong("updatedAt"),
            )
        }
    } catch (e: Exception) {
        null
    }
}
