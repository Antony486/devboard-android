package com.devboard.android

import android.app.Application
import com.devboard.android.di.*
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class DevBoardApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@DevBoardApp)
            modules(
                appModule,
                databaseModule,
                networkModule,
                repositoryModule,
                viewModelModule
            )
        }
    }
}
