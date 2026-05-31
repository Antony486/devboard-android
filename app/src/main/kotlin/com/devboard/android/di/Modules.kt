package com.devboard.android.di

import androidx.room.Room
import com.devboard.android.data.local.DevBoardDatabase
import com.devboard.android.data.remote.api.*
import com.devboard.android.data.repository.*
import com.devboard.android.presentation.viewmodel.*
import com.devboard.android.util.TokenManager
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { TokenManager(androidContext()) }
}

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            DevBoardDatabase::class.java,
            "devboard.db"
        ).fallbackToDestructiveMigration().build()
    }
    single { get<DevBoardDatabase>().taskDao() }
    single { get<DevBoardDatabase>().snippetDao() }
    single { get<DevBoardDatabase>().goalDao() }
}

val networkModule = module {
    single { createHttpClient(get()) }
    single { AuthApiService(get()) }
    single { TaskApiService(get()) }
    single { SnippetApiService(get()) }
    single { GoalApiService(get()) }
}

val repositoryModule = module {
    single { AuthRepository(get(), get()) }
    single { TaskRepository(get(), get()) }
    single { SnippetRepository(get(), get()) }
    single { GoalRepository(get(), get()) }
}

val viewModelModule = module {
    viewModel { AuthViewModel(get()) }
    viewModel { TaskViewModel(get()) }
    viewModel { SnippetViewModel(get()) }
    viewModel { GoalViewModel(get()) }
    viewModel { DashboardViewModel(get(), get(), get()) }
}
