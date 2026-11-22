package com.rkg.medicinereminder.feature_family.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.rkg.medicinereminder.feature_family.domain.model.FamilyRole
import com.rkg.medicinereminder.feature_family.domain.model.FamilySession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private object FamilyKeys {
    val USER_ID = stringPreferencesKey("family_user_id")
    val TOKEN = stringPreferencesKey("family_auth_token")
    val ROLE = stringPreferencesKey("family_role")
    val NAME = stringPreferencesKey("family_display_name")
}

@Singleton
class FamilySessionStore @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    val session: Flow<FamilySession?> = dataStore.data.map { prefs ->
        val userId = prefs[FamilyKeys.USER_ID]
        val token = prefs[FamilyKeys.TOKEN]
        val role = FamilyRole.entries.find { it.name == prefs[FamilyKeys.ROLE] }
        if (userId != null && token != null && role != null) {
            FamilySession(userId, token, role, prefs[FamilyKeys.NAME].orEmpty())
        } else null
    }

    suspend fun getSession(): FamilySession? = session.first()

    suspend fun save(session: FamilySession) {
        dataStore.edit { prefs ->
            prefs[FamilyKeys.USER_ID] = session.userId
            prefs[FamilyKeys.TOKEN] = session.authToken
            prefs[FamilyKeys.ROLE] = session.role.name
            prefs[FamilyKeys.NAME] = session.displayName
        }
    }

    suspend fun clear() {
        dataStore.edit { prefs ->
            prefs.remove(FamilyKeys.USER_ID)
            prefs.remove(FamilyKeys.TOKEN)
            prefs.remove(FamilyKeys.ROLE)
            prefs.remove(FamilyKeys.NAME)
        }
    }
}