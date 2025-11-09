# Guía de Pruebas de Conexión Tegnvy

## ✅ Cambios Implementados

### **Módulo Celular (celular/)**

1. **Botón de Vinculación**
   - Agregado botón "⚙️ Configurar Vinculación" en `activity_main.xml`
   - Permite regresar a la pantalla de vinculación en cualquier momento

2. **Logs Mejorados**
   - Emoji indicators para mejor visibilidad:
     - ✅ Mensaje recibido
     - 📊 Procesando datos
     - 🔗 Mensaje de conexión
     - ⚠️ Advertencias
   - Muestra información detallada: ruta, nodo origen, datos

### **Módulo Watch (app/)**

1. **Búsqueda de Nodos Mejorada**
   - Prioriza el nodo guardado en SharedPreferences
   - Verifica que el nodo guardado siga conectado
   - Fallback al primer nodo disponible si el guardado no existe

2. **Logs Mejorados**
   - ✓ Nodo conectado encontrado
   - ⚠️ Advertencias cuando no hay nodo
   - 📤 Datos enviados con información completa
   - ❌ Errores con contexto

## 🧪 Pasos de Prueba

### **1. Verificar Emparejamiento**

En el teléfono físico:
```
Wear OS app → Debe mostrar el emulador conectado
```

En el emulador watch:
```
Settings → Connectivity → Bluetooth → Debe mostrar teléfono conectado
```

### **2. Verificar Logs del Watch**

En Android Studio, filtra por `MainActivity_Watch`:

```
Busca estos mensajes:
✓ Nodo guardado encontrado: [ID]
✓ Mensaje de conexión enviado a: [ID]
📤 Datos enviados - FC: [valor] a nodo: [ID]
```

**Si NO ves estos mensajes:**
- El watch no está enviando datos
- Verifica que los sensores estén activos en PantallaPrincipalSensores

### **3. Verificar Logs del Celular**

En Android Studio, filtra por `MainActivity_Celular`:

```
Busca estos mensajes:
✅ Mensaje recibido!
   Ruta: /datos_sensores
   Nodo origen: [ID]
   Datos: FC:[valor]
📊 Procesando datos de sensores: FC:[valor]
```

**Si NO ves estos mensajes:**
- El celular NO está recibiendo datos
- Continúa con las siguientes pruebas

### **4. Verificar IDs de Nodo**

**CRÍTICO:** Los IDs de nodo deben coincidir.

En el **watch**, busca:
```
MainActivity_Watch: ✓ Nodo conectado: [ID_A]
MainActivity_Watch: 📤 Datos enviados a nodo: [ID_A]
```

En el **celular**, busca:
```
MainActivity_Celular: ✅ Mensaje recibido!
                       Nodo origen: [ID_B]
```

**Si ID_A ≠ ID_B:**
- Hay un problema de emparejamiento
- Ve a la sección "Solución de Problemas"

### **5. Verificar Listeners**

En el **celular**, busca:
```
MainActivity_Celular: Listeners agregados
```

**Debe aparecer en `onResume()`**

Si ves:
```
MainActivity_Celular: Listeners removidos
```

Significa que la app está en segundo plano. Tráela al frente.

### **6. Probar Botón de Vinculación**

1. En la app del celular, presiona "⚙️ Configurar Vinculación"
2. Debe abrir PantallaVinculacion
3. Presiona "Buscar Dispositivo"
4. Debe mostrar el emulador watch
5. Presiona "Continuar" para regresar

## 🔧 Solución de Problemas

### **Problema: No se reciben datos en el celular**

**Causa 1: IDs de nodo no coinciden**

Solución:
1. En PantallaVinculacion (celular), presiona "Desconectar"
2. Presiona "Buscar Dispositivo"
3. Presiona "Vincular"
4. Verifica en logs que se guarde el ID correcto

**Causa 2: Listeners no activos**

Solución:
1. Cierra la app del celular completamente
2. Ábrela de nuevo
3. Verifica logs: "Listeners agregados"

**Causa 3: Watch no está enviando**

Solución:
1. En el watch, abre PantallaPrincipalSensores
2. Verifica que los valores de sensores cambien
3. Busca en logs: "📤 Datos enviados"

### **Problema: Watch envía pero celular no recibe**

**Diagnóstico con ADB:**

```powershell
# Ver todos los logs relacionados con mensajes
adb logcat | findstr "MessageEvent"

# Ver mensajes de ambos módulos
adb logcat | findstr "MainActivity_"
```

**Verificar rutas:**

Watch debe enviar a:
- `/datos_sensores` (para datos de sensores)
- `/conexion` (para mensajes de estado)

Celular debe escuchar las mismas rutas.

### **Problema: "Package has already queued 5 toasts"**

Esto es normal, significa que hay demasiados Toast. No afecta la funcionalidad.

## 📊 Comandos de Debug Útiles

### **Ver solo mensajes recibidos:**
```powershell
adb logcat | findstr "✅ Mensaje recibido"
```

### **Ver solo datos enviados:**
```powershell
adb logcat | findstr "📤 Datos enviados"
```

### **Ver conexión de nodos:**
```powershell
adb logcat | findstr "Nodo"
```

### **Limpiar logs y empezar de nuevo:**
```powershell
adb logcat -c
```

## ✅ Checklist de Verificación

Marca cada item cuando funcione:

- [ ] Wear OS app muestra emulador conectado
- [ ] Watch logs: "✓ Nodo conectado encontrado"
- [ ] Watch logs: "📤 Datos enviados"
- [ ] Celular logs: "✅ Mensaje recibido"
- [ ] Celular logs: "📊 Procesando datos"
- [ ] UI del celular muestra datos actualizándose
- [ ] Botón "⚙️ Configurar Vinculación" funciona
- [ ] PantallaVinculacion puede buscar y vincular
- [ ] IDs de nodo coinciden entre watch y celular

## 🎯 Resultado Esperado

**En el watch:**
- PantallaPrincipalSensores muestra valores cambiando
- Logs muestran "📤 Datos enviados" cada vez que cambia un sensor

**En el celular:**
- MainActivity muestra datos actualizándose en tiempo real
- Estado de conexión: "✓ CONECTADO:Marinero"
- Frecuencia cardíaca, velocidad, giroscopio, etc. se actualizan
- Logs muestran "✅ Mensaje recibido" constantemente

## 📝 Notas Importantes

1. **Emulador debe estar emparejado via Wear OS app**
   - No basta con que estén en la misma red
   - Deben estar emparejados formalmente

2. **Los sensores del emulador son simulados**
   - Puedes cambiar valores manualmente en el emulador
   - Ve a: `...` (More) → `Virtual sensors`

3. **La conexión puede tardar unos segundos**
   - Después de abrir las apps, espera 5-10 segundos
   - Los primeros mensajes pueden perderse

4. **Si todo falla, reinicia:**
   - Cierra ambas apps
   - Reinicia el emulador watch
   - Abre primero el celular, luego el watch
