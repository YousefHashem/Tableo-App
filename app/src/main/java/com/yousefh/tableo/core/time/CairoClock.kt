package com.yousefh.tableo.core.time

import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.time.Instant
import java.time.LocalTime

object CairoClock {

    val BUSINESS_ZONE: ZoneId = ZoneId.of("Africa/Cairo")

    private val apiDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US)

    private val shortDisplayDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH)

    private val fullDisplayDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.ENGLISH)

    private val apiTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.US)

    private val display12HourFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)

    fun today(): LocalDate = LocalDate.now(BUSINESS_ZONE)

    fun toApiDate(date : LocalDate): String = date.format(apiDateFormatter)

    fun fromDatePickerUtcMillis(utcMillis: Long): LocalDate = Instant.ofEpochMilli(utcMillis)
        .atZone(ZoneId.of("UTC"))
        .toLocalDate()

    fun toDatePickerUtcMillis(date: LocalDate): Long = date.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()

    fun formatShortDate(date: LocalDate): String = date.format(shortDisplayDateFormatter)

    fun formatFullApiDate(apiDate: String): String =
        runCatching {
            LocalDate.parse(apiDate, apiDateFormatter).format(fullDisplayDateFormatter)
        }.getOrDefault(apiDate)

    fun formatStartTimeForDisplay(startTime: String): String =
        runCatching {
            LocalTime.parse(startTime, apiTimeFormatter).format(display12HourFormatter)
        }.getOrDefault(startTime)

}