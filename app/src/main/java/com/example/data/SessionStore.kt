package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "indian_insta_session")

class SessionStore(private val context: Context) {

  private object Keys {
    val ACTIVE_HANDLE = stringPreferencesKey("active_handle")
  }

  val activeHandleFlow: Flow<String?> =
    context.sessionDataStore.data.map { prefs -> prefs[Keys.ACTIVE_HANDLE]?.takeIf { it.isNotBlank() } }

  suspend fun setActiveHandle(handle: String) {
    context.sessionDataStore.edit { it[Keys.ACTIVE_HANDLE] = handle }
  }

  suspend fun clearSession() {
    context.sessionDataStore.edit { it.remove(Keys.ACTIVE_HANDLE) }
  }
}
