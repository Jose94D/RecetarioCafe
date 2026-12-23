# Manual de desarrollador

Guía para entender, modificar y publicar **Recetas de café**. Para saber qué hace la app, empieza por el [README](../README.md).

- [1. Primeros pasos](#1-primeros-pasos)
- [2. Cómo está organizada](#2-cómo-está-organizada)
- [3. Los datos: recetas y técnicas](#3-los-datos-recetas-y-técnicas)
- [4. Tareas frecuentes](#4-tareas-frecuentes)
- [5. Cómo funcionan las piezas](#5-cómo-funcionan-las-piezas)
- [6. Diseño y accesibilidad](#6-diseño-y-accesibilidad)
- [7. Pruebas](#7-pruebas)
- [8. Publicar una versión](#8-publicar-una-versión)
- [9. Limitaciones conocidas](#9-limitaciones-conocidas)
- [10. Problemas comunes](#10-problemas-comunes)

## 1. Primeros pasos

Necesitas Android Studio reciente, que incluye el JDK, y el SDK de Android con la API 37.

1. Abre la carpeta del proyecto con *File → Open*. Android Studio descarga lo necesario y crea `local.properties` con la ruta de tu SDK; ese archivo no se sube a Git.
2. Elige un teléfono o emulador con Android 8.0 o superior.
3. Presiona ▶ (Run).

Desde la terminal, en la carpeta del proyecto:

| Para | Windows | macOS y Linux |
|---|---|---|
| Compilar | `.\gradlew.bat assembleDebug` | `./gradlew assembleDebug` |
| Compilar e instalar en el teléfono conectado | `.\gradlew.bat installDebug` | `./gradlew installDebug` |
| Correr las pruebas | `.\gradlew.bat testDebugUnitTest` | `./gradlew testDebugUnitTest` |

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

### Versiones

| Pieza | Versión | Dónde se cambia |
|---|---|---|
| Gradle | 9.8.2 | `gradle/wrapper/gradle-wrapper.properties` |
| Plugin de Android (AGP) | 9.4.1 | `build.gradle.kts` |
| Plugin de Compose para Kotlin | 2.4.21 | `build.gradle.kts` |
| Compose (BOM) | 2026.09.00 | `app/build.gradle.kts` |
| Android | mínimo 26, objetivo 36, compilación 37 | `app/build.gradle.kts` |

AGP 9 ya incluye Kotlin, por eso no aparece el plugin `kotlin-android`.

## 2. Cómo está organizada

Es una app de una sola actividad, hecha con Jetpack Compose. No tiene base de datos ni ViewModels, y solo usa la red para buscar actualizaciones: el contenido vive en el código y el estado, en la función `App`.

| Archivo | Responsabilidad |
|---|---|
| `MainActivity.kt` | Punto de entrada. Traduce los atajos del ícono y la notificación a la pantalla inicial |
| `Screens.kt` | Navegación (`App`), las pantallas principales y sus tarjetas, incluido el cronómetro |
| `Recipes.kt` | Modelo `Coffee`, las recetas, el buscador y el cálculo de dosis y cantidades |
| `Techniques.kt` | Modelo `Technique`, las técnicas, el glosario y los enlaces desde las recetas |
| `Drawings.kt` | Dibujos que explican las técnicas |
| `Language.kt` | El idioma y la traducción al inglés de recetas, técnicas y glosario |
| `About.kt` | Pantalla "Acerca de" y actualización desde GitHub |
| `Reminder.kt` | Recordatorio del cold brew: alarma, notificación y tarjeta |
| `Cup.kt` | Dibujo de las tazas: capas, vapor, decoración y arte latte |
| `Brewers.kt` | Dibujo de los aparatos sin máquina, en el lugar de la taza |
| `Intro.kt` | Animación de inicio |
| `Theme.kt` | Colores claros y oscuros, tipografía y curva de animación |

Todos están en `app/src/main/java/com/recetas/cafe/`. Los textos de la interfaz están en `app/src/main/res/values-es/strings.xml` (español) y `app/src/main/res/values/strings.xml` (inglés).

### Navegación

No usa la librería Navigation. Una sola variable, `selected`, decide qué pantalla se ve:

```mermaid
flowchart LR
    Intro --> Menu["Menú<br/>selected = null"]
    Menu --> Receta["Receta<br/>id de Coffee"]
    Menu --> Acerca["Acerca de<br/>acerca"]
    Menu --> Lista["Lista de técnicas<br/>tecnicas"]
    Menu -->|desde el buscador| Tecnica
    Receta --> Tecnica["Técnica<br/>id que empieza con tec-"]
    Lista --> Tecnica
```

- `open(id)` abre una pantalla. Si es una técnica, guarda en `origin` desde dónde se llegó.
- `back()` vuelve: una técnica regresa a su `origin`; lo demás, al menú.
- `SaveableStateHolder` conserva la posición y la dosis de una receta mientras se mira una de sus técnicas.

### Qué se guarda

Todo está en `SharedPreferences`, en el archivo `pasos`:

| Clave | Valor |
|---|---|
| `favoritos` | Conjunto con los `id` de las bebidas favoritas |
| `nota-` y el `id` de la receta | Nota personal, de hasta 200 letras. La lee y guarda `NoteCard` |
| `aviso-cold-brew` | Hora del recordatorio, en milisegundos. Se borra al avisar o cancelar |
| `<id>` de una receta o técnica | Conjunto con los pasos marcados, contados desde 0 |

> **No cambies el `id` de una receta o técnica ya publicada:** quienes usan la app perderían su favorito y sus pasos marcados.

## 3. Los datos: recetas y técnicas

### Receta (`Coffee`)

| Campo | Qué es |
|---|---|
| `id` | Identificador único, en minúsculas y con guiones |
| `name`, `tagline`, `size` | Nombre, descripción corta y volumen |
| `family` | Grupo del menú: `Solo`, `Leche`, `Sabor` o `Frio` |
| `vessel` | `Taza` (con asa y plato) o `Vaso` |
| `scale` | Tamaño del dibujo; `1f` es el vaso de 350 ml |
| `layers` | Capas de la bebida, de abajo hacia arriba |
| `steps`, `tips`, `ingredients` | Pasos, consejos e ingredientes |
| `note` | Nota bajo los pasos (opcional) |
| `deco` | `Caramel`, `Cinnamon`, `Ice` o `None` |
| `art` | Arte latte: `Heart`, `Rosetta`, `Tulip` o `None` |
| `shot` | Segundos de extracción. Por defecto `25..30`; `null` oculta el cronómetro |
| `startDouble` | Si el selector parte en doble. Por defecto, sí |
| `perDrink` | `false` si la receta rinde una tanda completa, como el cold brew: oculta el selector de cantidad |

### Reglas de escritura

Estas cuatro convenciones hacen funcionar la receta. Si no se siguen, la app no falla, pero muestra datos equivocados.

**1. Simple o doble: `{simple|doble}`.** Vale en pasos e ingredientes, y hace aparecer el selector.

```text
Extraer {25–30 ml|36–40 ml}  →  simple: "Extraer 25–30 ml"  ·  doble: "Extraer 36–40 ml"
```

**2. La medida va al inicio del ingrediente.** Solo se multiplica un número entero, o un rango, en `g` o `ml` y seguido de más texto. El rango lleva guion largo (`–`), no el corto (`-`).

| Ingrediente | Con cantidad 2 |
|---|---|
| `18 g de café` | `36 g de café` |
| `120–150 ml de leche` | `240–300 ml de leche` |
| `Hielo` | `Hielo` |
| `Leche (200 ml)` | Sin cambios: la medida no está al inicio |
| `120-150 ml de leche` | Sin cambios: guion corto |

**3. La leche que se vaporiza va entre corchetes en el paso.** Es lo único de los pasos que se multiplica por la cantidad, porque se prepara junta. Debe ser la misma medida del ingrediente.

```text
Vaporizar [200 ml] de leche  →  con cantidad 3: "Vaporizar 600 ml de leche"
Poner 15 ml de jarabe        →  igual: se repite en cada bebida
```

**4. Las palabras de los pasos crean los enlaces a técnicas.** Lo decide `Coffee.techniques()`:

| Si la receta… | Enlaza a |
|---|---|
| dice "portafiltro" o "prensar" | Moler y dosificar, Distribuir y compactar |
| tiene `shot` | Extraer el espresso |
| dice "vaporizar" | Texturizar la leche, Leches vegetales |
| tiene `art` | Dibujos con la espuma |

### Capas de la taza

Cada `Layer(desde, hasta, líquido, etiqueta)` usa fracciones de la altura: `0f` es el fondo y `1f`, el borde. Cada capa debe empezar donde termina la anterior.

```kotlin
listOf(
    Layer(0f, .3f, Liquid.Esp, "Espresso"),
    Layer(.3f, .6f, Liquid.Milk, "Leche"),
    Layer(.6f, .92f, Liquid.Foam, "Espuma 2–3 cm"),
)
```

### Técnica (`Technique`)

Tiene `id` (empieza con `tec-`), `name`, `tagline`, `steps` y `tips`. Además:

- `shot` agrega la calculadora y el cronómetro.
- `panels` son sus tres dibujos explicativos, cada uno con título, detalle y la función que lo pinta.
- `cups` muestra las tazas de esas recetas, que deben tener arte latte.
- Sus pasos no admiten `{simple|doble}`.

## 4. Tareas frecuentes

### Agregar una receta

Añade un `Coffee` a la lista `COFFEES` de `Recipes.kt`. Dentro de cada familia, el menú sigue el orden de la lista.

```kotlin
Coffee(
    "vienes", "Café vienés", Family.Sabor, "Espresso cubierto de crema batida.", "120 ml", Vessel.Taza, .55f,
    listOf(
        Layer(0f, .6f, Liquid.Esp, "Espresso"),
        Layer(.6f, .9f, Liquid.Foam, "Crema batida"),
    ),
    listOf(
        "Extraer un espresso {simple|doble} en la taza.",
        "Cubrir con la crema batida, sin revolver.",
    ),
    tips = listOf("Bate la crema a medio punto: debe flotar y seguir siendo suave."),
    ingredients = listOf(Grind, "40 ml de crema para batir"),
),
```

`Grind` es el ingrediente habitual: `{7–9 g|18 g} de café molido fino`.

El menú, el buscador, los favoritos, el dibujo y los enlaces se actualizan solos. Después:

1. Agrega a `ENGLISH`, en `Language.kt`, la traducción de cada texto nuevo. La prueba `todo texto tiene su traduccion` dice cuáles faltan.
2. Corre las pruebas. Las de búsqueda comparan listas exactas: si la nueva receta coincide con una de ellas, actualiza el resultado esperado.
3. Mírala en el teléfono, en los dos idiomas y en modo claro y oscuro.
4. Actualiza el número de recetas del README.

### Agregar un método sin máquina

Es una receta más, de la familia `Manual`, con dos datos propios:

- `brewer` elige el aparato que se dibuja. Uno nuevo va en el enum `Brewer` y necesita en `Brewers.kt` su contorno (`inside`) y sus piezas (`drawBrewer`). Se dibuja en 100 × 100, y las capas usan esa misma altura.
- `stages` son las etapas del cronómetro guiado: `Stage(segundo, "Qué hacer.")`. Parten en 0, van en orden y la última marca el final. Si el tiempo no es fijo, como en la moka, déjala vacía.

Usa `shot = null`, porque lleva un solo cronómetro, y `perDrink = false`, porque los tiempos dependen de la cantidad.

### Agregar una técnica o un término

- **Técnica:** añade un `Technique` a `TECHNIQUES`, en `Techniques.kt`, con sus tres `panels`. Cada dibujo es una función de `Drawings.kt` que pinta en un cuadro de 100 × 100; reutiliza sus piezas, como `metalRect`, `arrow` o `shotCup`. Para enlazarla desde recetas, agrega su regla en `Coffee.techniques()`.
- **Término:** añade `"Término" to "Definición."` al grupo que corresponda de `TERMS`, en orden alfabético.
- En ambos casos, agrega también su traducción en `Language.kt`.

### Agregar un ingrediente visible, una decoración o un arte latte

- **Líquido:** agrega su color al enum `Liquid`, en `Recipes.kt`.
- **Decoración:** agrégala a `Deco`, dibújala en `drawCup` y ubica su etiqueta en `labels`, ambos en `Cup.kt`.
- **Arte latte:** agrégalo a `Art` y dibújalo en `drawLatteArt`.

### Agregar una familia

Añádela al enum `Family`. El filtro y la sección del menú aparecen solos.

### Agregar un atajo al ícono

1. Agrega un `<shortcut>` en `res/xml/shortcuts.xml`, con su propia `action`.
2. Agrega su ícono en `res/drawable/` y sus textos en los dos `strings.xml`.
3. Asocia esa acción con el `id` de una pantalla en `MainActivity.kt`.

### Cambiar un color

Edita `Light` y `Dark` en `Theme.kt`. Si cambias `bg`, cambia también el color `crema` en `values/themes.xml` (claro) y `values-night/colors.xml` (oscuro): es el fondo que se ve antes de que cargue la app.

## 5. Cómo funcionan las piezas

### Dosis, cantidad y búsqueda

Son funciones puras, en `Recipes.kt`:

| Función | Qué hace |
|---|---|
| `pick(texto, double)` | Elige un lado de cada `{simple\|doble}` |
| `times(ingrediente, n)` | Multiplica la medida inicial |
| `matchesAll(búsqueda, partes)` | Exige todas las palabras, en cualquier orden, sin distinguir tildes ni mayúsculas |

Un ingrediente en pantalla es `times(pick(item, double), count)`: primero la dosis, después la cantidad. Un paso es `scaled(pick(step, double), count)`, que solo multiplica lo que va entre corchetes.

`jugs` calcula en cuántas jarras vaporizar la leche, con unos 400 ml (`JUG`) en cada una.

### Dibujo de la taza

`Cup.kt` dibuja en un espacio virtual de 300 de ancho, que luego se escala a la pantalla. `CupGeom` calcula la forma a partir de `scale`.

- `CupIcon` es la taza pequeña y fija del menú.
- `CupFigure` es la grande: se llena capa por capa, luego aparece la decoración y al final se vierte el arte latte.

Las etiquetas se separan solas para no encimarse. En las bebidas con hielo no se dibuja vapor.

### Cronómetro

`TimerCard` recibe el rango objetivo y cambia de mensaje según el tiempo: antes, dentro o después del rango. Vibra al entrar y al salir de él, y se detiene solo a los 90 segundos. Su estado (`ShotTimer`) se guarda en la pantalla, para que siga contando al girar el teléfono.

`BrewTimerCard` es el cronómetro guiado de los métodos sin máquina: muestra la etapa actual, la siguiente y cuánto falta, vibra en cada cambio y se detiene en la última. Los dos usan `TimerFrame`, que tiene el conteo, la vibración, el anillo y el botón.

### Recordatorio del cold brew

`Reminder` guarda la hora y programa el aviso; `ReminderReceiver` lo entrega. Todo pasa por `sync()`: si la hora llegó, avisa; si falta, programa las alarmas. También se llama al reiniciar el teléfono y al actualizar la app, porque Android borra las alarmas en esos casos.

Hay dos alarmas para la misma hora y ninguna es exacta, para no pedir un permiso especial. Una tiene 10 minutos de margen, pero espera si el teléfono está en reposo profundo; la otra lo despierta, con hasta una hora de margen. La primera que llega avisa y borra la hora, así que la segunda no hace nada.

El permiso de notificaciones se pide solo al tocar el botón. Si está rechazado, la tarjeta ofrece abrir los ajustes.

### Actualizaciones

Al abrir "Acerca de", `Updater.check` consulta el último release del repositorio en GitHub y compara su etiqueta con el `versionName` instalado. Si es más nueva, muestra sus novedades y el botón **Actualizar**, que descarga el APK a la caché y abre el instalador de Android.

- `isNewer` compara número por número: `1.10` es más nueva que `1.9`.
- `releaseNotes` muestra solo la primera sección de las notas del release o, con la app en inglés, la titulada `## What's new`.
- `Updater` vive fuera de la pantalla, para que girar el teléfono no corte la descarga.

### Idioma

Las recetas y técnicas se escriben en español y se traducen con el mapa `ENGLISH` de `Language.kt`, cuya clave es el texto exacto en español.

- Al abrir, `MainActivity` aplica el idioma elegido en "Acerca de" o, si no se eligió, el del teléfono: español si está en español e inglés en cualquier otro caso. Al cambiarlo, la pantalla se crea de nuevo.
- Las pantallas usan `recipes`, `techniques` y `terms`, que vienen en el idioma actual. `COFFEES`, `TECHNIQUES` y `TERMS` son siempre los originales.
- Los favoritos, las notas y los pasos marcados se guardan por `id`, así que no dependen del idioma.
- Las técnicas de cada receta se deducen siempre del texto en español.
- Si cambias un texto en español, cambia también su clave en `ENGLISH`: sin ella, se vería en español. Las pruebas lo detectan.

### Animaciones

- **`Gentle`** (`Theme.kt`) es la curva de casi todas. Úsala para que el movimiento se sienta igual en toda la app.
- **`FadeUp`** hace aparecer los elementos en cascada, una sola vez por sesión.
- **`cupBounds`** une la taza del menú con la de la receta, para que una crezca hasta ser la otra.
- **`phase(t, inicio, duración)`** divide una animación larga en tramos; la usan la intro y el arte latte.

## 6. Diseño y accesibilidad

- **Colores:** siempre desde `LocalPalette.current`, nunca escritos en la pantalla. La franja superior es igual en ambos modos.
- **Tipografía:** `Display` (Cormorant Garamond) para títulos y números; la del sistema para el resto.
- **Textos:** los de la interfaz van en los dos `strings.xml`, con `plurals` cuando llevan cantidad. Los de recetas y técnicas van en el código, con su traducción en `Language.kt`.
- **Idioma:** textos, comentarios y nombres de pruebas en español; los nombres del código, en inglés.
- **Zonas táctiles:** al menos 48 dp. Los filtros del menú son la excepción visual, con 40 dp.
- **Lectores de pantalla:** marca los títulos con `heading()` y describe los dibujos y símbolos con `contentDescription`.
- **Texto grande y pantallas anchas:** revisa con la letra del sistema al máximo y en horizontal. La receta pasa a dos columnas desde 760 dp.
- **Dependencias:** antes de agregar una, comprueba si Compose o Kotlin ya lo resuelven.

## 7. Pruebas

Están en `app/src/test/java/com/recetas/cafe/RecipesTest.kt`. Son 33 y corren en el computador, sin emulador.

| Grupo | Qué protege |
|---|---|
| Simple o doble | Que cada opción se resuelva y no queden llaves a la vista |
| Cantidad | Que se multipliquen las medidas, y solo ellas |
| Búsqueda | Tildes, mayúsculas y varias palabras |
| Enlaces | Que cada receta lleve a sus técnicas |
| Cronómetro guiado | Que cada segundo caiga en su etapa y que las etapas estén en orden |
| Datos | Identificadores únicos, fichas completas con sus dibujos, términos ordenados y capas que encajan |
| Inglés | Que nada quede sin traducir, que coincidan números y opciones, y que búsqueda, cantidades y enlaces funcionen igual |
| Actualizaciones | Comparación de versiones y novedades del release |

No cubren pantallas ni animaciones. Antes de publicar, revisa a mano:

- [ ] La animación de inicio, y que al tocarla se salte
- [ ] Una receta con arte latte, una con hielo y una sin cronómetro (chai latte)
- [ ] Simple, doble y varias bebidas
- [ ] El cronómetro completo, incluida la vibración (en un teléfono real)
- [ ] El cronómetro guiado de un método sin máquina, hasta el final
- [ ] Favoritos, notas y pasos marcados, después de cerrar y abrir la app
- [ ] El botón atrás: receta → técnica → receta → menú
- [ ] Los dos atajos del ícono
- [ ] El recordatorio del cold brew: aceptar y rechazar el permiso, cancelar, y que llegue con la app cerrada
- [ ] Acerca de, con y sin conexión
- [ ] Cambiar de idioma y volver a abrir la app
- [ ] Modo oscuro, letra grande y pantalla horizontal

Para probar como si fuera la primera vez, borra los datos de la app. **Esto elimina los favoritos, notas y pasos marcados de ese dispositivo:**

```bash
adb shell pm clear com.recetas.cafe
```

## 8. Publicar una versión

La primera vez, crea la llave de firma siguiendo [FIRMA.md](../FIRMA.md). Nunca subas la llave ni `keystore.properties` a Git: ya están en `.gitignore`.

Para cada versión:

1. En `app/build.gradle.kts`, sube `versionCode` en 1 y actualiza `versionName`.
2. Corre las pruebas y la revisión a mano de la sección 7.
3. Genera el archivo:

   | Para | Comando (Windows) | Resultado |
   |---|---|---|
   | Instalar directo | `.\gradlew.bat assembleRelease` | `app/build/outputs/apk/release/app-release.apk` |
   | Google Play | `.\gradlew.bat bundleRelease` | `app/build/outputs/bundle/release/app-release.aab` |

4. Pruébala instalada: esta versión pasa por R8, que optimiza el código y podría comportarse distinto a la de desarrollo.

5. Publica el release en GitHub, para que la app lo ofrezca como actualización:
   - **Etiqueta:** `v` seguida del `versionName`, por ejemplo `v1.1`.
   - **Archivo:** un solo `.apk`, el firmado. No lo marques como *pre-release*: la app no los ve.
   - **Notas:** empieza con `## Novedades` y una lista. Lo que vaya después, en otra sección, no se muestra en la app. Agrega `## What's new` con lo mismo en inglés, para quien use la app en ese idioma.

   Firma siempre con la misma llave: Android rechaza la actualización si cambia.

### Página web

La [página del proyecto](https://jose94d.github.io/RecetarioCafe/) es `docs/index.html`, sin herramientas de compilación. GitHub Pages la publica desde la carpeta `docs` de `main`.

- La versión y el tamaño del APK se leen solos del último release. El botón y el código QR dependen de que el archivo se llame `RecetasDeCafe.apk`.
- La carta y el celular interactivo de la portada (5 recetas) son copias de `Recipes.kt`: si cambias una receta, actualízala también ahí.
- Está en español e inglés: cada texto va dos veces, en un `<span class="es">` y un `<span class="en">`, y en el celular interactivo como `[español, inglés]`. Cambia siempre los dos.
- Usa las imágenes de `docs/capturas`, y las de `docs/capturas/en` en inglés: se renueva al cambiarlas.

## 9. Limitaciones conocidas

- **Los pasos marcados se guardan por posición.** Si una actualización quita o reordena pasos, pueden quedar marcas en el paso equivocado.
- **La cantidad solo cambia los ingredientes y la leche de los pasos.** El resto se describe para una bebida, y la app avisa que se repite.
- **Los atajos del ícono siguen el idioma del teléfono,** no el elegido en "Acerca de": sus textos los muestra Android. Lo mismo pasa con el nombre bajo el ícono.
- **El nombre del paquete está repetido** en `shortcuts.xml` y `MainActivity.kt`. Si cambia `applicationId`, hay que actualizarlos.

## 10. Problemas comunes

| Síntoma | Solución |
|---|---|
| `gradlew.bat` no se reconoce | En PowerShell se escribe `.\gradlew.bat` |
| `JAVA_HOME is not set` | Apúntala al JDK de Android Studio, la carpeta `jbr` dentro de su instalación |
| `SDK location not found` | Abre el proyecto una vez en Android Studio, que crea `local.properties` |
| El emulador se cierra o queda en negro | Inícialo con `-gpu host` |
| El APK de release no se instala | Sin `keystore.properties` queda sin firmar: ver [FIRMA.md](../FIRMA.md) |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | La instalada tiene otra firma. Hay que desinstalarla, lo que borra sus datos |
| "Tienes la última versión", pero hay una más nueva | La etiqueta no supera al `versionName` instalado, el release es borrador o *pre-release*, o le falta el `.apk` |
| No aparece el selector simple o doble | Falta un `{simple\|doble}` en los pasos o ingredientes |
| Un ingrediente no se multiplica | Revisa la regla 2 de la [sección 3](#reglas-de-escritura) |
