package com.example.tegnvy.presentation

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.*
import com.example.tegnvy.R

class PantallaVinculacionWatch : ComponentActivity(),
    DataClient.OnDataChangedListener,
    MessageClient.OnMessageReceivedListener,
    CapabilityClient.OnCapabilityChangedListener {
    
    private lateinit var btnBuscar: Button
    private lateinit var btnVincular: Button
    private lateinit var btnDesconectar: Button
    private lateinit var btnContinuar: Button
    private lateinit var tvEstado: TextView
    private lateinit var tvDispositivos: TextView
    
    private var clienteMensajes: MessageClient? = null
    private var clienteDatos: DataClient? = null
    private var clienteCapacidad: CapabilityClient? = null
    private var clienteNodos: NodeClient? = null
    
    private var nodosDisponibles = mutableListOf<Node>()
    private var nodoConectado: String? = null
    
    private val PERMISOS_NECESARIOS = arrayOf(
        Manifest.permission.BODY_SENSORS,
        Manifest.permission.ACTIVITY_RECOGNITION
    )
    
    companion object {
        private const val TAG = "VinculacionWatch"
        private const val RUTA_VINCULACION = "/vinculacion"
        private const val CODIGO_PERMISOS = 1001
        private const val CLAVE_NODO_CONECTADO = "nodo_conectado"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.pantalla_vinculacion_watch)
        
        inicializarVistas()
        inicializarClientesWearable()
        verificarPermisos()
        configurarBotones()
        verificarConexionGuardada()
    }
    
    private fun inicializarVistas() {
        btnBuscar = findViewById(R.id.btn_buscar_watch)
        btnVincular = findViewById(R.id.btn_vincular_watch)
        btnDesconectar = findViewById(R.id.btn_desconectar_watch)
        btnContinuar = findViewById(R.id.btn_continuar_watch)
        tvEstado = findViewById(R.id.tv_estado_watch)
        tvDispositivos = findViewById(R.id.tv_dispositivos_watch)
        
        btnContinuar.visibility = Button.GONE
        actualizarEstadoUI(false)
    }
    
    private fun inicializarClientesWearable() {
        try {
            clienteMensajes = Wearable.getMessageClient(this)
            clienteDatos = Wearable.getDataClient(this)
            clienteCapacidad = Wearable.getCapabilityClient(this)
            clienteNodos = Wearable.getNodeClient(this)
            Log.d(TAG, "Clientes inicializados")
        } catch (e: Exception) {
            Log.e(TAG, "Error al inicializar", e)
        }
    }
    
    private fun verificarPermisos() {
        if (!PERMISOS_NECESARIOS.all { 
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED 
        }) {
            ActivityCompat.requestPermissions(this, PERMISOS_NECESARIOS, CODIGO_PERMISOS)
        }
    }
    
    private fun configurarBotones() {
        btnBuscar.setOnClickListener {
            buscarTelefonos()
        }
        
        btnVincular.setOnClickListener {
            vincularTelefono()
        }
        
        btnDesconectar.setOnClickListener {
            desconectar()
        }
        
        btnContinuar.setOnClickListener {
            irAPantallaPrincipal()
        }
    }
    
    private fun verificarConexionGuardada() {
        val preferencias = getSharedPreferences("TegnvyPrefs", Context.MODE_PRIVATE)
        nodoConectado = preferencias.getString(CLAVE_NODO_CONECTADO, null)
        
        if (nodoConectado != null) {
            tvEstado.text = "Verificando..."
            verificarNodoExistente()
        } else {
            tvEstado.text = "Sin conexión"
        }
    }
    
    private fun buscarTelefonos() {
        btnBuscar.isEnabled = false
        tvEstado.text = "Buscando..."
        tvDispositivos.text = ""
        nodosDisponibles.clear()
        
        val contexto = this
        
        Thread {
            try {
                val tarea = clienteNodos?.connectedNodes
                val nodos = if (tarea != null) Tasks.await(tarea) else null
                
                runOnUiThread {
                    if (nodos != null && nodos.isNotEmpty()) {
                        nodosDisponibles.addAll(nodos)
                        
                        val texto = StringBuilder()
                        texto.append("Encontrados:\n\n")
                        nodos.forEachIndexed { index, nodo ->
                            texto.append("${index + 1}. ${nodo.displayName}\n")
                        }
                        
                        tvDispositivos.text = texto.toString()
                        tvEstado.text = "${nodos.size} teléfono(s)"
                        btnVincular.isEnabled = true
                        
                        Toast.makeText(contexto, "${nodos.size} encontrado(s)", Toast.LENGTH_SHORT).show()
                    } else {
                        tvEstado.text = "No encontrados"
                        tvDispositivos.text = "Verifica:\n• Bluetooth ON\n• Wear OS app"
                        btnVincular.isEnabled = false
                        Toast.makeText(contexto, "Sin dispositivos", Toast.LENGTH_SHORT).show()
                    }
                    btnBuscar.isEnabled = true
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error", e)
                runOnUiThread {
                    tvEstado.text = "Error"
                    btnBuscar.isEnabled = true
                }
            }
        }.start()
    }
    
    private fun vincularTelefono() {
        if (nodosDisponibles.isEmpty()) {
            Toast.makeText(this, "Busca primero", Toast.LENGTH_SHORT).show()
            return
        }
        
        btnVincular.isEnabled = false
        tvEstado.text = "Vinculando..."
        
        val nodo = nodosDisponibles[0]
        nodoConectado = nodo.id
        
        val contexto = this
        
        Thread {
            try {
                val mensaje = "VINCULAR:watch".toByteArray()
                val tarea = clienteMensajes?.sendMessage(nodo.id, RUTA_VINCULACION, mensaje)
                if (tarea != null) {
                    Tasks.await(tarea)
                }
                
                val preferencias = getSharedPreferences("TegnvyPrefs", Context.MODE_PRIVATE)
                preferencias.edit().putString(CLAVE_NODO_CONECTADO, nodo.id).apply()
                
                runOnUiThread {
                    actualizarEstadoUI(true)
                    tvEstado.text = "✓ Conectado"
                    Toast.makeText(contexto, "Vinculado", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error", e)
                runOnUiThread {
                    tvEstado.text = "Error vincular"
                    btnVincular.isEnabled = true
                }
            }
        }.start()
    }
    
    private fun desconectar() {
        nodoConectado?.let { nodo ->
            Thread {
                try {
                    val mensaje = "DESCONECTAR".toByteArray()
                    val tarea = clienteMensajes?.sendMessage(nodo, RUTA_VINCULACION, mensaje)
                    if (tarea != null) {
                        Tasks.await(tarea)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error", e)
                }
            }.start()
        }
        
        val preferencias = getSharedPreferences("TegnvyPrefs", Context.MODE_PRIVATE)
        preferencias.edit().remove(CLAVE_NODO_CONECTADO).apply()
        
        nodoConectado = null
        nodosDisponibles.clear()
        
        actualizarEstadoUI(false)
        tvEstado.text = "Desconectado"
        tvDispositivos.text = ""
        
        Toast.makeText(this, "Desconectado", Toast.LENGTH_SHORT).show()
    }
    
    private fun verificarNodoExistente() {
        val contexto = this
        
        Thread {
            try {
                val tarea = clienteNodos?.connectedNodes
                val nodos = if (tarea != null) Tasks.await(tarea) else null
                val existe = nodos?.any { it.id == nodoConectado } ?: false
                
                runOnUiThread {
                    if (existe) {
                        actualizarEstadoUI(true)
                        tvEstado.text = "✓ Conectado"
                        Toast.makeText(contexto, "Ya vinculado", Toast.LENGTH_SHORT).show()
                    } else {
                        desconectar()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error", e)
                runOnUiThread {
                    tvEstado.text = "Error verificar"
                }
            }
        }.start()
    }
    
    private fun actualizarEstadoUI(conectado: Boolean) {
        if (conectado) {
            btnVincular.isEnabled = false
            btnBuscar.isEnabled = false
            btnDesconectar.isEnabled = true
            btnContinuar.visibility = Button.VISIBLE
        } else {
            btnVincular.isEnabled = false
            btnBuscar.isEnabled = true
            btnDesconectar.isEnabled = false
            btnContinuar.visibility = Button.GONE
        }
    }
    
    private fun irAPantallaPrincipal() {
        val intent = Intent(this, PantallaPrincipalSensores::class.java)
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
        } catch (e: Exception) {
            Log.e(TAG, "Error onResume", e)
        }
    }

    override fun onPause() {
        super.onPause()
        try {
            Wearable.getDataClient(this).removeListener(this)
            Wearable.getMessageClient(this).removeListener(this)
            Wearable.getCapabilityClient(this).removeListener(this)
        } catch (e: Exception) {
            Log.e(TAG, "Error onPause", e)
        }
    }
    
    override fun onDataChanged(dataEvents: DataEventBuffer) {}
    
    override fun onMessageReceived(messageEvent: MessageEvent) {
        Log.d(TAG, "Mensaje: ${messageEvent.path}")
    }
    
    override fun onCapabilityChanged(capabilityInfo: CapabilityInfo) {}
}
