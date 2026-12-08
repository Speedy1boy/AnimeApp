package com.krivykh.animeapp

import android.app.Application
import com.krivykh.animeapp.core.di.coreModule
import com.krivykh.animeapp.di.domainModule
import com.krivykh.animeapp.di.networkModule
import com.krivykh.animeapp.di.presentationModule
import com.krivykh.animeapp.di.storageModule
import com.krivykh.animeapp.profile.di.profileModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class KitsuApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@KitsuApp)
            modules(
                coreModule,
                networkModule,
                storageModule,
                domainModule,
                presentationModule,
                profileModule
            )
        }
    }
}
