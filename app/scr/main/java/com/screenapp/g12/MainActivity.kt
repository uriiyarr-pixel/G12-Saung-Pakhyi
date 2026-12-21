package com.screenapp.g12

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var adapter: ScheduleAdapter

    private val ticker = object : Runnable {
        override fun run() {
            updateClockUI()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
        }

        val rv = findViewById<RecyclerView>(R.id.rvSchedule)
        rv.layoutManager = LinearLayoutManager(this)
        val cal = Calendar.getInstance()
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        adapter = ScheduleAdapter(ScheduleData.items, nowMin)
        rv.adapter = adapter

        findViewById<Button>(R.id.btnSetAlarms).setOnClickListener {
            AlarmScheduler.scheduleAll(this)
            Toast.makeText(this, "Alarm ၁၆ ခုလုံး ထည့်ပြီးပါပြီ ✓", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(ticker)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(ticker)
    }

    private fun updateClockUI() {
        val cal = Calendar.getInstance()
        val h = cal.get(Calendar.HOUR_OF_DAY)
        val m = cal.get(Calendar.MINUTE)
        val s = cal.get(Calendar.SECOND)
        val nowMin = h * 60 + m
        val nowSec = h * 3600 + m * 60 + s

        findViewById<TextView>(R.id.tvLiveClock).text =
            String.format("%02d:%02d:%02d", h, m, s)
        findViewById<TextView>(R.id.tvLiveDate).text =
            SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(cal.time)

        val current = ScheduleData.items.firstOrNull { nowMin >= it.startMin && nowMin < it.endMin }
        val doneCount = ScheduleData.items.count { nowMin >= it.endMin }

        val tvName = findViewById<TextView>(R.id.tvCurrentName)
        val tvRem = findViewById<TextView>(R.id.tvCurrentRemaining)
        if (current != null) {
            val leftSec = (current.endMin * 60 - nowSec).coerceAtLeast(0)
            tvName.text = "${current.icon} ${current.name}"
            tvRem.text = "ကျန်ချိန် - ${leftSec / 60} မိနစ် ${leftSec % 60} စက္ကန့်"
        } else {
            tvName.text = "စောင့်ဆိုင်းနေသည်..."
            tvRem.text = ""
        }

        findViewById<TextView>(R.id.tvProgressLabel).text =
            "ဒီနေ့ပြီးစီးမှု - $doneCount / ${ScheduleData.items.size}"
        findViewById<ProgressBar>(R.id.progressBarDay).progress = doneCount
        adapter.updateNowMin(nowMin)
    }
}
