# Crea la llave de firma y keystore.properties. Se ejecuta una sola vez; ver FIRMA.md.
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if ((Test-Path recetas-cafe.jks) -or (Test-Path keystore.properties)) { throw 'Ya existe una llave o keystore.properties: no se toca nada.' }

$keytool = @("$env:JAVA_HOME\bin\keytool.exe", "$env:ProgramFiles\Android\Android Studio\jbr\bin\keytool.exe") | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $keytool) { throw 'No se encontro keytool. Instala Android Studio o define JAVA_HOME.' }

function Read-Password($label) {
    [Runtime.InteropServices.Marshal]::PtrToStringBSTR([Runtime.InteropServices.Marshal]::SecureStringToBSTR((Read-Host $label -AsSecureString)))
}
$pass = Read-Password 'Inventa una contrasena (solo letras y numeros, 12 o mas)'
if ($pass -notmatch '^[A-Za-z0-9]{12,}$') { throw 'Usa solo letras (sin tildes ni enie) y numeros, 12 o mas. Vuelve a ejecutar.' }
if ($pass -cne (Read-Password 'Repitela')) { throw 'No coinciden. Vuelve a ejecutar.' }

# Por variable de entorno, para que la contrasena no quede en la linea de comandos.
$env:CAFE_PASS = $pass
$ErrorActionPreference = 'Continue'
& $keytool -genkeypair -keystore recetas-cafe.jks -alias recetas -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=Jose94D' -storepass:env CAFE_PASS -keypass:env CAFE_PASS
$code = $LASTEXITCODE
Remove-Item Env:CAFE_PASS
if ($code -ne 0) { throw 'keytool fallo: no se creo la llave.' }
"storeFile=recetas-cafe.jks", "storePassword=$pass", "keyAlias=recetas", "keyPassword=$pass" | Set-Content keystore.properties -Encoding ascii
Write-Host 'Listo. Guarda una copia de recetas-cafe.jks y la contrasena en un lugar seguro.'
