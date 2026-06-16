package com.example.fifa26schedular.feature.widget

import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object WidgetStateKeys {
    val TODAY_MATCHES = stringPreferencesKey("today_matches")
    val UPCOMING_MATCHES = stringPreferencesKey("upcoming_matches")
    val LIVE_MATCHES = stringPreferencesKey("live_matches")
    val SELECTED_TAB = intPreferencesKey("selected_tab")
    val LAST_UPDATE = longPreferencesKey("last_update")
}

const val WIDGET_TAB_TODAY = 0
const val WIDGET_TAB_UPCOMING = 1
const val WIDGET_TAB_LIVE = 2
