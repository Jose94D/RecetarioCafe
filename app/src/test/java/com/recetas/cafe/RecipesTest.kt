package com.recetas.cafe

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas de los cálculos y del contenido. Corren en el computador, sin emulador. */
class RecipesTest {
    // Ayudas: una receta por su id, los ids que encuentra una búsqueda y las técnicas que enlaza una receta.
    private fun coffee(id: String) = COFFEES.single { it.id == id }
    private fun found(query: String) = COFFEES.filter { it.matches(query) }.map { it.id }
    private fun techniques(id: String) = coffee(id).techniques().map { it.id }

    @After fun `volver al espanol`() { english = false }

    // ---------- Simple / doble ----------

    @Test fun `pick elige el lado simple o doble`() {
        assertEquals("7–9 g de café", pick("{7–9 g|18 g} de café", double = false))
        assertEquals("18 g de café", pick("{7–9 g|18 g} de café", double = true))
    }

    @Test fun `pick resuelve varias opciones en un mismo paso`() {
        assertEquals("Moler 18 g en la canasta doble.", pick("Moler {7–9 g|18 g} en la canasta {simple|doble}.", double = true))
    }

    @Test fun `pick no toca un paso sin opciones`() {
        assertEquals("Servir de inmediato.", pick("Servir de inmediato.", double = true))
    }

    @Test fun `ninguna receta deja llaves sin resolver`() {
        for (c in COFFEES) for (text in c.steps + c.ingredients) for (double in listOf(false, true)) {
            assertFalse("${c.id}: $text", scaled(pick(text, double), 2).any { it in "{|}[]" })
        }
    }

    // ---------- Cantidad ----------

    @Test fun `times multiplica gramos y mililitros`() {
        assertEquals("72 g de café molido fino", times("18 g de café molido fino", 4))
        assertEquals("1440–1800 ml de leche entera", times("120–150 ml de leche entera", 12))
    }

    @Test fun `times con una bebida no cambia nada`() {
        for (c in COFFEES) for (item in c.ingredients) pick(item, true).let { assertEquals(it, times(it, 1)) }
    }

    @Test fun `times no toca ingredientes sin medida al inicio`() {
        for (item in listOf("Hielo", "Canela en polvo", "1 litro de agua fría", "Leche (200 ml en total)")) assertEquals(item, times(item, 3))
    }

    @Test fun `toda medida de una bebida se multiplica`() {
        for (c in COFFEES.filter { it.perDrink }) for (item in c.ingredients) {
            val text = pick(item, true)
            if (text.first().isDigit()) assertFalse("${c.id}: $text", times(text, 2) == text)
        }
    }

    @Test fun `scaled multiplica solo lo que va entre corchetes`() {
        assertEquals("Vaporizar 600–750 ml de leche a 65 °C.", scaled("Vaporizar [200–250 ml] de leche a 65 °C.", 3))
        assertEquals("Vaporizar 200 ml de leche.", scaled("Vaporizar [200 ml] de leche.", 1))
        assertEquals("Poner 15 ml de jarabe.", scaled("Poner 15 ml de jarabe.", 3))
    }

    @Test fun `la leche de los pasos es la misma de los ingredientes`() {
        val marked = Regex("""\[([^\]]+)\]""")
        for (c in COFFEES) for (double in listOf(false, true)) for (step in c.steps.map { pick(it, double) }) {
            val milk = marked.find(step)?.groupValues?.get(1) ?: continue
            assertTrue("${c.id}: $milk", c.perDrink && c.ingredients.any { pick(it, double).startsWith("$milk de leche") })
        }
    }

    @Test fun `la leche se reparte en jarras`() {
        assertEquals(listOf(1, 1, 2, 6), listOf(1, 2, 3, 12).map { jugs(coffee("mocha"), true, it) }) // 200 ml cada uno
        assertEquals(2, jugs(coffee("latte"), true, 2)) // hasta 560 ml
        assertEquals(1, jugs(coffee("cortado"), false, 12)) // 360 ml
        assertEquals(0, jugs(coffee("espresso"), true, 4))
    }

    // ---------- Búsqueda ----------

    @Test fun `la busqueda ignora tildes y mayusculas`() {
        assertEquals(listOf("bombon"), found("CAFE BOMBON"))
        assertEquals(found("tónica"), found("tonica"))
        assertEquals(listOf("espresso-tonic"), found("tonica"))
    }

    @Test fun `la busqueda exige todas las palabras en cualquier orden`() {
        assertEquals(listOf("caramel-macchiato"), found("leche caramelo"))
        assertEquals(found("leche caramelo"), found("caramelo leche"))
        assertTrue(found("caramelo pizza").isEmpty())
    }

    @Test fun `la busqueda vacia muestra todo`() {
        assertEquals(COFFEES.size, found("").size)
        assertEquals(COFFEES.size, found("   ").size)
    }

    @Test fun `la busqueda encuentra tecnicas por sus pasos y consejos`() {
        fun techniquesFor(query: String) = TECHNIQUES.filter { it.matches(query) }.map { it.id }
        assertEquals(listOf("tec-vegetales"), techniquesFor("almendra"))
        assertEquals(listOf("tec-extraer"), techniquesFor("calculadora"))
    }

    // ---------- Enlaces receta → técnica ----------

    @Test fun `cada receta enlaza a las tecnicas que usa`() {
        assertEquals(listOf("tec-moler", "tec-compactar", "tec-extraer"), techniques("espresso"))
        assertEquals(listOf("tec-extraer", "tec-leche", "tec-vegetales", "tec-latte-art"), techniques("capuchino"))
        assertEquals(listOf("tec-leche", "tec-vegetales"), techniques("chai-latte"))
        assertEquals(listOf("tec-extraer"), techniques("affogato"))
        assertTrue(techniques("cold-brew").isEmpty())
        for (c in COFFEES) assertEquals(c.id, if (c.brewer != null) listOf("tec-sin-maquina") else emptyList<String>(), techniques(c.id).filter { it == "tec-sin-maquina" || c.brewer != null })
    }

    // ---------- Cronómetro guiado ----------

    @Test fun `cada segundo cae en su etapa`() {
        val stages = coffee("v60").stages
        for ((s, stage) in listOf(0 to 0, 14 to 0, 15 to 1, 44 to 1, 45 to 2, 179 to 4, 180 to 5, 999 to 5)) assertEquals("segundo $s", stage, stageAt(stages, s))
    }

    @Test fun `las etapas parten en cero y van en orden`() {
        for (c in COFFEES.filter { it.stages.isNotEmpty() }) {
            assertEquals(c.id, 0, c.stages.first().at)
            assertTrue(c.id, c.stages.zipWithNext().all { (a, b) -> a.at < b.at })
            assertTrue("${c.id}: un solo cronómetro", c.shot == null)
        }
    }

    @Test fun `el reloj escribe minutos y segundos`() {
        assertEquals(listOf("0:00", "0:09", "1:15", "4:30"), listOf(0, 9, 75, 270).map { clock(it) })
    }

    // ---------- Datos ----------

    @Test fun `los identificadores son unicos`() {
        val ids = COFFEES.map { it.id } + TECHNIQUES.map { it.id } + TECHNIQUES_LIST + ABOUT
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test fun `toda ficha tiene su contenido`() {
        for (c in COFFEES) assertTrue(c.id, c.steps.isNotEmpty() && c.tips.isNotEmpty() && c.ingredients.isNotEmpty() && c.layers.isNotEmpty())
        for (t in TECHNIQUES) assertTrue(t.id, t.steps.isNotEmpty() && t.tips.isNotEmpty())
    }

    @Test fun `las capas de cada taza encajan sin solaparse`() {
        for (c in COFFEES) {
            for (l in c.layers) assertTrue("${c.id}: ${l.label}", l.from >= 0f && l.from < l.to && l.to <= 1f)
            c.layers.zipWithNext { a, b -> assertEquals("${c.id}: ${b.label}", a.to, b.from, .001f) }
        }
    }

    @Test fun `la ficha de dibujos muestra bebidas que existen y llevan dibujo`() {
        for (t in TECHNIQUES) for (id in t.cups) assertTrue(id, coffee(id).art != Art.None)
    }

    @Test fun `toda tecnica tiene tres dibujos con su texto`() {
        for (t in TECHNIQUES) {
            assertEquals(t.id, 3, t.panels.size)
            assertTrue(t.id, t.panels.all { it.title.isNotBlank() && it.detail.isNotBlank() })
        }
    }

    @Test fun `los terminos van en orden alfabetico y sin repetirse`() {
        for ((group, terms) in TERMS) assertEquals(group, terms.map { it.first }.sorted(), terms.map { it.first })
        val all = TERMS.flatMap { it.second }.map { it.first }
        assertEquals(all.toSet().size, all.size)
    }

    // ---------- Inglés ----------

    @Test fun `todo texto tiene su traduccion`() {
        val texts = COFFEES.flatMap { c -> listOf(c.name, c.tagline) + c.steps + c.tips + c.ingredients + c.layers.map { it.label } + c.stages.map { it.text } + listOfNotNull(c.note) } +
            TECHNIQUES.flatMap { t -> listOf(t.name, t.tagline) + t.steps + t.tips + t.panels.flatMap { listOf(it.title, it.detail) } } +
            TERMS.flatMap { (group, items) -> listOf(group) + items.flatMap { listOf(it.first, it.second) } } +
            Family.entries.map { it.spanish } + Vessel.entries.map { it.spanish } + Deco.entries.map { it.spanish } + Art.entries.map { it.spanish }
        assertEquals(emptyList<String>(), texts.filter { it.isNotEmpty() && it !in ENGLISH }.distinct())
        assertEquals("traducciones que ya no se usan", emptySet<String>(), ENGLISH.keys - texts.toSet())
    }

    @Test fun `la traduccion conserva numeros y opciones`() {
        fun numbers(s: String) = Regex("""\d+""").findAll(s).map { it.value }.toList().sorted()
        for ((es, en) in ENGLISH) {
            assertEquals(es, numbers(es), numbers(en))
            for (mark in "{[") assertEquals(es, es.count { it == mark }, en.count { it == mark })
        }
    }

    @Test fun `en ingles las cantidades tambien se multiplican`() {
        english = true
        for (c in recipes.filter { it.perDrink }) for (item in c.ingredients) {
            val text = pick(item, true)
            if (text.first().isDigit()) assertFalse("${c.id}: $text", times(text, 2) == text)
        }
    }

    @Test fun `en ingles se busca en ingles y los enlaces no cambian`() {
        val links = COFFEES.map { c -> c.techniques().map { it.id } }
        english = true
        assertEquals(listOf("espresso-tonic"), recipes.filter { it.matches("tonic water") }.map { it.id })
        assertEquals(links, recipes.map { c -> c.techniques().map { it.id } })
        assertEquals("Grinding and dosing", recipes.first().techniques().first().name)
    }

    @Test fun `en ingles los terminos tambien van en orden`() {
        english = true
        for ((group, items) in terms) assertEquals(group, items.map { it.first }.sorted(), items.map { it.first })
    }

    // ---------- Actualizaciones ----------

    @Test fun `las versiones se comparan numero por numero`() {
        for ((tag, current) in listOf("v1.1" to "1.0", "v1.10" to "1.9", "2.0" to "1.9.9", "v1.0.1" to "1.0")) assertTrue(tag, isNewer(tag, current))
        for ((tag, current) in listOf("v1.0" to "1.0", "v1.0" to "1.0.0", "v0.9" to "1.0")) assertFalse(tag, isNewer(tag, current))
    }

    @Test fun `las novedades son la primera seccion y sin marcas`() {
        val body = "## Novedades\r\n\r\n- **Técnicas** con `dibujos`.\r\n- Otra cosa.\r\n\r\n## Instalar\r\n\r\nDescarga el APK."
        assertEquals("• Técnicas con dibujos.\n• Otra cosa.", releaseNotes(body))
        assertEquals("Solo texto.", releaseNotes("Solo texto."))
        assertEquals("", releaseNotes(""))
        english = true
        assertEquals("• New.", releaseNotes("## Novedades\n- Nuevo.\n\n## What's new\n- New.\n\n## Instalar\nX"))
        assertEquals("• Nuevo.", releaseNotes("## Novedades\n- Nuevo."))
    }

    /** El atajo del ícono abre esta técnica por su id; si cambia, el atajo deja de funcionar. */
    @Test fun `el atajo del cronometro apunta a una tecnica con cronometro`() {
        assertEquals(25..30, TECHNIQUES.single { it.id == "tec-extraer" }.shot)
    }
}
