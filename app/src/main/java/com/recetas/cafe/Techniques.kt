/*
 * Las técnicas básicas, el glosario y los enlaces desde las recetas.
 */
package com.recetas.cafe

/** Una técnica básica de barista, explicada paso a paso. Su [id] empieza con "tec-". */
data class Technique(
    val id: String,
    val name: String,
    val tagline: String,
    val steps: List<String>,
    val tips: List<String>,
    /** Segundos de extracción recomendados. Si hay, se muestran la calculadora y el cronómetro. */
    val shot: IntRange? = null,
    /** Ids de las recetas cuyas tazas muestran los dibujos que se explican aquí. */
    val cups: List<String> = emptyList(),
    /** Dibujos explicativos, tres por técnica. Las funciones que los pintan están en Drawings.kt. */
    val panels: List<Panel> = emptyList(),
)

/** Busca en el nombre, la descripción, los pasos y los consejos. */
fun Technique.matches(query: String) = matchesAll(query, listOf(name, tagline) + steps + tips)

/**
 * Técnicas que usa una receta. No se anotan a mano: se deducen de sus datos y de las palabras de sus pasos en español,
 * así que cambiar "vaporizar" por otro verbo quitaría el enlace a la técnica de la leche.
 */
fun Coffee.techniques(): List<Technique> {
    val spanish = COFFEES.first { it.id == id }.steps // las palabras se buscan siempre en el texto original
    /** Indica si algún paso contiene la palabra. */
    fun says(word: String) = spanish.any { it.contains(word, ignoreCase = true) }
    val fromScratch = says("portafiltro") || says("prensar") // la receta es el espresso mismo
    return techniques.filter {
        when (it.id) {
            "tec-moler", "tec-compactar" -> fromScratch
            "tec-extraer" -> shot != null
            "tec-leche", "tec-vegetales" -> says("vaporizar")
            "tec-latte-art" -> art != Art.None
            "tec-sin-maquina" -> brewer != null
            else -> false
        }
    }
}

/** Las técnicas en el idioma actual. Es lo que usan las pantallas. */
val techniques get() = if (english) TECHNIQUES_EN else TECHNIQUES
private val TECHNIQUES_EN by lazy { TECHNIQUES.map { it.inEnglish() } }

/** Todas las técnicas, en español y en el orden en que se muestran. Su traducción va en Language.kt. */
val TECHNIQUES = listOf(
    Technique(
        "tec-moler", "Moler y dosificar", "La cantidad justa de café, recién molido.",
        listOf(
            "Moler justo antes de extraer: el café molido pierde aroma en minutos.",
            "Pesar la dosis en el portafiltro: 7–9 g para simple, 16–20 g para doble.",
            "Moler fino, con una textura entre azúcar y sal fina.",
            "Romper los grumos y repartir el café en la canasta antes de compactar.",
        ),
        listOf(
            "Una balanza de 0,1 g es la mejor inversión: a ojo la dosis varía demasiado.",
            "Cambia una sola cosa a la vez (dosis o molienda) para saber qué funcionó.",
            "Guarda el café en grano en un envase hermético, lejos de la luz y el calor. No en el refrigerador.",
        ),
        panels = listOf(
            Panel("Moler fino", "Entre azúcar y sal fina.") { drawGrind(it) },
            Panel("Pesar", "Simple 7–9 g, doble 16–20 g.") { drawWeigh(it) },
            Panel("Repartir", "Sin grumos y parejo.") { drawSpread(it) },
        ),
    ),
    Technique(
        "tec-compactar", "Distribuir y compactar", "Una cama pareja para que el agua pase igual por todo el café.",
        listOf(
            "Nivelar el café con golpes suaves al portafiltro o con un distribuidor.",
            "Apoyar el portafiltro en una superficie firme, a la altura del codo.",
            "Prensar recto, con el codo sobre la muñeca, hasta que el café no ceda.",
            "Girar suave el tamper al final para pulir la superficie, sin volver a presionar.",
            "Limpiar el borde del portafiltro con la mano antes de encajarlo.",
        ),
        listOf(
            "La fuerza exacta importa menos que prensar recto y siempre igual.",
            "No golpees el portafiltro después de prensar: la cama se agrieta y el agua se canaliza.",
            "Si el disco usado sale aguado o con agujeros, revisa la distribución.",
        ),
        panels = listOf(
            Panel("Recto", "Bien: el agua pasa pareja.") { drawTamp(it, 0f) },
            Panel("Inclinado", "Mal: pasa más por un lado.") { drawTamp(it, 10f) },
            Panel("Agrietado", "Mal: el agua se cuela.") { drawCrack(it) },
        ),
    ),
    Technique(
        "tec-extraer", "Extraer el espresso", "Proporción 1:2 en 25–30 segundos.",
        listOf(
            "Purgar el grupo 2–3 segundos para limpiarlo y estabilizar la temperatura.",
            "Encajar el portafiltro y empezar enseguida, para que el café no se queme en el grupo.",
            "Iniciar el cronómetro junto con la bomba.",
            "Buscar el doble del peso del café en la taza: 18 g de café dan unos 36 g de espresso.",
            "Cortar a los 25–30 segundos, cuando el chorro se aclara y adelgaza.",
        ),
        listOf(
            "Un buen chorro cae continuo y delgado, color miel oscuro.",
            "Cuando el chorro se vuelve rubio claro ya salió lo mejor: corta ahí.",
            "Usa la calculadora y el cronómetro de esta ficha para medir cada extracción.",
        ),
        shot = 25..30,
        panels = listOf(
            Panel("Al inicio", "Primeras gotas, oscuras.") { drawPour(it, 0) },
            Panel("En marcha", "Chorro continuo, color miel.") { drawPour(it, 1) },
            Panel("A los 25–30 s", "Se aclara y adelgaza: corta.") { drawPour(it, 2) },
        ),
    ),
    Technique(
        "tec-ajustar", "Ajustar la molienda", "Leer la taza y corregir: ácido o amargo.",
        listOf(
            "Extraer y probar el espresso solo, sin azúcar.",
            "Si salió en menos de 20 segundos o sabe ácido y aguado: moler más fino.",
            "Si tardó más de 35 segundos o sabe amargo y seco: moler más grueso.",
            "Mover el molino de a un punto y botar el primer café molido, que quedó del ajuste anterior.",
            "Repetir hasta que salga en 25–30 segundos y sepa equilibrado.",
        ),
        listOf(
            "Ácido es poca extracción; amargo es demasiada. Lo ideal es dulce con un final agradable.",
            "El café cambia día a día: revisa la molienda cada mañana y al abrir una bolsa nueva.",
            "Ácido y amargo a la vez suele ser canalización: revisa la distribución y el prensado.",
        ),
        panels = listOf(
            Panel("Muy gruesa", "Cae rápido y sale ácido. Muele más fino.") { drawGrindSize(it, 0) },
            Panel("En su punto", "25–30 s, sabor equilibrado.") { drawGrindSize(it, 1) },
            Panel("Muy fina", "Gotea y sale amargo. Muele más grueso.") { drawGrindSize(it, 2) },
        ),
    ),
    Technique(
        "tec-leche", "Texturizar la leche", "Microespuma brillante, sin burbujas grandes.",
        listOf(
            "Llenar la jarra con leche fría hasta justo debajo del pico.",
            "Purgar la lanceta 1–2 segundos para sacar el agua.",
            "Sumergir la punta apenas bajo la superficie, hacia un costado, y abrir el vapor a fondo.",
            "Estirar: dejar entrar aire con un siseo suave mientras la leche aún está fría.",
            "Hundir un poco la lanceta para que la leche gire en remolino y la espuma se mezcle.",
            "Cerrar el vapor a 55–65 °C, justo antes de que la jarra queme al tacto.",
            "Limpiar la lanceta con un paño húmedo y purgarla enseguida.",
            "Golpear la jarra en la mesa y girarla hasta que la leche brille como pintura.",
        ),
        listOf(
            "Leche entera y bien fría: la espuma queda más estable y tienes más tiempo para estirar.",
            "Si chirría, la punta está muy afuera; si no suena nada, está muy adentro.",
            "No pases de 65 °C: la leche pierde dulzor y la espuma se rompe.",
            "No vuelvas a calentar leche ya texturizada: empieza con leche fría.",
        ),
        panels = listOf(
            Panel("Estirar", "Punta apenas bajo la superficie: entra aire.") { drawStretch(it) },
            Panel("Remolino", "Punta más hundida: la leche gira.") { drawWhirl(it) },
            Panel("Lista", "Lisa y brillante, a 55–65 °C.") { drawSilky(it) },
        ),
    ),
    Technique(
        "tec-espumas", "Tipos de espuma", "Cuánto aire lleva cada bebida.",
        listOf(
            "Flat white y piccolo: espuma muy fina, de medio centímetro. Estirar solo 2–3 segundos.",
            "Latte: espuma sedosa, de un centímetro. Estirar 3–5 segundos. El cortado lleva un poco menos.",
            "Capuchino: espuma más espesa, de 2 a 3 cm. Estirar 5–8 segundos.",
            "Latte macchiato: leche con una capa alta de espuma encima, que separa las capas del vaso.",
        ),
        listOf(
            "Siempre es microespuma: lo que cambia es la cantidad de aire, no el tamaño de las burbujas.",
            "La espuma se separa de la leche en segundos: sirve enseguida o vuelve a girar la jarra.",
        ),
        panels = listOf(
            Panel("Flat white", "Medio centímetro.") { drawFoam(it, 4f) },
            Panel("Latte", "Un centímetro.") { drawFoam(it, 8f) },
            Panel("Capuchino", "De 2 a 3 cm.") { drawFoam(it, 20f) },
        ),
    ),
    Technique(
        "tec-vegetales", "Leches vegetales", "Avena, almendra y soya: cada una espuma distinto.",
        listOf(
            "Elegir una versión «barista» y sin azúcar: espuma mejor que la común.",
            "Agitar bien el envase frío: lo espeso se queda en el fondo.",
            "Llenar la jarra y purgar la lanceta, igual que con leche entera.",
            "Estirar solo al principio, con la leche fría, y pasar pronto al remolino.",
            "Cerrar el vapor a 55–60 °C: más caliente, se separa o sabe a cocido.",
            "Girar la jarra y verter enseguida: la espuma dura menos que la de leche entera.",
        ),
        listOf(
            "Avena: la más fácil. Queda cremosa y dulce, y es la mejor para practicar dibujos.",
            "Almendra: espuma ligera que baja rápido. Estira un poco más y no pases de 55 °C.",
            "Soya: espuma firme, pero se corta con el café ácido o muy caliente. Elige un tueste medio u oscuro y vierte despacio.",
            "Si es por alergia, usa jarra y paño limpios y limpia bien la lanceta antes. Revisa la etiqueta: la soya y la almendra son alérgenos, y la avena puede tener gluten. En una máquina compartida siempre pueden quedar trazas.",
        ),
        panels = listOf(
            Panel("Avena", "Cremosa: la más fácil.") { drawPlantMilk(it, 0) },
            Panel("Almendra", "Ligera: baja rápido.") { drawPlantMilk(it, 1) },
            Panel("Soya", "Firme, pero puede cortarse.") { drawPlantMilk(it, 2) },
        ),
    ),
    Technique(
        "tec-latte-art", "Dibujos con la espuma", "Corazón, tulipán y roseta.",
        listOf(
            "Inclinar la taza y verter desde unos 10 cm en un chorro fino hasta la mitad: la leche se hunde bajo la crema.",
            "Bajar la jarra casi hasta tocar la superficie: el chorro empieza a dibujar en blanco.",
            "Corazón: verter quieto en el centro hasta que crezca un círculo; al final subir la jarra y cruzarlo hacia adelante.",
            "Tulipán: verter un punto y parar; verter otro detrás que empuje al primero; repetir 2–3 veces y cruzar con un hilo fino.",
            "Roseta: mover la jarra de lado a lado mientras retrocede hacia el borde; al final subir y cruzar por el centro.",
            "Enderezar la taza a medida que se llena.",
        ),
        listOf(
            "Empieza por el corazón: casi todos los dibujos son variaciones de él.",
            "Si la leche no corre como pintura, no dibuja: vuelve a girar la jarra antes de verter.",
            "Practica con agua y una gota de detergente para no gastar leche.",
        ),
        cups = listOf("flat-white", "capuchino", "latte"),
        panels = listOf(
            Panel("Desde alto", "A unos 10 cm: la leche se hunde.") { drawArtPour(it, 0) },
            Panel("Acercar", "Casi tocando: aparece el blanco.") { drawArtPour(it, 1) },
            Panel("Cruzar", "Subir la jarra y cortar el dibujo.") { drawArtPour(it, 2) },
        ),
    ),
    Technique(
        "tec-sin-maquina", "Café sin máquina", "Molienda, agua y proporción para los métodos a mano.",
        listOf(
            "Elegir la molienda: gruesa para la prensa francesa; media-fina para V60, AeroPress y moka.",
            "Usar agua limpia y sin olor: es casi todo lo que hay en la taza.",
            "Calentar el agua: hervirla y esperar unos 30 segundos la deja cerca de 95 °C.",
            "Pesar: unos 60 g de café por litro de agua, es decir, 15 g para 250 ml.",
            "Mojar primero todo el café: si está fresco, burbujea y suelta gas.",
            "Medir el tiempo desde el primer chorro de agua.",
        ),
        listOf(
            "Ácido y aguado: muele más fino o dale más tiempo. Amargo y seco: muele más grueso o dale menos.",
            "Más café por litro lo hace más intenso, no más amargo. Ajusta de a 1 g por taza.",
            "Para tuestes oscuros usa agua menos caliente, entre 85 y 90 °C: amargan menos.",
        ),
        panels = listOf(
            Panel("Moler", "Gruesa para prensa, media-fina para el resto.") { drawTwoGrinds(it) },
            Panel("Calentar", "Hervir y esperar 30 segundos.") { drawKettle(it) },
            Panel("Pesar", "15 g de café para 250 ml.") { drawRatio(it) },
        ),
    ),
    Technique(
        "tec-limpieza", "Limpieza básica", "Después de cada café y al cerrar el día.",
        listOf(
            "Después de cada café: botar el disco, secar la canasta con un paño y purgar el grupo.",
            "Después de cada leche: limpiar la lanceta con un paño húmedo y purgarla.",
            "Al cerrar: retrolavar con la canasta ciega, con agua cada día y con detergente de máquina una vez por semana.",
            "Remojar portafiltros y canastas en agua caliente con detergente de máquina.",
            "Cepillar la ducha y la junta del grupo.",
            "Descalcificar según el manual de la máquina, más seguido si el agua es dura.",
        ),
        listOf(
            "El aceite viejo del café da sabores rancios: un grupo limpio se nota en la taza.",
            "Deja el portafiltro puesto en la máquina para que se mantenga caliente.",
            "Si la lanceta tiene agujeros tapados, remójala en agua caliente y destápalos con un alfiler.",
        ),
        panels = listOf(
            Panel("Purgar", "El grupo, después de cada café.") { drawFlush(it) },
            Panel("Limpiar", "La lanceta, después de cada leche.") { drawWipe(it) },
            Panel("Retrolavar", "Con la canasta ciega, al cerrar.") { drawBackflush(it) },
        ),
    ),
)

/** El glosario en el idioma actual. En inglés cada grupo se vuelve a ordenar alfabéticamente. */
val terms get() = if (english) TERMS_EN else TERMS
private val TERMS_EN by lazy {
    fun en(text: String) = ENGLISH[text] ?: text
    TERMS.map { (group, items) -> en(group) to items.map { (term, meaning) -> en(term) to en(meaning) }.sortedBy { it.first } }
}

/** Glosario que se muestra bajo la lista de técnicas: grupos con sus términos y definiciones, en orden alfabético. */
val TERMS = listOf(
    "La máquina" to listOf(
        "Canasta ciega" to "Canasta sin agujeros, para retrolavar el grupo.",
        "Grupo" to "Donde se encaja el portafiltro y por donde sale el agua.",
        "Lanceta" to "Tubo de vapor para calentar y texturizar la leche.",
        "Portafiltro" to "El mango con la canasta donde va el café.",
        "Purgar" to "Dejar salir agua o vapor unos segundos para limpiar.",
        "Tamper" to "Prensa con la que se compacta el café en la canasta.",
    ),
    "El café y la leche" to listOf(
        "Canalización" to "El agua se cuela por un camino fácil y se salta parte del café: sale ácido y amargo a la vez.",
        "Crema" to "Espuma dorada sobre el espresso, hecha de aceites y gas del café.",
        "Dosis" to "Gramos de café molido que van en el portafiltro.",
        "Microespuma" to "Leche con burbujas tan finas que no se ven: brilla y permite dibujar.",
        "Ratio" to "Relación entre café molido y espresso en la taza; por ejemplo, 1:2.",
    ),
)
