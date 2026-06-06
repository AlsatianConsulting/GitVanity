package dev.alsatianconsulting.gitvanity.data.auth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dataStore: DataStore<Preferences>
) {
    private val masterKey by lazy {
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
    }

    private val encryptedPrefs by lazy {
        EncryptedSharedPreferences.create(
            context,
            "gitvanity_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun getToken(): String? = encryptedPrefs.getString(KEY_TOKEN, null)

    fun setToken(token: String) {
        encryptedPrefs.edit().putString(KEY_TOKEN, token).apply()
    }

    fun clearToken() {
        encryptedPrefs.edit().remove(KEY_TOKEN).apply()
    }

    val selectedRepoId: Flow<String?> = dataStore.data.map { prefs ->
        prefs[SELECTED_REPO_ID_KEY]
    }

    suspend fun setSelectedRepoId(repoId: String?) {
        dataStore.edit { prefs ->
            if (repoId != null) prefs[SELECTED_REPO_ID_KEY] = repoId
            else prefs.remove(SELECTED_REPO_ID_KEY)
        }
    }

    companion object {
        private const val KEY_TOKEN = "github_pat"
        private val SELECTED_REPO_ID_KEY = stringPreferencesKey("selected_repo_id")
    }
}
