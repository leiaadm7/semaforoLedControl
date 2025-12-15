package com.example.semaforoled

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.focus.FocusRequester
import com.example.semaforoled.bluetooth.BluetoothManager
import com.example.semaforoled.joystick.JoystickHandler
import com.example.semaforoled.ui.AppScreen

class MainActivity : ComponentActivity() {

    private lateinit var btManager: BluetoothManager
    private lateinit var joystickHandler: JoystickHandler

    private val arduinoConnected = mutableStateOf(false)
    private val joystickConnected = mutableStateOf(false)
    private val lastAction = mutableStateOf("—")

    private val permissionLauncher: androidx.activity.result.ActivityResultLauncher<String> =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                println("✅ Permiso BLUETOOTH_CONNECT concedido")
            } else {
                println("❌ Permiso BLUETOOTH_CONNECT denegado")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        btManager = BluetoothManager(this)
        joystickHandler = JoystickHandler(btManager)

        setContent {
            val focusRequester = remember { FocusRequester() }
            var hasFocus by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) { focusRequester.requestFocus() }

            AppScreen(
                arduinoConnected = arduinoConnected.value,
                joystickConnected = joystickConnected.value,
                lastAction = lastAction.value,
                onConnectArduino = {
                    btManager.startService()
                    arduinoConnected.value = true
                },
                onDetectJoystick = {
                    joystickConnected.value = joystickHandler.detectJoystick()
                },
                onSend = { cmd ->
                    btManager.sendCommand(cmd)
                    lastAction.value = cmd
                },
                focusRequester = focusRequester,
                onFocusChange = { hasFocus = it },
                onHatInput = { x, y -> joystickHandler.handleHat(x, y) },
                onKeyPress = { e: KeyEvent -> joystickHandler.handleKey(e) }
            )
        }

        btManager.initializeBluetooth(permissionLauncher)
        joystickConnected.value = joystickHandler.detectJoystick()
    }
}
