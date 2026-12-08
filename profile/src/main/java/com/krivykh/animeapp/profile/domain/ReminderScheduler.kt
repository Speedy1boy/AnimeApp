package com.krivykh.animeapp.profile.domain

interface ReminderScheduler {
    fun schedule(userName: String, time: ClassTime)
    fun areNotificationsEnabled(): Boolean
}
