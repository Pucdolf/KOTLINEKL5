package com.example.lab5v2024_2025

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.widget.TextView

class MySensor(private val hostActivity: MainActivity) : SensorEventListener {

    private val valueLabel: TextView
        get() = hostActivity.findViewById<TextView>(R.id.label)

    init {
        val systemSensorManager =
            hostActivity.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val gyroscopeList = systemSensorManager.getSensorList(Sensor.TYPE_GYROSCOPE)
        val gyroscope = gyroscopeList[0]
        systemSensorManager.registerListener(
            this,
            gyroscope,
            SensorManager.SENSOR_DELAY_NORMAL
        )
    }

    override fun onSensorChanged(event: SensorEvent?) {
        valueLabel.text = event?.values?.get(0)?.toString()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

    }
}