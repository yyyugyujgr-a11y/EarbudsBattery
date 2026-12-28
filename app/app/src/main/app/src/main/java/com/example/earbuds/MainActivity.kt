package com.example.earbuds

import android.Manifest
import android.bluetooth.*
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var tv: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tv = TextView(this).apply { textSize = 24f; setPadding(48, 96, 48, 48) }
        setContentView(tv)
        if (Build.VERSION.SDK_INT >= 31 &&
            checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_CONNECT), 1)
        } else load()
    }

    override fun onRequestPermissionsResult(c: Int, p: Array<out String>, r: IntArray) {
        super.onRequestPermissionsResult(c, p, r)
        load()
    }

    private fun load() {
        val adapter = (getSystemService(BLUETOOTH_SERVICE) as BluetoothManager).adapter
        adapter.getProfileProxy(this, object : BluetoothProfile.ServiceListener {
            override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
                val sb = StringBuilder()
                for (d in proxy.connectedDevices) {
                    val level = try {
                        BluetoothDevice::class.java.getMethod("getBatteryLevel").invoke(d) as Int
                    } catch (e: Exception) { -1 }
                    sb.append(d.name).append("\nالسماعات: ")
                        .append(if (level in 0..100) "$level%" else "غير متاحة")
                        .append("\nالعلبة: غير مدعومة من السماعة\n\n")
                }
                runOnUiThread {
                    tv.text = if (sb.isEmpty()) "لا توجد سماعة متصلة" else sb.toString()
                }
                adapter.closeProfileProxy(profile, proxy)
            }
            override fun onServiceDisconnected(profile: Int) {}
        }, BluetoothProfile.HEADSET)
    }
}
