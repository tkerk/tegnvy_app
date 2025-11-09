package com.example.tegnvy.presentation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat
import com.example.tegnvy.R
import java.text.SimpleDateFormat
import java.util.*

class PantallaPrincipalSensores : ComponentActivity(), SensorEventListener {
    
    private lateinit var gestorSensores: SensorManager
    private var sensorFrecuenciaCardiaca: Sensor? = null
    private var sensorAcelerometro: Sensor? = null
    private var sensorGiroscopio: Sensor? = null
    private var sensorBarometro: Sensor? = null
    private var sensorLuz: Sensor? = null
    private var sensorHumedad: Sensor? = null
    
    // Views
    private lateinit var tvSaludo: TextView
    private lateinit var tvFrecuenciaCardiaca: TextView
    private lateinit var tvVelocidad: TextView
    private lateinit var tvGiroscopio: TextView
    private lateinit var tvBarometro: TextView
    private lateinit var tvHumedad: TextView
    private lateinit var tvLuz: TextView
    private lateinit var tvEstadoAgua: TextView
    private lateinit var tvHora: TextView
    
    private var nombreUsuario: String = "Marinero"
    private var velocidadActual: Float = 0f
    private var ultimaLecturaluz: Float = 0f
    
    companion object {
        private const val TAG = "PantallaSensores"
        private const val UMBRAL_LUZ_AGUA = 100f // Lux
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.pantalla_sensores)
        
        nombreUsuario = intent.getStringExtra("nombre_usuario") ?: "Marinero"
        
        inicializarVistas()
        inicializarSensores()
        mostrarSaludo()
        actualizarHora()
    }
    
    private fun inicializarVistas() {
        tvSaludo = findViewById(R.id.tv_saludo)
        tvFrecuenciaCardiaca = findViewById(R.id.tv_frecuencia_cardiaca)
        tvVelocidad = findViewById(R.id.tv_velocidad)
        tvGiroscopio = findViewById(R.id.tv_giroscopio)
        tvBarometro = findViewById(R.id.tv_barometro)
        tvHumedad = findViewById(R.id.tv_humedad)
        tvLuz = findViewById(R.id.tv_luz)
        tvEstadoAgua = findViewById(R.id.tv_estado_agua)
        tvHora = findViewById(R.id.tv_hora)
    }
    
    private fun inicializarSensores() {
        gestorSensores = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        
        if (verificarPermisos()) {
            sensorFrecuenciaCardiaca = gestorSensores.getDefaultSensor(Sensor.TYPE_HEART_RATE)
            sensorAcelerometro = gestorSensores.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            sensorGiroscopio = gestorSensores.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
            sensorBarometro = gestorSensores.getDefaultSensor(Sensor.TYPE_PRESSURE)
            sensorLuz = gestorSensores.getDefaultSensor(Sensor.TYPE_LIGHT)
            sensorHumedad = gestorSensores.getDefaultSensor(Sensor.TYPE_RELATIVE_HUMIDITY)
        }
    }
    
    private fun verificarPermisos(): Boolean {
        return ContextCompat.checkSelfPermission(
            this, Manifest.permission.BODY_SENSORS
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    private fun mostrarSaludo() {
        val calendario = Calendar.getInstance()
        val hora = calendario.get(Calendar.HOUR_OF_DAY)
        
        val saludo = when (hora) {
            in 6..11 -> "Buenos días"
            in 12..18 -> "Buenas tardes"
            else -> "Buenas noches"
        }
        
        tvSaludo.text = "$saludo, $nombreUsuario"
    }
    
    private fun actualizarHora() {
        val formato = SimpleDateFormat("HH:mm", Locale.getDefault())
        tvHora.text = formato.format(Date())
        
        // Actualizar cada minuto
        tvHora.postDelayed({ actualizarHora() }, 60000)
    }
    
    private fun calcularVelocidadNudos(aceleracion: Float): Float {
        // Conversión aproximada de m/s² a nudos
        // Esta es una aproximación simplificada
        return aceleracion * 1.94384f
    }
    
    private fun detectarInmersionAgua(luz: Float) {
        if (luz < UMBRAL_LUZ_AGUA && ultimaLecturaluz >= UMBRAL_LUZ_AGUA) {
            tvEstadoAgua.text = "⚠️ ALERTA: Posible inmersión detectada"
            tvEstadoAgua.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_light))
        } else if (luz >= UMBRAL_LUZ_AGUA) {
            tvEstadoAgua.text = "✓ Fuera del agua"
            tvEstadoAgua.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_light))
        }
        ultimaLecturaluz = luz
    }
    
    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_HEART_RATE -> {
                val frecuencia = event.values[0].toInt()
                tvFrecuenciaCardiaca.text = "$frecuencia BPM"
            }
            
            Sensor.TYPE_ACCELEROMETER -> {
                val magnitud = Math.sqrt(
                    (event.values[0] * event.values[0] + 
                     event.values[1] * event.values[1] + 
                     event.values[2] * event.values[2]).toDouble()
                ).toFloat()
                
                velocidadActual = calcularVelocidadNudos(magnitud)
                tvVelocidad.text = String.format("%.2f nudos", velocidadActual)
            }
            
            Sensor.TYPE_GYROSCOPE -> {
                val rotacionZ = event.values[2]
                tvGiroscopio.text = String.format("%.2f°/s", Math.toDegrees(rotacionZ.toDouble()))
            }
            
            Sensor.TYPE_PRESSURE -> {
                val presion = event.values[0]
                tvBarometro.text = String.format("%.1f hPa", presion)
            }
            
            Sensor.TYPE_LIGHT -> {
                val luz = event.values[0]
                tvLuz.text = String.format("%.0f lux", luz)
                detectarInmersionAgua(luz)
            }
            
            Sensor.TYPE_RELATIVE_HUMIDITY -> {
                val humedad = event.values[0]
                tvHumedad.text = String.format("%.1f%%", humedad)
            }
        }
    }
    
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No se requiere implementación
    }
    
    override fun onResume() {
        super.onResume()
        if (verificarPermisos()) {
            sensorFrecuenciaCardiaca?.let {
                gestorSensores.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
            }
            sensorAcelerometro?.let {
                gestorSensores.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
            }
            sensorGiroscopio?.let {
                gestorSensores.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
            }
            sensorBarometro?.let {
                gestorSensores.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
            }
            sensorLuz?.let {
                gestorSensores.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
            }
            sensorHumedad?.let {
                gestorSensores.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
            }
        }
    }
    
    override fun onPause() {
        super.onPause()
        gestorSensores.unregisterListener(this)
    }
}
