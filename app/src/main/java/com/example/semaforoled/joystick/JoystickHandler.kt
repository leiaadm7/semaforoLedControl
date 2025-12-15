package com.example.semaforoled.joystick

import android.view.InputDevice
import android.view.KeyEvent
import com.example.semaforoled.bluetooth.BluetoothManager

class JoystickHandler(private val btManager: BluetoothManager) {

    private val dualSenseVendorId = 1356
    private val dualSenseProductId = 3302

    fun detectJoystick(): Boolean {
        val ids = InputDevice.getDeviceIds()
        val devices = ids.toList().mapNotNull { id -> InputDevice.getDevice(id) } // ✅ FIX

        val detected = devices.any { dev ->
            val s = dev.sources
            (s and InputDevice.SOURCE_JOYSTICK) != 0 ||
                    (s and InputDevice.SOURCE_GAMEPAD) != 0 ||
                    (s and InputDevice.SOURCE_DPAD) != 0
        }

        devices.forEach { dev ->
            println("🎮 Detectado: ${dev.name} [Vendor=${dev.vendorId}, Product=${dev.productId}]")
        }

        println(if (detected) "✅ Joystick conectado" else "⚠️ Sin joystick detectado")
        return detected
    }

    fun handleKey(event: KeyEvent) {
        when (event.keyCode) {
            KeyEvent.KEYCODE_BUTTON_L1 -> btManager.sendCommand("t")
            KeyEvent.KEYCODE_BUTTON_R1 -> btManager.sendCommand("o")
            KeyEvent.KEYCODE_DPAD_UP -> btManager.sendCommand("v")
            KeyEvent.KEYCODE_DPAD_RIGHT -> btManager.sendCommand("a")
            KeyEvent.KEYCODE_DPAD_DOWN -> btManager.sendCommand("r")
            KeyEvent.KEYCODE_DPAD_LEFT -> btManager.sendCommand("b")
        }
    }

    fun handleHat(hatX: Float, hatY: Float) {
        when {
            hatY <= -0.5f -> btManager.sendCommand("v")
            hatY >= 0.5f -> btManager.sendCommand("r")
            hatX >= 0.5f -> btManager.sendCommand("a")
            hatX <= -0.5f -> btManager.sendCommand("b")
        }
    }
}