package com.example.lab5v2024_2025

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.opengl.GLSurfaceView
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var openGlSurface: GLSurfaceView
    private lateinit var ballRenderer: MyRenderer

    private lateinit var motionSensorManager: SensorManager
    private var motionSensor: Sensor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        ballRenderer = MyRenderer()
        val gameSurface = MyGLSurfaceView(this)
        gameSurface.setRenderer(ballRenderer)
        openGlSurface = gameSurface
        setContentView(openGlSurface)


        motionSensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        motionSensor = motionSensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    override fun onResume() {
        super.onResume()
        openGlSurface.onResume()
        motionSensor?.let { sensor ->
            motionSensorManager.registerListener(
                this,
                sensor,
                SensorManager.SENSOR_DELAY_GAME
            )
        }
    }

    override fun onPause() {
        super.onPause()
        openGlSurface.onPause()
        motionSensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(sensorEvent: SensorEvent?) {
        if (sensorEvent?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {

            val tiltY = sensorEvent.values[1]
            ballRenderer.updateAcceleration(-tiltY)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

    }
}