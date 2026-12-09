package com.adhan.app
import android.app.*
import android.content.*

object Scheduler {
    fun scheduleNext(ctx: Context) {
        val now = System.currentTimeMillis()
        val all = PrayerCalc.millis(ctx, 0) + PrayerCalc.millis(ctx, 1)
        val idx = all.indices.firstOrNull { it % 6 != 1 && Prefs.enabled(ctx, it % 6) && all[it] > now } ?: return
        val pi = PendingIntent.getBroadcast(ctx, 7, Intent(ctx, AdhanReceiver::class.java).putExtra("i", idx % 6),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val am = ctx.getSystemService(AlarmManager::class.java)
        if (android.os.Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms())
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, all[idx], pi)
        else am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, all[idx], pi)
    }
}
class AdhanReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        c.startForegroundService(Intent(c, AdhanService::class.java).putExtra("i", i.getIntExtra("i", 0)))
        Scheduler.scheduleNext(c)
    }
}
class BootReceiver : BroadcastReceiver() { override fun onReceive(c: Context, i: Intent) = Scheduler.scheduleNext(c) }
