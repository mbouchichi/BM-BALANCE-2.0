package com.bm.balance.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

private val Context.dataStore by preferencesDataStore(name = "bm_balance_prefs")

data class UserPrefs(
    val fullName: String = "",
    val companyName: String = "",
    val logoPath: String = "",
    val signaturePath: String = "",
    val onboarded: Boolean = false,
    val pinEnabled: Boolean = false,
    val pinCode: String = "",
    val bioEnabled: Boolean = false,
    val hidePreview: Boolean = false,
    val driveConnected: Boolean = false,
    val driveEmail: String = ""
)

class PrefsStore(private val context: Context) {
    private object Keys {
        val FULL_NAME = stringPreferencesKey("full_name")
        val COMPANY_NAME = stringPreferencesKey("company_name")
        val LOGO_PATH = stringPreferencesKey("logo_path")
        val SIGNATURE_PATH = stringPreferencesKey("signature_path")
        val ONBOARDED = booleanPreferencesKey("onboarded")
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val PIN_CODE = stringPreferencesKey("pin_code")
        val BIO_ENABLED = booleanPreferencesKey("bio_enabled")
        val HIDE_PREVIEW = booleanPreferencesKey("hide_preview")
        val DRIVE_CONNECTED = booleanPreferencesKey("drive_connected")
        val DRIVE_EMAIL = stringPreferencesKey("drive_email")
    }

    val prefsFlow: Flow<UserPrefs> = context.dataStore.data.map { p ->
        UserPrefs(
            fullName = p[Keys.FULL_NAME] ?: "",
            companyName = p[Keys.COMPANY_NAME] ?: "",
            logoPath = p[Keys.LOGO_PATH] ?: "",
            signaturePath = p[Keys.SIGNATURE_PATH] ?: "",
            onboarded = p[Keys.ONBOARDED] ?: false,
            pinEnabled = p[Keys.PIN_ENABLED] ?: false,
            pinCode = p[Keys.PIN_CODE] ?: "",
            bioEnabled = p[Keys.BIO_ENABLED] ?: false,
            hidePreview = p[Keys.HIDE_PREVIEW] ?: false,
            driveConnected = p[Keys.DRIVE_CONNECTED] ?: false,
            driveEmail = p[Keys.DRIVE_EMAIL] ?: ""
        )
    }

    companion object {
        fun hashPin(pin: String): String {
            if (pin.isBlank()) return ""
            val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
            val digest = sha256(salt, pin)
            return "s256:${Base64.getEncoder().encodeToString(salt)}:${Base64.getEncoder().encodeToString(digest)}"
        }

        fun verifyPin(stored: String, input: String): Boolean {
            if (stored.isBlank() || input.isBlank()) return false
            if (!stored.startsWith("s256:")) return stored == input
            val parts = stored.split(":")
            if (parts.size != 3) return false
            val salt = runCatching { Base64.getDecoder().decode(parts[1]) }.getOrNull() ?: return false
            val expected = runCatching { Base64.getDecoder().decode(parts[2]) }.getOrNull() ?: return false
            val actual = sha256(salt, input)
            return MessageDigest.isEqual(expected, actual)
        }

        private fun sha256(salt: ByteArray, pin: String): ByteArray {
            val md = MessageDigest.getInstance("SHA-256")
            md.update(salt)
            return md.digest(pin.toByteArray(Charsets.UTF_8))
        }
    }

    suspend fun saveIdentity(fullName: String, companyName: String, onboarded: Boolean = true) {
        context.dataStore.edit {
            it[Keys.FULL_NAME] = fullName.trim()
            it[Keys.COMPANY_NAME] = companyName.trim()
            it[Keys.ONBOARDED] = onboarded
        }
    }

    suspend fun setOnboarded(value: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDED] = value }
    }

    suspend fun setLogoPath(path: String) {
        context.dataStore.edit { it[Keys.LOGO_PATH] = path }
    }

    suspend fun setSignaturePath(path: String) {
        context.dataStore.edit { it[Keys.SIGNATURE_PATH] = path }
    }

    suspend fun setSecurity(pinEnabled: Boolean, pinCode: String, bioEnabled: Boolean) {
        context.dataStore.edit {
            it[Keys.PIN_ENABLED] = pinEnabled
            if (!pinEnabled) {
                it[Keys.PIN_CODE] = ""
            } else if (pinCode.isNotBlank()) {
                it[Keys.PIN_CODE] = if (pinCode.startsWith("s256:")) pinCode else hashPin(pinCode)
            }
            it[Keys.BIO_ENABLED] = bioEnabled
        }
    }

    suspend fun setHidePreview(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HIDE_PREVIEW] = enabled }
    }

    suspend fun setDriveState(connected: Boolean, email: String) {
        context.dataStore.edit {
            it[Keys.DRIVE_CONNECTED] = connected
            it[Keys.DRIVE_EMAIL] = email
        }
    }
}
