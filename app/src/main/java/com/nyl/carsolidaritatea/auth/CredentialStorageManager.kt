package com.nyl.carsolidaritatea.auth

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

class CredentialStorageManager(context: Context) {

    private val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)

    private val sharedPreferences = EncryptedSharedPreferences.create(
        "secret_shared_prefs",
        masterKeyAlias,
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveCredentials(username: String, password: String) {
        with(sharedPreferences.edit()) {
            putString("USERNAME", username)
            putString("PASSWORD", password)
            apply()
        }
    }

    fun getUsername(): String? {
        return sharedPreferences.getString("USERNAME", null)
    }

    fun getPassword(): String? {
        return sharedPreferences.getString("PASSWORD", null)
    }

    fun hasStoredCredentials(): Boolean {
        return getUsername() != null && getPassword() != null
    }

    fun clearCredentials() {
        with(sharedPreferences.edit()) {
            remove("USERNAME")
            remove("PASSWORD")
            apply()
        }
    }
}
