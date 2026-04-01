# App Android — UNG Pasantías
## Guía de Compilación con Android Studio

---

## REQUISITOS PREVIOS

Antes de compilar, necesitás instalar en tu PC:

1. **Android Studio** (última versión)
   https://developer.android.com/studio

2. **JDK 17** o superior
   Viene incluido con Android Studio

3. En Android Studio, abrir **SDK Manager** y descargar:
   - Android SDK Platform 34 (Android 14)
   - Android SDK Build-Tools 34

---

## PASO 1 — Abrir el proyecto

1. Descomprimí la carpeta `android_app/` de este ZIP
2. Abrí Android Studio
3. Seleccioná **File → Open**
4. Navegá hasta la carpeta `android_app/` y hacé clic en **OK**
5. Esperá que Gradle sincronice (puede tardar 2-5 minutos la primera vez)
6. Si pide instalar dependencias, aceptá todo

---

## PASO 2 — Agregar al build.gradle (repositories)

Si aparece error con `com.github.PhilJay:MPAndroidChart`, abrí el archivo
`settings.gradle` y reemplazá `dependencyResolutionManagement` con esto:

```gradle
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```

---

## PASO 3 — Compilar el APK

### Opción A: APK de debug (para probar)
1. En el menú superior: **Build → Build Bundle(s)/APK(s) → Build APK(s)**
2. Esperá la compilación (1-3 minutos)
3. Hacé clic en **locate** cuando aparezca el aviso
4. El APK estará en: `app/build/outputs/apk/debug/app-debug.apk`

### Opción B: APK de release (para distribuir)
1. **Build → Generate Signed Bundle/APK**
2. Seleccioná **APK**
3. Creá o usá un keystore existente
4. Completá los datos y compilá

---

## PASO 4 — Instalar en el celular

### Por USB:
1. En el celular: **Ajustes → Opciones de desarrollador → Depuración USB** (activar)
2. Conectá el celular por USB
3. En Android Studio, seleccioná el dispositivo en la barra superior
4. Clic en ▶ **Run**

### Por archivo APK:
1. Copiá `app-debug.apk` al celular
2. En el celular: **Ajustes → Seguridad → Fuentes desconocidas** (activar)
3. Abrí el archivo APK y seguí los pasos de instalación

---

## PASO 5 — Configurar y usar la app

### En la PC (servidor):
```bash
python app_movil.py
```
Anotá la IP que aparece en la consola, ej: `http://192.168.1.5:5000`

### En el celular:
1. Abrí **UNG Pasantías**
2. En el campo **"Dirección del servidor"** ingresá: `192.168.1.5:5000`
3. Ingresá tu cédula y contraseña
4. ¡Listo!

---

## FUNCIONAMIENTO OFFLINE / ONLINE

| Función              | Sin WiFi | Con WiFi institucional |
|----------------------|----------|------------------------|
| Ver horas y progreso | ✔ (datos guardados) | ✔ (sincronizado) |
| Ver historial        | ✗        | ✔                      |
| Escanear QR          | ✗        | ✔                      |
| Cambiar contraseña   | ✗        | ✔                      |
| Cambiar email        | ✗        | ✔                      |

Los datos del dashboard se guardan automáticamente en el celular
la última vez que tuviste conexión. Así podés consultarlos offline.

El escaneo QR **siempre requiere** estar en la red institucional.
El servidor verifica la IP del celular al momento del escaneo.

---

## CÓMO FUNCIONA EL ESCANEO QR

1. El admin crea un evento QR en el panel de escritorio
2. El QR aparece en pantalla (proyectable o imprimible)
3. En la app → pestaña **"Escanear QR"** → botón **ESCANEAR CON CÁMARA**
4. Apuntás la cámara al QR en pantalla
5. La app lee el token automáticamente y lo envía al servidor
6. El servidor verifica:
   - Que el token sea válido y no haya expirado
   - Que el celular esté en la red institucional configurada
   - Que el alumno no haya escaneado ese evento antes
7. Si todo está bien → horas acreditadas automáticamente ✔

---

## ESTRUCTURA DEL PROYECTO

```
android_app/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/py/edu/nihongakko/pasantias/
│   │   │   ├── api/
│   │   │   │   ├── ApiService.java       ← Endpoints REST
│   │   │   │   ├── ApiModels.java        ← Modelos de datos
│   │   │   │   └── RetrofitClient.java   ← HTTP client
│   │   │   ├── ui/
│   │   │   │   ├── LoginActivity.java    ← Pantalla de login
│   │   │   │   ├── MainActivity.java     ← Navegación principal
│   │   │   │   ├── DashboardFragment.java← Progreso de horas
│   │   │   │   ├── QrScanFragment.java   ← Escaneo QR + red
│   │   │   │   ├── HistorialFragment.java← Historial de registros
│   │   │   │   ├── PerfilFragment.java   ← Perfil y contraseña
│   │   │   │   └── ServerConfigActivity.java
│   │   │   └── util/
│   │   │       ├── SessionManager.java   ← Token y offline data
│   │   │       └── NetworkUtils.java     ← Conectividad y WiFi IP
│   │   └── res/
│   │       ├── layout/                   ← Pantallas XML
│   │       ├── values/                   ← Colores, strings, temas
│   │       └── menu/                     ← Menú bottom navigation
│   └── build.gradle                      ← Dependencias
└── settings.gradle
```

---

## API REST (endpoints en app_movil.py)

| Método | Endpoint               | Descripción              |
|--------|------------------------|--------------------------|
| POST   | /api/v1/login          | Iniciar sesión           |
| POST   | /api/v1/logout         | Cerrar sesión            |
| GET    | /api/v1/ping           | Verificar servidor       |
| GET    | /api/v1/dashboard      | Resumen de horas         |
| GET    | /api/v1/historial      | Lista de registros       |
| POST   | /api/v1/qr/scan        | Escanear QR              |
| GET    | /api/v1/perfil         | Datos del perfil         |
| POST   | /api/v1/perfil/password| Cambiar contraseña       |
| POST   | /api/v1/perfil/email   | Cambiar correo           |

Autenticación: header `X-Auth-Token: <token>` en todas las requests.

---

## SOLUCIÓN DE PROBLEMAS

**"No se pudo conectar al servidor"**
→ Verificá que `python app_movil.py` esté corriendo en la PC
→ Verificá que el celular y la PC estén en la misma red WiFi
→ Verificá que el firewall de Windows no bloquee el puerto 5000
→ Intentá abrir `http://192.168.X.X:5000` en el navegador del celular primero

**"El QR no se escanea"**
→ Asegurate de tener el permiso de cámara activado para la app
→ Probá en un lugar con buena iluminación
→ Si el QR es muy chico en pantalla, acercate más

**"Red institucional no permitida"**
→ Verificá que el celular esté conectado a la WiFi correcta
→ En el panel admin, revisá qué prefijo de red tiene configurado el evento QR
→ El botón "Detectar mi red" en el formulario del evento QR muestra la IP correcta

---

Universidad Nihon Gakko — Sistema de Gestión de Pasantías v1.0
