<p align="center">
  <img src="docs/banner.webp" alt="Recetas de café: del grano a la taza, paso a paso">
</p>

<p align="center">
  <a href="https://jose94d.github.io/RecetarioCafe/"><b>Página web</b></a> ·
  <a href="https://github.com/Jose94D/RecetarioCafe/releases/latest/download/RecetasDeCafe.apk"><b>Descargar APK</b></a> ·
  <a href="#instalar">Instalar</a> ·
  <a href="docs/MANUAL-DESARROLLADOR.md">Manual del desarrollador</a>
</p>

App Android con recetas de **cafetería** para preparar en casa o detrás de la barra. Reúne 23 bebidas paso a paso, con sus medidas, cronómetros y las técnicas básicas del barista. Incluye métodos sin máquina: prensa francesa, V60, AeroPress y moka. Está en **español e inglés**.

Funciona **sin conexión**, sin cuentas y sin anuncios. Los favoritos, las notas y los pasos marcados se guardan en el dispositivo. Internet solo se usa al abrir **Acerca de**, para buscar una versión nueva y descargarla.

> Para usar la app, el punto de partida es [Instalar](#instalar). Para trabajar en el código, el [Manual del desarrollador](docs/MANUAL-DESARROLLADOR.md).

> **Estado:** todas las funciones principales andan, probadas en el emulador. Sigue la prueba de uso diario, preparando café de verdad, para ajustar las recetas.

## Capturas

<!-- Tira horizontal: GitHub deja deslizar de lado las tablas que no caben. Los &nbsp; bajo cada título fijan el ancho de la columna: sin ellos GitHub achica las imágenes para que la tabla quepa. -->
<table>
  <tr>
    <td><img src="docs/capturas/menu.png" width="230" alt="Menú: buscador, filtros y bebidas agrupadas por familia"></td>
    <td><img src="docs/capturas/receta.png" width="230" alt="Receta del capuchino con la ilustración de sus capas y el cronómetro"></td>
    <td><img src="docs/capturas/preparacion.png" width="230" alt="Ingredientes con selector simple o doble, cantidad y pasos de preparación"></td>
    <td><img src="docs/capturas/tecnicas.png" width="230" alt="Lista de técnicas básicas del barista"></td>
    <td><img src="docs/capturas/extraccion.png" width="230" alt="Técnica de extracción con dibujos explicativos, calculadora 1:2 y cronómetro"></td>
    <td><img src="docs/capturas/acerca.png" width="230" alt="Acerca de: versión instalada, idioma, actualizaciones, desarrollador, página web y repositorio"></td>
    <td><img src="docs/capturas/oscuro.png" width="230" alt="Receta del caramel macchiato en modo oscuro"></td>
  </tr>
  <tr>
    <td align="center"><b>Menú</b><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</td>
    <td align="center"><b>Receta</b><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</td>
    <td align="center"><b>Preparación</b><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</td>
    <td align="center"><b>Técnicas básicas</b><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</td>
    <td align="center"><b>Extracción</b><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</td>
    <td align="center"><b>Acerca de</b><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</td>
    <td align="center"><b>Modo oscuro</b><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</td>
  </tr>
</table>

<sub>Desliza hacia el lado para ver todas las pantallas.</sub>

- **Menú:** bebidas por familia, con buscador por nombre o ingrediente (sin importar los acentos), filtros y favoritos.
- **Receta:** la taza ilustrada capa por capa y el cronómetro de extracción.
- **Preparación:** ingredientes según la dosis y la cantidad, y pasos que se marcan al avanzar.
- **Técnicas básicas:** lo esencial detrás de cada receta, más un glosario ordenado por temas.
- **Extracción:** dibujos de cada momento, calculadora de proporción y cronómetro con el tiempo objetivo.
- **Acerca de:** la versión instalada, el idioma, si hay una versión más nueva para actualizar, el desarrollador y los enlaces a la página y al repositorio.
- **Animación de apertura:** una taza se prepara y aparece el nombre; se salta con un toque.
- **Modo claro y oscuro:** sigue el tema del teléfono.
- **Interfaz:** Material 3 con colores de cafetería y la fuente Cormorant Garamond incluida en la app.

## Funciones

**Ya funcionan:**

- **23 recetas** en cinco familias, cada una con ingredientes, pasos y consejos del barista:

  | Familia | Bebidas |
  |---|---|
  | Solo espresso | Espresso, ristretto, lungo, americano |
  | Con leche | Macchiato, cortado, piccolo, flat white, capuchino, latte, latte macchiato |
  | Con sabor | Caramel macchiato, mocha, chai latte, café bombón, affogato |
  | Fríos | Latte helado, cold brew, espresso tonic |
  | Sin máquina | Prensa francesa, V60, AeroPress, moka |

- **Tazas ilustradas:** cada bebida se dibuja con sus capas, su vapor y su arte latte (corazón, tulipán o roseta).
- **Cronómetro de extracción** con el tiempo objetivo de cada bebida: indica cuándo cortar y, al detenerlo, si quedó corto o largo y cómo corregir la molienda.
- **Cronómetro guiado** para prensa francesa, V60 y AeroPress: dice qué hacer en cada momento, cuánto falta para la etapa siguiente y vibra al cambiar.
- **Recordatorio del cold brew:** avisa con una notificación cuando se cumplen las 12 horas de reposo, aunque la app esté cerrada.
- **Simple o doble:** al cambiar la dosis se ajustan los ingredientes y los pasos.
- **Cantidad:** calcula los ingredientes para preparar hasta 12 bebidas, la leche que se vaporiza en total y en cuántas jarras.
- **Técnicas básicas:** diez fichas con dibujos explicativos, desde moler y dosificar hasta el latte art, las leches vegetales, el café sin máquina y la limpieza. Cada receta enlaza a las que necesita.
- **Calculadora 1:2:** según los gramos de café, indica cuánto espresso debe caer en la taza.
- **Nota personal:** guarda tu ajuste en cada receta, como el punto del molino o los gramos.
- **Favoritos:** marca tus bebidas con la estrella y fíltralas en el menú.
- **Pensada para manos ocupadas:** la pantalla no se apaga durante la preparación y los pasos marcados se conservan.
- **Actualizaciones:** en **Acerca de**, la app avisa si hay una versión nueva en GitHub, muestra sus novedades y con un botón la descarga y abre el instalador.
- **Español e inglés:** sigue el idioma del teléfono y se puede cambiar en **Acerca de**.
- **Atajos:** al mantener presionado el ícono se abre directo el cronómetro o las técnicas.

**Próximos pasos:**

- Llave de firma propia y publicación en Google Play.

## Privacidad

- La app no pide acceso a ubicación, cámara, micrófono ni archivos, y no tiene analítica ni anuncios.
- El permiso de notificaciones es opcional: solo se pide al activar el recordatorio del cold brew.
- Los favoritos, las notas y los pasos marcados se guardan en el teléfono.
- Internet solo se usa al abrir **Acerca de**, para preguntarle a GitHub si hay una versión nueva, y para descargarla si aceptas. La app no envía datos tuyos; como en cualquier visita, GitHub ve la dirección IP.

## Tecnología

| Pieza | Elección |
|---|---|
| Lenguaje e interfaz | Kotlin + Jetpack Compose (Material 3) |
| Ilustraciones y animaciones | Dibujadas en código con Canvas, sin imágenes |
| Datos | Recetas en el código; favoritos, notas y pasos en SharedPreferences |
| Tipografía | [Cormorant Garamond](https://github.com/CatharsisFonts/Cormorant) (licencia SIL OFL 1.1) |
| Pruebas | JUnit 4 |
| Android mínimo | 8.0 (API 26) |

## Instalar

Requiere Android 8.0 o superior.

1. Descarga el `.apk` desde la [página web](https://jose94d.github.io/RecetarioCafe/) o desde [la última versión](https://github.com/Jose94D/RecetarioCafe/releases/latest), o compílalo (ver [Compilar](#compilar)) y cópialo al teléfono.
2. Ábrelo. La primera vez Android pide permitir "instalar apps desconocidas" para la app de archivos: acéptalo y vuelve atrás.
3. Presiona **Instalar**.

Para actualizar, usa el botón de **Acerca de** o instala el `.apk` nuevo encima del anterior: los favoritos y las notas se conservan. Si tenías una versión compilada por ti, Android pedirá desinstalarla antes, porque está firmada con otra llave.

## Compilar

Requisitos: Android Studio reciente (incluye el JDK y el SDK de Android con la API 37).

**Desde Android Studio:** *File → Open*, elige la carpeta del proyecto y presiona ▶ (Run).

**Desde la terminal:**

```bash
./gradlew assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`. Las pruebas se corren con `./gradlew testDebugUnitTest`.

Para generar la versión firmada, sigue los pasos de [FIRMA.md](FIRMA.md).

## Estructura

```
app/src/main/java/com/recetas/cafe/
├── MainActivity.kt          Punto de entrada y atajos del ícono
├── Intro.kt                 Animación de inicio
├── Screens.kt               Menú, receta, técnicas y cronómetro
├── Cup.kt                   Dibujo de las tazas
├── Brewers.kt               Dibujo de la prensa, el V60, la AeroPress y la moka
├── Recipes.kt               Las 23 recetas, el buscador y las cantidades
├── Techniques.kt            Las técnicas y el glosario
├── Drawings.kt              Dibujos que explican las técnicas
├── Language.kt              El idioma y la traducción de recetas y técnicas al inglés
├── About.kt                 Acerca de y actualización desde GitHub
└── Theme.kt                 Colores y tipografía
app/src/main/assets/licenses/ Licencia de la fuente (OFL)
app/src/test/                Pruebas automáticas
docs/
├── MANUAL-DESARROLLADOR.md  Cómo modificar, probar y publicar la app
├── index.html               Página web del proyecto (GitHub Pages), con fonts/, icon.svg, qr.svg y og.png
├── banner.webp              Banner de este README
└── capturas/                Imágenes de este README y de la página; en/ tiene las de inglés
```

## Nota de uso

Las medidas y los tiempos son un punto de partida: cada café, molino y máquina pide sus ajustes.

## Documentación

- [Página web](https://jose94d.github.io/RecetarioCafe/): presentación de la app en español e inglés, con descarga y capturas. Es `docs/index.html`, publicada con GitHub Pages desde la carpeta `docs` de `main`: cada cambio que se sube ahí se publica solo.
- [Manual del desarrollador](docs/MANUAL-DESARROLLADOR.md): arquitectura, datos, reglas de escritura de las recetas, pruebas, publicación y cómo extender la app
- [Firmar la app](FIRMA.md): crear la llave y generar la versión para publicar
- [Lista de trabajo](PENDIENTES.md): etapas hechas e ideas descartadas

## Licencia

El código de Recetas de café se distribuye bajo la [licencia MIT](LICENSE): puedes usarlo, copiarlo y modificarlo, manteniendo el aviso de copyright. La fuente Cormorant Garamond tiene su propia licencia, la [SIL Open Font License 1.1](app/src/main/assets/licenses/CormorantGaramond-OFL.txt).
