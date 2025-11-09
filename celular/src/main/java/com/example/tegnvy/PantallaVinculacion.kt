package com.example.tegnvy

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.*
import kotlinx.coroutines.*

class PantallaVinculacion : AppCompatActivity(),
    CoroutineScope by MainScope(),
    DataClient.OnDataChangedListener,
    MessageClient.OnMessageReceivedListener,
    CapabilityClient.OnCapabilityChangedListener {
    
    private lateinit var btnVincular: Button
    private lateinit var btnBuscar: Button
    private lateinit var btnDesconectar: Button
    private lateinit var tvEstado: TextView
    private lateinit var tvDispositivosEncontrados: TextView
    private lateinit var tvInstrucciones: TextView
    
    private var clienteMensajes: MessageClient? = null
    private var clienteDatos: DataClient? = null
    private var clienteCapacidad: CapabilityClient? = null
    private var clienteNodos: NodeClient? = null
    
    private var nodosDisponibles = mutableListOf<Node>()
    private var nodoConectado: String? = null
    private var dispositivoConectado: Boolean = false
    
    companion object {
        private const val TAG = "PantallaVinculacion_Phone"
        private const val RUTA_VINCULACION = "/vinculacion"
        private const val RUTA_PING = "/ping"
        private const val CLAVE_NODO_CONECTADO = "nodo_conectado"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.pantalla_vinculacion_celular)
        
        inicializarVistas()
        inicializarClientesWearable()
        configurarBotones()
        verificarConexionGuardada()
    }
    
    private fun inicializarVistas() {
        btnVincular = findViewById(R.id.btn_vincular)
        btnBuscar = findViewById(R.id.btn_buscar)
        btnDesconectar = findViewById(R.id.btn_desconectar)
        tvEstado = findViewById(R.id.tv_estado)
        tvDispositivosEncontrados = findViewById(R.id.tv_dispositivos_encontrados)
        tvInstrucciones = findViewById(R.id.tv_instrucciones)
        
        actualizarEstadoUI(false)
    }
    
    private fun inicializarClientesWearable() {
        try {
            clienteMensajes = Wearable.getMessageClient(this)
            clienteDatos = Wearable.getDataClient(this)
            clienteCapacidad = Wearable.getCapabilityClient(this)
            clienteNodos = Wearable.getNodeClient(this)
            Log.d(TAG, "Clientes Wearable inicializados")
        } catch (e: Exception) {
            Log.e(TAG, "Error al inicializar clientes", e)
            Toast.makeText(this, "Error al inicializar conexión", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun configurarBotones() {
        btnBuscar.setOnClickListener {
            buscarDispositivosWearable()
        }
        
        btnVincular.setOnClickListener {
            vincularDispositivo()
        }
        
        btnDesconectar.setOnClickListener {
            desconectarDispositivo()
        }
    }
    
    private fun verificarConexionGuardada() {
        val preferencias = getSharedPreferences("TegnvyPrefs", Context.MODE_PRIVATE)
        nodoConectado = preferencias.getString(CLAVE_NODO_CONECTADO, null)
        
        if (nodoConectado != null) {
            tvEstado.text = "⟳ Verificando conexión guardada..."
            verificarNodoExistente()
        } else {
            tvEstado.text = "❌ Sin conexión"
            tvInstrucciones.text = "Presiona 'Buscar Dispositivos' para comenzar"
        }
    }
    
    private fun buscarDispositivosWearable() {
        btnBuscar.isEnabled = false
        tvEstado.text = "🔍 Buscando dispositivos Wear OS..."
        tvDispositivosEncontrados.text = ""
        nodosDisponibles.clear()
        
        launch(Dispatchers.Default) {
            try {
                // Buscar nodos conectados
                val tareaListaNodos = clienteNodos?.connectedNodes
                val nodos = if (tareaListaNodos != null) Tasks.await(tareaListaNodos) else null
                
                withContext(Dispatchers.Main) {
                    if (nodos != null && nodos.isNotEmpty()) {
                        nodosDisponibles.addAll(nodos)
                        
                        val dispositivosTexto = StringBuilder()
                        dispositivosTexto.append("📱 Dispositivos encontrados:\n\n")
                        
                        nodos.forEachIndexed { index, nodo ->
                            dispositivosTexto.append("${index + 1}. ${nodo.displayName}\n")
                            dispositivosTexto.append("   ID: ${nodo.id}\n")
                            dispositivosTexto.append("   Cercano: ${if (nodo.isNearby) "Sí" else "No"}\n\n")
                            Log.d(TAG, "Nodo encontrado: ${nodo.displayName} - ID: ${nodo.id}")
                        }
                        
                        tvDispositivosEncontrados.text = dispositivosTexto.toString()
                        tvEstado.text = "✓ Encontrados ${nodos.size} dispositivo(s)"
                        tvInstrucciones.text = "Presiona 'Vincular' para conectar"
                        btnVincular.isEnabled = true
                        
                        Toast.makeText(
                            this@PantallaVinculacion,
                            "Se encontraron ${nodos.size} dispositivo(s)",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        tvEstado.text = "❌ No se encontraron dispositivos"
                        tvDispositivosEncontrados.text = "No hay dispositivos Wear OS conectados"
                        tvInstrucciones.text = buildString {
                            append("Asegúrate de:\n\n")
                            append("• El smartwatch está encendido\n")
                            append("• Bluetooth está activado\n")
                            append("• El watch está emparejado\n")
                            append("• Para emulador: ejecuta\n")
                            append("  adb -d forward tcp:5601 tcp:5601")
                        }
                        btnVincular.isEnabled = false
                        
                        Toast.makeText(
                            this@PantallaVinculacion,
                            "No se encontraron dispositivos",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    btnBuscar.isEnabled = true
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error al buscar dispositivos", e)
                withContext(Dispatchers.Main) {
                    tvEstado.text = "❌ Error al buscar"
                    tvDispositivosEncontrados.text = "Error: ${e.message}"
                    btnBuscar.isEnabled = true
                    btnVincular.isEnabled = false
                    Toast.makeText(
                        this@PantallaVinculacion,
                        "Error al buscar dispositivos",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
    
    private fun vincularDispositivo() {
        if (nodosDisponibles.isEmpty()) {
            Toast.makeText(this, "Primero busca dispositivos", Toast.LENGTH_SHORT).show()
            return
        }
        
        btnVincular.isEnabled = false
        tvEstado.text = "🔗 Vinculando dispositivo..."
        
        // Tomar el primer nodo disponible (o podrías mostrar un selector)
        val nodo = nodosDisponibles[0]
        nodoConectado = nodo.id
        
        launch(Dispatchers.Default) {
            try {
                // Enviar mensaje de vinculación
                val mensaje = "VINCULAR:celular".toByteArray()
                val tarea = clienteMensajes?.sendMessage(nodo.id, RUTA_VINCULACION, mensaje)
                if (tarea != null) {
                    Tasks.await(tarea)
                }
                
                // Guardar conexión
                val preferencias = getSharedPreferences("TegnvyPrefs", Context.MODE_PRIVATE)
                preferencias.edit().putString(CLAVE_NODO_CONECTADO, nodo.id).apply()
                
                withContext(Dispatchers.Main) {
                    dispositivoConectado = true
                    actualizarEstadoUI(true)
                    tvEstado.text = "✓ Conectado: ${nodo.displayName}"
                    tvInstrucciones.text = "Dispositivo vinculado correctamente.\n\nPresiona 'Continuar' para usar la aplicación."
                    
                    Toast.makeText(
                        this@PantallaVinculacion,
                        "Dispositivo vinculado exitosamente",
                        Toast.LENGTH_SHORT
                    ).show()
                    
                    Log.d(TAG, "Dispositivo vinculado: ${nodo.displayName}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error al vincular dispositivo", e)
                withContext(Dispatchers.Main) {
                    tvEstado.text = "❌ Error al vincular"
                    btnVincular.isEnabled = true
                    Toast.makeText(
                        this@PantallaVinculacion,
                        "Error al vincular dispositivo",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
    
    private fun desconectarDispositivo() {
        nodoConectado?.let { nodo ->
            launch(Dispatchers.Default) {
                try {
                    // Enviar mensaje de desconexión
                    val mensaje = "DESCONECTAR".toByteArray()
                    val tarea = clienteMensajes?.sendMessage(nodo, RUTA_VINCULACION, mensaje)
                    if (tarea != null) {
                        Tasks.await(tarea)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error al enviar mensaje de desconexión", e)
                }
            }
        }
        
        // Limpiar conexión guardada
        val preferencias = getSharedPreferences("TegnvyPrefs", Context.MODE_PRIVATE)
        preferencias.edit().remove(CLAVE_NODO_CONECTADO).apply()
        
        nodoConectado = null
        dispositivoConectado = false
        nodosDisponibles.clear()
        
        actualizarEstadoUI(false)
        tvEstado.text = "❌ Desconectado"
        tvDispositivosEncontrados.text = ""
        tvInstrucciones.text = "Presiona 'Buscar Dispositivos' para comenzar"
        
        Toast.makeText(this, "Dispositivo desconectado", Toast.LENGTH_SHORT).show()
        Log.d(TAG, "Dispositivo desconectado")
    }
    
    private fun verificarNodoExistente() {
        launch(Dispatchers.Default) {
            try {
                val tareaListaNodos = clienteNodos?.connectedNodes
                val nodos = if (tareaListaNodos != null) Tasks.await(tareaListaNodos) else null
                
                val nodoExiste = nodos?.any { it.id == nodoConectado } ?: false
                
                withContext(Dispatchers.Main) {
                    if (nodoExiste) {
                        dispositivoConectado = true
                        actualizarEstadoUI(true)
                        tvEstado.text = "✓ Conectado"
                        tvInstrucciones.text = "Dispositivo ya vinculado.\n\nPresiona 'Continuar' para usar la aplicación."
                        Toast.makeText(
                            this@PantallaVinculacion,
                            "Dispositivo ya vinculado",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        // El nodo guardado ya no existe
                        desconectarDispositivo()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error al verificar nodo", e)
                withContext(Dispatchers.Main) {
                    tvEstado.text = "❌ Error al verificar conexión"
                }
            }
        }
    }
    
    private fun actualizarEstadoUI(conectado: Boolean) {
        if (conectado) {
            btnVincular.isEnabled = false
            btnBuscar.isEnabled = false
            btnDesconectar.isEnabled = true
            
            // Mostrar botón de continuar
            val btnContinuar: Button = findViewById(R.id.btn_continuar)
            btnContinuar.visibility = Button.VISIBLE
            btnContinuar.setOnClickListener {
                irAPantallaPrincipal()
            }
        } else {
            btnVincular.isEnabled = false
            btnBuscar.isEnabled = true
            btnDesconectar.isEnabled = false
            
            val btnContinuar: Button = findViewById(R.id.btn_continuar)
            btnContinuar.visibility = Button.GONE
        }
    }
    
    private fun irAPantallaPrincipal() {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("nodo_conectado", nodoConectado)
        startActivity(intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        try {
            Wearable.getDataClient(this).addListener(this)
            Wearable.getMessageClient(this).addListener(this)
            Wearable.getCapabilityClient(this)
                .addListener(this, Uri.parse("wear://"), CapabilityClient.FILTER_REACHABLE)
            Log.d(TAG, "Listeners agregados")
        } catch (e: Exception) {
            Log.e(TAG, "Error en onResume", e)
        }
    }

    override fun onPause() {
        super.onPause()
        try {
            Wearable.getDataClient(this).removeListener(this)
            Wearable.getMessageClient(this).removeListener(this)
            Wearable.getCapabilityClient(this).removeListener(this)
            Log.d(TAG, "Listeners removidos")
        } catch (e: Exception) {
            Log.e(TAG, "Error en onPause", e)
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
        Log.d(TAG, "Mensaje recibido: ${eventoMensaje.path}")
        
        when (eventoMensaje.path) {
            RUTA_VINCULACION -> {
                val mensaje = String(eventoMensaje.data)
                runOnUiThread {
                    Toast.makeText(this, "Watch: $mensaje", Toast.LENGTH_SHORT).show()
                }
            }
            RUTA_PING -> {
                Log.d(TAG, "Ping recibido del watch")
            }
        }
    }
    
    override fun onCapabilityChanged(infoCapacidad: CapabilityInfo) {
        Log.d(TAG, "Capacidad cambiada: ${infoCapacidad.name}")
    }
    
    override fun onDestroy() {
        super.onDestroy()
        cancel()
    }
}
