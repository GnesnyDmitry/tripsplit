package com.gnesny.tripsplit.core.designsystem.format

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

object DateFormatter {

    private val dayMonth = LocalDate.Format {
        day(padding = Padding.NONE)
        char(' ')
        monthName(MonthNames.ENGLISH_ABBREVIATED)
    }

    /** `30 Nov` in the device time zone. */
    fun dayMonth(instant: Instant, timeZone: TimeZone = TimeZone.currentSystemDefault()): String =
        instant.toLocalDateTime(timeZone).date.format(dayMonth)
}
