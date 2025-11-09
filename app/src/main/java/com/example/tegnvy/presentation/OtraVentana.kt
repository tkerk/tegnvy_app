package com.example.tegnvy.presentation


import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.Manifest
import android.widget.TextView
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import com.example.tegnvy.R

class OtraVentana : ComponentActivity(), SensorEventListener {


    private lateinit var sensorManager: SensorManager
    private var sensor:Sensor?=null
    private var sensorType=Sensor.TYPE_ACCELEROMETER

    private lateinit var texto: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.otra_ventana)

        sensorManager=getSystemService(Context.SENSOR_SERVICE) as SensorManager
        sensor= sensorManager.getDefaultSensor(sensorType)

        setContentView(R.layout.otra_ventana)
        startSensor()

    }

    private fun startSensor() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BODY_SENSORS)
            != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat
                .requestPermissions(this, arrayOf(Manifest.permission.BODY_SENSORS), 1001)

        }

        if (sensor != null) {
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)}

    }

    override fun onAccuracyChanged(p0: Sensor?, p1: Int) {
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == sensorType) {
            val lectura = event.values[0]
            texto = findViewById(R.id.texto)
            texto.text = "Lectura: $lectura"
            Log.d("onSensorChanged", "Lectura: $lectura")

        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)

    }

    override fun onResume() {
        super.onResume()
        sensor?.also { pressure ->
            sensorManager.registerListener(this, pressure, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

}