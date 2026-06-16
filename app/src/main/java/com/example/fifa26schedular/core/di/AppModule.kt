package com.example.fifa26schedular.core.di

import com.example.fifa26schedular.core.network.createHttpClient
import com.example.fifa26schedular.data.local.SearchHistoryRepository
import com.example.fifa26schedular.data.remote.FootballApiService
import com.example.fifa26schedular.data.repository.MatchRepository
import com.example.fifa26schedular.data.repository.StandingsRepository
import com.example.fifa26schedular.feature.dashboard.DashboardViewModel
import com.example.fifa26schedular.feature.knockout.KnockoutViewModel
import com.example.fifa26schedular.feature.live.LiveViewModel
import com.example.fifa26schedular.feature.matches.MatchesViewModel
import com.example.fifa26schedular.feature.standings.StandingsViewModel
import com.example.fifa26schedular.feature.teamprofile.TeamProfileViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { createHttpClient() }
    single { FootballApiService(get()) }
    single { MatchRepository(get()) }
    single { StandingsRepository(get()) }
    single { SearchHistoryRepository(androidContext()) }

    viewModel { MatchesViewModel(get()) }
    viewModel { LiveViewModel(get()) }
    viewModel { StandingsViewModel(get()) }
    viewModel { KnockoutViewModel(get()) }
    viewModel { DashboardViewModel(get(), get()) }
    viewModel { params -> TeamProfileViewModel(params.get(), params.get(), get(), get()) }
}
