package id.jsofthouse.umkmcatatin.util

import java.text.NumberFormat
import java.util.Locale

private val idLocale: Locale = Locale.Builder().setLanguage("id").setRegion("ID").build()
private val rupiahFormat: NumberFormat = NumberFormat.getNumberInstance(idLocale)

fun Long.toRupiah(): String = "Rp" + rupiahFormat.format(this)
