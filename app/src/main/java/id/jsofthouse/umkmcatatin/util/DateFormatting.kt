package id.jsofthouse.umkmcatatin.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val idLocale: Locale = Locale.Builder().setLanguage("id").setRegion("ID").build()

/** e.g. "Senin, 20 Juli 2026". */
fun todayLabel(): String =
    SimpleDateFormat("EEEE, d MMMM yyyy", idLocale).format(Date())

/** Short weekday label (Sen/Sel/Rab/Kam/Jum/Sab/Min) for a given epoch-millis timestamp. */
fun shortDayLabel(epochMillis: Long): String =
    SimpleDateFormat("EEE", idLocale).format(Date(epochMillis))

/** e.g. "11:35". */
fun timeLabel(epochMillis: Long): String =
    SimpleDateFormat("HH:mm", idLocale).format(Date(epochMillis))
