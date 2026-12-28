package com.example.earbuds

import android.app.NotificationManager
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BluetoothReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        try {
            val d = intent.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE)
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            for (s in nm.activeNotifications) {
    if (s.notification.channelId == "level") nm.cancel(s.id)
            }
        } catch (e: Exception) {
        }
    }
}
