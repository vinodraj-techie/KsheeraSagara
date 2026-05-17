package com.example.ksheerasagara.util

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val dayFormat  = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    private val shortFormat = SimpleDateFormat("dd/MM", Locale.getDefault())

    fun Long.toDisplayDate(): String = dayFormat.format(Date(this))
    fun Long.toMonthYear(): String   = monthFormat.format(Date(this))
    fun Long.toShortDate(): String   = shortFormat.format(Date(this))

    /** Returns epoch millis for the first millisecond of the given month */
    fun monthStart(year: Int, month: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(year, month, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /** Returns epoch millis for the last millisecond of the given month */
    fun monthEnd(year: Int, month: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(year, month, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.MONTH, 1)
        cal.add(Calendar.MILLISECOND, -1)
        return cal.timeInMillis
    }

    /** Today's epoch at day start */
    fun todayStart(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun currentYear(): Int  = Calendar.getInstance().get(Calendar.YEAR)
    fun currentMonth(): Int = Calendar.getInstance().get(Calendar.MONTH)
}

object CurrencyUtils {
    fun Double.toRupees(): String = "₹%.2f".format(this)
    fun Double.toRupeesInt(): String = "₹%,.0f".format(this)
}
