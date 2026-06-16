package com.example.fifa26schedular.feature.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.fifa26schedular.data.repository.MatchRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.TimeUnit

class WidgetRefreshWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params), KoinComponent {

    private val matchRepository: MatchRepository by inject()

    override suspend fun doWork(): Result {
        val manager = GlanceAppWidgetManager(applicationContext)
        val glanceIds = manager.getGlanceIds(MatchWidget::class.java)
        if (glanceIds.isEmpty()) return Result.success()

        val todayResult = matchRepository.getTodayMatches()
        val upcomingResult = matchRepository.getUpcomingMatches()
        val liveResult = matchRepository.getLiveMatches()

        val todayJson = todayResult.getOrNull()
            ?.map { it.toWidgetMatch() }
            ?.toJson() ?: "[]"
        val upcomingJson = upcomingResult.getOrNull()
            ?.take(20)
            ?.map { it.toWidgetMatch() }
            ?.toJson() ?: "[]"
        val liveJson = liveResult.getOrNull()
            ?.map { it.toWidgetMatch() }
            ?.toJson() ?: "[]"

        glanceIds.forEach { glanceId ->
            updateAppWidgetState(applicationContext, glanceId) { prefs ->
                prefs[WidgetStateKeys.TODAY_MATCHES] = todayJson
                prefs[WidgetStateKeys.UPCOMING_MATCHES] = upcomingJson
                prefs[WidgetStateKeys.LIVE_MATCHES] = liveJson
                prefs[WidgetStateKeys.LAST_UPDATE] = System.currentTimeMillis()
            }
            MatchWidget().update(applicationContext, glanceId)
        }

        return if (todayResult.isFailure && upcomingResult.isFailure) Result.retry() else Result.success()
    }

    companion object {
        const val PERIODIC_WORK_NAME = "widget_refresh_periodic"

        fun schedulePeriodicRefresh(context: Context) {
            val request = PeriodicWorkRequestBuilder<WidgetRefreshWorker>(15, TimeUnit.MINUTES)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
