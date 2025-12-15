package com.example.semaforoled.ui

import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp

@Composable
fun AppScreen(
    arduinoConnected: Boolean,
    joystickConnected: Boolean,
    lastAction: String,
    onConnectArduino: () -> Unit,
    onDetectJoystick: () -> Unit,
    onSend: (String) -> Unit,
    focusRequester: FocusRequester,
    onFocusChange: (Boolean) -> Unit,
    onHatInput: (Float, Float) -> Unit,
    onKeyPress: (KeyEvent) -> Unit
) {
    val view = LocalView.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .focusRequester(focusRequester)
            .onFocusChanged { onFocusChange(it.isFocused) }
            .onKeyEvent {
                if (it.nativeKeyEvent.action == KeyEvent.ACTION_DOWN) {
                    onKeyPress(it.nativeKeyEvent); true
                } else false
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🚦 Control de Semáforo con Joystick y Bluetooth", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))
        Text("Arduino: ${if (arduinoConnected) "🟢 Conectado" else "🔴 No conectado"}")
        Text("Joystick: ${if (joystickConnected) "🟢 Detectado" else "🔴 No detectado"}")
        Text("Último comando: $lastAction")
        Spacer(Modifier.height(16.dp))

        Button(onClick = onConnectArduino) { Text("🔗 Iniciar Servicio HC-05") }
        Spacer(Modifier.height(8.dp))
        Button(onClick = onDetectJoystick) { Text("🎮 Detectar Joystick") }
        Spacer(Modifier.height(16.dp))
        Divider()
        Spacer(Modifier.height(16.dp))

        Text("Controles Manuales", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        listOf("v" to "LED Verde", "a" to "LED Amarillo", "r" to "LED Rojo", "b" to "LED Azul", "t" to "Todos ON", "o" to "Todos OFF").forEach { (cmd, label) ->
            Button(onClick = { onSend(cmd) }, modifier = Modifier.fillMaxWidth()) { Text(label) }
            Spacer(Modifier.height(8.dp))
        }
    }

    DisposableEffect(Unit) {
        view.setOnGenericMotionListener { _, event ->
            if (event.action == MotionEvent.ACTION_MOVE &&
                ((event.source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK ||
                        (event.source and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD)
            ) {
                onHatInput(event.getAxisValue(MotionEvent.AXIS_HAT_X), event.getAxisValue(MotionEvent.AXIS_HAT_Y))
                true
            } else false
        }
        onDispose { view.setOnGenericMotionListener(null) }
    }
}
