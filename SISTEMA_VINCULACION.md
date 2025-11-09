# Sistema de Vinculación Tegnvy

## Descripción General

El sistema de vinculación permite conectar el smartwatch (emulador o dispositivo físico) con el teléfono celular a través de nodos de la API Wearable de Google.

## Componentes

### Módulo Smartwatch (app)

**PantallaVinculacionWatch.kt**
- Pantalla inicial cuando no hay conexión guardada
- Busca teléfonos disponibles usando `NodeClient.connectedNodes`
- Vincula con el teléfono seleccionado
- Guarda la conexión en SharedPreferences
- Permite desconectar dispositivos

### Módulo Celular (celular)

**PantallaVinculacion.kt**
- Pantalla de configuración de vinculación para el teléfono
- Busca smartwatches disponibles
- Establece conexión bidireccional
- Verifica conexiones guardadas al reiniciar

## Flujo de Vinculación

### 1. Primera Ejecución - Smartwatch

1. Usuario inicia la app en el smartwatch
2. MainActivity verifica si hay `nodo_conectado` en SharedPreferences
3. Si no existe, redirige a `PantallaVinculacionWatch`
4. Usuario presiona "Buscar" para encontrar teléfonos
5. Usuario presiona "Vincular" para conectar
6. Se envía mensaje `VINCULAR:watch` al teléfono
7. Se guarda el ID del nodo en SharedPreferences
8. Botón "Continuar" aparece para ir a PantallaPrincipalSensores

### 2. Primera Ejecución - Teléfono

1. Usuario inicia la app en el teléfono
2. MainActivity verifica si hay `nodo_conectado` en SharedPreferences
3. Si no existe, redirige a `PantallaVinculacion`
4. Usuario presiona "Buscar Dispositivo" para encontrar watches
5. Usuario presiona "Vincular" para conectar
6. Se envía mensaje `VINCULAR:celular` al watch
7. Se guarda el ID del nodo en SharedPreferences
8. Botón "Continuar" aparece para ir a MainActivity

### 3. Ejecuciones Posteriores

1. MainActivity verifica la conexión guardada
2. Si el nodo sigue conectado, continúa normalmente
3. Si el nodo no existe, redirige a pantalla de vinculación

## Conexión Emulador - Teléfono

Para conectar un emulador de Wear OS con un teléfono físico o emulador de Android:

### Opción 1: Emulador Watch → Teléfono Físico

```bash
# 1. Activar depuración USB en el teléfono
# 2. Conectar el teléfono a la PC
# 3. En Android Studio > Pair Devices Using Wi-Fi

# 4. Ejecutar forwarding:
adb -d forward tcp:5601 tcp:5601

# 5. Ejecutar en el emulador del watch:
adb -e forward tcp:5601 tcp:5601
```

### Opción 2: Dos Emuladores (Watch + Phone)

```bash
# 1. Iniciar emulador de teléfono
adb -s emulator-5554 forward tcp:5601 tcp:5601

# 2. Iniciar emulador de watch
adb -s emulator-5556 forward tcp:5601 tcp:5601
```

### Opción 3: Wear OS Companion App

1. Instalar "Wear OS" app en el teléfono
2. Habilitar modo desarrollador en ambos dispositivos
3. Emparejar dispositivos desde la app Wear OS
4. Los nodos se detectarán automáticamente

## Botones de Vinculación

### Pantalla Smartwatch

- **Buscar** (Azul #4ECDC4): Busca teléfonos conectados
- **Vincular** (Amarillo #FFD93D): Vincula con el primer teléfono encontrado
- **Desconectar** (Rojo #FF6B6B): Elimina la vinculación
- **Continuar** (Verde #6BCB77): Va a la pantalla principal (solo visible cuando está conectado)

### Pantalla Teléfono

- **Buscar Dispositivo** (Azul #4ECDC4): Busca smartwatches conectados
- **Vincular** (Amarillo #FFD93D): Vincula con el primer watch encontrado
- **Desconectar** (Rojo #FF6B6B): Elimina la vinculación
- **Continuar** (Verde #6BCB77): Va a la pantalla principal (solo visible cuando está conectado)

## Mensajes Wearable

### Ruta: `/vinculacion`

- `VINCULAR:watch` - Enviado por el watch al teléfono
- `VINCULAR:celular` - Enviado por el teléfono al watch
- `DESCONECTAR` - Enviado por cualquier dispositivo para terminar conexión

### Ruta: `/datos_sensores`

- Usada para enviar datos de sensores del watch al teléfono
- Formato JSON con valores de los 6 sensores

### Ruta: `/conexion`

- Mensajes de estado de conexión
- Heartbeat para verificar que la conexión sigue activa

## SharedPreferences

### Clave: `nodo_conectado`

- Almacena el ID del nodo conectado (ej: "emulator-5554")
- Se verifica al iniciar MainActivity
- Se elimina al desconectar

### Clave: `nombre_usuario`

- Nombre del usuario mostrado en la interfaz
- Valor por defecto: "Marinero"

## Solución de Problemas

### No se encuentran dispositivos

1. Verificar que ambos dispositivos tienen Bluetooth activado
2. Verificar que la app Wear OS está instalada y emparejada
3. Ejecutar `adb forward` para emuladores
4. Verificar permisos BLUETOOTH y BLUETOOTH_ADMIN

### Conexión se pierde

1. La app verifica conexiones guardadas en `onResume()`
2. Si el nodo no existe, redirige a vinculación
3. Usar botón "Desconectar" antes de cerrar dispositivos

### Emulador no detecta teléfono

1. Verificar que ambos emuladores estén ejecutándose
2. Ejecutar `adb devices` para ver dispositivos conectados
3. Repetir comandos `adb forward` en ambos dispositivos
4. Reiniciar ambos emuladores si es necesario

## Arquitectura Técnica

### API Utilizada

- `NodeClient`: Obtiene nodos conectados (`connectedNodes`)
- `MessageClient`: Envía mensajes entre dispositivos (`sendMessage`)
- `DataClient`: Sincroniza datos (listener `onDataChanged`)
- `CapabilityClient`: Detecta capacidades de dispositivos

### Métodos Principales

```kotlin
// Buscar nodos
val nodos = Tasks.await(clienteNodos?.connectedNodes)

// Enviar mensaje
val mensaje = "VINCULAR:watch".toByteArray()
val tarea = clienteMensajes?.sendMessage(nodo.id, "/vinculacion", mensaje)
Tasks.await(tarea)

// Guardar conexión
preferencias.edit().putString("nodo_conectado", nodo.id).apply()

// Verificar conexión
val nodoGuardado = preferencias.getString("nodo_conectado", null)
val existe = nodos?.any { it.id == nodoGuardado } ?: false
```

## Notas de Implementación

- Todas las operaciones de red se ejecutan en threads separados
- Se usa `Tasks.await()` para operaciones asíncronas
- Los listeners se registran en `onResume()` y se desregistran en `onPause()`
- La UI se actualiza en el thread principal usando `runOnUiThread()`
- Los errores se manejan con try-catch y se muestran en Logcat
