# DSSShop — Práctica 3 DSS
**Universidad de Granada · Curso 2026–2027 · Mercedes Lorenzo Aragón**

Cliente Android nativo para el catálogo informático de la práctica 1. Java, Android Views (XML), Retrofit/Gson, RecyclerView, carrito persistente, pedidos académicos, Maps SDK y administración protegida. El backend adapta el código Spring Boot de P1 y conserva el sitio web Thymeleaf.

## 1. Requisitos
- Windows, Android Studio (profesor: Rabbit 2), Android SDK 35, Platform-Tools y un Pixel 8 con imagen Android 15/API 35 **Google Play** o Google APIs. Tablet Android 8 (API 26) o superior con Google Play Services para mapas.
- JDK 21 para Spring Boot (el POM conserva la versión 4.1.1 de P1). JDK 17 o 21 para Gradle 8.9 / AGP 8.7.3. Internet para descargar dependencias y consultar Maps.
- PowerShell. No es necesario instalar Maven globalmente: se conserva el Maven Wrapper de P1. Python 3 opcional para el smoke test REST.

## 2. Arrancar el backend (primero)
Descomprime el ZIP en una carpeta normal (no abras dentro del ZIP). Abre PowerShell en `DSSShop`:

```powershell
cd backend
java -version
$env:DSS_ADMIN_PASSWORD = (New-Object System.Management.Automation.PSCredential('admin',(Read-Host 'Contraseña local de admin' -AsSecureString))).GetNetworkCredential().Password
$env:DSS_USER_PASSWORD = (New-Object System.Management.Automation.PSCredential('user',(Read-Host 'Contraseña local de user' -AsSecureString))).GetNetworkCredential().Password
.\mvnw.cmd spring-boot:run
```

Elige contraseñas de demostración distintas, no tus credenciales personales. Se crean las cuentas `admin` (ADMIN) y `user` (USER) en el primer arranque, solo si aún no existen y sus variables tienen valor. Las contraseñas se codifican con BCrypt. La base H2 se crea en `backend/data/`; no se copia la antigua base de P1 ni sus cuentas. La semilla carga 36 productos originales y 20 unidades de stock ficticias por producto. Si la base ya existe, cambiar variables no cambia las contraseñas de cuentas existentes. Para reiniciar únicamente una base desechable de pruebas, detén el servidor, haz copia de `backend/data` fuera del repositorio y renombra esa carpeta; el siguiente arranque crea otra.

No cierres esta terminal. En el navegador de Windows, abre <http://localhost:8080/api/products> (JSON) y <http://localhost:8080/products> (catálogo web). Si no hay JSON, corrige el backend antes de Android. En otra terminal:

```powershell
Invoke-RestMethod http://localhost:8080/api/products | Select-Object -First 3
Invoke-RestMethod http://localhost:8080/api/stores
```

Se enlaza únicamente a 127.0.0.1. No abras puertos del router ni publiques este servidor HTTP. Para tablet se usa USB/ADB reverse, no la red pública. El antiguo acceso a consola H2 se ha deshabilitado.

## 3. Preparar Gradle y abrir Android Studio
El ZIP incluye scripts de arranque y configuración de Gradle 8.9. No se incluye el JAR binario oficial del wrapper porque no fue posible descargarlo en el entorno de creación. **Antes de abrir Android Studio**, desde la raíz ejecuta lo siguiente una vez; el script descarga Gradle desde services.gradle.org, verifica SHA-256 y genera el wrapper oficial:

```powershell
cd .. # solo si estás en backend; usa una segunda terminal
java -version
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk" # ajusta si tu SDK está en otra ruta
.\gradlew.bat wrapper --gradle-version 8.9 --distribution-type bin
```

Si la política de PowerShell bloquea el script local revisado, puedes ejecutar `powershell -NoProfile -ExecutionPolicy RemoteSigned -File .\bootstrap-gradle.ps1` o configurar Gradle 8.9 localmente en Android Studio. No cambies la política global. Si falta Java, configura JAVA_HOME con la ruta de un JDK instalado. El primer arranque necesita internet.

En Android Studio: File → Open → selecciona **DSSShop**, no `backend` ni `app`. Trust Project si has revisado los archivos. Settings → Build, Execution, Deployment → Build Tools → Gradle: Gradle JDK 17/21 y wrapper. SDK Manager: instala Android 15 (API 35), SDK Build-Tools y Platform-Tools. Deja que Android Studio cree `local.properties` con `sdk.dir`. Sync Project with Gradle Files. Si el IDE propone actualizar AGP, no es necesario para esta versión; usa las versiones fijadas inicialmente.

En `local.properties`, sin borrar `sdk.dir`, añade:

```properties
API_BASE_URL=http://10.0.2.2:8080/
MAPS_API_KEY=TU_CLAVE_RESTRINGIDA
```

Sustituye el marcador por tu clave local real o deja MAPS_API_KEY vacío hasta configurarla. No subas el archivo. El resto de funciones no requiere Google Maps. El botón de mapas muestra un aviso cuando la clave está vacía.

## 4. Google Maps (configuración local)
1. Google Cloud Console → proyecto propio → APIs y servicios → Biblioteca → habilitar **Maps SDK for Android**. Se necesita un proyecto con facturación activa; revisa costes/cuotas y utiliza una cuenta autorizada para gestionarlos.
2. En la terminal de Android Studio, ejecuta `.\gradlew.bat signingReport` y localiza SHA-1 de `debug`.
3. APIs y servicios → Credenciales → crea o edita una API key. Restricciones de aplicación → Android apps → añade paquete `es.ugr.dss.dssshop` y el SHA-1 debug real. Restricciones de API → solo Maps SDK for Android.
4. Copia la clave a `local.properties`, sincroniza y recompila. Si cambias de ordenador/keystore o haces release, añade la huella correspondiente (idealmente una clave separada). El SHA-1 no es contraseña. El APK contiene la clave: ocultarla de Git no basta; las restricciones de Google son imprescindibles.
5. En la pantalla Almacenes se muestran dos ubicaciones ficticias en Granada obtenidas de REST. Pulsa Mi ubicación y concede permiso solo durante el uso; selecciona marcador y pulsa Indicaciones. Abre Google Maps o un navegador mediante Maps URL; no necesita Directions API ni una segunda clave. La app no guarda ni envía al backend la ubicación.

## 5. Ejecutar en Pixel 8
1. Device Manager → Create virtual device → Phone → Pixel 8 → Android 15/API 35, imagen Google Play/Google APIs → Finish → Start.
2. Confirma `API_BASE_URL=http://10.0.2.2:8080/` en local.properties. `10.0.2.2` es el alias del loopback de Windows desde Android Emulator.
3. Selector de ejecución → app → Pixel 8 → Run (triángulo verde). Comprueba catálogo, búsqueda, añadir, carrito y checkout con `user`; administración con `admin`.
4. Para simular GPS: Extended controls (⋯) → Location → Single points → selecciona una ubicación de prueba en Granada → Set location. Abre Almacenes → Mi ubicación y permite el permiso.

## 6. Ejecutar en tablet USB (sin abrir firewall)
1. Tablet → Ajustes → Acerca de la tablet → pulsa 7 veces Número de compilación (en algunos modelos está en Información de software). Abre Opciones de desarrollador → Depuración USB.
2. Conecta un cable USB de datos, desbloquea y acepta la huella RSA de tu propio portátil. En Windows, instala el controlador USB del fabricante si Android Studio no detecta el dispositivo.
3. En PowerShell (ajusta SDK si instalaste en otra ruta):

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices -l
# si solo hay una tablet conectada y el emulador está cerrado:
& $adb reverse tcp:8080 tcp:8080
& $adb reverse --list
# si hay varios dispositivos, indica su número de serie:
& $adb -s SERIAL_TABLET reverse tcp:8080 tcp:8080
```

4. Cambia en `local.properties` a `API_BASE_URL=http://127.0.0.1:8080/`. Sync y Run seleccionando la tablet. El túnel redirige el puerto 8080 de la tablet a Windows. Repite reverse si desconectas/reinicias. Para comprobar también el cliente web responsive, abre en el navegador de la tablet `http://127.0.0.1:8080/products` mientras el túnel está activo.
5. Para volver al emulador, cambia la URL a 10.0.2.2 y recompila; alternativamente, crea reverse también para el emulador (`adb -s emulator-5554 reverse tcp:8080 tcp:8080`, usando su serie real) y conserva 127.0.0.1 para ambos. La tablet necesita su propia conexión a internet para Maps, aunque REST viaja por USB.
6. Al terminar, quita el túnel (`adb -s SERIAL_TABLET reverse --remove tcp:8080`), desconecta y desactiva depuración USB si no la necesitas.

## 7. Arquitectura y endpoints
```text
DSSShop/
  app/src/main/java/es/ugr/dss/dssshop/
    api/          Retrofit, interfaz ProductApi y manejo de errores
    model/        Product, Store, Cart, CartLine, OrderRequest, Receipt
    adapters/     ProductAdapter, CartAdapter (RecyclerView)
    views/        MainActivity, CartActivity, MapsActivity, AdminActivity, Ui
    data/         CartStore (SharedPreferences)
  app/src/main/res/layout/   pantallas y filas XML
  app/src/main/res/drawable/ ilustraciones vectoriales de categorías
  app/src/main/AndroidManifest.xml
  app/src/debug/AndroidManifest.xml (HTTP solo debug)
  app/src/test/              tests JUnit
  backend/                   P1 adaptada; Spring MVC, Security, JPA, H2
  tests/                     smoke test REST y comprobación Java autónoma
  docs/                      manual, documentación y pruebas
```

| Método | Endpoint | Acceso / efecto |
|---|---|---|
| GET | /api/products | Público, lista id/name/price/stock |
| GET | /api/products/{id} | Público, detalle |
| POST | /api/products | ADMIN, crea (201) |
| PUT | /api/products/{id} | ADMIN, actualiza (conservado de P1; no se exige pantalla de edición móvil) |
| DELETE | /api/products/{id} | ADMIN, elimina (204) |
| GET | /api/admin/me | ADMIN, verifica identidad y rol |
| GET | /api/stores | Público, nombre y coordenadas de almacenes de demostración |
| POST | /api/orders | USER/ADMIN, confirma pedido y reduce stock (201); repetición del mismo requestId y usuario devuelve el pedido previo (200) |

Checkout envía `{"requestId":"UUID","items":[{"productId":1,"quantity":2}]}` con HTTP Basic. El servidor obtiene identidad autenticada, valida cantidades, bloquea filas de producto, calcula el total desde precios reales, guarda el pedido y reduce stock dentro de una transacción. No hay pago real. Los errores 400/401/403/404/409 se muestran al usuario; el carrito se vacía solo al confirmar. Las credenciales se solicitan en diálogos; no se almacenan en SharedPreferences ni se envían a Maps. El carrito contiene solo productos y cantidades, y un identificador de reintento asociado al nombre de usuario. Para producción, HTTPS obligatorio y autenticación con tokens de corta duración; HTTP Basic local es únicamente una solución docente. Las rutas web mantienen su propio login y CSRF; el API stateless valida rol en servidor.

Dependencias: Retrofit 2.11.0, converter-gson 2.11.0, RecyclerView 1.4.0, AppCompat 1.7.0, Maps 19.2.0, Location 21.3.0, JUnit 4.13.2. Java 17 en app, Java 21 en backend. compileSdk 35, minSdk 26, targetSdk 34 (evita cambios de edge-to-edge para la maqueta docente; no es una configuración de publicación en Play Store).

## 8. Pruebas y diagnóstico
```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
# con backend y cuentas creadas, en otra terminal desde raíz:
python tests/rest_smoke.py
```
El smoke test solicita contraseñas de demo en consola, crea un producto temporal y prueba acceso anónimo, USER, ADMIN, pedido, stock e idempotencia; elimina el producto de prueba al final. Queda un pedido académico de evidencia en H2. Ejecútalo sobre una base de prueba. Las pruebas de emulador/tablet y Maps requieren tu entorno; consulta `docs/03_Pruebas.pdf` para registrar resultados reales.

- Connection refused: verifica backend y puerto 8080, URL y reverse para tablet.
- 401: credenciales incorrectas/no inicializadas; 403: rol USER intentando administrar.
- 409: producto eliminado o stock insuficiente; quita la línea o actualiza catálogo.
- Mapas grises: revisar Maps SDK habilitado, facturación autorizada, clave, SHA-1, paquete y red. Logcat: Authorization failure.
- No aparece tablet: cable de datos, autorización RSA, driver OEM, `adb devices`.
- No se obtiene GPS: localización activada, permisos, imagen con Google Play Services; simular punto en emulador.
- Error de Maven: confirma Java 21 y la disponibilidad de las versiones originales de P1; no se ha probado la descarga en este entorno.

## 9. GitHub sin secretos
El ZIP no incluye la antigua carpeta .git, base de datos, claves reales, hashes de contraseñas de P1, ni archivos IDE de usuario. El `.gitignore` excluye `local.properties`, bases H2, `.env`, claves de firma, APK/AAB, logs y builds. Los scripts de Gradle y el wrapper oficial generado sí deben versionarse. Nunca añadas contraseñas al README, comandos guardados, capturas, archivos Java/XML o URLs.

Crea un repositorio **privado** vacío en GitHub (recomendado para trabajo académico), sin README ni .gitignore remoto. Añade al profesor como colaborador según las instrucciones de la asignatura. En PowerShell, raíz DSSShop:

```powershell
git init -b main
git add .
git status --short
git check-ignore -v local.properties backend/data/testdb.mv.db
git ls-files | Select-String 'local\.properties$|\.env$|\.jks$|\.keystore$|\.mv\.db$|\.apk$|\.aab$'
git diff --cached --stat
git diff --cached --name-only
git diff --cached
# Si no aparecen datos privados ni secretos:
git commit -m "Implementa DSSShop Android y API REST de P3"
git remote add origin https://github.com/TU_USUARIO/TU_REPOSITORIO.git
git push -u origin main
```
La búsqueda de archivos sensibles no debería devolver coincidencias. Revisa el diff local sin compartir capturas con claves. Si algún archivo ya se añadió, retíralo del índice con `git rm --cached local.properties` antes de commit. Si una clave se publicó en algún commit, revócala/rota inmediatamente y elimina el secreto del historial siguiendo la guía de GitHub. No basta con borrar el archivo en un nuevo commit. El profesor debe usar su propia clave Maps y contraseñas locales, no las tuyas. Para la entrega en ZIP, usa el ZIP limpio o genera otro desde Git (`git archive --format=zip --prefix=DSSShop/ -o DSSShop_source.zip HEAD`) tras revisar lo versionado. Nunca comprimas la carpeta de trabajo completa con archivos privados.

## 10. Entrega y alcance
El profesor propone dos ZIP: `LorenzoAragonMercedes_AppSource.zip` (proyecto y backend) y `LorenzoAragonMercedes_DocsAndTests.zip` (README, PDFs, pruebas). Hay que añadir capturas reales de Pixel y tablet y anotar resultados tras ejecutar. No se han inventado capturas ni resultados de dispositivos. Se han usado ilustraciones por categoría en lugar de fotos comerciales específicas, porque P1 no dispone de campo de imagen. Los almacenes y stock inicial son datos de demostración. La página web existente se conserva y se adapta a pantallas estrechas; el checkout de P3 se implementa en Android/API, no como pasarela de pago en el sitio web.

Referencias: guion P3, DSS_Introduccion_P3, Presentation Google Maps Integration y tutorial de geolocalización entregados por el profesor; documentación oficial [Maps SDK](https://developers.google.com/maps/documentation/android-sdk/get-api-key), [AGP 8.7](https://developer.android.com/build/releases/agp-8-7-0-release-notes), [ADB](https://developer.android.com/tools/adb).
