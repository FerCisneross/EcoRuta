# EcoRuta

Aplicación Android de movilidad colaborativa enfocada en el transporte público de la Ciudad de México (Metro y Metrobús). Permite consultar la ocupación en tiempo real de estaciones, guardar rutas habituales, enviar y validar reportes comunitarios de incidentes, recibir alertas y trabajar con soporte **Offline-First**.

---

## Funcionalidades principales

- **Mapa interactivo y exploración de estaciones**
  - Visualización de estaciones de la CDMX sobre mapas con **osmdroid** (sin necesidad de API Key de mapas).
  - Indicadores de ocupación en cuatro niveles: **Vacío**, **Normal**, **Lleno** y **Muy lleno**.
  - Detalle por estación con **promedio histórico por franja horaria** y opción para **comparar salidas** alternativas.
  - Marcación de estaciones favoritas y detección de ubicación mediante GPS.
- **Mis rutas habituales y recomendación de salida**
  - Registro de trayectos frecuentes con estación origen/destino, días y horario de salida.
  - Recomendación inteligente del mejor horario para salir utilizando **Gemini** (opcional) con respaldo automático **100% local/offline** basado en reportes vigentes e historial.
- **Reportes colaborativos y alertas comunitarias**
  - Envío rápido de reportes de saturación e incidentes (retrasos, tren detenido, fallas, etc.) con fotografía opcional optimizada automáticamente.
  - Validación comunitaria de alertas vigentes y sincronización en tiempo real mediante **Cloud Firestore**.
- **Arquitectura Offline-First**
  - Persistencia local con **Room** y preferencias de usuario con **DataStore**.
  - Detección de conectividad y cola de sincronización automática en segundo plano con **WorkManager** cuando se recupera la conexión.
- **Notificaciones y personalización**
  - Alertas configurables en segundo plano (incidentes en ruta, saturación a tu hora habitual y resumen previo a salir).
  - Tema **Claro**, **Oscuro** o **Sistema** con identidad visual inspirada en la señalética de la CDMX.

---

## Tecnologías utilizadas

- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose + Material 3 + Navigation Compose
- **Persistencia local:** Room (KSP) y Jetpack DataStore Preferences
- **Backend / Nube:** Firebase Authentication y Cloud Firestore
- **Trabajo en segundo plano:** WorkManager
- **Mapas y ubicación:** osmdroid + Google Play Services Location
- **Imágenes:** Coil Compose
- **IA (opcional):** Google Generative AI SDK (Gemini)

---

## Estructura del proyecto

```text
app/src/main/java/com/example/ecoruta/
├── EcoRutaApplication.kt        # Inicialización de osmdroid, DI, Room y listeners
├── MainActivity.kt              # Navegación principal y tema
├── core/
│   ├── ai/                      # Asistente de recomendación de salida (Gemini + fallback local)
│   ├── data/                    # Repositorios (Estaciones, Reportes, Rutas)
│   ├── database/                # Base de datos Room, entidades y DAOs
│   ├── datastore/               # Preferencias de usuario (tema, alertas, sesión)
│   ├── di/                      # Contenedor manual de dependencias (AppContainer)
│   ├── location/                # Helpers de ubicación GPS
│   ├── media/                   # Compresión y manejo de fotos de reportes
│   ├── model/                   # Modelos de dominio y enums
│   ├── navigation/              # Rutas de navegación
│   ├── network/                 # Monitor de estado de red
│   └── notifications/           # Notificaciones locales y AlertasRutasWorker
├── feature/
│   ├── auth/                    # Autenticación y diálogo de inicio de sesión
│   ├── explore/                 # Mapa, detalle de estación y comparar salidas
│   ├── offline/                 # Banner sin conexión y SyncReportesWorker
│   ├── reporting/               # Envío de reportes y feed de alertas
│   ├── routes/                  # Gestión de rutas habituales
│   └── settings/                # Perfil, tema y preferencias de alertas
└── ui/
    ├── components/              # Componentes reutilizables (señalética, badges, imágenes)
    └── theme/                   # Colores, tipografía y tokens de tema
```

---

## Requisitos previos

- **Android Studio** reciente (compatible con AGP 9.x)
- **JDK 11+** (el proyecto compila con compatibilidad Java 11)
- **Android SDK:** `minSdk 26` (Android 8.0+) / `compileSdk 37` / `targetSdk 37`
- Una cuenta y proyecto de **Firebase** (plan gratuito Spark es suficiente)

---

## Configuración e instalación

### 1. Clonar el repositorio

```bash
git clone <URL_DEL_REPOSITORIO>
cd EcoRuta
```

### 2. Configurar Firebase (`google-services.json`)

Por seguridad, el archivo real `app/google-services.json` está excluido del repositorio mediante `.gitignore`.

1. Crea un proyecto en [Firebase Console](https://console.firebase.google.com/).
2. Registra una app Android con el paquete `com.example.ecoruta`.
3. Habilita **Cloud Firestore** (y opcionalmente **Authentication**).
4. Descarga tu archivo `google-services.json` y colócalo en:
   ```text
   app/google-services.json
   ```
   *(Puedes consultar la estructura esperada en `app/google-services.json.example`.)*

### 3. (Opcional) Configurar API Key de Gemini

La app funciona completamente sin configurar Gemini gracias a su motor de recomendaciones local. Si deseas habilitar las recomendaciones remotas con Gemini, agrega tu clave como `<meta-data>` dentro de `<application>` en `app/src/main/AndroidManifest.xml` (sin subirla al repositorio):

```xml
<meta-data
    android:name="com.example.ecoruta.GEMINI_API_KEY"
    android:value="TU_API_KEY_DE_GEMINI" />
```

### 4. Compilar y ejecutar

Abre el proyecto en **Android Studio**, espera la sincronización de Gradle y ejecuta el módulo `:app` en un emulador o dispositivo físico Android 8.0+.

O desde la terminal:

```bash
./gradlew :app:assembleDebug
```

---

## Permisos utilizados

- `INTERNET` y `ACCESS_NETWORK_STATE`: sincronización con Firestore y carga de mapas.
- `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`: ubicación del usuario en el mapa y cercanía a estaciones.
- `POST_NOTIFICATIONS`: envío de alertas de saturación e incidentes en Android 13+.

---

## Seguridad

- Nunca subas `app/google-services.json`, `local.properties`, archivos `.env`, keystores (`*.jks`, `*.keystore`) ni claves privadas al repositorio.
- Si despliegas en producción, restringe tu API Key de Google Cloud por nombre de paquete y huella SHA-1, y configura **Reglas de Seguridad de Firestore** adecuadas.
