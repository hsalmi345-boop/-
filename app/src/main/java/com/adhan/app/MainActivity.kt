package com.adhan.app
import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.os.*
import android.provider.Settings
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private val names = intArrayOf(R.string.fajr, R.string.sunrise, R.string.dhuhr, R.string.asr, R.string.maghrib, R.string.isha)
    private val rows = ArrayList<TextView>()
    private lateinit var next: TextView
    private val h = Handler(Looper.getMainLooper())
    private val tick = object : Runnable { override fun run() { refresh(); h.postDelayed(this, 1000) } }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun spinner(items: List<String>, sel: Int, on: (Int) -> Unit) = Spinner(this).apply {
        adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, items); setSelection(sel)
        var first = true
        onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) { if (first) { first = false; return }; on(pos) }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
    }
    private fun label(t: Int) = TextView(this).apply { setText(t); setPadding(0, dp(14), 0, dp(2)); textSize = 14f }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        if (Build.VERSION.SDK_INT >= 31 && !getSystemService(AlarmManager::class.java).canScheduleExactAlarms())
            startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).setData(android.net.Uri.parse("package:$packageName")))
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(20), dp(20), dp(20)) }
        next = TextView(this).apply { textSize = 22f; setPadding(0, 0, 0, dp(12)) }
        root.addView(next)
        for (i in 0..5) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = android.view.Gravity.CENTER_VERTICAL }
            val tv = TextView(this).apply { textSize = 20f; setPadding(0, dp(8), 0, dp(8)) }
            rows.add(tv); row.addView(tv, LinearLayout.LayoutParams(0, -2, 1f))
            if (i != 1) row.addView(Switch(this).apply {
                isChecked = Prefs.enabled(this@MainActivity, i)
                setOnCheckedChangeListener { _, v -> Prefs.set(this@MainActivity, "on$i", v); Scheduler.scheduleNext(this@MainActivity) }
            })
            root.addView(row)
        }
        val isAr = Prefs.lang(this) == "ar"
        root.addView(label(R.string.city))
        root.addView(spinner(Prefs.cities.map { if (isAr) it.ar else it.en }, Prefs.cityIdx(this)) { Prefs.set(this, "city", it); Scheduler.scheduleNext(this); refresh() })
        root.addView(label(R.string.muezzin))
        root.addView(spinner(Prefs.muezzins.map { it.first }, Prefs.muezzinIdx(this)) { Prefs.set(this, "mz", it) })
        root.addView(label(R.string.madhhab))
        root.addView(spinner(listOf(getString(R.string.maliki), getString(R.string.hanafi)), Prefs.madhhab(this)) { Prefs.set(this, "madhhab", it); refresh() })
        root.addView(label(R.string.method))
        root.addView(TextView(this).apply { setText(R.string.habous); textSize = 16f })
        root.addView(label(R.string.tz))
        val zones = (-12..14).toList()
        root.addView(spinner(zones.map { "GMT" + if (it >= 0) "+$it" else "$it" }, zones.indexOf(Prefs.tz(this))) { Prefs.set(this, "tz", zones[it]); Scheduler.scheduleNext(this); refresh() })
        root.addView(Button(this).apply { setText(R.string.test); setOnClickListener { startForegroundService(Intent(this@MainActivity, AdhanService::class.java)) } })
        root.addView(Button(this).apply { setText(R.string.stop); setOnClickListener { startService(Intent(this@MainActivity, AdhanService::class.java).setAction("STOP")) } })
        root.addView(Button(this).apply { setText(R.string.lang); setOnClickListener {
            val n = if (isAr) "en" else "ar"; Prefs.set(this@MainActivity, "lang", n)
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(n)) } })
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun refresh() {
        val t = PrayerCalc.millis(this, 0)
        for (i in 0..5) rows[i].text = getString(names[i]) + "   " + PrayerCalc.fmt(this, t[i])
        val now = System.currentTimeMillis()
        val all = t + PrayerCalc.millis(this, 1)
        val i = all.indices.first { it % 6 != 1 && all[it] > now }
        val s = (all[i] - now) / 1000
        next.text = getString(R.string.next) + ": " + getString(names[i % 6]) + "\n" +
            String.format(Locale.US, "%02d:%02d:%02d", s / 3600, s / 60 % 60, s % 60) + " " + getString(R.string.remaining)
    }
    override fun onResume() { super.onResume(); h.post(tick) }
    override fun onPause() { super.onPause(); h.removeCallbacks(tick) }
}
