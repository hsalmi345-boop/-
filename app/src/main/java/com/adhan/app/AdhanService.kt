package com.adhan.app
import android.app.*
import android.content.*
import android.media.*
import android.os.*

class AdhanService : Service() {
    private var mp: MediaPlayer? = null
    override fun onBind(i: Intent?): IBinder? = null
    override fun onStartCommand(i: Intent?, f: Int, s: Int): Int {
        if (i?.action == "STOP") { stopSelf(); return START_NOT_STICKY }
        val names = intArrayOf(R.string.fajr, R.string.sunrise, R.string.dhuhr, R.string.asr, R.string.maghrib, R.string.isha)
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel("adhan", getString(R.string.app_name), NotificationManager.IMPORTANCE_HIGH))
        val stop = PendingIntent.getService(this, 0, Intent(this, AdhanService::class.java).setAction("STOP"), PendingIntent.FLAG_IMMUTABLE)
        val open = PendingIntent.getActivity(this, 1, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(this, "adhan").setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(getString(R.string.app_name)).setContentText(getString(names[i?.getIntExtra("i", 0) ?: 0]))
            .setContentIntent(open).addAction(Notification.Action.Builder(null, getString(R.string.stop), stop).build()).build()
        if (Build.VERSION.SDK_INT >= 29) startForeground(1, n, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK) else startForeground(1, n)
        val attrs = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
        val id = resources.getIdentifier(Prefs.raw(this), "raw", packageName)
        mp?.release()
        mp = if (id != 0) MediaPlayer.create(this, id, attrs, 0)
             else MediaPlayer.create(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), null, attrs, 0)
        mp?.setOnCompletionListener { stopSelf() }
        mp?.start() ?: stopSelf()
        return START_NOT_STICKY
    }
    override fun onDestroy() { mp?.release(); super.onDestroy() }
}
