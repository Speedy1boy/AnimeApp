package com.krivykh.animeapp.profile.domain

import com.krivykh.animeapp.data.local.ProfileDataStore
import com.krivykh.animeapp.domain.model.UserProfile

class SaveProfileUseCase(
    private val profileDataStore: ProfileDataStore,
    private val reminderScheduler: ReminderScheduler
) {
    suspend operator fun invoke(profile: UserProfile, time: ClassTime) {
        profile
            .copy(favoriteClassTime = time.format())
            .also { profileDataStore.saveProfile(it) }
        reminderScheduler.schedule(profile.fullName, time)
    }
}
