package com.example.agrogestion.util

import java.util.Locale
import kotlin.math.abs

object FormatoCoordenada {

    fun texto(lat: Double, lon: Double): String {
        val ns = if (lat < 0) "S" else "N"
        val ew = if (lon < 0) "W" else "E"
        return String.format(Locale.US, "%.4f° %s, %.4f° %s", abs(lat), ns, abs(lon), ew)
    }
}
