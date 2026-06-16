package com.example.fifa26schedular.feature.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.example.fifa26schedular.MainActivity
import com.example.fifa26schedular.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MatchWidget : GlanceAppWidget() {
    override val stateDefinition = PreferencesGlanceStateDefinition
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent { GlanceTheme { WidgetContent() } }
    }
}

// ── Data helpers ──────────────────────────────────────────────────────────────

private sealed class WidgetItem {
    data class Header(val label: String) : WidgetItem()
    data class Match(val match: WidgetMatch) : WidgetItem()
}

private fun List<WidgetMatch>.toItems(): List<WidgetItem> {
    val result = mutableListOf<WidgetItem>()
    var lastGroup = ""
    forEach { match ->
        val group = (match.group ?: "Knockout Stage").replace("_", " ")
        if (group != lastGroup) {
            result.add(WidgetItem.Header(group.uppercase()))
            lastGroup = group
        }
        result.add(WidgetItem.Match(match))
    }
    return result
}

// ── Root content ──────────────────────────────────────────────────────────────

@Composable
private fun WidgetContent() {
    val prefs = currentState<Preferences>()
    val selectedTab = prefs[WidgetStateKeys.SELECTED_TAB] ?: WIDGET_TAB_TODAY
    val lastUpdate = prefs[WidgetStateKeys.LAST_UPDATE]

    val todayMatches    = (prefs[WidgetStateKeys.TODAY_MATCHES]    ?: "[]").decodeWidgetMatches()
    val upcomingMatches = (prefs[WidgetStateKeys.UPCOMING_MATCHES] ?: "[]").decodeWidgetMatches()
    val liveMatches     = (prefs[WidgetStateKeys.LIVE_MATCHES]     ?: "[]").decodeWidgetMatches()

    val displayMatches = when (selectedTab) {
        WIDGET_TAB_UPCOMING -> upcomingMatches
        WIDGET_TAB_LIVE     -> liveMatches
        else                -> todayMatches
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.widgetBackground)
    ) {
        WidgetHeader(lastUpdate)
        WidgetTabRow(selectedTab, liveCount = liveMatches.size)
        if (displayMatches.isEmpty()) {
            EmptyContent(selectedTab)
        } else {
            LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                items(displayMatches.toItems()) { item ->
                    when (item) {
                        is WidgetItem.Header -> SectionHeader(item.label)
                        is WidgetItem.Match  -> MatchRow(item.match)
                    }
                }
            }
        }
    }
}

// ── Header ────────────────────────────────────────────────────────────────────

@Composable
private fun WidgetHeader(lastUpdate: Long?) {
    val timeStr = lastUpdate?.let {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it))
    }

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(GlanceTheme.colors.primary)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "FIFA 26",
            style = TextStyle(
                color = GlanceTheme.colors.onPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = GlanceModifier.defaultWeight()
        )
        Row(
            modifier = GlanceModifier
                .clickable(actionRunCallback<RefreshWidgetAction>())
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (timeStr != null) {
                Text(
                    text = timeStr,
                    style = TextStyle(
                        color = GlanceTheme.colors.onPrimary,
                        fontSize = 10.sp
                    )
                )
                Spacer(GlanceModifier.width(4.dp))
            }
            Image(
                provider = ImageProvider(R.drawable.ic_widget_refresh),
                contentDescription = "Refresh",
                modifier = GlanceModifier.size(16.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}

// ── Tab row ───────────────────────────────────────────────────────────────────

@Composable
private fun WidgetTabRow(selectedTab: Int, liveCount: Int) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(GlanceTheme.colors.primaryContainer)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WidgetTab(label = "Today",    selected = selectedTab == WIDGET_TAB_TODAY,    tab = WIDGET_TAB_TODAY)
        Spacer(GlanceModifier.width(4.dp))
        WidgetTab(label = "Upcoming", selected = selectedTab == WIDGET_TAB_UPCOMING, tab = WIDGET_TAB_UPCOMING)
        Spacer(GlanceModifier.width(4.dp))
        WidgetTab(
            label    = if (liveCount > 0) "● Live $liveCount" else "Live",
            selected = selectedTab == WIDGET_TAB_LIVE,
            tab      = WIDGET_TAB_LIVE,
            isLive   = liveCount > 0
        )
    }
}

@Composable
private fun WidgetTab(label: String, selected: Boolean, tab: Int, isLive: Boolean = false) {
    val bgMod = if (selected)
        GlanceModifier
            .background(GlanceTheme.colors.onPrimary)
            .cornerRadius(20.dp)
    else
        GlanceModifier

    Box(
        modifier = bgMod
            .clickable(actionRunCallback<SwitchTabAction>(actionParametersOf(tabKey to tab)))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TextStyle(
                color = when {
                    selected -> GlanceTheme.colors.primary
                    isLive   -> GlanceTheme.colors.error
                    else     -> GlanceTheme.colors.onPrimaryContainer
                },
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        )
    }
}

// ── Match list items ──────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(label: String) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(start = 14.dp, top = 8.dp, end = 14.dp, bottom = 2.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(
                color = GlanceTheme.colors.primary,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
private fun MatchRow(match: WidgetMatch) {
    val intent = Intent().apply {
        setClassName("com.example.fifa26schedular", MainActivity::class.java.name)
        putExtra("matchId", match.id)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    val isLive     = match.status == "LIVE"
    val isFinished = match.status == "FINISHED"

    val scoreText = when {
        isLive || isFinished -> "${match.homeScore ?: 0} - ${match.awayScore ?: 0}"
        else                 -> match.displayTime
    }

    val scoreColor = when {
        isLive     -> GlanceTheme.colors.error
        isFinished -> GlanceTheme.colors.onSurfaceVariant
        else       -> GlanceTheme.colors.onSurface
    }

    Column(modifier = GlanceModifier.fillMaxWidth()) {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .clickable(actionStartActivity(intent))
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home team — right-aligned
            Box(
                modifier = GlanceModifier.defaultWeight(),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = match.homeTeam,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 13.sp,
                        fontWeight = if (isLive) FontWeight.Bold else FontWeight.Medium,
                        textAlign = TextAlign.End
                    )
                )
            }

            // Center: live indicator + score/time
            Column(modifier = GlanceModifier.width(70.dp)) {
                if (isLive) {
                    Text(
                        text = "● ${match.displayTime}",
                        style = TextStyle(
                            color = GlanceTheme.colors.error,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        modifier = GlanceModifier.fillMaxWidth()
                    )
                }
                Text(
                    text = scoreText,
                    style = TextStyle(
                        color = scoreColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    ),
                    modifier = GlanceModifier.fillMaxWidth()
                )
            }

            // Away team — left-aligned
            Box(
                modifier = GlanceModifier.defaultWeight(),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = match.awayTeam,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Start
                    )
                )
            }
        }

        // Divider
        Spacer(
            GlanceModifier
                .fillMaxWidth()
                .height(1.dp)
                .background(GlanceTheme.colors.surfaceVariant)
        )
    }
}

// ── Empty state ───────────────────────────────────────────────────────────────

@Composable
private fun EmptyContent(selectedTab: Int) {
    val message = when (selectedTab) {
        WIDGET_TAB_LIVE     -> "No live matches right now"
        WIDGET_TAB_UPCOMING -> "No upcoming matches"
        else                -> "No matches today"
    }
    Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = message,
            style = TextStyle(
                color = GlanceTheme.colors.onSurfaceVariant,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        )
    }
}
