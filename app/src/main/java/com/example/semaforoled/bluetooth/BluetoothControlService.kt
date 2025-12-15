package com.example.semaforoled.bluetooth

import android.Manifest
import android.R
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import java.io.IOException
import java.util.UUID

class BluetoothControlService : Service() {

    private var socket: BluetoothSocket? = null
    private val adapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private val mac = "98:D3:21:F8:66:5B"
    private val uuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private var running = true

    override fun onCreate() {
        super.onCreate()
        startForegroundNotification()
        connectAsync()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "SEND_CMD") {
            val cmd = intent.getStringExtra("cmd")
            if (!cmd.isNullOrEmpty()) send(cmd)
        }
        return START_STICKY
    }

    private fun connectAsync() {
        Thread {
            while (running) {
                try {
                    val device: BluetoothDevice = adapter?.getRemoteDevice(mac) ?: continue

                    // ✅ Cancelar discovery solo si tenemos permiso
                    if (checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN)
                        == PackageManager.PERMISSION_GRANTED
                    ) {
                        adapter?.cancelDiscovery()
                    }

                    socket = device.createRfcommSocketToServiceRecord(uuid)
                    socket?.connect()
                    println("✅ Conectado al HC-05 desde servicio")
                    break
                } catch (e: IOException) {
                    println("⚠️ Error de conexión: ${e.message}")
                    Thread.sleep(5000)
                } catch (e: SecurityException) {
                    println("🚫 Permiso de Bluetooth denegado: ${e.message}")
                    break
                }
            }
        }.start()
    }

    private fun send(cmd: String) {
        try {
            socket?.outputStream?.write(cmd.toByteArray())
            println("📤 Enviado desde Servicio: $cmd")
        } catch (e: Exception) {
            println("⚠️ Error enviando: ${e.message}")
        }
    }

    private fun startForegroundNotification() {
        val channelId = "bt_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Control Semáforo Bluetooth",
                NotificationManager.IMPORTANCE_LOW
            )

            // ✅ Corrección aquí
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("🚦 Control Bluetooth activo")
            .setContentText("Conectando con HC-05...")
            .setSmallIcon(R.drawable.stat_sys_data_bluetooth)
            .build()

        startForeground(1, notification)
    }

    override fun onDestroy() {
        running = false
        socket?.close()
        println("🛑 Servicio detenido")
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}