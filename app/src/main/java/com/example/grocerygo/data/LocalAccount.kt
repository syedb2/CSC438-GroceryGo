package com.example.grocerygo.data

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** One optional offline profile protects access to this device's existing shopping data. */
class LocalAccount(context: Context) {
    private val prefs = context.getSharedPreferences("local_account", Context.MODE_PRIVATE)
    val name: String? get() = prefs.getString("name", null)
    val signedIn: Boolean get() = prefs.getBoolean("signed_in", false)
    val guest: Boolean get() = name == null && prefs.getBoolean("guest", false)

    fun create(name: String, password: String): Boolean {
        if (this.name != null || name.trim().isEmpty() || password.length < 6) return false
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return prefs.edit()
            .putString("name", name.trim())
            .putString("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString("hash", Base64.encodeToString(hash(password, salt), Base64.NO_WRAP))
            .putBoolean("signed_in", true)
            .remove("guest").commit()
    }

    fun signIn(name: String, password: String): Boolean {
        if (!this.name.equals(name.trim(), ignoreCase = true)) return false
        val salt = prefs.getString("salt", null) ?: return false
        val expected = prefs.getString("hash", null) ?: return false
        if (!MessageDigest.isEqual(Base64.decode(expected, Base64.NO_WRAP),
                hash(password, Base64.decode(salt, Base64.NO_WRAP)))) return false
        return prefs.edit().putBoolean("signed_in", true).commit()
    }

    fun continueAsGuest() = name == null && prefs.edit().putBoolean("guest", true).commit()
    fun signOut() = prefs.edit().remove("signed_in").remove("guest").commit()

    private fun hash(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, 120_000, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
