# GalaxyPulse — Monitor Avanzado de Actualizaciones Samsung Galaxy + Shizuku

Proyecto completo **Frontend Android (Kotlin + Jetpack Compose + Material 3)** + **Backend (Python FastAPI)** diseñado desde cero para monitorear actualizaciones OTA de Samsung Galaxy, extraer telemetría avanzada y oculta mediante **Shizuku**, visualizar un catálogo interactivo de modelos Galaxy y analizar el impacto real de cada actualización en redes sociales y foros.

## Arquitectura y Tecnologías

### Frontend Android (`android-app/`)
- **Kotlin 2.1 + Jetpack Compose (BOM `2026.11.01`) + Material 3 Expressive**: paleta vibrante de alto contraste (Electric Violet, Neon Cyan, Coral Pulse, Solar Amber, Emerald Neon) sobre fondo cósmico animado con esferas mesh.
- **Animaciones físicas con rebote y gráficos fluidos (`ui/components/`)**:
  - `BouncyMotion.kt`: modificador `bouncyClickable` con `Spring.DampingRatioMediumBouncy`, vibración háptica y entradas escalonadas (`StaggeredSpringEntrance`).
  - `FluidCharts.kt`: medidor líquido de batería con doble onda sinusoidal (`LiquidBatteryGauge`), curvas Bézier en tiempo real (`FluidBezierChart`) y anillos comunitarios animados (`AnimatedScoreRing`).
- **Integración profunda con Shizuku (`dev.rikka.shizuku:api:13.1.5` + AIDL `IShellService`)**:
  - Ejecuta un `UserService` privilegiado (UID 2000 ADB / root) que desbloquea datos ocultos de Samsung al conceder permiso: ciclos reales de batería (`battery_cycle`), salud real (`fg_asoc`), capacidad real vs. diseño, estado **Samsung Knox (`ro.boot.warranty_bit`)**, CSC/OMC activo, versión de Bootloader/PDA/Changelist, estado OEM, memoria UFS, zonas térmicas (`dumpsys thermalservice`), refresco LTPO (`SurfaceFlinger`) y wakelocks (`dumpsys power`).
- **Catálogo visual de 28 modelos Samsung Galaxy (`GalaxyCatalogRepository.kt` + `GalaxyDeviceArtwork.kt`)**:
  - Series **S** (S26/S25/S24/S23), **Z** (Fold7/6/5, Flip7/6/5), **A** (A56/A55/A36/A35/A25/A16) y **Tab S** (S10 Ultra / S10+). Carga fotografías remotas con Coil e incluye siluetas vectoriales detalladas por familia como respaldo instantáneo.
- **Notificaciones OTA en segundo plano (`FotaCheckWorker.kt`)**:
  - Consulta periódicamente `https://fota-cloud-dn.ospserver.net/firmware/{CSC}/{MODEL}/version.xml` y enlaza con `https://doc.samsungmobile.com/{MODEL}/{CSC}/doc.html`.

### Backend (`backend/`)
- **FastAPI + httpx + BeautifulSoup4**:
  - `GET /api/v1/updates/{model}/{csc}`: analiza `version.xml` y `version.test.xml` de Samsung FOTA y extrae destacados del changelog oficial.
  - `GET /api/v1/community/{model}`: agrega hilos recientes de Reddit (`r/samsunggalaxy`) y referencias de XDA/Samsung Members con puntuación por categoría (Batería, Fluidez, Térmica, Cámara, Estabilidad).

---

## Cómo compilar el archivo `.apk`

### Opción 1: En tu PC con Android Studio (recomendado)
1. Descomprime `GalaxyPulse_Android_and_Backend.zip`.
2. Abre la carpeta `GalaxyPulse/android-app` en **Android Studio** (Meerkat o superior con JDK 17).
3. Espera a que finalice la sincronización de Gradle.
4. Ve a **Build > Build Bundle(s) / APK(s) > Build APK(s)** (o ejecuta `gradle assembleDebug` en la terminal).
5. Tu instalador quedará en: `android-app/app/build/outputs/apk/debug/app-debug.apk`.

### Opción 2: Sin instalar Android Studio (en la nube con GitHub Actions)
1. Sube el contenido de `GalaxyPulse/` a un repositorio de GitHub.
2. El archivo `.github/workflows/build-apk.yml` compilará automáticamente el proyecto en Ubuntu con Android SDK y JDK 17.
3. Entra a la pestaña **Actions > Compilar APK GalaxyPulse** y descarga el artefacto `GalaxyPulse-debug-apk`.

---

## Cómo activar los datos ocultos con Shizuku
1. Instala **Shizuku** desde Google Play o GitHub (`RikkaApps/Shizuku`).
2. En tu Samsung Galaxy activa **Opciones de desarrollador > Depuración inalámbrica**.
3. Empareja e inicia Shizuku desde su app.
4. Abre **GalaxyPulse**, entra a la pestaña **Shizuku**, pulsa **Conceder Permiso a Shizuku** y luego **Extraer Toda la Información Oculta**.

## Cómo ejecutar el Backend FastAPI
```bash
cd backend
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```
En `android-app/app/build.gradle.kts`, cambia `BACKEND_BASE_URL` por la IP de tu servidor (en emulador Android ya apunta a `http://10.0.2.2:8000/`).
