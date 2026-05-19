package com.uniduka.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.uniduka.app.data.api.models.SessionData
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "uniduka_session")

class SessionManager private constructor(private val context: Context) {

    companion object {
        @Volatile
        private var INSTANCE: SessionManager? = null

        fun getInstance(context: Context): SessionManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SessionManager(context.applicationContext).also { INSTANCE = it }
            }
        }

        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        private val KEY_USER_FULL_NAME = stringPreferencesKey("user_full_name")
        private val KEY_USER_ROLE = stringPreferencesKey("user_role")
        private val KEY_ACCOUNT_ID = stringPreferencesKey("account_id")
        private val KEY_ACCOUNT_PLAN = stringPreferencesKey("account_plan")
        private val KEY_DAYS_REMAINING = stringPreferencesKey("days_remaining")
        private val KEY_SHOP_ID = stringPreferencesKey("shop_id")
    }

    @Volatile
    var cachedToken: String? = null
        private set

    fun getToken(): String? = cachedToken

    suspend fun save(
        accessToken: String,
        refreshToken: String,
        userId: String,
        userEmail: String,
        userFullName: String,
        userRole: String,
        accountId: String,
        accountPlan: String,
        daysRemaining: Int? = null,
        shopId: String? = null
    ) {
        cachedToken = accessToken
        context.dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
            prefs[KEY_REFRESH_TOKEN] = refreshToken
            prefs[KEY_USER_ID] = userId
            prefs[KEY_USER_EMAIL] = userEmail
            prefs[KEY_USER_FULL_NAME] = userFullName
            prefs[KEY_USER_ROLE] = userRole
            prefs[KEY_ACCOUNT_ID] = accountId
            prefs[KEY_ACCOUNT_PLAN] = accountPlan
            if (daysRemaining != null) prefs[KEY_DAYS_REMAINING] = daysRemaining.toString()
            if (shopId != null) prefs[KEY_SHOP_ID] = shopId
        }
    }

    suspend fun clear() {
        cachedToken = null
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    suspend fun loadSession(): SessionData? {
        val prefs = context.dataStore.data.firstOrNull() ?: return null
        val token = prefs[KEY_ACCESS_TOKEN] ?: return null
        val refreshToken = prefs[KEY_REFRESH_TOKEN] ?: return null
        val userId = prefs[KEY_USER_ID] ?: return null
        val userFullName = prefs[KEY_USER_FULL_NAME] ?: return null
        val userEmail = prefs[KEY_USER_EMAIL] ?: return null
        val userRole = prefs[KEY_USER_ROLE] ?: return null
        val accountPlan = prefs[KEY_ACCOUNT_PLAN] ?: return null
        val daysRemainingStr = prefs[KEY_DAYS_REMAINING]
        val shopId = prefs[KEY_SHOP_ID]

        cachedToken = token

        return SessionData(
            token = token,
            refreshToken = refreshToken,
            userId = userId,
            userFullName = userFullName,
            userEmail = userEmail,
            userRole = userRole,
            accountPlan = accountPlan,
            daysRemaining = daysRemainingStr?.toIntOrNull(),
            shopId = shopId
        )
    }

    fun sessionFlow() = context.dataStore.data.map { prefs ->
        val token = prefs[KEY_ACCESS_TOKEN] ?: return@map null
        val refreshToken = prefs[KEY_REFRESH_TOKEN] ?: return@map null
        val userId = prefs[KEY_USER_ID] ?: return@map null
        val userFullName = prefs[KEY_USER_FULL_NAME] ?: return@map null
        val userEmail = prefs[KEY_USER_EMAIL] ?: return@map null
        val userRole = prefs[KEY_USER_ROLE] ?: return@map null
        val accountPlan = prefs[KEY_ACCOUNT_PLAN] ?: return@map null
        val daysRemainingStr = prefs[KEY_DAYS_REMAINING]
        val shopId = prefs[KEY_SHOP_ID]

        SessionData(
            token = token,
            refreshToken = refreshToken,
            userId = userId,
            userFullName = userFullName,
            userEmail = userEmail,
            userRole = userRole,
            accountPlan = accountPlan,
            daysRemaining = daysRemainingStr?.toIntOrNull(),
            shopId = shopId
        )
    }
}
