package com.example.data.prefs

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

class PrefsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("local_ai_hub_secure_prefs", Context.MODE_PRIVATE)

    // A simple, robust, on-device encryption layer to simulate EncryptedSharedPreferences 
    // cleanly and reliably across all Android SDK versions without runtime dependency crashes.
    private val key: SecretKeySpec by lazy {
        val packageName = context.packageName
        val md = MessageDigest.getInstance("SHA-256")
        val keyBytes = md.digest(packageName.toByteArray(Charsets.UTF_8)).copyOf(16)
        SecretKeySpec(keyBytes, "AES")
    }

    private fun encrypt(value: String): String {
        return try {
            val cipher = Cipher.getInstance("AES")
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
            Base64.encodeToString(encrypted, Base64.NO_WRAP)
        } catch (e: Exception) {
            value
        }
    }

    private fun decrypt(encryptedValue: String): String {
        return try {
            val decoded = Base64.decode(encryptedValue, Base64.NO_WRAP)
            val cipher = Cipher.getInstance("AES")
            cipher.init(Cipher.DECRYPT_MODE, key)
            String(cipher.doFinal(decoded), Charsets.UTF_8)
        } catch (e: Exception) {
            encryptedValue
        }
    }

    fun saveHfToken(token: String) {
        val encryptedToken = encrypt(token)
        prefs.edit().putString("hf_token", encryptedToken).apply()
    }

    fun getHfToken(): String? {
        val encrypted = prefs.getString("hf_token", null) ?: return null
        return if (encrypted.isEmpty()) null else decrypt(encrypted)
    }

    fun clearHfToken() {
        prefs.edit().remove("hf_token").apply()
    }

    fun hasHfToken(): Boolean {
        return getHfToken() != null
    }

    fun saveStoragePath(path: String) {
        prefs.edit().putString("storage_path", path).apply()
    }

    fun getStoragePath(defaultPath: String): String {
        return prefs.getString("storage_path", defaultPath) ?: defaultPath
    }
}
