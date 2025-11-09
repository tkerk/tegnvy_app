# 🚀 GUÍA RÁPIDA DE COMPILACIÓN Y EJECUCIÓN

## ⚡ Compilación Rápida

### Opción 1: Android Studio (Recomendado)

1. **Abrir el proyecto** en Android Studio
2. **Sync Gradle** (Build → Make Project)
3. **Compilar módulos**:
   - Para Watch: Run → Edit Configurations → Seleccionar módulo 'app'
   - Para Phone: Run → Edit Configurations → Seleccionar módulo 'celular'

### Opción 2: Línea de Comandos

```bash
# Navegar al directorio del proyecto
cd C:\Users\thiramk\AndroidStudioProjects\Tegnvy

# Compilar módulo Smartwatch
gradlew :app:assembleDebug

# Compilar módulo Celular
gradlew :celular:assembleDebug

# Compilar todo
gradlew assembleDebug
```

---

## 📱 Instalación en Dispositivos

### Emulador Watch + Emulador Phone

#### Paso 1: Crear Emuladores
```
AVD Manager → Create Virtual Device
- Watch: Wear OS Large Round, API 34
- Phone: Pixel 6, API 34
```

#### Paso 2: Iniciar Emuladores
```
Iniciar ambos emuladores desde AVD Manager
```

#### Paso 3: Configurar Port Forwarding
```bash
# Listar dispositivos
adb devices

# Forward (ejecutar en terminal)
adb -d forward tcp:5601 tcp:5601
```

#### Paso 4: Instalar Apps
```bash
# Instalar en Watch
gradlew :app:installDebug

# Instalar en Phone
gradlew :celular:installDebug
```

#### Paso 5: Ejecutar
1. Abrir app en Watch primero
2. Conceder permisos de sensores
3. Abrir app en Phone
4. Verificar conexión (debe mostrar "✓ Reloj conectado")

---

### Dispositivo Físico Watch + Phone

#### Paso 1: Habilitar Depuración
**En el Watch**:
1. Settings → About → Tap "Build number" 7 veces
2. Settings → Developer options → ADB debugging → ON
3. Settings → Developer options → Debug over Bluetooth → ON

**En el Phone**:
1. Settings → About → Tap "Build number" 7 veces
2. Settings → Developer options → USB debugging → ON

#### Paso 2: Emparejar Dispositivos
1. Instalar **Wear OS app** en el teléfono
2. Emparejar el smartwatch con el teléfono
3. Verificar emparejamiento

#### Paso 3: Conectar vía ADB
```bash
# Para Watch (vía Bluetooth)
adb forward tcp:4444 localabstract:/adb-hub
adb connect 127.0.0.1:4444

# Para Phone (vía USB)
# Conectar cable USB y aceptar permiso en el teléfono
adb devices
```

#### Paso 4: Instalar Apps
```bash
# Verificar dispositivos conectados
adb devices

# Instalar en Watch específico
adb -s <WATCH_SERIAL> install app/build/outputs/apk/debug/app-debug.apk

# Instalar en Phone específico
adb -s <PHONE_SERIAL> install celular/build/outputs/apk/debug/celular-debug.apk
```

O desde Android Studio:
1. Run → Select Device → Elegir Watch
2. Run 'app'
3. Run → Select Device → Elegir Phone
4. Run 'celular'

#### Paso 5: Configurar Permisos
**En el Watch**:
1. Abrir Tegnvy
2. Permitir "Sensores corporales"
3. Permitir "Reconocimiento de actividad"

**En el Phone**:
1. Abrir Tegnvy
2. Permisos se otorgan automáticamente

---

## 🔍 Verificación de Conexión

### Ver Logs en Tiempo Real

```bash
# Watch logs
adb -s <WATCH_SERIAL> logcat | findstr "MainActivity_Watch"

# Phone logs
adb -s <PHONE_SERIAL> logcat | findstr "MainActivity_Celular"

# Ver todos los logs de Tegnvy
adb logcat | findstr "Tegnvy"
```

### Mensajes Esperados

**En Watch**:
```
D/MainActivity_Watch: Clientes Wearable inicializados correctamente
D/MainActivity_Watch: Nombre de usuario: Marinero
D/MainActivity_Watch: Nodo conectado encontrado: <NODE_ID>
D/MainActivity_Watch: Mensaje de conexión enviado
D/MainActivity_Watch: Datos enviados - FC: 72.0
```

**En Phone**:
```
D/MainActivity_Celular: Clientes Wearable inicializados
D/MainActivity_Celular: Nodo conectado encontrado: <NODE_ID>
D/MainActivity_Celular: Mensaje recibido: /datos_sensores
D/MainActivity_Celular: Mensaje de conexión: CONECTADO:Marinero
```

---

## 🐛 Solución de Problemas Comunes

### Error: "No se encontraron nodos conectados"

**Emulador → Emulador**:
```bash
# Ejecutar nuevamente el port forward
adb -d forward tcp:5601 tcp:5601
adb -e forward tcp:5601 tcp:5601
```

**Físico → Físico**:
1. Verificar emparejamiento en Wear OS app
2. Verificar Bluetooth activado en ambos
3. Reiniciar Bluetooth
4. Reiniciar ambas aplicaciones

### Error: "Gradle sync failed"

```bash
# Limpiar proyecto
gradlew clean

# Invalidar cachés
# En Android Studio: File → Invalidate Caches → Invalidate and Restart
```

### Error: "Permisos denegados"

**Watch**:
```bash
# Forzar permisos vía ADB
adb -s <WATCH_SERIAL> shell pm grant com.example.tegnvy android.permission.BODY_SENSORS
adb -s <WATCH_SERIAL> shell pm grant com.example.tegnvy android.permission.ACTIVITY_RECOGNITION
```

**Phone**:
```bash
adb -s <PHONE_SERIAL> shell pm grant com.example.tegnvy android.permission.INTERNET
```

### No aparecen datos de sensores

1. **Verificar sensores disponibles**:
```bash
adb -s <WATCH_SERIAL> shell dumpsys sensorservice
```

2. **En emulador**: Los sensores pueden no estar simulados
   - Usar Extended Controls → Virtual Sensors
   - Activar "Heart Rate"
   - Modificar valores manualmente

3. **Forzar lectura de sensores**:
   - Mover el emulador/dispositivo
   - En emulador: Extended Controls → Accelerometer

---

## 📊 Verificar Funcionamiento

### Checklist de Pruebas

✅ **Watch**:
- [ ] App abre correctamente
- [ ] Muestra saludo personalizado
- [ ] Solicita permisos de sensores
- [ ] Muestra hora actual
- [ ] Tarjetas de sensores visibles
- [ ] Valores de sensores actualizándose
- [ ] Scroll funciona correctamente

✅ **Phone**:
- [ ] App abre correctamente
- [ ] Muestra saludo personalizado
- [ ] Estado de conexión: "✓ Reloj conectado"
- [ ] Datos en tiempo real actualizándose
- [ ] Resumen diario muestra estadísticas
- [ ] Scroll funciona correctamente

✅ **Conexión**:
- [ ] Watch encuentra el Phone
- [ ] Phone encuentra el Watch
- [ ] Mensajes se transmiten correctamente
- [ ] Datos aparecen en tiempo real
- [ ] Logs muestran comunicación exitosa

---

## 🎯 Prueba Rápida de 5 Minutos

```bash
# 1. Compilar e instalar
gradlew assembleDebug
gradlew :app:installDebug
gradlew :celular:installDebug

# 2. Configurar port forward (solo emuladores)
adb -d forward tcp:5601 tcp:5601

# 3. Verificar logs
adb logcat | findstr "MainActivity"

# 4. Abrir apps
# - Abrir Tegnvy en Watch
# - Conceder permisos
# - Abrir Tegnvy en Phone
# - Verificar "✓ Reloj conectado"

# 5. Verificar datos
# - Mover emulador/watch
# - Ver valores actualizándose
# - Revisar resúmenes
```

---

## 📞 Comandos Útiles ADB

```bash
# Listar dispositivos
adb devices

# Instalar APK
adb -s <SERIAL> install <PATH_TO_APK>

# Desinstalar app
adb -s <SERIAL> uninstall com.example.tegnvy

# Limpiar datos de app
adb -s <SERIAL> shell pm clear com.example.tegnvy

# Ver logs
adb -s <SERIAL> logcat

# Tomar screenshot
adb -s <SERIAL> shell screencap /sdcard/screen.png
adb -s <SERIAL> pull /sdcard/screen.png

# Reiniciar app
adb -s <SERIAL> shell am force-stop com.example.tegnvy
adb -s <SERIAL> shell monkey -p com.example.tegnvy 1
```

---

## ✨ Todo Listo!

Ahora tienes una aplicación completa de monitoreo marítimo funcionando en tu smartwatch y teléfono.

**¡Disfruta navegando con Tegnvy!** 🌊⚓
