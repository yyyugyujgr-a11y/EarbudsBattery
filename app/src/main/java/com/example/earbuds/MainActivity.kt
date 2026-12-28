package com.example.earbuds

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var tv: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tv = TextView(this)
        tv.textSize = 24f
        tv.setPadding(48, 96, 48, 48)
        setContentView(tv)
        if (Build.VERSION.SDK_INT >= 31 &&
            checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_CONNECT), 1)
        } else {
            show()
        }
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
            }
        } catch (e: SecurityException) {
            sb.append("اسمح بصلاحية البلوتوث")
        }
        tv.text = sb.toString()
    }
}
