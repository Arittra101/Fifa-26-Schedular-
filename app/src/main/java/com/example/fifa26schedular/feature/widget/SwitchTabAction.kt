package com.example.fifa26schedular.feature.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.state.updateAppWidgetState

val tabKey = ActionParameters.Key<Int>("tab")

class SwitchTabAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val tab = parameters[tabKey] ?: WIDGET_TAB_TODAY
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[WidgetStateKeys.SELECTED_TAB] = tab
        }
        MatchWidget().update(context, glanceId)
    }
}
