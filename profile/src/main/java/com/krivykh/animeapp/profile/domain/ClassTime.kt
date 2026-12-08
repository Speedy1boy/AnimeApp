package com.krivykh.animeapp.profile.domain

import java.util.Locale

data class ClassTime(val hour: Int, val minute: Int) {

    fun format(): String = String.format(Locale.ROOT, "%02d:%02d", hour, minute)

    companion object {
        private val fullPattern = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$")
        private val partialPattern = Regex("^([01]?\\d?|2[0-3]?)(:([0-5]\\d?)?)?$")

        fun parse(raw: String): ClassTime? = fullPattern
            .matchEntire(raw.trim())
            ?.destructured
            ?.let { (hour, minute) -> ClassTime(hour.toInt(), minute.toInt()) }

        fun isPartiallyValid(raw: String): Boolean = raw.trim().matches(partialPattern)
    }
}
