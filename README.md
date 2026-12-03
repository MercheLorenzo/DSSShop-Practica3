# DSSShop — Práctica 3 de DSS

**Mercedes Lorenzo Aragón · Universidad de Granada · Curso 2026–2027**

Cliente Android nativo de comercio electrónico que reutiliza y amplía el backend Spring Boot de la práctica 1. Ofrece catálogo informático, carrito, pedidos académicos, administración autorizada, geolocalización y almacenes. Conserva la web Thymeleaf de P1, independiente del cliente Android. No se realizan pagos reales.

Repositorio privado: [MercheLorenzo/DSSShop-Practica3](https://github.com/MercheLorenzo/DSSShop-Practica3).

## Funcionalidades

- Catálogo público: RecyclerView, cuadrícula adaptable de 1–4 columnas según ancho, búsqueda por nombre sobre todos los resultados y paginación local de 12 productos.
- Identidad morada, ilustraciones vectoriales por categoría, nombre completo en detalles, precio en euros y etiquetas de stock (disponible, bajo o agotado).
- Carrito agrupado por producto, cantidades, subtotales, vaciado y persistencia en SharedPreferences. Checkout autenticado, control de existencias, total calculado en el servidor e idempotencia por usuario y `requestId`.
- Gestión con rol ADMIN: alta, edición, baja, búsqueda y paginación; sesión administrativa temporal en memoria y revalidación al volver a Gestión.
- Almacenes de demostración recibidos desde REST, marcadores con nombre y dirección orientativa, información del almacén, ubicación del dispositivo con permiso e indicaciones mediante Google Maps.
- Navegación inferior común: Catálogo, Carrito, Almacenes y Gestión.

## Tecnologías y requisitos

| Componente | Tecnología / versión |
|---|---|
| Android | Java (nivel de compilación 17), XML / Views, AppCompat 1.7.0 |
| SDK | compileSdk 35, targetSdk 34, minSdk 26 |
| Gradle | Wrapper 8.9, Android Gradle Plugin 8.7.3, Daemon JVM 21 |
| REST | Retrofit 2.11.0, converter-gson 2.11.0, OkHttp |
| Listas | RecyclerView 1.4.0 |
| Mapas | Maps SDK 19.2.0, Play Services Location 21.3.0 |
| Backend | JDK 21, Spring Boot 4.1.1 (POM), Spring MVC, Security, JPA, H2, Thymeleaf |
| Pruebas | JUnit 4.13.2, Java autónomo y Python 3 |

Instalar Android Studio, Android SDK 35, Build-Tools y Platform-Tools. Para Pixel 8 usar Android 15/API 35 con Google APIs o Google Play. Para tablet, Android 8 o posterior y Google Play Services para mapas. Se requiere JDK 21, PowerShell y conexión a internet para dependencias y mapas. Los wrappers Gradle y Maven están incluidos; no hace falta regenerarlos ni instalar Maven globalmente.

## 1. Arrancar el backend (Windows)

Desde la raíz, en una terminal dedicada:

```powershell
cd backend
java -version
$env:DSS_ADMIN_PASSWORD = (New-Object System.Management.Automation.PSCredential('admin',(Read-Host 'Contraseña admin de prueba' -AsSecureString))).GetNetworkCredential().Password
$env:DSS_USER_PASSWORD = (New-Object System.Management.Automation.PSCredential('user',(Read-Host 'Contraseña user de prueba' -AsSecureString))).GetNetworkCredential().Password
.\mvnw.cmd spring-boot:run
```

Elegir contraseñas de demostración distintas de las personales. `DataInitializer` crea `admin` (ADMIN) y `user` (USER) solo si no existen y hay valor en sus variables; almacena hashes BCrypt. Cambiar las variables no cambia las contraseñas ya existentes. H2 usa `jdbc:h2:file:./data/testdb` (en `backend/data/` si se inicia desde esa carpeta). Una base nueva carga 36 productos de P1 con stock inicial ficticio de 20. `DSS_DB_USER` y `DSS_DB_PASSWORD` son configurables; por defecto `sa` con contraseña vacía para desarrollo local. La consola H2 está deshabilitada.

Dejar el backend en ejecución, ligado a `127.0.0.1:8080`. En otra terminal:

```powershell
Invoke-RestMethod http://localhost:8080/api/products | Select-Object -First 3
Invoke-RestMethod http://localhost:8080/api/stores
```

La web heredada está en <http://localhost:8080/> y <http://localhost:8080/products>; no es la app Android. No exponer el servidor local HTTP a internet ni abrir el firewall.

## 2. Preparar Android Studio

Abrir la carpeta raíz `DSSShop`, no `app` ni `backend`. Seleccionar JDK 21 en Settings → Build, Execution, Deployment → Build Tools → Gradle; usar wrapper. Comprobar `gradle/gradle-daemon-jvm.properties` (`toolchainVersion=21`) y sincronizar.

En `local.properties` (creado por Android Studio; conservar `sdk.dir`), añadir:

```properties
API_BASE_URL=http://10.0.2.2:8080/
MAPS_API_KEY=
```

La barra final de la URL es necesaria para Retrofit. La clave puede quedarse vacía hasta configurar Maps; la navegación a Almacenes mostrará un aviso. No versionar `local.properties`.

```powershell
.\gradlew.bat --version
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
```

## 3. Google Maps

En un proyecto de Google Cloud autorizado, habilitar **Maps SDK for Android** y comprobar las condiciones de facturación y cuotas. Obtener el SHA-1 del certificado debug:

```powershell
.\gradlew.bat signingReport
```

Restringir la clave a aplicaciones Android: paquete `es.ugr.dss.dssshop` y SHA-1 debug real. Restringir también la API a Maps SDK for Android. Escribir la clave local en `MAPS_API_KEY` dentro de `local.properties`, sincronizar y recompilar. Otro equipo o certificado puede requerir otra restricción/clave. El APK incorpora la clave, por lo que las restricciones son imprescindibles; no publicar el APK con una clave personal.

Las indicaciones se abren mediante un `Intent ACTION_VIEW` con una Maps URL cuyo destino son las coordenadas del almacén. No se emplea Directions API ni se dibuja una ruta propia. La posición del dispositivo no se envía al backend de DSSShop. Los dos almacenes y sus direcciones son ejemplos académicos, no establecimientos comerciales verificados.

## 4. Ejecutar en Pixel 8

Con backend activo, configurar `API_BASE_URL=http://10.0.2.2:8080/`. Crear/iniciar el Pixel 8 en Device Manager, elegir `app` y pulsar Run. Alternativa con PowerShell desde la raíz, dejando solo el dispositivo objetivo conectado:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices -l
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
& $adb -e shell am force-stop es.ugr.dss.dssshop
& $adb -e shell am start -n es.ugr.dss.dssshop/.views.MainActivity
```

`10.0.2.2` es el alias al loopback del ordenador desde el emulador. Para simular ubicación de prueba en Granada (zona ETSIIT): `& $adb -e emu geo fix -3.623889 37.197222`. Alternativa: Extended Controls → Location → Set location. En Almacenes, pulsar Mi ubicación y aceptar el permiso durante el uso.

## 5. Ejecutar en tablet por USB

En la tablet, con autorización de su propietario, activar Opciones de desarrollador (pulsar siete veces Número de compilación/versión del sistema), Depuración USB y, si el fabricante lo requiere, autorizar Instalar vía USB. Conectar un cable de datos y aceptar la autorización del ordenador. Mantener la tablet desbloqueada al instalar. Cerrar el Pixel o seleccionar expresamente la tablet.

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices -l
& $adb -d reverse tcp:8080 tcp:8080
& $adb -d reverse --list
```

Cambiar solo `API_BASE_URL=http://127.0.0.1:8080/` en `local.properties` y mantener SDK y clave. Compilar, instalar y ejecutar:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
& $adb -d shell am force-stop es.ugr.dss.dssshop
& $adb -d shell am start -n es.ugr.dss.dssshop/.views.MainActivity
```

ADB reverse conecta el puerto de la tablet con el servidor local del portátil; Maps necesita internet en la tablet. Si hay varios dispositivos, usar `adb -s SERIAL ...` con la serie real (y seleccionar el dispositivo en Android Studio o instalar con `adb -s SERIAL install -r app/build/outputs/apk/debug/app-debug.apk`). Repetir el túnel si se pierde. Para volver a Pixel, cambiar a `10.0.2.2` y recompilar/instalar. Opcionalmente usar `127.0.0.1` para ambos con `& $adb -e reverse tcp:8080 tcp:8080` en el Pixel. Al acabar, eliminar el túnel de la tablet con `& $adb -d reverse --remove tcp:8080` y desactivar depuración USB si no se necesita.

## 6. Estructura del proyecto

```text
DSSShop/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── java/es/ugr/dss/dssshop/
│       │   │   ├── api/       # ApiClient, ProductApi, Result
│       │   │   ├── model/     # Product, Store, Cart, CartLine, OrderRequest, Receipt
│       │   │   ├── data/      # CartStore, AdminSession
│       │   │   ├── adapters/  # ProductAdapter, CartAdapter, ProductPresentation
│       │   │   └── views/     # Main/Cart/Maps/AdminActivity, Navigation, Ui
│       │   ├── res/          # layout, drawable, color, values
│       │   └── AndroidManifest.xml
│       ├── debug/AndroidManifest.xml
│       └── test/java/        # CartTest (JUnit)
├── backend/
│   ├── pom.xml, mvnw, mvnw.cmd, .mvn/
│   └── src/main/
│       ├── java/com/example/demo/
│       │   ├── config/       # cadenas Security y DataInitializer
│       │   ├── controller/   # REST y controladores web de P1
│       │   ├── model/        # entidades JPA
│       │   ├── repository/   # interfaces Spring Data JPA
│       │   └── service/      # productos, usuarios, carrito web y exportación
│       └── resources/       # application.properties, catalog-seed.sql, templates, static
├── gradle/                  # wrapper y criterio JVM 21
├── tests/                   # CartSelfTest.java, rest_smoke.py, instrucciones
├── docs/                    # manual, documentación técnica e informe de pruebas
├── gradlew, gradlew.bat, build.gradle.kts, settings.gradle.kts
├── local.properties.example
└── .gitignore
```

Arquitectura cliente-servidor: Activities + adaptadores → interfaz Retrofit → HTTP/JSON → Spring Security → controladores REST → servicios/repositorios JPA → H2. Google Maps SDK es una integración externa separada. La app usa llamadas asíncronas y representa los datos con Gson. La web P1 usa MVC y Thymeleaf; su carrito no comparte el almacenamiento local de Android.

## 7. Contrato completo de la API REST

Base: `http://localhost:8080/api/` en Windows. Las rutas públicas no requieren autenticación; las protegidas usan `Authorization: Basic ...`. La API no utiliza sesiones HTTP del servidor.

| Método | Ruta | Acceso | Éxito | Función |
|---|---|---|---|---|
| GET | `/api/products` | Público | 200 | Lista completa (id, name, price, stock) |
| GET | `/api/products/{id}` | Público | 200 | Detalle; 404 si no existe (servidor, no llamado por ProductApi) |
| POST | `/api/products` | ADMIN | 201 | Crear producto; ignora el ID recibido |
| PUT | `/api/products/{id}` | ADMIN | 200 | Actualizar nombre, precio y stock; 404 si no existe |
| DELETE | `/api/products/{id}` | ADMIN | 204 | Eliminar; 404 si no existe |
| GET | `/api/stores` | Público | 200 | Almacenes: id, name, latitude, longitude, address |
| GET | `/api/admin/me` | ADMIN | 200 | Identidad autenticada y rol (`username`, `role`) |
| POST | `/api/orders` | USER o ADMIN | 201 / 200 | Registrar pedido; 200 al repetir el mismo requestId para el mismo usuario |

Ejemplo de alta/edición:

```json
{"name":"Ratón de prueba","price":19.99,"stock":10}
```

Validación: nombre no vacío, máximo 255 caracteres; precio positivo hasta 1.000.000; stock entero de 0 a 100.000. Usar punto decimal en JSON. En Android se admite coma al introducir el precio. Stock cero significa agotado.

Ejemplo de pedido:

```json
{"requestId":"550e8400-e29b-41d4-a716-446655440000","items":[{"productId":1,"quantity":2}]}
```

Respuesta ilustrativa (total calculado por el servidor):

```json
{"id":1,"total":1998.00,"status":"CONFIRMED"}
```

El pedido admite hasta 100 líneas distintas y cantidades de 1 a 99. Se verifica disponibilidad, se bloquean filas de producto con `PESSIMISTIC_WRITE`, se calcula el precio actual mediante `BigDecimal`, se actualiza stock y se persiste `ShopOrder` en una transacción. La restricción única `(username, request_id)` protege frente a duplicados. Repetir el mismo identificador para el mismo usuario recupera el recibo anterior; no se debe reutilizar para un carrito diferente. La lógica está orientada al entorno local, no garantiza por sí sola una plataforma de pagos distribuida.

| HTTP | Significado |
|---|---|
| 400 | Entrada inválida |
| 401 | Falta autenticación o credenciales incorrectas |
| 403 | Usuario autenticado sin permisos |
| 404 | Recurso inexistente |
| 409 | Producto no disponible o stock insuficiente |

Rutas web heredadas (HTML/formularios, no REST móvil): GET `/`, `/products`, `/cart`, `/login`, `/acceso-denegado`; GET `/products/add`, `/products/edit/{id}`, `/admin`, `/admin/export` para ADMIN; POST `/products/save`, `/products/delete/{id}`, `/cart/add/{id}`, `/cart/remove/{id}`, `/cart/clear`; POST `/login` y `/logout` gestionados por Spring Security. La exportación web genera SQL de productos, no es un respaldo integral de H2.

## 8. Seguridad y persistencia

- `ApiSecurityConfig` (`@Order(1)`) aplica a `/api/**`: HTTP Basic, STATELESS, 401/403 JSON explícitos, CSRF desactivado solo para esta cadena y denegación de rutas no previstas. `SecurityConfig` (`@Order(2)`) conserva login web, sesiones y protección CSRF.
- `UserService` lee usuarios desde H2; `BCryptPasswordEncoder` compara hashes. Los roles del servidor son la autoridad; deshabilitar botones no sustituye la autorización.
- `AdminSession` conserva temporalmente la cabecera Basic y el usuario en memoria; se limpia al cerrar sesión, terminar el proceso o fallar la revalidación. No es un token ni se escribe en disco. Checkout pide credenciales por separado.
- `CartStore` serializa el carrito con Gson en SharedPreferences (privado de la app) y mantiene un UUID por usuario mientras no cambie el carrito. No almacena la contraseña; el stock mostrado en carrito es una instantánea. El servidor revalida stock y precio.
- El manifiesto principal impide HTTP claro y backup; el manifiesto debug habilita HTTP únicamente para la demo local. No usar Basic sobre HTTP en producción: migrar a HTTPS y autenticación con tokens/revocación.
- `local.properties`, base H2, APK, certificados y cachés están excluidos por `.gitignore`. No añadirlos a mano ni adjuntar la carpeta de trabajo completa a la entrega. El SHA-1 no sustituye la clave ni es una contraseña.

## 9. Pruebas

```powershell
.\gradlew.bat testDebugUnitTest
Invoke-Item .\app\build\reports\tests\testDebugUnitTest\index.html
# Con backend activo y una base de demostración:
python .\tests\rest_smoke.py
```

JUnit: 3 pruebas / 0 fallos / 0 errores en el informe guardado del proyecto. REST: 24/24 solicitudes correctas según la ejecución del 3/12/2026; incluye CRUD, 401/403, 400, 409, 404, pedido e idempotencia. El script crea y elimina un producto temporal y deja un pedido académico. Usar solo datos de prueba. `tests/CartSelfTest.java` permite comprobar el modelo sin Android ni Gradle; instrucciones en `tests/README.md`. Validación funcional comunicada: Pixel 8 y tablet física conectada por USB.

## 10. Solución de incidencias

| Síntoma | Solución |
|---|---|
| Gradle selecciona Java 25 | Seleccionar JDK 21 y `toolchainVersion=21`; `gradlew.bat --stop` |
| `mvnw.cmd` no encontrado | Entrar en `backend/` |
| `assembleDebug` OK pero se ve versión antigua | Ejecutar `installDebug` o Run y reabrir DSSShop |
| `illegal character: \ufeff` | Guardar Java como UTF-8 sin BOM (PowerShell 5.1 añade BOM con `Set-Content -Encoding UTF8`) |
| No hay conexión REST | Verificar servidor, URL con barra final, ADB reverse y recompilar |
| `INSTALL_FAILED_USER_RESTRICTED` | Autorizar la instalación USB en la tablet si el propietario lo permite |
| Mapa vacío | Revisar clave, SDK habilitado, SHA-1, paquete, internet y autorización/facturación |
| Usuario normal recibe 403 | Comportamiento esperado al entrar en Gestión con contraseña válida |

## 11. Entrega y documentación

`docs/01_Manual_usuario.pdf`, `docs/02_Documentacion_tecnica.pdf` y `docs/03_Pruebas.pdf` describen la versión final. `tests/` contiene pruebas reproducibles. Para entregar el código, actualizar y confirmar primero los archivos legítimos en Git, verificar que no hay secretos en los archivos versionados y usar `git archive --format=zip --prefix=DSSShop/ --output=../LorenzoAragonMercedes_AppSource.zip HEAD`. No comprimir toda la carpeta local. El segundo ZIP contiene README, documentación y pruebas, sin credenciales ni datos de ejecución privados.

**Alcance:** prototipo académico local. Las ilustraciones son genéricas, los almacenes ficticios, no existe pasarela de pago y la paginación es en cliente. El carrito web heredado es independiente del carrito Android; la validación final se centra en el cliente Android.
