/*
 * Las recetas y sus cálculos: buscador, dosis y cantidades. No dibuja nada, por eso se puede probar sin emulador.
 * Para agregar una receta, añádela a [COFFEES]; los pasos están en docs/MANUAL-DESARROLLADOR.md.
 */
package com.recetas.cafe

import androidx.compose.ui.graphics.Color
import java.text.Normalizer

/** Grupos del menú, en el orden en que aparecen. */
enum class Family(val spanish: String) {
    Solo("Solo espresso"), Leche("Con leche"), Sabor("Con sabor"), Frio("Fríos"), Manual("Sin máquina");

    val title get() = spanish.tr()
}

/** Recipiente: la taza se dibuja con asa y plato; el vaso, con un brillo. */
enum class Vessel(val spanish: String) {
    Taza("Taza"), Vaso("Vaso");

    val title get() = spanish.tr()
}

/** Adorno de la bebida. [label] es su etiqueta junto al dibujo. */
enum class Deco(val spanish: String) {
    None(""), Caramel("Caramelo"), Cinnamon("Canela"), Ice("Hielo");

    val label get() = spanish.tr()
}

/** Dibujo de espuma (arte latte) sobre la bebida. */
enum class Art(val spanish: String) {
    None(""), Heart("Corazón"), Rosetta("Roseta"), Tulip("Tulipán");

    val label get() = spanish.tr()
}

/** Aparato de los métodos sin máquina. Si una receta lo tiene, se dibuja en lugar de la taza (ver Brewers.kt). */
enum class Brewer { Press, V60, AeroPress, Moka }

/** Una etapa del cronómetro guiado: qué hacer desde el segundo [at]. */
data class Stage(val at: Int, val text: String)

/** Líquidos e ingredientes que forman las capas, cada uno con su color. */
enum class Liquid(val color: Color) {
    Esp(Color(0xFF3A2016)),
    Crema(Color(0xFFB9773F)),
    Mix(Color(0xFF7A4A2F)),
    Milk(Color(0xFFEAD8BF)),
    Foam(Color(0xFFFAF4EA)),
    Water(Color(0xFFBCD3D4)),
    Syrup(Color(0xFFE3BB6C)),
    Choc(Color(0xFF2A150E)),
    Chai(Color(0xFFB47843)),
    Condensed(Color(0xFFF1E1BC)),
    IceCream(Color(0xFFF8EED8)),
    ColdBrew(Color(0xFF4A2B1B)),
    Tonic(Color(0xFFE4ECDD)),
    Brewed(Color(0xFF4A2B1B)),
    Grounds(Color(0xFF8A5A3C)),
}

/** Color de la salsa de caramelo que adorna la bebida. */
val CaramelColor = Color(0xFFB8681F)

/**
 * Una capa de la bebida. [from] y [to] son fracciones de la altura: 0 es el fondo y 1, el borde.
 * Cada capa debe empezar donde termina la anterior.
 */
data class Layer(val from: Float, val to: Float, val liquid: Liquid, val label: String)

/**
 * Una receta. Lo que muestra la app sobre ella sale de aquí.
 *
 * No cambies el [id] de una receta publicada: los favoritos y los pasos marcados se guardan con él.
 */
data class Coffee(
    val id: String,
    val name: String,
    val family: Family,
    val tagline: String,
    val size: String,
    val vessel: Vessel,
    /** Tamaño del dibujo; 1 es el vaso más grande (350 ml). */
    val scale: Float,
    /** Capas de abajo hacia arriba. */
    val layers: List<Layer>,
    /** Pasos en orden. Admiten opciones {simple|doble} y, entre corchetes, la leche que se vaporiza junta (ver [scaled]). */
    val steps: List<String>,
    /** Nota que aparece bajo los pasos. */
    val note: String? = null,
    val deco: Deco = Deco.None,
    val art: Art = Art.None,
    /** Segundos de extracción recomendados. Con null no se muestra el cronómetro. */
    val shot: IntRange? = 25..30,
    /** Si el selector parte en doble. Solo se muestra cuando hay opciones {simple|doble}. */
    val startDouble: Boolean = true,
    /** Consejos del barista: qué cuidar y cómo corregir errores comunes. */
    val tips: List<String> = emptyList(),
    /** Lo que hay que tener a mano. La medida va al inicio (ver [times]); admite opciones {simple|doble}. */
    val ingredients: List<String> = emptyList(),
    /** Con false, la receta rinde una tanda completa y no se muestra el selector de cantidad. */
    val perDrink: Boolean = true,
    val brewer: Brewer? = null,
    /** Etapas del cronómetro guiado, en orden y desde el segundo 0. La última marca el final. Vacía si no lleva. */
    val stages: List<Stage> = emptyList(),
)

/** Ingrediente que comparten casi todas las recetas. */
private const val Grind = "{7–9 g|18 g} de café molido fino"

/** Reconoce una opción {simple|doble}. */
private val Choice = Regex("""\{([^|}]*)\|([^}]*)\}""")

/** Reconoce las tildes ya separadas de su letra. */
private val Marks = Regex("""\p{Mn}+""")

/**
 * Pasa a minúsculas y quita tildes, para que "cafe" encuentre "café".
 * NFD separa cada letra de su tilde ("é" pasa a "e" + "´") y así la tilde se puede borrar.
 */
private fun String.plain() = Normalizer.normalize(lowercase(), Normalizer.Form.NFD).replace(Marks, "")

/** Indica si todas las palabras de [query] aparecen en [parts], sin importar orden, tildes ni mayúsculas. */
fun matchesAll(query: String, parts: List<String>): Boolean {
    val text = parts.joinToString(" ").plain()
    return query.plain().split(' ').filter { it.isNotBlank() }.all { it in text }
}

/** Busca en el nombre, la descripción, la familia y los ingredientes. */
fun Coffee.matches(query: String) = matchesAll(query, listOf(name, tagline, family.title) + ingredients)

/**
 * Resuelve las opciones {simple|doble} de un texto.
 * Ejemplo en doble: "Moler {7–9 g|18 g} de café" da "Moler 18 g de café".
 */
fun pick(step: String, double: Boolean) = Choice.replace(step) { it.groupValues[if (double) 2 else 1] }

/** Reconoce una medida al inicio, en g o ml: un número ("18 g ") o un rango ("120–150 ml "). */
private val Amount = Regex("""^(\d+)(–(\d+))?(?= (g|ml) )""")

/**
 * Multiplica por [n] los gramos o mililitros con que empieza un ingrediente; si no empieza así, lo deja igual.
 * Ejemplo con n = 2: "7–9 g de café" da "14–18 g de café". Los rangos llevan guion largo (–).
 */
fun times(item: String, n: Int) = Amount.replace(item) { m ->
    "${m.groupValues[1].toInt() * n}" + m.groupValues[3].let { if (it.isEmpty()) "" else "–${it.toInt() * n}" }
}

/** Reconoce lo que se prepara junto para todas las bebidas: "[200 ml]". */
private val Together = Regex("""\[([^\]]+)\]""")

/**
 * Multiplica por [n] la leche marcada con corchetes en un paso, y quita los corchetes. Lo demás se repite en cada bebida.
 * Ejemplo con n = 2: "Vaporizar [200 ml] de leche" da "Vaporizar 400 ml de leche".
 */
fun scaled(step: String, n: Int) = Together.replace(step) { times(it.groupValues[1] + " ", n).trimEnd() }

/** Leche fría que cabe en una jarra de 600 ml dejando lugar para la espuma. */
const val JUG = 400

/** En cuántas jarras hay que vaporizar la leche de una receta para [n] bebidas; 0 si sus pasos no dicen cuánta lleva. */
fun jugs(c: Coffee, double: Boolean, n: Int): Int {
    val milk = c.steps.firstNotNullOfOrNull { Together.find(pick(it, double)) } ?: return 0
    val most = Regex("""\d+""").findAll(milk.value).last().value.toInt() * n // de un rango, la medida mayor
    return (most + JUG - 1) / JUG
}

/** Posición de la etapa que corresponde al segundo [s]. */
fun stageAt(stages: List<Stage>, s: Int) = stages.indexOfLast { it.at <= s }

/** Escribe segundos como reloj: 75 da "1:15". */
fun clock(s: Int) = "${s / 60}:${"${s % 60}".padStart(2, '0')}"

/** Las recetas en el idioma actual. Es lo que usan las pantallas. */
val recipes get() = if (english) RECIPES_EN else COFFEES
private val RECIPES_EN by lazy { COFFEES.map { it.inEnglish() } }

/** Todas las recetas, en español. Dentro de cada familia, el menú sigue este orden. Su traducción va en Language.kt. */
val COFFEES = listOf(
    Coffee(
        "espresso", "Espresso", Family.Solo, "La base de todo: corto, intenso y con crema.", "60–90 ml", Vessel.Taza, .42f,
        listOf(Layer(0f, .75f, Liquid.Esp, "Espresso"), Layer(.75f, .9f, Liquid.Crema, "Crema")),
        listOf(
            "Purgar el grupo 2–3 segundos.",
            "Moler {7–9 g|18 g} de café en la canasta {simple|doble}, bien seca.",
            "Nivelar y prensar recto, una sola vez.",
            "Extraer {25–30 ml|36–40 ml} en 25–30 segundos.",
            "Servir de inmediato en la taza caliente.",
        ),
        tips = listOf(
            "La crema debe ser color avellana y durar: si es pálida y desaparece rápido, el café está viejo o le faltó extracción.",
            "Usa café tostado hace 7 a 30 días: más fresco suelta demasiado gas, más viejo pierde aroma.",
            "Calienta la taza con agua antes: en loza fría el espresso se enfría en segundos.",
        ),
        ingredients = listOf(Grind),
    ),
    Coffee(
        "ristretto", "Ristretto", Family.Solo, "Misma dosis, la mitad de agua. Más dulce.", "60–90 ml", Vessel.Taza, .42f,
        listOf(Layer(0f, .4f, Liquid.Esp, "Ristretto"), Layer(.4f, .52f, Liquid.Crema, "Crema")),
        listOf(
            "Preparar el portafiltro igual que un espresso: {7–9 g|18 g} de café.",
            "Cortar la extracción a los {15–20 ml|25–30 ml}, unos 15–20 segundos.",
            "Servir: sabe más dulce y concentrado.",
        ),
        shot = 15..20,
        tips = listOf(
            "Usa la misma molienda que para el espresso y corta antes: no hace falta moler más fino.",
            "Es la mejor base para bebidas pequeñas con leche: más dulce y menos amargo.",
        ),
        ingredients = listOf(Grind),
    ),
    Coffee(
        "lungo", "Lungo", Family.Solo, "Misma dosis, el doble de agua. Más ligero.", "90–120 ml", Vessel.Taza, .52f,
        listOf(Layer(0f, .72f, Liquid.Esp, "Lungo"), Layer(.72f, .82f, Liquid.Crema, "Crema")),
        listOf(
            "Preparar el portafiltro igual que un espresso: {7–9 g|18 g} de café.",
            "Dejar correr la extracción hasta unos {50–60 ml|90–110 ml} (35–45 segundos).",
            "Servir: sabe más ligero y amargo.",
        ),
        shot = 35..45,
        tips = listOf(
            "Un lungo no es un americano: toda el agua pasa por el café, por eso amarga más.",
            "Si sale muy amargo, prueba una molienda un poco más gruesa.",
        ),
        ingredients = listOf(Grind),
    ),
    Coffee(
        "americano", "Americano", Family.Solo, "Agua caliente primero, espresso encima.", "240 ml", Vessel.Taza, .78f,
        listOf(
            Layer(0f, .6f, Liquid.Water, "Agua 85–90 °C"),
            Layer(.6f, .8f, Liquid.Esp, "Espresso"),
            Layer(.8f, .86f, Liquid.Crema, "Crema"),
        ),
        listOf(
            "Poner {100–120 ml|120–150 ml} de agua caliente (85–90 °C) en la taza.",
            "Extraer un espresso {simple|doble} directo sobre el agua.",
            "Servir: así se conserva la crema.",
        ),
        tips = listOf(
            "Agua primero y espresso después: así la crema queda arriba. Al revés se rompe.",
            "No uses agua hirviendo: entre 85 y 90 °C no quema el café.",
        ),
        ingredients = listOf(Grind, "{100–120 ml|120–150 ml} de agua caliente"),
    ),
    Coffee(
        "macchiato", "Macchiato", Family.Leche, "Un espresso manchado con una cucharada de espuma.", "90 ml", Vessel.Taza, .46f,
        listOf(Layer(0f, .6f, Liquid.Esp, "Espresso"), Layer(.6f, .74f, Liquid.Foam, "Espuma")),
        listOf(
            "Extraer un espresso {simple|doble} en la taza.",
            "Vaporizar un poco de leche con espuma abundante.",
            "Poner {una cucharada|dos cucharadas} de espuma en el centro del espresso.",
        ),
        startDouble = false,
        tips = listOf(
            "Solo va la espuma, no la leche líquida: la mancha debe quedar blanca y en el centro.",
            "Sírvelo en taza de espresso caliente: se toma en dos o tres sorbos.",
        ),
        ingredients = listOf(Grind, "Un poco de leche entera fría, para la espuma"),
    ),
    Coffee(
        "cortado", "Cortado", Family.Leche, "Espresso y leche en partes iguales.", "120–150 ml", Vessel.Vaso, .6f,
        listOf(
            Layer(0f, .4f, Liquid.Esp, "Espresso"),
            Layer(.4f, .8f, Liquid.Milk, "Leche"),
            Layer(.8f, .88f, Liquid.Foam, "Poca espuma"),
        ),
        listOf(
            "Extraer un espresso {simple|doble} en el vaso.",
            "Vaporizar {[30 ml]|[60 ml]} de leche con poca espuma.",
            "Agregar la misma cantidad de leche que de café (1:1), con una capa fina de espuma.",
        ),
        startDouble = false,
        tips = listOf(
            "Texturiza la leche sin espuma alta y a unos 55–60 °C: así no enfría ni quema el café.",
            "Sírvelo en vaso pequeño de vidrio: se luce la proporción 1:1.",
        ),
        ingredients = listOf(Grind, "{30 ml|60 ml} de leche entera"),
    ),
    Coffee(
        "piccolo", "Piccolo", Family.Leche, "Un ristretto con leche sedosa, en vaso pequeño.", "90–120 ml", Vessel.Vaso, .45f,
        listOf(
            Layer(0f, .3f, Liquid.Esp, "Ristretto"),
            Layer(.3f, .82f, Liquid.Milk, "Leche"),
            Layer(.82f, .9f, Liquid.Foam, "Microespuma"),
        ),
        listOf(
            "Extraer un ristretto {simple|doble} en el vaso.",
            "Vaporizar [60–90 ml] de leche con microespuma fina, a unos 55–60 °C.",
            "Verter hasta llenar el vaso y terminar con un pequeño corazón.",
        ),
        art = Art.Heart,
        shot = 15..20,
        startDouble = false,
        tips = listOf(
            "Es un latte en miniatura: hay mucho más café en proporción, así que el sabor manda.",
            "Usa una jarra pequeña (350 ml): con poca leche en una jarra grande no se forma el remolino.",
        ),
        ingredients = listOf(Grind, "60–90 ml de leche entera"),
    ),
    Coffee(
        "flat-white", "Flat white", Family.Leche, "Doble ristretto y leche sedosa, casi sin espuma.", "150–180 ml", Vessel.Taza, .66f,
        listOf(
            Layer(0f, .3f, Liquid.Esp, "Ristretto x2"),
            Layer(.3f, .88f, Liquid.Milk, "Leche sedosa"),
            Layer(.88f, .93f, Liquid.Foam, "Espuma 5 mm"),
        ),
        listOf(
            "Extraer un doble ristretto (o doble espresso) en la taza.",
            "Vaporizar unos [120 ml] de leche con espuma muy fina (≈5 mm), sin burbujas.",
            "Verter desde cerca y rápido: superficie lisa, brillante, casi sin espuma visible.",
        ),
        art = Art.Heart,
        shot = 15..20,
        tips = listOf(
            "La clave es la microespuma: aire solo 2–3 segundos y luego dejar que la leche gire.",
            "Golpea suave la jarra y hazla girar antes de verter: la leche debe brillar como pintura.",
            "Vierte cerca de la superficie para que la espuma se integre en vez de quedar arriba.",
        ),
        ingredients = listOf("18 g de café molido fino", "120 ml de leche entera"),
    ),
    Coffee(
        "capuchino", "Capuchino", Family.Leche, "Un tercio de café, uno de leche y uno de espuma.", "150–180 ml", Vessel.Taza, .66f,
        listOf(
            Layer(0f, .3f, Liquid.Esp, "Espresso"),
            Layer(.3f, .6f, Liquid.Milk, "Leche"),
            Layer(.6f, .92f, Liquid.Foam, "Espuma 2–3 cm"),
        ),
        listOf(
            "Extraer un espresso {simple|doble} en la taza.",
            "Vaporizar [120–150 ml] de leche con espuma abundante (que crezca cerca de un tercio).",
            "Verter la leche y terminar con 2–3 cm de espuma.",
            "Opcional: cacao o canela encima.",
        ),
        art = Art.Tulip,
        tips = listOf(
            "Airea más que para un latte, unos 5–8 segundos, hasta que la jarra se sienta tibia.",
            "Si ves burbujas grandes, golpea la jarra en la mesa y gírala para integrarlas.",
            "Detente a 60–65 °C: si la jarra quema al tocarla, ya te pasaste.",
        ),
        ingredients = listOf(Grind, "120–150 ml de leche entera", "Cacao o canela en polvo (opcional)"),
    ),
    Coffee(
        "latte", "Latte", Family.Leche, "Mucha leche, poco café y 1 cm de espuma fina.", "240–350 ml", Vessel.Taza, .84f,
        listOf(
            Layer(0f, .18f, Liquid.Esp, "Espresso"),
            Layer(.18f, .85f, Liquid.Milk, "Leche"),
            Layer(.85f, .92f, Liquid.Foam, "Espuma 1 cm"),
        ),
        listOf(
            "Extraer un espresso {simple|doble} en la taza.",
            "Vaporizar [180–280 ml] de leche con espuma fina.",
            "Verter desde unos 10 cm hasta llenar dos tercios.",
            "Acercar la jarra y terminar con ≈1 cm de espuma (aquí se hace el arte latte).",
        ),
        art = Art.Rosetta,
        tips = listOf(
            "Empieza a verter alto y lento para que la leche se hunda; baja la jarra al final para dibujar.",
            "Leche entera bien fría, recién sacada del refrigerador: da la espuma más estable.",
            "No pases de 65 °C: la leche pierde dulzor y la espuma se rompe.",
        ),
        ingredients = listOf(Grind, "180–280 ml de leche entera"),
    ),
    Coffee(
        "latte-macchiato", "Latte macchiato", Family.Leche, "El espresso va al final y forma tres capas.", "300 ml", Vessel.Vaso, .94f,
        listOf(
            Layer(0f, .5f, Liquid.Milk, "Leche"),
            Layer(.5f, .7f, Liquid.Mix, "Espresso"),
            Layer(.7f, .92f, Liquid.Foam, "Espuma"),
        ),
        listOf(
            "Vaporizar [200–250 ml] de leche con espuma media y verterla en el vaso.",
            "Dejar reposar unos segundos para que suba la espuma.",
            "Verter un espresso {simple|doble} lento, por el centro.",
            "Quedan tres capas: leche abajo, café al medio, espuma arriba.",
        ),
        startDouble = false,
        tips = listOf(
            "Vierte el espresso muy lento, sobre el dorso de una cuchara si hace falta, para no romper las capas.",
            "Espera unos 30 segundos después de la leche: la espuma sube y las capas se marcan mejor.",
        ),
        ingredients = listOf(Grind, "200–250 ml de leche entera"),
    ),
    Coffee(
        "caramel-macchiato", "Caramel macchiato", Family.Sabor, "Vainilla, leche, espresso y caramelo en capas.", "350 ml", Vessel.Vaso, 1f,
        listOf(
            Layer(0f, .08f, Liquid.Syrup, "Vainilla"),
            Layer(.08f, .55f, Liquid.Milk, "Leche"),
            Layer(.55f, .72f, Liquid.Mix, "Espresso x2"),
            Layer(.72f, .9f, Liquid.Foam, "Espuma"),
        ),
        listOf(
            "Poner 15 ml (1 cucharada) de jarabe de vainilla al fondo del vaso.",
            "Vaporizar [250 ml] de leche con espuma media y verterla sobre el jarabe.",
            "Verter un espresso doble lentamente por el centro, para que manche la leche.",
            "Decorar con salsa de caramelo en cuadrícula y un círculo en el borde.",
            "Servir sin revolver: el cliente lo mezcla.",
        ),
        note = "Versión fría: vainilla, leche fría y hielo en el vaso; espresso encima y caramelo.",
        deco = Deco.Caramel,
        tips = listOf(
            "Mide el jarabe: más de 15 ml tapa el sabor del café.",
            "Usa la salsa de caramelo a temperatura ambiente: fría no fluye y el dibujo sale grueso.",
        ),
        ingredients = listOf("18 g de café molido fino", "15 ml de jarabe de vainilla", "250 ml de leche entera", "Salsa de caramelo, para decorar"),
    ),
    Coffee(
        "mocha", "Mocha", Family.Sabor, "Chocolate y espresso, luego leche como un latte.", "300–350 ml", Vessel.Taza, .92f,
        listOf(
            Layer(0f, .25f, Liquid.Choc, "Choco + café"),
            Layer(.25f, .82f, Liquid.Milk, "Leche"),
            Layer(.82f, .9f, Liquid.Foam, "Espuma fina"),
        ),
        listOf(
            "Poner 20–30 ml de salsa de chocolate en la taza.",
            "Extraer un espresso doble encima y revolver hasta integrar.",
            "Vaporizar unos [200 ml] de leche con espuma fina y verter como un latte.",
            "Opcional: crema batida y cacao encima.",
        ),
        tips = listOf(
            "Disuelve bien el chocolate con el espresso caliente antes de la leche, o quedan grumos al fondo.",
            "Un chocolate amargo (70 %) equilibra mejor el dulzor.",
        ),
        ingredients = listOf("18 g de café molido fino", "20–30 ml de salsa de chocolate", "200 ml de leche entera", "Crema batida y cacao (opcional)"),
    ),
    Coffee(
        "chai-latte", "Chai latte", Family.Sabor, "Té especiado con leche. Sin café.", "300 ml", Vessel.Taza, .9f,
        listOf(
            Layer(0f, .3f, Liquid.Chai, "Chai"),
            Layer(.3f, .85f, Liquid.Milk, "Leche"),
            Layer(.85f, .92f, Liquid.Foam, "Espuma"),
        ),
        listOf(
            "Poner el concentrado de chai en la taza (según la marca, unos 60–100 ml).",
            "Vaporizar unos [200 ml] de leche con espuma media y verter.",
            "Espolvorear canela.",
        ),
        note = "Dirty chai: agrega un espresso simple.",
        deco = Deco.Cinnamon,
        shot = null,
        tips = listOf(
            "Vaporiza el chai junto con la leche en la jarra: queda más cremoso y caliente parejo.",
            "Prueba antes de servir: cada marca de concentrado tiene distinto dulzor.",
        ),
        ingredients = listOf("60–100 ml de concentrado de chai", "200 ml de leche entera", "Canela en polvo", "Un espresso simple por taza (opcional, para dirty chai)"),
    ),
    Coffee(
        "bombon", "Café bombón", Family.Sabor, "Espresso sobre leche condensada, en dos capas.", "90–120 ml", Vessel.Vaso, .48f,
        listOf(Layer(0f, .4f, Liquid.Condensed, "Leche condensada"), Layer(.4f, .85f, Liquid.Esp, "Espresso")),
        listOf(
            "Poner 20–30 ml de leche condensada en un vaso pequeño de vidrio.",
            "Extraer un espresso {simple|doble} y verterlo despacio sobre el dorso de una cuchara.",
            "Servir sin revolver para que se vean las dos capas; se mezcla al tomarlo.",
        ),
        startDouble = false,
        tips = listOf(
            "Si el espresso cae directo, perfora la leche condensada y las capas se mezclan.",
            "Entibia el vaso con agua caliente antes: la leche condensada fría enfría el café.",
        ),
        ingredients = listOf(Grind, "20–30 ml de leche condensada"),
    ),
    Coffee(
        "affogato", "Affogato", Family.Sabor, "Una bola de helado bañada en espresso caliente.", "120–150 ml", Vessel.Vaso, .5f,
        listOf(Layer(0f, .55f, Liquid.IceCream, "Helado de vainilla"), Layer(.55f, .8f, Liquid.Esp, "Espresso")),
        listOf(
            "Enfriar el vaso unos minutos en el congelador.",
            "Poner una bola grande de helado de vainilla (unos 60 g).",
            "Extraer un espresso {simple|doble} y verterlo sobre el helado justo al servir.",
        ),
        note = "Se sirve con cuchara: se come y se bebe a la vez.",
        startDouble = false,
        tips = listOf(
            "Extrae el espresso al final: si espera, se enfría y pierde la crema.",
            "Un helado denso y cremoso aguanta mejor el calor del café.",
        ),
        ingredients = listOf(Grind, "60 g de helado de vainilla (una bola grande por vaso)"),
    ),
    Coffee(
        "latte-helado", "Latte helado", Family.Frio, "Espresso y leche fría sobre hielo.", "350 ml", Vessel.Vaso, 1f,
        listOf(Layer(0f, .62f, Liquid.Milk, "Leche fría"), Layer(.62f, .88f, Liquid.Mix, "Espresso")),
        listOf(
            "Llenar el vaso con hielo hasta tres cuartos.",
            "Agregar unos 200 ml de leche fría.",
            "Extraer un espresso {simple|doble} y verterlo despacio encima.",
        ),
        note = "Para endulzar, pon el jarabe antes que la leche: en frío el azúcar no se disuelve.",
        deco = Deco.Ice,
        tips = listOf(
            "Usa hielo grande y firme: el pequeño se derrite rápido y aguará la bebida.",
            "Para que se marquen las capas, vierte el espresso sobre el hielo y no directo en la leche.",
        ),
        ingredients = listOf(Grind, "200 ml de leche fría", "Hielo", "Jarabe para endulzar (opcional)"),
    ),
    Coffee(
        "cold-brew", "Cold brew", Family.Frio, "Café infusionado en frío: suave y poco ácido.", "300 ml", Vessel.Vaso, .9f,
        listOf(Layer(0f, .86f, Liquid.ColdBrew, "Cold brew")),
        listOf(
            "Moler 100 g de café grueso, como para prensa francesa.",
            "Mezclar con 1 litro de agua fría en un frasco y revolver bien.",
            "Tapar y dejar reposar en el refrigerador 12–18 horas.",
            "Filtrar con papel o tela y servir sobre hielo.",
        ),
        note = "Dura hasta 2 semanas refrigerado. Si lo prefieres más suave, diluye con agua o leche.",
        deco = Deco.Ice,
        shot = null,
        tips = listOf(
            "Molienda gruesa siempre: la fina deja el café turbio y amargo.",
            "No pases de 20 horas de reposo: empieza a sacar sabores a madera.",
        ),
        ingredients = listOf("100 g de café molido grueso", "1 litro de agua fría", "Hielo"),
        perDrink = false,
    ),
    Coffee(
        "espresso-tonic", "Espresso tonic", Family.Frio, "Agua tónica con hielo y un espresso encima.", "250 ml", Vessel.Vaso, .85f,
        listOf(Layer(0f, .62f, Liquid.Tonic, "Agua tónica"), Layer(.62f, .82f, Liquid.Mix, "Espresso")),
        listOf(
            "Llenar el vaso con hielo.",
            "Agregar 150 ml de agua tónica bien fría.",
            "Extraer un espresso {simple|doble} y verterlo lento sobre el hielo.",
            "Opcional: una rodaja de naranja o limón.",
        ),
        deco = Deco.Ice,
        tips = listOf(
            "Vierte el espresso muy despacio: la tónica hace espuma y puede desbordarse.",
            "Un café de tueste claro y frutal combina mejor con el amargor de la tónica.",
        ),
        ingredients = listOf(Grind, "150 ml de agua tónica", "Hielo", "Rodaja de naranja o limón (opcional)"),
    ),
    Coffee(
        "prensa", "Prensa francesa", Family.Manual, "Con cuerpo y sin filtro de papel. Para dos tazas.", "450 ml", Vessel.Taza, 1f,
        listOf(Layer(0f, .16f, Liquid.Grounds, "Café molido"), Layer(.16f, .7f, Liquid.Brewed, "Café")),
        listOf(
            "Calentar la jarra con agua caliente y botarla.",
            "Poner 30 g de café molido grueso en la jarra.",
            "Iniciar el cronómetro y verter 500 ml de agua a 93–96 °C, mojando todo el café.",
            "A los 30 segundos, revolver suave y poner la tapa sin bajar el émbolo.",
            "A los 4 minutos, bajar el émbolo lento y parejo.",
            "Servir enseguida: si se queda en la jarra, sigue extrayendo y amarga.",
        ),
        shot = null,
        tips = listOf(
            "Si cuesta mucho bajar el émbolo, no lo fuerces: el café está muy fino. Súbelo un poco y vuelve a bajar despacio.",
            "Un poco de sedimento en el fondo es normal: deja el último sorbo en la taza.",
        ),
        ingredients = listOf("30 g de café molido grueso", "500 ml de agua a 93–96 °C"),
        perDrink = false,
        brewer = Brewer.Press,
        stages = listOf(
            Stage(0, "Vierte los 500 ml y moja todo el café."),
            Stage(30, "Revuelve suave y pon la tapa, sin bajar el émbolo."),
            Stage(45, "Espera: el café se está infusionando."),
            Stage(240, "Baja el émbolo lento y parejo."),
            Stage(270, "Listo: sirve enseguida."),
        ),
    ),
    Coffee(
        "v60", "V60", Family.Manual, "Filtrado a mano: limpio, ligero y aromático.", "220 ml", Vessel.Taza, 1f,
        listOf(Layer(0f, .34f, Liquid.Brewed, "Café"), Layer(.34f, .62f, Liquid.Grounds, "Café molido"), Layer(.62f, .8f, Liquid.Water, "Agua")),
        listOf(
            "Poner el filtro de papel, enjuagarlo con agua caliente y botar esa agua.",
            "Agregar 15 g de café de molienda media-fina y nivelar.",
            "Iniciar el cronómetro y verter 45 ml de agua a 92–96 °C. Esperar hasta los 45 segundos.",
            "Verter en círculos, lento, hasta llegar a 150 ml.",
            "Al minuto y 15 segundos, verter hasta llegar a 250 ml.",
            "Dejar que termine de caer, cerca de los 3 minutos, y retirar el filtro.",
        ),
        shot = null,
        tips = listOf(
            "Pon la jarra sobre una balanza: 1 ml de agua pesa 1 g, así sabes cuánto llevas.",
            "Si termina antes de 2:30, muele más fino; si pasa de 3:30, más grueso.",
            "Vierte sobre el café y no sobre el papel: por el borde el agua pasa sin extraer.",
        ),
        ingredients = listOf("15 g de café de molienda media-fina", "250 ml de agua a 92–96 °C", "Un filtro de papel para V60"),
        perDrink = false,
        brewer = Brewer.V60,
        stages = listOf(
            Stage(0, "Vierte 45 ml y moja todo el café."),
            Stage(15, "Espera: el café suelta gas."),
            Stage(45, "Vierte en círculos hasta 150 ml."),
            Stage(75, "Vierte hasta 250 ml."),
            Stage(105, "Deja que termine de caer."),
            Stage(180, "Listo: retira el filtro y sirve."),
        ),
    ),
    Coffee(
        "aeropress", "AeroPress", Family.Manual, "Rápida, suave y fácil de limpiar.", "200 ml", Vessel.Taza, 1f,
        listOf(Layer(0f, .24f, Liquid.Brewed, "Café"), Layer(.24f, .52f, Liquid.Grounds, "Café molido"), Layer(.52f, .7f, Liquid.Water, "Agua")),
        listOf(
            "Poner el filtro de papel en la tapa, enjuagarlo y enroscarla al tubo.",
            "Apoyar el tubo en una taza firme y agregar 15 g de café de molienda media-fina.",
            "Iniciar el cronómetro y verter 220 ml de agua a 85–90 °C.",
            "Revolver 10 segundos y poner el émbolo arriba, para que no gotee.",
            "Al minuto y medio, bajar el émbolo suave, en unos 30 segundos.",
            "Parar al oír el siseo del aire y servir.",
        ),
        shot = null,
        tips = listOf(
            "Usa una taza resistente y de boca ancha: al bajar el émbolo haces fuerza sobre ella.",
            "Si queda muy intenso, agrégale agua caliente en la taza.",
        ),
        ingredients = listOf("15 g de café de molienda media-fina", "220 ml de agua a 85–90 °C", "Un filtro de papel para AeroPress"),
        perDrink = false,
        brewer = Brewer.AeroPress,
        stages = listOf(
            Stage(0, "Vierte los 220 ml."),
            Stage(15, "Revuelve 10 segundos."),
            Stage(25, "Pon el émbolo arriba y espera."),
            Stage(90, "Baja el émbolo suave."),
            Stage(120, "Listo: para al oír el siseo."),
        ),
    ),
    Coffee(
        "moka", "Moka", Family.Manual, "La cafetera italiana: corta, intensa y al fuego.", "120 ml", Vessel.Taza, 1f,
        listOf(Layer(0f, .3f, Liquid.Water, "Agua"), Layer(.3f, .42f, Liquid.Grounds, "Café molido"), Layer(.42f, .68f, Liquid.Brewed, "Café")),
        listOf(
            "Llenar la base con 150 ml de agua caliente, sin tapar la válvula.",
            "Llenar el embudo con 15–17 g de café de molienda media-fina, al ras y sin apretar.",
            "Enroscar firme, sujetando la base con un paño porque está caliente.",
            "Poner a fuego medio-bajo con la tapa abierta.",
            "Retirar del fuego cuando el chorro se aclare y empiece a burbujear.",
            "Enfriar la base con un paño húmedo, revolver y servir.",
        ),
        note = "Medidas para una moka de 3 tazas. En otra, llena la base hasta la válvula y el embudo al ras.",
        shot = null,
        tips = listOf(
            "No aprietes el café ni uses molienda de espresso: el agua no pasa y sube la presión.",
            "Revisa que la válvula esté limpia: es la que libera la presión si algo se tapa.",
            "Si sale amargo, baja el fuego y retírala antes.",
        ),
        ingredients = listOf("15–17 g de café de molienda media-fina", "150 ml de agua caliente"),
        perDrink = false,
        brewer = Brewer.Moka,
    ),
)
