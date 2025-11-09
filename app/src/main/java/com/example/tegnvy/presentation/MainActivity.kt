package com.example.tegnvy.presentation

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.*
import com.example.tegnvy.R

class MainActivity : ComponentActivity(), 
    DataClient.OnDataChangedListener,
    MessageClient.OnMessageReceivedListener,
    CapabilityClient.OnCapabilityChangedListener,
    SensorEventListener {

    private var contextoActividad: Context? = null
    private var clienteMensajes: MessageClient? = null
    private var clienteDatos: DataClient? = null
    private var clienteCapacidad: CapabilityClient? = null
    private var nodoConectado: String? = null
    
    // Sensores
    private lateinit var gestorSensores: SensorManager
    private var sensorFrecuenciaCardiaca: Sensor? = null
    private var sensorAcelerometro: Sensor? = null
    private var sensorGiroscopio: Sensor? = null
    private var sensorBarometro: Sensor? = null
    private var sensorLuz: Sensor? = null
    private var sensorHumedad: Sensor? = null
    
    // Datos del usuario
    private var nombreUsuario: String = "Marinero"
    
    // Permisos necesarios
    private val PERMISOS_NECESARIOS = arrayOf(
        Manifest.permission.BODY_SENSORS,
        Manifest.permission.ACTIVITY_RECOGNITION
    )
    
    companion object {
        private const val TAG = "MainActivity_Watch"
        private const val CODIGO_PERMISOS = 1001
        private const val RUTA_DATOS_SENSORES = "/datos_sensores"
        private const val RUTA_CONEXION = "/conexion"
        private const val CLAVE_NOMBRE_USUARIO = "nombre_usuario"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        contextoActividad = this
        
        // Verificar si hay conexión guardada
        val preferencias = getSharedPreferences("TegnvyPrefs", Context.MODE_PRIVATE)
        val nodoGuardado = preferencias.getString("nodo_conectado", null)
        
        if (nodoGuardado == null) {
            // No hay conexión guardada, ir a pantalla de vinculación
            val intent = Intent(this, PantallaVinculacionWatch::class.java)
            startActivity(intent)
            finish()
            return
        }
        
        // Inicializar clientes de Wearable
        inicializarClientesWearable()
        
        // Obtener nombre del usuario desde preferencias
        obtenerNombreUsuario()
        
        // Verificar y solicitar permisos
        if (verificarPermisos()) {
            inicializarSensores()
        } else {
            solicitarPermisos()
        }
        
        // Configurar interfaz de usuario
        configurarInterfaz()
        
        // Buscar nodos conectados
        buscarNodosConectados()
    }
    
    private fun inicializarClientesWearable() {
        try {
            clienteMensajes = Wearable.getMessageClient(this)
            clienteDatos = Wearable.getDataClient(this)
            clienteCapacidad = Wearable.getCapabilityClient(this)
            Log.d(TAG, "Clientes Wearable inicializados correctamente")
        } catch (e: Exception) {
            Log.e(TAG, "Error al inicializar clientes Wearable", e)
            Toast.makeText(this, "Error al inicializar conexión", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun obtenerNombreUsuario() {
        val preferencias = getSharedPreferences("TegnvyPrefs", Context.MODE_PRIVATE)
        nombreUsuario = preferencias.getString(CLAVE_NOMBRE_USUARIO, "Marinero") ?: "Marinero"
        Log.d(TAG, "Nombre de usuario: $nombreUsuario")
    }
    
    private fun verificarPermisos(): Boolean {
        return PERMISOS_NECESARIOS.all { permiso ->
            ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED
        }
    }
    
    private fun solicitarPermisos() {
        ActivityCompat.requestPermissions(this, PERMISOS_NECESARIOS, CODIGO_PERMISOS)
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CODIGO_PERMISOS) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                inicializarSensores()
                Toast.makeText(this, "Permisos concedidos", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Se requieren permisos para funcionar", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    private fun inicializarSensores() {
        gestorSensores = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        
        sensorFrecuenciaCardiaca = gestorSensores.getDefaultSensor(Sensor.TYPE_HEART_RATE)
        sensorAcelerometro = gestorSensores.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        sensorGiroscopio = gestorSensores.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        sensorBarometro = gestorSensores.getDefaultSensor(Sensor.TYPE_PRESSURE)
        sensorLuz = gestorSensores.getDefaultSensor(Sensor.TYPE_LIGHT)
        sensorHumedad = gestorSensores.getDefaultSensor(Sensor.TYPE_RELATIVE_HUMIDITY)
        
        Log.d(TAG, "Sensores inicializados - FC: ${sensorFrecuenciaCardiaca != null}, " +
                "Accel: ${sensorAcelerometro != null}, Giro: ${sensorGiroscopio != null}, " +
                "Baro: ${sensorBarometro != null}, Luz: ${sensorLuz != null}, Hum: ${sensorHumedad != null}")
    }
    
    private fun configurarInterfaz() {
        // Navegar a la pantalla principal de sensores
        val intent = Intent(this, PantallaPrincipalSensores::class.java)
        intent.putExtra("nombre_usuario", nombreUsuario)
        startActivity(intent)
    }
    
    private fun buscarNodosConectados() {
        Thread {
            try {
                // Primero verificar si ya tenemos un nodo guardado
                val preferencias = getSharedPreferences("TegnvyPrefs", Context.MODE_PRIVATE)
                val nodoGuardado = preferencias.getString("nodo_conectado", null)
                
                val tarea = Wearable.getNodeClient(this).connectedNodes
                val nodosConectados = if (tarea != null) Tasks.await(tarea) else null
                
                if (nodosConectados != null && nodosConectados.isNotEmpty()) {
                    // Si hay un nodo guardado, verificar que siga conectado
                    if (nodoGuardado != null) {
                        val nodoEncontrado = nodosConectados.find { it.id == nodoGuardado }
                        if (nodoEncontrado != null) {
                            nodoConectado = nodoEncontrado.id
                            Log.d(TAG, "✓ Nodo guardado encontrado: $nodoConectado")
                        } else {
                            nodoConectado = nodosConectados[0].id
                            Log.d(TAG, "⚠️ Nodo guardado no encontrado, usando: $nodoConectado")
                        }
                    } else {
                        nodoConectado = nodosConectados[0].id
                        Log.d(TAG, "✓ Nodo conectado: $nodoConectado")
                    }
                    
                    enviarMensajeConexion()
                } else {
                    Log.d(TAG, "❌ No se encontraron nodos conectados")
                    runOnUiThread {
                        Toast.makeText(this, "No hay dispositivos conectados", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error al buscar nodos", e)
            }
        }.start()
    }
    
    private fun enviarMensajeConexion() {
        nodoConectado?.let { nodo ->
            Thread {
                try {
                    val mensaje = "CONECTADO:$nombreUsuario".toByteArray()
                    val tarea = clienteMensajes?.sendMessage(nodo, RUTA_CONEXION, mensaje)
                    if (tarea != null) {
                        Tasks.await(tarea)
                        Log.d(TAG, "✓ Mensaje de conexión enviado a: $nodo")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "❌ Error al enviar mensaje de conexión", e)
                }
            }.start()
        } ?: Log.e(TAG, "❌ No hay nodo conectado para enviar mensaje")
    }
    
    private fun enviarDatosSensores(tipo: String, valor: Float) {
        nodoConectado?.let { nodo ->
            Thread {
                try {
                    val mensaje = "$tipo:$valor".toByteArray()
                    val tarea = clienteMensajes?.sendMessage(nodo, RUTA_DATOS_SENSORES, mensaje)
                    if (tarea != null) {
                        Tasks.await(tarea)
                        Log.d(TAG, "📤 Datos enviados - $tipo: $valor a nodo: $nodo")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "❌ Error al enviar datos de sensores - $tipo", e)
                }
            }.start()
        } ?: Log.w(TAG, "⚠️ No hay nodo conectado para enviar $tipo: $valor")
    }

    override fun onPause() {
        super.onPause()
        try {
            Wearable.getDataClient(contextoActividad!!).removeListener(this)
            Wearable.getMessageClient(contextoActividad!!).removeListener(this)
            Wearable.getCapabilityClient(contextoActividad!!).removeListener(this)
            
            // Desregistrar sensores solo si fueron inicializados
            if (::gestorSensores.isInitialized) {
                gestorSensores.unregisterListener(this)
            }
            
            Log.d(TAG, "Listeners removidos en onPause")
        } catch (e: Exception) {
            Log.e(TAG, "Error en onPause", e)
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            Wearable.getDataClient(contextoActividad!!).addListener(this)
            Wearable.getMessageClient(contextoActividad!!).addListener(this)
            Wearable.getCapabilityClient(contextoActividad!!)
                .addListener(this, Uri.parse("wear://"), CapabilityClient.FILTER_REACHABLE)
            
            // Registrar sensores solo si fueron inicializados
            if (::gestorSensores.isInitialized && verificarPermisos()) {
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
            
            Log.d(TAG, "Listeners agregados en onResume")
        } catch (e: Exception) {
            Log.e(TAG, "Error en onResume", e)
        }
    }
    
    override fun onDataChanged(dataEvents: DataEventBuffer) {
        for (event in dataEvents) {
            if (event.type == DataEvent.TYPE_CHANGED) {
                Log.d(TAG, "Datos recibidos: ${event.dataItem.uri}")
            }
        }
    }
    
    override fun onMessageReceived(messageEvent: MessageEvent) {
        Log.d(TAG, "Mensaje recibido: ${messageEvent.path}")
        when (messageEvent.path) {
            "/configuracion" -> {
                val datos = String(messageEvent.data)
                Log.d(TAG, "Configuración recibida: $datos")
            }
            "/clima" -> {
                val alerta = String(messageEvent.data)
                runOnUiThread {
                    Toast.makeText(this, "Alerta: $alerta", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    
    override fun onCapabilityChanged(capabilityInfo: CapabilityInfo) {
        Log.d(TAG, "Capacidad cambiada: ${capabilityInfo.name}")
        buscarNodosConectados()
    }
    
    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_HEART_RATE -> {
                val frecuencia = event.values[0]
                enviarDatosSensores("FC", frecuencia)
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val magnitud = Math.sqrt(
                    (event.values[0] * event.values[0] + 
                     event.values[1] * event.values[1] + 
                     event.values[2] * event.values[2]).toDouble()
                ).toFloat()
                enviarDatosSensores("ACELEROMETRO", magnitud)
            }
            Sensor.TYPE_GYROSCOPE -> {
                val rotacion = event.values[2] // Rotación en eje Z
                enviarDatosSensores("GIROSCOPIO", rotacion)
            }
            Sensor.TYPE_PRESSURE -> {
                val presion = event.values[0]
                enviarDatosSensores("BAROMETRO", presion)
            }
            Sensor.TYPE_LIGHT -> {
                val luz = event.values[0]
                enviarDatosSensores("LUZ", luz)
            }
            Sensor.TYPE_RELATIVE_HUMIDITY -> {
                val humedad = event.values[0]
                enviarDatosSensores("HUMEDAD", humedad)
            }
        }
    }
    
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No se requiere implementación
    }
    
    override fun onDestroy() {
        super.onDestroy()
        contextoActividad = null
    }
}