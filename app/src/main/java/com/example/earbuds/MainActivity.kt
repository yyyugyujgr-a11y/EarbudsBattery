package com.example.earbuds

import android.Manifest
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.bluetooth.BluetoothManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var tv: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(48, 96, 48, 48)
        val btn = Button(this)
        btn.text = "تحديث"
        btn.setOnClickListener { show() }
        tv = TextView(this)
        tv.textSize = 24f
        root.addView(btn)
        root.addView(tv)
        setContentView(root)
        if (Build.VERSION.SDK_INT >= 31 &&
            checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_CONNECT), 1)
        }
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 2)
    }

    override fun onResume() {
        super.onResume()
        show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        show()
    }

    private fun show() {
        val sb = StringBuilder()
        try {
            val adapter = (getSystemService(BLUETOOTH_SERVICE) as BluetoothManager).adapter
            for (d in adapter.bondedDevices) {
                val level = try {
                    d.javaClass.getMethod("getBatteryLevel").invoke(d) as Int
                } catch (e: Exception) {
                    -1
                }
                sb.append(d.name).append(": ")
                sb.append(if (level >= 0) "$level%" else "غير متاح").append("\n\n")
                if (level in 0..20) notifyLow(d.name, level)
                if (level >= 0) notifyLevel(d.name, level) else (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).cancel(1000 + d.name.hashCode())
            }
        } catch (e: SecurityException) {
            sb.append("اسمح بصلاحية البلوتوث")
        }
        tv.text = sb.toString()
    }
    private fun notifyLow(name: String?, level: Int) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel("low", "Low battery", NotificationManager.IMPORTANCE_HIGH))
        val n = Notification.Builder(this, "low")
            .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
            .setContentTitle("بطارية منخفضة")
            .setContentText("$name: $level%")
            .build()
        nm.notify(name.hashCode(), n)
    }
        private fun notifyLevel(name: String?, level: Int) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel("level", "Battery level", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, "level")
            .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
            .setContentTitle(name)
            .setContentText("$level%")
            .setOngoing(true)
            .build()
        nm.notify(1000 + name.hashCode(), n)
        }
}
