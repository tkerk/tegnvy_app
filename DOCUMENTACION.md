# Tegnvy - Sistema de Monitoreo Marítimo para Wear OS

## 📋 Descripción General

Tegnvy es una aplicación completa de monitoreo marítimo diseñada para pescadores y tripulantes de embarcaciones pequeñas. Consta de dos módulos principales:

### 🎯 Módulos

1. **Módulo App (Smartwatch - Wear OS)**
   - Aplicación principal que corre en el smartwatch
   - Recopila datos de sensores en tiempo real
   - Envía datos al dispositivo móvil mediante nodos
   - Interfaz optimizada para pantallas circulares grandes

2. **Módulo Celular (Teléfono Móvil - Android)**
   - Recibe y muestra datos del smartwatch
   - Presenta resúmenes diarios y semanales
   - Interfaz maritima minimalista

## 🔧 Funcionalidades Implementadas

### Módulo Smartwatch (App)

#### Conexión por Nodos
- **MainActivity.kt**: Gestión completa de conexión Wearable
  - `inicializarClientesWearable()`: Inicializa MessageClient, DataClient y CapabilityClient
  - `buscarNodosConectados()`: Busca dispositivos móviles conectados
  - `enviarMensajeConexion()`: Envía mensaje de confirmación de conexión
  - `enviarDatosSensores()`: Transmite datos de sensores al móvil

#### Sensores Monitoreados
1. **❤️ Frecuencia Cardíaca** (TYPE_HEART_RATE)
   - Monitoreo continuo de BPM
   - Importante para detectar estrés o emergencias

2. **⚓ Velocidad** (TYPE_ACCELEROMETER)
   - Convertida a nudos marítimos
   - Cálculo basado en acelerómetro

3. **🧭 Giroscopio** (TYPE_GYROSCOPE)
   - Rotación en grados por segundo
   - Útil para estabilidad de la embarcación

4. **🌡️ Barómetro** (TYPE_PRESSURE)
   - Presión atmosférica en hPa
   - Predicción de cambios climáticos

5. **💧 Humedad** (TYPE_RELATIVE_HUMIDITY)
   - Porcentaje de humedad relativa

6. **☀️ Luz** (TYPE_LIGHT)
   - Medición en lux
   - **Detección de inmersión en agua**: Alerta cuando la luz cae por debajo de 100 lux

#### Características de UI
- **Saludo personalizado** basado en hora del día
- **Pantalla principal** (PantallaPrincipalSensores.kt)
- **Tarjetas de sensores** con colores distintivos
- **Alerta de inmersión** automática
- **Estilo marítimo** con tonos azules oscuros (#001F3F, #0A2F5F)

#### Métodos Override Implementados
```kotlin
override fun onPause() // Desregistra listeners y sensores
override fun onResume() // Registra listeners y sensores
override fun onDataChanged() // Recibe cambios de datos
override fun onMessageReceived() // Procesa mensajes del móvil
override fun onCapabilityChanged() // Detecta cambios en capacidades
override fun onSensorChanged() // Procesa lecturas de sensores
```

### Módulo Celular (Mobile)

#### Conexión por Nodos
- **MainActivity.kt**: Recepción y visualización de datos
  - Implementa los mismos listeners que el watch
  - `buscarNodosConectados()`: Conecta con el smartwatch
  - `procesarDatosSensores()`: Interpreta datos recibidos
  - `actualizarResumenes()`: Genera estadísticas

#### Visualización de Datos
1. **Tiempo Real**
   - Muestra todos los sensores en tarjetas individuales
   - Actualización instantánea al recibir datos
   - Colores consistentes con el watch

2. **Resúmenes**
   - **📊 Diario**: Promedio, máximo y mínimo de frecuencia cardíaca
   - **📈 Semanal**: Promedio de velocidad y días activos

#### Características de UI
- **Saludo personalizado** con nombre de usuario
- **Estado de conexión** visual (✓ Conectado / ✗ Sin conexión)
- **ScrollView** para ver todos los datos
- **Grid layout** para sensores secundarios
- **Tarjetas estilizadas** con gradientes marítimos

## 🎨 Paleta de Colores (Tema Marítimo)

- **Fondo Principal**: #001F3F (Azul marino oscuro)
- **Tarjetas**: #0A2F5F (Azul marino)
- **Bordes**: #1E5A8E (Azul acero)
- **Resúmenes**: #16213E (Azul medianoche)
- **Acentos**:
  - Rojo: #FF6B6B (Frecuencia cardíaca)
  - Turquesa: #4ECDC4 (Velocidad)
  - Amarillo: #FFD93D (Giroscopio)
  - Cyan: #95E1D3 (Barómetro)
  - Verde: #6BCB77 (Humedad)
  - Naranja: #FFA500 (Luz)

## 📱 Configuración para Emulador y Dispositivo Físico

### Para Emulador
1. Crear AVD con Wear OS Large Round, API 34
2. Usar `adb forward` para conectar emuladores:
   ```
   adb -d forward tcp:5601 tcp:5601
   ```
3. Ambos módulos detectarán conexión automáticamente

### Para Dispositivo Físico
1. Emparejar smartwatch con teléfono mediante Wear OS app
2. Habilitar "Depuración a través de Bluetooth"
3. La aplicación detectará nodos automáticamente
4. No requiere configuración adicional

## 🔐 Permisos Necesarios

### Smartwatch (app/AndroidManifest.xml)
```xml
<uses-permission android:name="android.permission.BODY_SENSORS" />
<uses-permission android:name="android.permission.ACTIVITY_RECOGNITION" />
<uses-permission android:name="android.permission.BLUETOOTH" />
<uses-permission android:name="android.permission.BLUETOOTH_ADMIN" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
```

### Celular (celular/AndroidManifest.xml)
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.BLUETOOTH" />
<uses-permission android:name="android.permission.BLUETOOTH_ADMIN" />
```

## 📂 Estructura de Archivos

### Módulo App (Smartwatch)
```
app/src/main/
├── java/.../presentation/
│   ├── MainActivity.kt (Gestión de conexión y sensores)
│   ├── PantallaPrincipalSensores.kt (UI principal)
│   └── OtraVentana.kt (Pantalla secundaria)
├── res/
│   ├── layout/
│   │   ├── activity_main.xml
│   │   └── pantalla_sensores.xml (UI optimizada para round)
│   └── drawable/
│       ├── sensor_card_background.xml
│       └── alert_background.xml
└── AndroidManifest.xml
```

### Módulo Celular
```
celular/src/main/
├── java/.../
│   └── MainActivity.kt (Recepción y visualización)
├── res/
│   ├── layout/
│   │   └── activity_main.xml (UI completa con scroll)
│   └── drawable/
│       ├── header_background.xml
│       ├── data_card_background.xml
│       └── summary_background.xml
└── AndroidManifest.xml
```

## 🚀 Cómo Usar

### Primera vez
1. Instalar ambas aplicaciones (watch y móvil)
2. Abrir aplicación en smartwatch
3. Conceder permisos de sensores
4. Aplicación buscará automáticamente el teléfono
5. Al conectarse, verás "✓ Reloj conectado" en el móvil

### Personalización
El nombre de usuario se puede configurar mediante SharedPreferences:
```kotlin
val preferencias = getSharedPreferences("TegnvyPrefs", Context.MODE_PRIVATE)
preferencias.edit().putString("nombre_usuario", "TuNombre").apply()
```

## 🌊 Características Marítimas Especiales

### Detección de Inmersión
- Monitorea sensor de luz continuamente
- Umbral: 100 lux
- Alerta visual cuando se detecta caída al agua
- Color cambia de verde (seguro) a rojo (alerta)

### Velocidad en Nudos
- Conversión automática de m/s² a nudos
- Factor de conversión: 1.94384
- Visualización en formato marítimo estándar

### Predicción de Clima
- Monitoreo de presión barométrica
- Base para futuras alertas meteorológicas
- Compatible con servicios externos de clima

## 🔄 Flujo de Datos

```
[Smartwatch]                    [Móvil]
    │                              │
    ├── Sensores                   │
    │   ├── FC                     │
    │   ├── Acelerómetro           │
    │   ├── Giroscopio             │
    │   ├── Barómetro              │
    │   ├── Luz                    │
    │   └── Humedad                │
    │                              │
    ├── MessageClient ────────────>├── onMessageReceived()
    │   (RUTA_DATOS_SENSORES)      │
    │                              ├── procesarDatosSensores()
    │                              ├── Actualizar UI
    │                              └── Generar resúmenes
    │                              │
    │<──────────── MessageClient ──┤
    │   (Alertas clima/config)     │
```

## 🛠️ Próximas Mejoras

1. **Alertas de Clima**
   - Integración con API meteorológica
   - Notificaciones push para mal tiempo

2. **Historial Completo**
   - Base de datos local (Room)
   - Gráficos de tendencias

3. **Modo Offline**
   - Almacenamiento cuando no hay conexión
   - Sincronización automática

4. **Exportación de Datos**
   - CSV para análisis externo
   - Compartir resúmenes por email

## 📝 Notas Técnicas

- **API Level**: 34 (Wear OS 4.0+)
- **Kotlin**: Todas las clases en español para mejor comprensión
- **Compatibilidad**: Emulador y dispositivo físico
- **Threading**: Uso de Coroutines para operaciones de red
- **Lifecycle-aware**: Manejo correcto de onPause/onResume

---

**Desarrollado para pescadores y tripulantes de embarcaciones marítimas** 🎣⚓🌊
