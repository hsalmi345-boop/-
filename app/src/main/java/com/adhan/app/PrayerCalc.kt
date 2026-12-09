package com.adhan.app
import java.util.*
import kotlin.math.*

object PrayerCalc {
    private fun r(d: Double) = Math.toRadians(d)
    private fun dg(x: Double) = Math.toDegrees(x)
    private fun fix(a: Double, b: Double) = a - b * floor(a / b)

    /** Hours (local) for: fajr, sunrise, dhuhr, asr, maghrib, isha. Morocco method (Fajr 19°, Isha 17°). */
    fun hours(y: Int, m: Int, d: Int, lat: Double, lng: Double, tz: Double, asrFactor: Double = 1.0): DoubleArray {
        var yy = y; var mm = m
        if (mm <= 2) { yy -= 1; mm += 12 }
        val a = floor(yy / 100.0); val b = 2 - a + floor(a / 4)
        val jd = floor(365.25 * (yy + 4716)) + floor(30.6001 * (mm + 1)) + d + b - 1524.5 - lng / 360.0
        fun sun(t: Double): Pair<Double, Double> {
            val D = jd + t - 2451545.0
            val g = fix(357.529 + 0.98560028 * D, 360.0); val q = fix(280.459 + 0.98564736 * D, 360.0)
            val L = fix(q + 1.915 * sin(r(g)) + 0.020 * sin(r(2 * g)), 360.0)
            val e = 23.439 - 0.00000036 * D
            val ra = fix(dg(atan2(cos(r(e)) * sin(r(L)), cos(r(L)))) / 15, 24.0)
            return dg(asin(sin(r(e)) * sin(r(L)))) to (q / 15 - ra)
        }
        fun mid(t: Double) = fix(12 - sun(t).second, 24.0)
        fun at(ang: Double, t: Double, ccw: Boolean): Double {
            val dec = sun(t).first
            val v = dg(acos((-sin(r(ang)) - sin(r(dec)) * sin(r(lat))) / (cos(r(dec)) * cos(r(lat))))) / 15
            return mid(t) + if (ccw) -v else v
        }
        val asrAng = -dg(atan(1.0 / (asrFactor + tan(r(abs(lat - sun(13 / 24.0).first))))))
        val raw = doubleArrayOf(at(19.0, 5 / 24.0, true), at(0.833, 6 / 24.0, true), mid(0.5),
            at(asrAng, 13 / 24.0, false), at(0.833, 18 / 24.0, false), at(17.0, 18 / 24.0, false))
        val adj = doubleArrayOf(0.0, -3.0, 5.0, 0.0, 5.0, 0.0) // وزارة الأوقاف: الشروق -3، الظهر +5، المغرب +5 (دقائق)
        return DoubleArray(6) { raw[it] + tz - lng / 15 + adj[it] / 60 }
    }

    /** Epoch millis for the 6 times of (today + dayOffset). */
    fun millis(ctx: android.content.Context, dayOffset: Int): LongArray {
        val tzH = Prefs.tz(ctx)
        val cal = Calendar.getInstance(TimeZone.getTimeZone(if (tzH >= 0) "GMT+$tzH" else "GMT$tzH"))
        cal.add(Calendar.DAY_OF_YEAR, dayOffset)
        val c = Prefs.city(ctx)
        val h = hours(cal[Calendar.YEAR], cal[Calendar.MONTH] + 1, cal[Calendar.DAY_OF_MONTH], c.lat, c.lng, tzH.toDouble(), if (Prefs.madhhab(ctx) == 1) 2.0 else 1.0)
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
        val base = cal.timeInMillis
        return LongArray(6) { base + (h[it] * 60).roundToLong() * 60000 }
    }

    fun fmt(ctx: android.content.Context, ms: Long): String {
        val tzH = Prefs.tz(ctx)
        val cal = Calendar.getInstance(TimeZone.getTimeZone(if (tzH >= 0) "GMT+$tzH" else "GMT$tzH")); cal.timeInMillis = ms
        return String.format(Locale.US, "%02d:%02d", cal[Calendar.HOUR_OF_DAY], cal[Calendar.MINUTE]) // 24h, Latin digits
    }
}
