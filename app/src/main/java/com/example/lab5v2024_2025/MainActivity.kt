package com.example.lab5v2024_2025

import android.content.Context
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.MediaPlayer
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity :
    AppCompatActivity(),
    SensorEventListener,
    MyRenderer.HitListener {

    private lateinit var openGlSurface: GLSurfaceView
    private lateinit var ballRenderer: MyRenderer

    private lateinit var motionSensorManager: SensorManager
    private var motionSensor: Sensor? = null

    private lateinit var hitCounterView: TextView
    private var hitCounterValue = 0

    private lateinit var bounceSound: MediaPlayer
    private lateinit var celebrationSound: MediaPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ballRenderer = MyRenderer()
        ballRenderer.setContext(this)
        ballRenderer.setHitListener(this)

        val gameSurface = MyGLSurfaceView(this)
        gameSurface.setRenderer(ballRenderer)
        openGlSurface = gameSurface

        hitCounterView = TextView(this).apply {
            text = "0"
            textSize = 24f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.argb(160, 0, 0, 0))
        }

        val root = FrameLayout(this)
        root.addView(openGlSurface)

        val counterParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        )
        counterParams.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        counterParams.topMargin = 16
        root.addView(hitCounterView, counterParams)

        setContentView(root)

        motionSensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        motionSensor = motionSensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        bounceSound = MediaPlayer.create(this, R.raw.pilka)
        celebrationSound = MediaPlayer.create(this, R.raw.radosc)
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

    override fun onDestroy() {
        super.onDestroy()
        bounceSound.release()
        celebrationSound.release()
    }

    override fun onSensorChanged(sensorEvent: SensorEvent?) {
        if (sensorEvent?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val tiltY = sensorEvent.values[1]
            ballRenderer.updateAcceleration(-tiltY)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { }

    override fun onWallHit(hitCount: Int) {
        runOnUiThread {
            hitCounterValue = hitCount
            hitCounterView.text = hitCounterValue.toString()

            if (bounceSound.isPlaying) {
                bounceSound.seekTo(0)
            }
            bounceSound.start()

            if (hitCounterValue > 0 && hitCounterValue % 10 == 0) {
                if (celebrationSound.isPlaying) {
                    celebrationSound.seekTo(0)
                }
                celebrationSound.start()
            }
        }
    }
}