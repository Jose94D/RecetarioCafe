<p align="center">
  <img src="docs/banner.webp" alt="Recetas de café: del grano a la taza, paso a paso">
</p>

App Android con recetas de cafetería para preparar en casa o detrás de la barra. Reúne 19 bebidas paso a paso, con sus medidas, un cronómetro de extracción y las técnicas básicas del barista.

Funciona **sin conexión**, sin cuentas y sin anuncios. Solo usa internet para buscar actualizaciones, al abrir **Acerca de**.

> **Estado:** versión 1.0 terminada. Sigue la prueba de uso diario, preparando café de verdad, para ajustar las recetas.

## Capturas

<!-- Sin tabla: en una tabla GitHub ajusta cada columna al texto y las imágenes quedan de distinto tamaño. -->
<p align="center">
  <img src="docs/capturas/menu.png" width="240" alt="Menú: buscador, filtros y bebidas agrupadas por familia">
  <img src="docs/capturas/receta.png" width="240" alt="Receta del capuchino con la ilustración de sus capas y el cronómetro">
  <img src="docs/capturas/preparacion.png" width="240" alt="Ingredientes con selector simple o doble, cantidad y pasos de preparación">
</p>
<p align="center">
  <img src="docs/capturas/tecnicas.png" width="240" alt="Lista de técnicas básicas del barista">
  <img src="docs/capturas/extraccion.png" width="240" alt="Técnica de extracción con dibujos explicativos, calculadora 1:2 y cronómetro">
  <img src="docs/capturas/oscuro.png" width="240" alt="Receta del caramel macchiato en modo oscuro">
</p>

- **Menú:** bebidas por familia, con buscador, filtros y favoritos.
- **Receta:** la taza ilustrada capa por capa y el cronómetro de extracción.
- **Preparación:** ingredientes según la dosis y la cantidad, y pasos que se marcan al avanzar.
- **Técnicas:** lo esencial detrás de cada receta, más un glosario.
- **Extracción:** dibujos de cada momento, calculadora de proporción y cronómetro con el tiempo objetivo.
- **Modo oscuro:** sigue el tema del teléfono.

## Funciones

- **19 recetas** en cuatro familias, cada una con ingredientes, pasos y consejos del barista:

  | Familia | Bebidas |
  |---|---|
  | Solo espresso | Espresso, ristretto, lungo, americano |
  | Con leche | Macchiato, cortado, piccolo, flat white, capuchino, latte, latte macchiato |
  | Con sabor | Caramel macchiato, mocha, chai latte, café bombón, affogato |
  | Fríos | Latte helado, cold brew, espresso tonic |

- **Tazas ilustradas:** cada bebida se dibuja con sus capas, su vapor y su arte latte (corazón, tulipán o roseta).
- **Cronómetro de extracción** con el tiempo objetivo de cada bebida: indica cuándo cortar y, al detenerlo, si quedó corto o largo y cómo corregir la molienda.
- **Simple o doble:** al cambiar la dosis se ajustan los ingredientes y los pasos.
- **Cantidad:** multiplica los ingredientes para preparar hasta 12 bebidas.
- **Técnicas básicas:** nueve fichas con dibujos explicativos, desde moler y dosificar hasta el latte art, las leches vegetales y la limpieza. Cada receta enlaza a las que necesita.
- **Calculadora 1:2:** según los gramos de café, indica cuánto espresso debe caer en la taza.
- **Favoritos y buscador:** busca por nombre o ingrediente, sin importar los acentos.
- **Pensada para manos ocupadas:** la pantalla no se apaga durante la preparación y los pasos marcados se conservan.
- **Acerca de:** muestra la versión instalada y, si hay una más nueva en GitHub, sus novedades y un botón que la descarga e instala.
- **Atajos:** al mantener presionado el ícono se abre directo el cronómetro o las técnicas.

## Privacidad

La app no pide acceso a ubicación, cámara ni archivos, y no tiene analítica ni anuncios. Los favoritos y los pasos marcados se guardan en el teléfono.

Internet se usa solo al abrir **Acerca de**, para consultar en GitHub si hay una versión nueva y, si la aceptas, descargarla. La app no envía datos tuyos; como en cualquier visita, GitHub ve la dirección IP.

## Tecnología

| Pieza | Elección |
|---|---|
| Lenguaje e interfaz | Kotlin + Jetpack Compose (Material 3) |
| Ilustraciones y animaciones | Dibujadas en código con Canvas, sin imágenes |
| Datos | Recetas en el código; favoritos y pasos en SharedPreferences |
| Tipografía | [Cormorant Garamond](https://github.com/CatharsisFonts/Cormorant) (licencia SIL OFL 1.1) |
| Pruebas | JUnit 4 |
| Android mínimo | 8.0 (API 26) |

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
├── Recipes.kt               Las 19 recetas, el buscador y las cantidades
├── Techniques.kt            Las técnicas y el glosario
├── Drawings.kt              Dibujos que explican las técnicas
├── About.kt                 Acerca de y actualización desde GitHub
└── Theme.kt                 Colores y tipografía
app/src/test/                Pruebas automáticas
docs/
├── MANUAL-DESARROLLADOR.md  Cómo modificar, probar y publicar la app
├── banner.webp              Banner de este README
└── capturas/                Imágenes de este README
```

## Documentación

- [Manual de desarrollador](docs/MANUAL-DESARROLLADOR.md)
- [Firmar la app para publicarla](FIRMA.md)
- [Lista de trabajo](PENDIENTES.md)
