package com.example.gyrogame


import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import com.example.gyrogame.ui.theme.GyrogameTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GyrogameTheme {
                GyroGame()
            }
        }
    }
}


@Composable
fun GyroGame() {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }

    var ballX by remember { mutableStateOf(500f) }
    var ballY by remember { mutableStateOf(1000f) }

    var speedX by remember { mutableStateOf(0f) }
    var speedY by remember { mutableStateOf(0f) }

    val density = LocalDensity.current.density
    var screenWidth by remember { mutableStateOf(0f) }
    var screenHeight by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        val displayMetrics = context.resources.displayMetrics
        screenWidth = displayMetrics.widthPixels / density
        screenHeight = displayMetrics.heightPixels / density
    }

    DisposableEffect(Unit) {
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    val roll = it.values[0]
                    val pitch = it.values[1]

                    // Adjust speed based on gyroscope data
                    speedX -= roll * 5
                    speedY += pitch * 5
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    LaunchedEffect(speedX, speedY) {
        ballX += speedX
        ballY += speedY

        if (ballX < 50) { ballX = 50f; speedX = 0f }
        if (ballX > screenWidth - 50) { ballX = screenWidth - 50f; speedX = 0f }
        if (ballY < 50) { ballY = 50f; speedY = 0f }
        if (ballY > screenHeight - 50) { ballY = screenHeight - 50f; speedY = 0f }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(Color.Gray, topLeft = Offset(200f, 800f), size = Size(600f, 50f))

        if (ballX > 200 && ballX < 800 && ballY > 800 && ballY < 850) {
            ballX = 500f
            ballY = 200f
            speedX = 0f
            speedY = 0f
        }

        drawCircle(Color.Blue, radius = 50f, center = Offset(ballX, ballY))
    }
}