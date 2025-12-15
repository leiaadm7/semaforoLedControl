package com.example.semaforoled.bluetooth

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.ContextCompat
import com.example.semaforoled.bluetooth.BluetoothControlService

class BluetoothManager(private val context: Context) {

    private var adapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()

    fun initializeBluetooth(permissionLauncher: ActivityResultLauncher<String>) {
        if (adapter == null) {
            println("❌ Este dispositivo no soporta Bluetooth")
            return
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT)
            != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            println("✅ Bluetooth listo para usar")
        }
    }

    fun startService() {
        val intent = Intent(context, BluetoothControlService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            context.startForegroundService(intent)
        else
            context.startService(intent)
        println("🚀 Servicio Bluetooth iniciado")
    }

    fun sendCommand(cmd: String) {
        val intent = Intent(context, BluetoothControlService::class.java).apply {
            action = "SEND_CMD"
            putExtra("cmd", cmd)
        }
        context.startService(intent)
        println("📤 Enviado: $cmd")
    }
}
