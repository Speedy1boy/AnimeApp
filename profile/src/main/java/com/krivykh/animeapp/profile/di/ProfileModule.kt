package com.krivykh.animeapp.profile.di

import com.krivykh.animeapp.presentation.profile.EditProfileViewModel
import com.krivykh.animeapp.presentation.profile.ProfileViewModel
import com.krivykh.animeapp.profile.data.download.DownloadManagerResumeDownloader
import com.krivykh.animeapp.profile.data.reminder.AndroidReminderScheduler
import com.krivykh.animeapp.profile.domain.ReminderScheduler
import com.krivykh.animeapp.profile.domain.ResumeDownloader
import com.krivykh.animeapp.profile.domain.SaveProfileUseCase
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val profileModule = module {
    single<ReminderScheduler> { AndroidReminderScheduler(androidContext()) }
    single<ResumeDownloader> { DownloadManagerResumeDownloader(androidContext()) }
    factoryOf(::SaveProfileUseCase)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::EditProfileViewModel)
}
