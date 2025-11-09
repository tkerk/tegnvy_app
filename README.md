# 🌊 Tegnvy - Aplicación Marítima para Wear OS

## Resumen Rápido

Aplicación profesional de monitoreo marítimo para smartwatches Wear OS y dispositivos Android. Diseñada específicamente para pescadores y tripulantes de embarcaciones pequeñas.

## ✨ Características Principales

### Smartwatch
- ❤️ Monitoreo de frecuencia cardíaca
- ⚓ Velocidad en nudos marítimos
- 🧭 Giroscopio para estabilidad
- 🌡️ Barómetro para predicción de clima
- 💧 Humedad relativa
- ☀️ Sensor de luz con detección de inmersión
- 🔗 Conexión automática por nodos con el teléfono

### Teléfono
- 📡 Visualización en tiempo real de todos los sensores
- 📊 Resumen diario de actividad
- 📈 Resumen semanal de estadísticas
- 🎨 Interfaz marítima minimalista
- ✓ Indicador de estado de conexión

## 🚀 Instalación

1. **Compilar el proyecto** en Android Studio
2. **Instalar en el smartwatch**:
   ```bash
   ./gradlew :app:installDebug
   ```
3. **Instalar en el teléfono**:
   ```bash
   ./gradlew :celular:installDebug
   ```

## 📱 Uso

### Primera Configuración

1. **En el Smartwatch**:
   - Abrir la aplicación Tegnvy
   - Conceder permisos de sensores corporales
   - La aplicación buscará automáticamente el teléfono

2. **En el Teléfono**:
   - Abrir la aplicación Tegnvy
   - Verificar estado de conexión (debe mostrar "✓ Reloj conectado")
   - Los datos comenzarán a aparecer automáticamente

### Personalizar Nombre de Usuario

Para cambiar el nombre que aparece en el saludo, modifica las SharedPreferences:

```kotlin
// En cualquiera de los dos módulos
val preferencias = getSharedPreferences("TegnvyPrefs", Context.MODE_PRIVATE)
preferencias.edit().putString("nombre_usuario", "Capitán Juan").apply()
```

## 🔌 Conexión Emulador ↔ Emulador

Si usas emuladores para pruebas:

```bash
# Terminal 1 - Listar dispositivos
adb devices

# Terminal 2 - Forward del watch al teléfono
adb -d forward tcp:5601 tcp:5601
```

## 🎨 Diseño Marítimo

La aplicación utiliza una paleta de colores inspirada en el mar:
- **Azul marino oscuro** (#001F3F) - Fondo principal
- **Azul marino** (#0A2F5F) - Tarjetas de datos
- **Turquesa** (#4ECDC4) - Velocidad
- **Rojo coral** (#FF6B6B) - Frecuencia cardíaca
- **Verde agua** (#6BCB77) - Humedad

## 🆘 Detección de Emergencias

### Alerta de Inmersión
La aplicación detecta automáticamente cuando alguien cae al agua:
- Monitorea el sensor de luz constantemente
- Si la luz cae por debajo de **100 lux**, activa alerta
- Cambia el estado visual de verde a rojo
- Mensaje: "⚠️ ALERTA: Posible inmersión detectada"

## 📊 Datos Monitoreados

| Sensor | Unidad | Descripción |
|--------|--------|-------------|
| Frecuencia Cardíaca | BPM | Latidos por minuto |
| Velocidad | Nudos | Velocidad marítima |
| Giroscopio | °/s | Rotación en grados por segundo |
| Barómetro | hPa | Presión atmosférica |
| Humedad | % | Humedad relativa |
| Luz | lux | Iluminación ambiental |

## 🔧 Requisitos del Sistema

- **Smartwatch**: Wear OS 4.0+ (API 34)
- **Teléfono**: Android 14+ (API 34)
- **Sensores requeridos**:
  - Monitor de frecuencia cardíaca
  - Acelerómetro
  - Giroscopio
  - Barómetro
  - Sensor de luz
  - Sensor de humedad (opcional)

## 📁 Estructura del Proyecto

```
Tegnvy/
├── app/                    # Módulo Smartwatch
│   ├── MainActivity.kt     # Gestión de conexión
│   └── PantallaPrincipalSensores.kt
├── celular/                # Módulo Teléfono
│   └── MainActivity.kt     # Recepción de datos
└── DOCUMENTACION.md        # Documentación técnica completa
```

## 🐛 Solución de Problemas

### No se conecta el reloj
1. Verificar que ambas apps estén instaladas
2. Verificar emparejamiento Bluetooth
3. Reiniciar ambas aplicaciones
4. Verificar permisos de Bluetooth

### No aparecen datos
1. Verificar permisos de sensores en el watch
2. Comprobar que los sensores estén disponibles
3. Ver logs con: `adb logcat | grep "MainActivity"`

### Alerta de inmersión falsa
- Ajustar el umbral de luz en `PantallaPrincipalSensores.kt`:
  ```kotlin
  private const val UMBRAL_LUZ_AGUA = 100f // Modificar este valor
  ```

## 👨‍💻 Desarrollo

### Arquitectura
- **Patrón**: Activity-based con sensores
- **Comunicación**: Google Wearable MessageClient
- **Threading**: Kotlin Coroutines
- **UI**: XML layouts con Material Design

### Logs Útiles
```bash
# Watch logs
adb -s <watch_device> logcat | grep "MainActivity_Watch"

# Phone logs
adb -s <phone_device> logcat | grep "MainActivity_Celular"
```

## 📄 Licencia

Proyecto educativo para monitoreo marítimo.

## 🙏 Créditos

Desarrollado para pescadores y tripulantes de embarcaciones marítimas.

---

**¡Buena suerte en el mar!** 🎣⚓🌊
