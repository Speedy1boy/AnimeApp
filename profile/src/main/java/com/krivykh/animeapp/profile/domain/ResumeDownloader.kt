package com.krivykh.animeapp.profile.domain

interface ResumeDownloader {
    suspend fun download(url: String): String
}

class ResumeDownloadException : Exception()
