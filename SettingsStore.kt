package com.cornerpocket.pos.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "corner_pocket_settings")

data class PosSettings(
    val clubName: String = "CORNER POCKET CLUB",
    val clubSubtitle: String = "Billiards & Snooker Lounge",
    val markersList: String = "အာကာ, ကျော်ကျော်, ဇော်လင်း",
    val webhookUrl: String = "",
    val minChargeMinutes: Int = 15,
    val printerMac: String = ""
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val CLUB_NAME = stringPreferencesKey("club_name")
        val CLUB_SUBTITLE = stringPreferencesKey("club_subtitle")
        val MARKERS_LIST = stringPreferencesKey("markers_list")
        val WEBHOOK_URL = stringPreferencesKey("webhook_url")
        val MIN_MINUTES = intPreferencesKey("min_minutes")
        val PRINTER_MAC = stringPreferencesKey("printer_mac")
    }

    val settingsFlow: Flow<PosSettings> = context.dataStore.data.map { prefs ->
        PosSettings(
            clubName = prefs[Keys.CLUB_NAME] ?: "CORNER POCKET CLUB",
            clubSubtitle = prefs[Keys.CLUB_SUBTITLE] ?: "Billiards & Snooker Lounge",
            markersList = prefs[Keys.MARKERS_LIST] ?: "အာကာ, ကျော်ကျော်, ဇော်လင်း",
            webhookUrl = prefs[Keys.WEBHOOK_URL] ?: "",
            minChargeMinutes = prefs[Keys.MIN_MINUTES] ?: 15,
            printerMac = prefs[Keys.PRINTER_MAC] ?: ""
        )
    }

    suspend fun saveSettings(settings: PosSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CLUB_NAME] = settings.clubName
            prefs[Keys.CLUB_SUBTITLE] = settings.clubSubtitle
            prefs[Keys.MARKERS_LIST] = settings.markersList
            prefs[Keys.WEBHOOK_URL] = settings.webhookUrl
            prefs[Keys.MIN_MINUTES] = settings.minChargeMinutes
            prefs[Keys.PRINTER_MAC] = settings.printerMac
        }
    }
}
