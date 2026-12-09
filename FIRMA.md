# Versión firmada (release)

La app ya está configurada para firmarse sola en cuanto exista `keystore.properties`.
Ese archivo y la llave quedan fuera de git (`.gitignore`).

## 1. Crear tu llave (una sola vez)

En PowerShell, dentro de la carpeta `cafe-android`:

```powershell
keytool -genkeypair -v -keystore recetas-cafe.jks -alias recetas -keyalg RSA -keysize 2048 -validity 10000
```

Te pedirá una contraseña y tus datos. **Guarda la llave y la contraseña en un lugar seguro**:
si las pierdes, no podrás publicar actualizaciones de la app con el mismo nombre.

## 2. Crear `keystore.properties`

En la misma carpeta, un archivo `keystore.properties` con:

```
storeFile=recetas-cafe.jks
storePassword=TU_CONTRASEÑA
keyAlias=recetas
keyPassword=TU_CONTRASEÑA
```

## 3. Compilar

- APK para instalar directo en un teléfono: `gradle assembleRelease`
  → `app/build/outputs/apk/release/app-release.apk`
- Paquete para Google Play: `gradle bundleRelease`
  → `app/build/outputs/bundle/release/app-release.aab`

La versión release pasa por R8 (minificación y recursos sin usar fuera): pesa unos 1,6 MB en vez de 12 MB.
Para cada nueva publicación, sube `versionCode` (y `versionName`) en `app/build.gradle.kts`.
