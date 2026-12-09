package com.example.ucp2pam_0035.repositori

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.example.ucp2pam_0035.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Menyimpan token JWT dan username secara permanen dengan DataStore.
// Cukup dibuat SATU kali (di ContainerApp), karena satu file DataStore
// tidak boleh dibuka oleh lebih dari satu instance.
class PreferensiSesi(context: Context) {
    private val appContext = context.applicationContext

    private val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
        produceFile = {
            appContext.preferencesDataStoreFile(appContext.getString(R.string.datastore_nama))
        }
    )

    private val kunciToken = stringPreferencesKey(appContext.getString(R.string.key_token))
    private val kunciUsername = stringPreferencesKey(appContext.getString(R.string.key_username))

    private val data = dataStore.data.catch {
        if (it is IOException) emit(emptyPreferences()) else throw it
    }

    val token: Flow<String?> = data.map { it[kunciToken] }
    val username: Flow<String?> = data.map { it[kunciUsername] }

    suspend fun simpanSesi(token: String, username: String) {
        dataStore.edit {
            it[kunciToken] = token
            it[kunciUsername] = username
        }
    }

    suspend fun hapusSesi() {
        dataStore.edit { it.clear() }
    }
}
