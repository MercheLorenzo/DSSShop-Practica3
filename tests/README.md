# Pruebas
- `CartSelfTest.java`: comprobación autónoma (JDK, sin Gradle). Desde la raíz en PowerShell: `$m = 'app/src/main/java/es/ugr/dss/dssshop/model'`; `javac -d "$env:TEMP/dssshop-cart-test" "$m/Product.java" "$m/CartLine.java" "$m/Cart.java" "$m/OrderRequest.java" tests/CartSelfTest.java`; `java -cp "$env:TEMP/dssshop-cart-test" CartSelfTest`.
- `app/src/test/.../CartTest.java`: JUnit con `gradlew.bat testDebugUnitTest`.
- `rest_smoke.py`: pruebas sobre servidor local iniciado. Usa cuentas de prueba y modifica inventario/crea un pedido de prueba; no usar sobre datos reales.
- `docs/03_Pruebas.pdf`: matriz de ejecución manual y alcance de lo verificado.
