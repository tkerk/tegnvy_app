package com.example.tegnvy

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.*
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity(),
    CoroutineScope by MainScope(),
    DataClient.OnDataChangedListener,
    MessageClient.OnMessageReceivedListener,
    CapabilityClient.OnCapabilityChangedListener {
    
    var contextoActividad: Context? = null
    private var clienteMensajes: MessageClient? = null
    private var clienteDatos: DataClient? = null
    private var clienteCapacidad: CapabilityClient? = null
    private var nodoConectado: String? = null
    private var dispositivoConectado: Boolean = false
    
    // Views
    private lateinit var tvSaludo: TextView
    private lateinit var tvEstadoConexion: TextView
    private lateinit var tvFrecuenciaCardiaca: TextView
    private lateinit var tvVelocidad: TextView
    private lateinit var tvGiroscopio: TextView
    private lateinit var tvBarometro: TextView
    private lateinit var tvHumedad: TextView
    private lateinit var tvLuz: TextView
    private lateinit var tvResumenDiario: TextView
    private lateinit var tvResumenSemanal: TextView
    
    // Datos acumulados
    private var datosFrecuenciaCardiaca = mutableListOf<Float>()
    private var datosVelocidad = mutableListOf<Float>()
    private var nombreUsuario = "Usuario"
    
    companion object {
        private const val TAG = "MainActivity_Celular"
        private const val RUTA_DATOS_SENSORES = "/datos_sensores"
        private const val RUTA_CONEXION = "/conexion"
        private const val CLAVE_NOMBRE_USUARIO = "nombre_usuario"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Verificar si hay conexión establecida
        val preferencias = getSharedPreferences("TegnvyPrefs", Context.MODE_PRIVATE)
        val nodoGuardado = preferencias.getString("nodo_conectado", null)
        
        if (nodoGuardado == null) {
            // No hay conexión, ir a pantalla de vinculación
            val intent = Intent(this, PantallaVinculacion::class.java)
            startActivity(intent)
            finish()
            return
        }
        
        // Obtener nodo del intent o de preferencias
        nodoConectado = intent.getStringExtra("nodo_conectado") ?: nodoGuardado
        
        setContentView(R.layout.activity_main)
        
        contextoActividad = this
        
        inicializarVistas()
        inicializarClientesWearable()
        obtenerNombreUsuario()
        mostrarSaludo()
        buscarNodosConectados()
    }
    
    private fun inicializarVistas() {
        tvSaludo = findViewById(R.id.tv_saludo)
        tvEstadoConexion = findViewById(R.id.tv_estado_conexion)
        tvFrecuenciaCardiaca = findViewById(R.id.tv_frecuencia_cardiaca)
        tvVelocidad = findViewById(R.id.tv_velocidad)
        tvGiroscopio = findViewById(R.id.tv_giroscopio)
        tvBarometro = findViewById(R.id.tv_barometro)
        tvHumedad = findViewById(R.id.tv_humedad)
        tvLuz = findViewById(R.id.tv_luz)
        tvResumenDiario = findViewById(R.id.tv_resumen_diario)
        tvResumenSemanal = findViewById(R.id.tv_resumen_semanal)
        
        // Configurar botón de vinculación
        val btnIrVinculacion = findViewById<android.widget.Button>(R.id.btn_ir_vinculacion)
        btnIrVinculacion.setOnClickListener {
            val intent = Intent(this, PantallaVinculacion::class.java)
            startActivity(intent)
        }
    }
    
    private fun inicializarClientesWearable() {
        try {
            clienteMensajes = Wearable.getMessageClient(this)
            clienteDatos = Wearable.getDataClient(this)
            clienteCapacidad = Wearable.getCapabilityClient(this)
            Log.d(TAG, "Clientes Wearable inicializados")
        } catch (e: Exception) {
            Log.e(TAG, "Error al inicializar clientes", e)
        }
    }
    
    private fun obtenerNombreUsuario() {
        val preferencias = getSharedPreferences("TegnvyPrefs", Context.MODE_PRIVATE)
        nombreUsuario = preferencias.getString(CLAVE_NOMBRE_USUARIO, "Usuario") ?: "Usuario"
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
    
    private fun buscarNodosConectados() {
        launch(Dispatchers.Default) {
            try {
                val tareaListaNodos = Wearable.getNodeClient(contextoActividad!!).connectedNodes
                val nodos = Tasks.await(tareaListaNodos)
                
                withContext(Dispatchers.Main) {
                    if (nodos.isNotEmpty()) {
                        for (nodo in nodos) {
                            Log.d(TAG, "Nodo encontrado: ${nodo.displayName} - ID: ${nodo.id}")
                            nodoConectado = nodo.id
                            dispositivoConectado = true
                        }
                        tvEstadoConexion.text = "✓ Reloj conectado"
                        tvEstadoConexion.setTextColor(getColor(android.R.color.holo_green_light))
                        Toast.makeText(this@MainActivity, "Reloj conectado", Toast.LENGTH_SHORT).show()
                    } else {
                        tvEstadoConexion.text = "✗ Sin conexión"
                        tvEstadoConexion.setTextColor(getColor(android.R.color.holo_red_light))
                        Log.d(TAG, "No hay nodos conectados")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error buscando nodos", e)
                withContext(Dispatchers.Main) {
                    tvEstadoConexion.text = "✗ Error de conexión"
                    tvEstadoConexion.setTextColor(getColor(android.R.color.holo_orange_light))
                }
            }
        }
    }
    
    private fun actualizarResumenes() {
        // Resumen Diario
        if (datosFrecuenciaCardiaca.isNotEmpty()) {
            val promedioFC = datosFrecuenciaCardiaca.average()
            val maximaFC = datosFrecuenciaCardiaca.maxOrNull() ?: 0f
            val minimaFC = datosFrecuenciaCardiaca.minOrNull() ?: 0f
            
            tvResumenDiario.text = """
                📊 RESUMEN DIARIO
                
                Frecuencia Cardíaca:
                • Promedio: ${promedioFC.toInt()} BPM
                • Máxima: ${maximaFC.toInt()} BPM
                • Mínima: ${minimaFC.toInt()} BPM
                
                Lecturas: ${datosFrecuenciaCardiaca.size}
            """.trimIndent()
        }
        
        // Resumen Semanal (simulado)
        if (datosVelocidad.isNotEmpty()) {
            val promedioVelocidad = datosVelocidad.average()
            
            tvResumenSemanal.text = """
                📈 RESUMEN SEMANAL
                
                Velocidad Promedio: ${String.format("%.2f", promedioVelocidad)} nudos
                Días activos: 1
                Total de sesiones: 1
            """.trimIndent()
        }
    }

    override fun onPause() {
        super.onPause()
        try {
            Wearable.getDataClient(contextoActividad!!).removeListener(this)
            Wearable.getMessageClient(contextoActividad!!).removeListener(this)
            Wearable.getCapabilityClient(contextoActividad!!).removeListener(this)
            Log.d(TAG, "Listeners removidos")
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
            Log.d(TAG, "Listeners agregados")
        } catch (e: Exception) {
            Log.e(TAG, "Error en onResume", e)
        }
    }
    
    override fun onDataChanged(bufferEventos: DataEventBuffer) {
        for (evento in bufferEventos) {
            if (evento.type == DataEvent.TYPE_CHANGED) {
                Log.d(TAG, "Datos cambiados: ${evento.dataItem.uri}")
            }
        }
    }
    
    override fun onMessageReceived(eventoMensaje: MessageEvent) {
        Log.d(TAG, "✅ Mensaje recibido!")
        Log.d(TAG, "   Ruta: ${eventoMensaje.path}")
        Log.d(TAG, "   Nodo origen: ${eventoMensaje.sourceNodeId}")
        Log.d(TAG, "   Datos: ${String(eventoMensaje.data)}")
        
        when (eventoMensaje.path) {
            RUTA_DATOS_SENSORES -> {
                val datos = String(eventoMensaje.data)
                Log.d(TAG, "📊 Procesando datos de sensores: $datos")
                procesarDatosSensores(datos)
            }
            RUTA_CONEXION -> {
                val mensaje = String(eventoMensaje.data)
                Log.d(TAG, "🔗 Mensaje de conexión: $mensaje")
                runOnUiThread {
                    tvEstadoConexion.text = "✓ $mensaje"
                    Toast.makeText(this, "Reloj: $mensaje", Toast.LENGTH_SHORT).show()
                }
            }
            else -> {
                Log.d(TAG, "⚠️ Ruta desconocida: ${eventoMensaje.path}")
            }
        }
    }
    
    private fun procesarDatosSensores(datos: String) {
        val partes = datos.split(":")
        if (partes.size == 2) {
            val tipo = partes[0]
            val valor = partes[1].toFloatOrNull() ?: 0f
            
            runOnUiThread {
                when (tipo) {
                    "FC" -> {
                        tvFrecuenciaCardiaca.text = "${valor.toInt()} BPM"
                        datosFrecuenciaCardiaca.add(valor)
                        if (datosFrecuenciaCardiaca.size > 100) {
                            datosFrecuenciaCardiaca.removeAt(0)
                        }
                        actualizarResumenes()
                    }
                    "ACELEROMETRO" -> {
                        // Convertir a velocidad aproximada
                        val velocidad = valor * 1.94384f
                        tvVelocidad.text = String.format("%.2f nudos", velocidad)
                        datosVelocidad.add(velocidad)
                        if (datosVelocidad.size > 100) {
                            datosVelocidad.removeAt(0)
                        }
                        actualizarResumenes()
                    }
                    "GIROSCOPIO" -> {
                        tvGiroscopio.text = String.format("%.2f°/s", Math.toDegrees(valor.toDouble()))
                    }
                    "BAROMETRO" -> {
                        tvBarometro.text = String.format("%.1f hPa", valor)
                    }
                    "LUZ" -> {
                        tvLuz.text = String.format("%.0f lux", valor)
                    }
                    "HUMEDAD" -> {
                        tvHumedad.text = String.format("%.1f%%", valor)
                    }
                }
            }
        }
    }
    
    override fun onCapabilityChanged(infoCapacidad: CapabilityInfo) {
        Log.d(TAG, "Capacidad cambiada: ${infoCapacidad.name}")
        buscarNodosConectados()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        contextoActividad = null
        cancel() // Cancelar coroutines
    }
}