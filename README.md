# 🌱 AgroSmart Curumaní

**Aplicación móvil Android para apoyar la gestión fitosanitaria y productiva de pequeños productores de cacao y plátano en Curumaní, Cesar (Colombia).**

AgroSmart busca acercar herramientas digitales al trabajo diario en finca: permite registrar cultivos y lotes, realizar diagnósticos preliminares de enfermedades, consultar información climática por vereda y llevar el control de aplicaciones e inventario de insumos. Su enfoque *offline-first* permite conservar información localmente y gestionar la sincronización cuando vuelve la conectividad.

> **Estado del proyecto:** desarrollo académico en evolución. Algunas funciones dependen de la configuración y disponibilidad del servicio backend. Los resultados de diagnóstico son orientativos y deben ser validados por personal técnico o profesional agrónomo.

---

## 📌 Objetivo

Desarrollar una herramienta móvil práctica y accesible que ayude a los productores de Curumaní a organizar información de sus fincas, hacer seguimiento a problemas fitosanitarios y consultar datos útiles para la toma de decisiones en campo.

## ✨ Funcionalidades

- **Gestión de fincas y lotes:** organización de la información productiva y de los cultivos.
- **Diagnóstico fitosanitario preliminar:** flujo de análisis por imagen orientado a moniliasis en cacao y Sigatoka negra en plátano.
- **Operación sin conexión:** almacenamiento local de información y diagnósticos mediante base de datos Room.
- **Sincronización diferida:** gestión de registros pendientes y reintentos cuando se recupera la conectividad.
- **Clima y mapa por veredas:** consulta y organización de información climática asociada a sectores de Curumaní.
- **Dosis y aplicaciones:** consulta de catálogos vigentes y registro de aplicaciones en campo.
- **Inventario de insumos:** seguimiento de cantidades y fechas de vencimiento mediante un semáforo de alertas.
- **Reportes:** generación de reportes PDF con historial de diagnósticos y aplicaciones.
- **Asistencia por WhatsApp:** preparación de mensajes con contexto de finca, vereda y diagnóstico para solicitar orientación técnica.

Las recomendaciones fitosanitarias y los cálculos de dosis dependen de fuentes y catálogos técnicos vigentes. La aplicación contempla avisos cuando la información no está disponible o requiere validación.

## 🧰 Tecnologías

| Área | Tecnologías |
| --- | --- |
| Lenguaje | Kotlin |
| Plataforma | Android nativo |
| Interfaz | Jetpack Compose, Material 3 |
| Arquitectura de UI | ViewModel, Navigation Compose |
| Persistencia local | Room, DataStore Preferences |
| Comunicación HTTP | Retrofit, OkHttp |
| Serialización | Moshi |
| Concurrencia | Kotlin Coroutines |
| Imágenes | Coil |
| Procesamiento y reportes | Android PDFDocument, FileProvider |
| Construcción | Gradle Kotlin DSL, Version Catalog, KSP |

## 🏗️ Arquitectura general

La aplicación está organizada por responsabilidades y funcionalidades:

```text
app/src/main/java/com/example/
├── MainActivity.kt
├── agrosmart/
│   ├── AgroSmartApp.kt
│   ├── core/
│   │   ├── BusinessRules.kt
│   │   └── Constants.kt
│   ├── data/
│   │   ├── AgroSmartRepository.kt
│   │   ├── local/       # Room: entidades, DAO y base de datos
│   │   ├── remote/      # API REST y modelos de respuesta
│   │   └── sync/        # Conectividad y sincronización
│   ├── features/
│   │   ├── clima_mapa/
│   │   ├── cuenta_sync/
│   │   ├── diagnostico/
│   │   ├── finca/
│   │   ├── inicio/
│   │   └── reportes/
│   ├── ui/
│   │   ├── AgroSmartViewModel.kt
│   │   ├── components/
│   │   └── navigation/
│   └── ...
└── ui/theme/
```

**Flujo de datos simplificado:**

1. El usuario interactúa con las pantallas construidas en Jetpack Compose.
2. El ViewModel coordina las acciones y expone el estado de la interfaz.
3. El repositorio conecta las fuentes locales (Room) y remotas (API REST).
4. Los registros se conservan localmente y los pendientes pueden sincronizarse al recuperar conexión.

## 🚀 Requisitos

- Android Studio con soporte para el Android Gradle Plugin del proyecto.
- JDK compatible con la versión de Gradle/Android Gradle Plugin configurada.
- Android SDK 36.
- Un dispositivo o emulador con Android 7.0 (API 24) o superior.
- Conexión a internet para las funciones que consumen servicios remotos.

## ⚙️ Instalación y ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/said-codes/agrosmart-movil.git
cd agrosmart-movil
```

### 2. Abrir el proyecto

Abre la carpeta del proyecto desde Android Studio y espera a que finalice la sincronización de Gradle.

### 3. Configurar el backend

La URL base de la API se define en:

```text
app/src/main/java/com/example/agrosmart/core/Constants.kt
```

Busca `AppConstants.DEFAULT_API_BASE_URL` y reemplaza el valor de ejemplo por la URL del backend que tengas desplegado. El valor incluido actualmente utiliza un dominio de ejemplo y **no representa un servidor público operativo**.

Asegúrate de que el backend implemente el contrato de endpoints esperado por la aplicación. Las funciones locales pueden utilizarse sin que el servicio remoto esté disponible, pero las operaciones que requieren API no podrán completarse hasta configurarlo.

### 4. Configurar servicios y credenciales (si aplica)

El repositorio incluye `.env.example` como referencia para variables opcionales. Si habilitas servicios que requieren claves, configura tus credenciales localmente y no subas archivos `.env`, claves privadas, tokens ni archivos de firma al repositorio.

### 5. Ejecutar la aplicación

Conecta un dispositivo Android o inicia un emulador y ejecuta el módulo `app desde Android Studio.

También puedes compilar desde la terminal:

```bash
# Windows
gradlew.bat assembleDebug

# Linux / macOS
./gradlew assembleDebug
```

El APK de depuración se genera normalmente en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 🧪 Pruebas

Para ejecutar las pruebas unitarias:

```bash
# Windows
gradlew.bat testDebugUnitTest

# Linux / macOS
./gradlew testDebugUnitTest
```

Para ejecutar las pruebas instrumentadas se requiere un dispositivo o emulador conectado:

```bash
./gradlew connectedDebugAndroidTest
```

## 🔐 Privacidad y uso responsable

- La aplicación solicita acceso a cámara para los flujos de diagnóstico por imagen.
- Los datos de finca y los registros locales se almacenan en el dispositivo mediante Room.
- La sincronización y el envío de información a servicios remotos dependen de la configuración del backend.
- No incluyas credenciales, datos personales reales ni información sensible en capturas, pruebas o commits.
- Los diagnósticos son orientaciones preliminares: no sustituyen una inspección en campo ni el concepto de un ingeniero agrónomo.
- Las dosis deben basarse en catálogos técnicos vigentes y validación profesional. No apliques productos únicamente a partir de una sugerencia automática.

## 🗺️ Alcance territorial

El proyecto está enfocado inicialmente en Curumaní, Cesar. La aplicación contempla referencias a la cabecera municipal y veredas como Sabanagrande, San Roque, Santa Isabel, El Champán, El Animito, Guaymaral y La Mata.

## 🛣️ Próximos pasos

- Completar y desplegar la integración con el backend.
- Validar los flujos de sincronización en escenarios de conectividad intermitente.
- Evaluar el módulo de diagnóstico con imágenes y acompañamiento de personal agrónomo.
- Validar catálogos de dosis, alertas y datos climáticos con fuentes confiables.
- Realizar pruebas de usabilidad con productores y ajustar la experiencia a las condiciones de trabajo en campo.

## 👨‍💻 Autor

**Said Valencia Castrillo**  
Desarrollo de software · Proyecto AgroSmart Curumaní

- GitHub: [@said-codes](https://github.com/said-codes)
- Repositorio: [agrosmart-movil](https://github.com/said-codes/agrosmart-movil)

---

**AgroSmart Curumaní** — tecnología útil para acompañar el trabajo del campo. 🌾
