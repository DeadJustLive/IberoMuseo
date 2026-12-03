# Guía Paso a Paso: Firma de APK y Generación Release por Terminal

Esta guía documenta exactamente el proceso seguido para crear la llave criptográfica `.jks`, configurar Gradle y generar/verificar el APK firmado de **IberoMuseos** desde la terminal.

---

## 1. Generación de la Llave de Firma (`.jks`)

Se creó el almacén de llaves RSA de 2048 bits con `keytool` (incluido en el JDK 17):

```powershell
cd C:\Users\retma\OneDrive\Escritorio\IberoMuseo\IberoMuseos\app
keytool -genkey -v -keystore release.jks -alias iberomuseos -keyalg RSA -keysize 2048 -validity 10000
```

- **Archivo generado:** `IberoMuseos/app/release.jks`
- **Alias:** `iberomuseos`
- **Algoritmo:** `RSA` 2048 bits, validez de `10000` días (~27 años).

---

## 2. Separación de Credenciales (`keystore.properties`)

Para no exponer contraseñas en el código fuente ni en Git, las credenciales se guardan en `IberoMuseos/keystore.properties` (ignorado en `.gitignore`, con plantilla en `keystore.properties.example`):

```properties
storeFile=release.jks
storePassword=TU_STORE_PASSWORD
keyAlias=iberomuseos
keyPassword=TU_KEY_PASSWORD
```

---

## 3. Configuración en Gradle (`IberoMuseos/app/build.gradle.kts`)

El archivo `IberoMuseos/app/build.gradle.kts` carga `keystore.properties` y define la configuración de firma con esquemas **V1 y V2**:

```kotlin
signingConfigs {
    create("release") {
        storeFile = file(keystoreProperties.getProperty("storeFile", "release.jks"))
        storePassword = keystoreProperties.getProperty("storePassword", System.getenv("KEYSTORE_PASSWORD") ?: "")
        keyAlias = keystoreProperties.getProperty("keyAlias", "iberomuseos")
        keyPassword = keystoreProperties.getProperty("keyPassword", System.getenv("KEY_PASSWORD") ?: "")
        enableV1Signing = true
        enableV2Signing = true
    }
}

buildTypes {
    release {
        isMinifyEnabled = false
        signingConfig = signingConfigs.getByName("release")
    }
}
```

---

## 4. Generación del APK Firmado por Terminal

Ubicarse dentro de la carpeta del proyecto Android (`IberoMuseos/`) y ejecutar el wrapper de Gradle:

```powershell
cd "C:\Users\retma\OneDrive\Escritorio\IberoMuseo\IberoMuseos"; .\gradlew.bat assembleRelease


## utilizar clean recompila nuevamente la app.
cd "C:\Users\retma\OneDrive\Escritorio\IberoMuseo\IberoMuseos"; .\gradlew.bat clean assembleRelease
```

- **Artefacto generado:** `IberoMuseos\app\build\outputs\apk\release\app-release.apk`

---

## 5. Verificación Criptográfica de la Firma (`apksigner`)

Para demostrar en vivo que el APK quedó correctamente firmado con V1 y V2:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.1.0\apksigner.bat" verify --verbose --print-certs "C:\Users\retma\OneDrive\Escritorio\IberoMuseo\IberoMuseos\app\build\outputs\apk\release\app-release.apk"
```

Resultado esperado:
- `Verifies`
- `Verified using v1 scheme (JAR signing): true`
- `Verified using v2 scheme (APK Signature Scheme v2): true`
- Datos del certificado del firmante (`Signer #1`).
