package com.example.fifa26schedular.feature.widget

import com.example.fifa26schedular.core.model.Match
import com.example.fifa26schedular.core.model.MatchStatus
import com.example.fifa26schedular.ui.util.formatWidgetTime
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class WidgetMatch(
    val id: Int,
    val homeTeam: String,
    val awayTeam: String,
    val homeScore: Int?,
    val awayScore: Int?,
    val displayTime: String,
    val status: String,
    val minute: Int?,
    val group: String?
)

fun Match.toWidgetMatch() = WidgetMatch(
    id = id,
    homeTeam = homeTeam.shortName,
    awayTeam = awayTeam.shortName,
    homeScore = score.home,
    awayScore = score.away,
    displayTime = when (status) {
        MatchStatus.LIVE -> if (minute != null) "$minute'" else "LIVE"
        MatchStatus.FINISHED -> "FT"
        else -> formatWidgetTime(utcDate)
    },
    status = status.name,
    minute = minute,
    group = group
)

private val widgetJson = Json { ignoreUnknownKeys = true }

fun List<WidgetMatch>.toJson(): String =
    widgetJson.encodeToString(kotlinx.serialization.builtins.ListSerializer(WidgetMatch.serializer()), this)

fun String.decodeWidgetMatches(): List<WidgetMatch> = try {
    widgetJson.decodeFromString(kotlinx.serialization.builtins.ListSerializer(WidgetMatch.serializer()), this)
} catch (e: Exception) {
    emptyList()
}
