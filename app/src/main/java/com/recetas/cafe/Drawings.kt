/*
 * Dibujos que explican las técnicas. Como las tazas de Cup.kt, se dibujan en código, sin imágenes.
 *
 * Cada función pinta un recuadro en un espacio virtual de 100 × 100, que [PanelFigure] escala al tamaño real.
 * Los textos que los acompañan están en Techniques.kt, en los `panels` de cada técnica.
 */
package com.recetas.cafe

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb

/** Un dibujo explicativo con su título y una línea de detalle. */
class Panel(val title: String, val detail: String, val draw: DrawScope.(Palette) -> Unit)

@Composable
fun PanelFigure(panel: Panel, modifier: Modifier) {
    val p = LocalPalette.current
    Canvas(modifier) { scale(size.width / 100f, Offset.Zero) { panel.draw(this, p) } }
}

private val Ground = Color(0xFF6B432E)
private val Honey = Color(0xFFA8611F)
private val Blond = Color(0xFFE2B878)
private val WaterBlue = Color(0xFF7FB0B8)

// ---------- Piezas ----------

/** Polígono cerrado a partir de pares x, y. */
internal fun poly(vararg v: Float) = Path().apply {
    moveTo(v[0], v[1])
    for (i in 2 until v.size step 2) lineTo(v[i], v[i + 1])
    close()
}

internal fun DrawScope.line(c: Color, w: Float, x1: Float, y1: Float, x2: Float, y2: Float) =
    drawLine(c, Offset(x1, y1), Offset(x2, y2), w, StrokeCap.Round)

internal fun DrawScope.outline(path: Path, p: Palette, w: Float = 2f) =
    drawPath(path, p.cup, style = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round))

/** Pieza de metal: relleno claro y contorno. */
internal fun DrawScope.metal(path: Path, p: Palette) {
    drawPath(path, p.saucer)
    outline(path, p)
}

internal fun DrawScope.metalRect(p: Palette, x: Float, y: Float, w: Float, h: Float, r: Float = 2f) {
    drawRoundRect(p.saucer, Offset(x, y), Size(w, h), CornerRadius(r))
    drawRoundRect(p.cup, Offset(x, y), Size(w, h), CornerRadius(r), style = Stroke(2f))
}

/** Flecha recta; la punta queda en x2, y2. */
private fun DrawScope.arrow(c: Color, x1: Float, y1: Float, x2: Float, y2: Float) {
    line(c, 2f, x1, y1, x2, y2)
    val d = Offset(x2 - x1, y2 - y1).let { it / it.getDistance() }
    for (s in listOf(-1f, 1f)) line(c, 2f, x2, y2, x2 - 5f * d.x + s * 4f * d.y, y2 - 5f * d.y - s * 4f * d.x)
}

internal fun DrawScope.drops(c: Color, x: Float, vararg ys: Float) = ys.forEach { drawOval(c, Offset(x - 1.6f, it), Size(3.2f, 5f)) }

/** Taza baja en corte, llena hasta [level] (0 a 1), con una línea de crema. */
private fun DrawScope.shotCup(p: Palette, level: Float, crema: Color) {
    val cup = poly(33f, 68f, 67f, 68f, 62f, 94f, 38f, 94f)
    val y = 94f - 24f * level
    clipPath(cup) {
        drawRect(Liquid.Esp.color, Offset(30f, y), Size(40f, 30f))
        drawRect(crema, Offset(30f, y), Size(40f, 3f))
    }
    outline(cup, p)
    drawPath(Path().apply { moveTo(66f, 74f); cubicTo(77f, 73f, 76f, 87f, 64f, 86f) }, p.cup, style = Stroke(2f))
}

// ---------- Moler y dosificar ----------

/** Molino: granos arriba, café molido abajo. */
internal fun DrawScope.drawGrind(p: Palette) {
    val hopper = poly(28f, 8f, 72f, 8f, 60f, 36f, 40f, 36f)
    drawPath(hopper, p.glass)
    for ((x, y, a) in listOf(Triple(36f, 17f, 20f), Triple(49f, 15f, -30f), Triple(62f, 17f, 40f), Triple(43f, 26f, -20f), Triple(56f, 27f, 25f))) {
        rotate(a, Offset(x, y)) {
            drawOval(Ground, Offset(x - 5.5f, y - 3.8f), Size(11f, 7.6f))
            line(Blond, 1f, x - 3.5f, y, x + 3.5f, y)
        }
    }
    outline(hopper, p)
    metalRect(p, 38f, 36f, 24f, 20f)
    for ((x, y) in listOf(47f to 61f, 52f to 63f, 49f to 67f, 53f to 70f, 46f to 71f)) drawCircle(Ground, 1.1f, Offset(x, y))
    drawPath(Path().apply { moveTo(20f, 93f); quadraticTo(36f, 90f, 50f, 73f); quadraticTo(64f, 90f, 80f, 93f); close() }, Ground)
    line(p.cup, 2f, 14f, 94f, 86f, 94f)
}

/** Portafiltro sobre la balanza. */
internal fun DrawScope.drawWeigh(p: Palette) {
    drawPath(Path().apply { moveTo(26f, 40f); quadraticTo(44f, 20f, 62f, 40f); close() }, Ground)
    metal(poly(24f, 40f, 64f, 40f, 59f, 60f, 29f, 60f), p)
    line(p.cup, 7f, 68f, 46f, 90f, 46f)
    metalRect(p, 16f, 62f, 64f, 5f)
    metalRect(p, 12f, 69f, 72f, 23f, 5f)
    drawRoundRect(p.band, Offset(30f, 73f), Size(36f, 15f), CornerRadius(3f))
    val paint = android.graphics.Paint().apply {
        isAntiAlias = true; textSize = 11f; textAlign = android.graphics.Paint.Align.CENTER; color = p.bandInk.toArgb()
    }
    drawContext.canvas.nativeCanvas.drawText(if (english) "18.0 g" else "18,0 g", 48f, 84.5f, paint)
}

/** Canasta vista desde arriba, con agujas que reparten el café en círculos. */
internal fun DrawScope.drawSpread(p: Palette) {
    val c = Offset(46f, 54f)
    drawCircle(p.saucer, 40f, c)
    drawCircle(p.cup, 40f, c, style = Stroke(2f))
    drawCircle(Ground, 34f, c)
    for ((r, a) in listOf(26f to 20f, 17f to 140f, 8f to 260f)) {
        drawArc(Blond.copy(alpha = .75f), a, 270f, false, Offset(c.x - r, c.y - r), Size(2 * r, 2 * r), style = Stroke(1.6f, cap = StrokeCap.Round))
    }
    for (d in listOf(-4f, 0f, 4f)) line(p.steam, 1.3f, 80f + d / 2f, 22f, 62f + d, 44f + d / 2f)
    line(p.band, 9f, 82f, 19f, 91f, 8f)
    line(p.cup, 6f, 82f, 19f, 91f, 8f)
}

// ---------- Distribuir y compactar ----------

private val Basket = poly(18f, 44f, 82f, 44f, 76f, 88f, 24f, 88f)

/** Prensa apoyada sobre el café; [tilt] la inclina, y con ella la cama. */
internal fun DrawScope.drawTamp(p: Palette, tilt: Float) {
    val dy = tilt * .55f
    clipPath(Basket) { drawPath(poly(10f, 62f - dy, 90f, 62f + dy, 90f, 95f, 10f, 95f), Ground) }
    outline(Basket, p)
    rotate(tilt, Offset(50f, 62f)) {
        metalRect(p, 24f, 53f, 52f, 8f)
        metalRect(p, 46f, 30f, 8f, 23f)
        drawRoundRect(p.acc, Offset(39f, 8f), Size(22f, 24f), CornerRadius(9f))
    }
    if (tilt == 0f) arrow(p.acc, 84f, 12f, 84f, 32f)
}

/** Cama agrietada: el agua se va por la grieta. */
internal fun DrawScope.drawCrack(p: Palette) {
    clipPath(Basket) {
        drawRect(Ground, Offset(10f, 60f), Size(80f, 30f))
        drawRect(WaterBlue.copy(alpha = .55f), Offset(10f, 48f), Size(80f, 12f))
        drawPath(poly(54f, 59f, 64f, 59f, 59f, 68f, 63f, 76f, 59f, 90f, 53f, 90f, 57f, 77f, 53f, 69f), WaterBlue)
    }
    outline(Basket, p)
    drops(WaterBlue, 56f, 90f)
    for (x in listOf(30f, 50f, 70f)) arrow(WaterBlue, x, 18f, x, 36f)
}

// ---------- Extraer ----------

/** Grupo con el portafiltro puesto, visto de frente. */
private fun DrawScope.group(p: Palette) {
    metalRect(p, 26f, 6f, 48f, 11f)
    line(p.cup, 7f, 75f, 24f, 94f, 27f)
    metal(poly(30f, 17f, 70f, 17f, 66f, 32f, 34f, 32f), p)
    metalRect(p, 45f, 32f, 10f, 6f)
}

/** Un momento de la extracción: 0, primeras gotas; 1, chorro continuo; 2, chorro rubio y delgado. */
internal fun DrawScope.drawPour(p: Palette, stage: Int) {
    val color = listOf(Liquid.Mix.color, Honey, Blond)[stage]
    if (stage == 0) drops(color, 50f, 43f, 55f, 72f) else line(color, if (stage == 1) 4f else 2f, 50f, 40f, 50f, 78f)
    group(p)
    shotCup(p, listOf(.12f, .5f, .85f)[stage], if (stage == 2) Blond else Liquid.Crema.color)
}

// ---------- Ajustar la molienda ----------

/** Café grueso, justo o muy fino en la canasta, y cómo cae el espresso en cada caso. */
internal fun DrawScope.drawGrindSize(p: Palette, size: Int) {
    val basket = poly(22f, 8f, 78f, 8f, 72f, 44f, 28f, 44f)
    val r = listOf(4.4f, 2.4f, 1.3f)[size]
    val gap = r * 2.25f
    clipPath(basket) {
        drawRect(Ground.copy(alpha = listOf(.12f, .3f, .55f)[size]), Offset(20f, 16f), Size(60f, 30f))
        var row = 0
        var y = 44f - r
        while (y > 16f) {
            var x = 20f + if (row % 2 == 0) 0f else gap / 2f
            while (x < 80f) { drawCircle(Ground, r, Offset(x, y)); x += gap }
            y -= gap * .87f; row++
        }
    }
    outline(basket, p)
    when (size) {
        0 -> line(Blond, 7f, 50f, 49f, 50f, 74f)
        1 -> line(Honey, 3.5f, 50f, 48f, 50f, 78f)
        else -> drops(Liquid.Mix.color, 50f, 49f, 59f)
    }
    shotCup(p, listOf(.95f, .6f, .2f)[size], if (size == 0) Blond else Liquid.Crema.color)
}

// ---------- Leche ----------

/** Jarra en corte con leche hasta [y] y una capa de espuma de [foam]. */
private fun DrawScope.pitcher(p: Palette, y: Float, foam: Float) {
    val body = Path().apply {
        moveTo(12f, 30f); lineTo(26f, 40f); lineTo(20f, 92f); lineTo(76f, 92f); lineTo(70f, 34f)
    }
    val inside = poly(12f, 30f, 26f, 40f, 20f, 92f, 76f, 92f, 70f, 34f)
    drawPath(inside, p.glass)
    clipPath(inside) {
        drawRect(Liquid.Milk.color, Offset(10f, y), Size(70f, 60f))
        drawRect(Liquid.Foam.color, Offset(10f, y), Size(70f, foam))
        line(p.cup.copy(alpha = .4f), 1f, 10f, y, 80f, y)
    }
    drawPath(Path().apply { moveTo(71f, 44f); cubicTo(96f, 42f, 94f, 82f, 75f, 80f) }, p.cup, style = Stroke(4f, cap = StrokeCap.Round))
    outline(body, p)
}

/** Lanceta de vapor con la punta en [x], [y]. */
private fun DrawScope.wand(p: Palette, x: Float, y: Float) {
    line(p.cup, 6f, x + 12f, 6f, x, y)
    line(p.saucer, 2.6f, x + 12f, 6f, x, y)
    drawCircle(p.cup, 4f, Offset(x, y))
}

/** Estirar: la punta apenas bajo la superficie deja entrar aire. */
internal fun DrawScope.drawStretch(p: Palette) {
    pitcher(p, 62f, 5f)
    for ((x, y, r) in listOf(Triple(38f, 70f, 2.4f), Triple(44f, 75f, 3f), Triple(54f, 75f, 2f), Triple(60f, 70f, 2.6f), Triple(49f, 81f, 1.8f))) {
        drawCircle(Liquid.Foam.color, r, Offset(x, y)); drawCircle(p.cup, r, Offset(x, y), style = Stroke(.9f))
    }
    wand(p, 49f, 65f)
    arrow(p.acc, 30f, 44f, 40f, 58f)
}

/** Remolino: la punta más hundida hace girar la leche. */
internal fun DrawScope.drawWhirl(p: Palette) {
    pitcher(p, 52f, 9f)
    drawArc(p.acc, 200f, -290f, false, Offset(31f, 67f), Size(35f, 19f), style = Stroke(2f, cap = StrokeCap.Round))
    line(p.acc, 2f, 48.5f, 67f, 54f, 63.5f); line(p.acc, 2f, 48.5f, 67f, 54f, 71f)
    wand(p, 40f, 70f)
}

/** Leche lista: lisa y brillante. */
internal fun DrawScope.drawSilky(p: Palette) {
    pitcher(p, 46f, 14f)
    for ((x, y, r) in listOf(Triple(38f, 22f, 7f), Triple(56f, 16f, 5f), Triple(24f, 14f, 4f))) {
        line(p.acc, 1.8f, x - r, y, x + r, y); line(p.acc, 1.8f, x, y - r, x, y + r)
    }
    drawPath(Path().apply { moveTo(32f, 51f); quadraticTo(46f, 56f, 62f, 50f) }, Color.White, style = Stroke(2.4f, cap = StrokeCap.Round))
}

/** Taza en corte con [foam] unidades de espuma; 8 unidades equivalen a 1 cm. */
internal fun DrawScope.drawFoam(p: Palette, foam: Float) {
    val cup = poly(14f, 22f, 74f, 22f, 66f, 92f, 22f, 92f)
    clipPath(cup) {
        drawRect(Color(0xFFB98457), Offset(10f, 28f), Size(70f, 70f))
        drawRect(Liquid.Foam.color, Offset(10f, 28f), Size(70f, foam))
    }
    outline(cup, p)
    // Marca la altura de la espuma, al costado de la taza.
    line(p.acc, 2f, 84f, 28f, 84f, 28f + foam)
    for (y in listOf(28f, 28f + foam)) line(p.acc, 2f, 80f, y, 88f, y)
}

// ---------- Leches vegetales ----------

/** Vaso de leche vegetal: 0, avena; 1, almendra; 2, soya. */
internal fun DrawScope.drawPlantMilk(p: Palette, kind: Int) {
    val glass = poly(12f, 20f, 62f, 20f, 56f, 92f, 18f, 92f)
    val top = listOf(28f, 42f, 28f)[kind]
    val foam = listOf(17f, 7f, 20f)[kind]
    drawPath(glass, p.glass)
    clipPath(glass) {
        drawRect(listOf(Color(0xFFE3C99B), Color(0xFFEBDAC2), Color(0xFFEFE3BE))[kind], Offset(10f, top), Size(60f, 80f))
        drawRect(Liquid.Foam.color, Offset(10f, top), Size(60f, foam))
        line(p.cup.copy(alpha = .4f), 1f, 10f, top, 70f, top)
        // La espuma de almendra parte alta y baja en poco rato.
        if (kind == 1) drawLine(p.acc, Offset(10f, 29f), Offset(66f, 29f), 1.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f)))
    }
    outline(glass, p)
    if (kind == 1) arrow(p.acc, 37f, 30f, 37f, 40f)
    when (kind) {
        0 -> {
            drawPath(Path().apply { moveTo(72f, 94f); quadraticTo(76f, 70f, 84f, 48f) }, Honey, style = Stroke(1.8f, cap = StrokeCap.Round))
            for (k in 0..3) for (s in listOf(-1f, 1f)) {
                val c = Offset(75.5f + k * 2.6f + s * 4.5f, 80f - k * 9f)
                rotate(s * 35f + 10f, c) { drawOval(Blond, Offset(c.x - 2.7f, c.y - 5.5f), Size(5.4f, 11f)); drawOval(Honey, Offset(c.x - 2.7f, c.y - 5.5f), Size(5.4f, 11f), style = Stroke(1f)) }
            }
        }
        1 -> for ((x, y, a) in listOf(Triple(78f, 82f, 25f), Triple(84f, 60f, -20f))) rotate(a, Offset(x, y)) {
            val nut = Path().apply { moveTo(x, y - 12f); cubicTo(x + 11f, y - 2f, x + 8f, y + 10f, x, y + 10f); cubicTo(x - 8f, y + 10f, x - 11f, y - 2f, x, y - 12f); close() }
            drawPath(nut, Color(0xFFB9773F))
            for (dx in listOf(-3f, 0f, 3f)) line(Color(0xFF8A5326), .9f, x + dx * .4f, y - 7f, x + dx, y + 6f)
        }
        else -> rotate(18f, Offset(80f, 70f)) {
            drawRoundRect(Color(0xFF9DAA62), Offset(72f, 46f), Size(16f, 48f), CornerRadius(8f))
            for (y in listOf(56f, 70f, 84f)) drawCircle(Color(0xFFE9DB9C), 5f, Offset(80f, y))
        }
    }
}

// ---------- Dibujos con la espuma ----------

/** Cómo verter: 0, desde lo alto; 1, con la jarra casi pegada; 2, subir y cruzar. */
internal fun DrawScope.drawArtPour(p: Palette, stage: Int) {
    val spout = listOf(Offset(44f, 26f), Offset(46f, 56f), Offset(44f, 40f))[stage]
    val cup = Path().apply { moveTo(14f, 70f); cubicTo(16f, 88f, 28f, 96f, 44f, 96f); cubicTo(60f, 96f, 72f, 88f, 74f, 70f) }
    drawPath(cup, p.saucer)
    outline(cup, p)
    drawOval(Color(0xFFB98457), Offset(14f, 61f), Size(60f, 19f))
    if (stage == 1) drawOval(Liquid.Foam.color, Offset(29f, 65f), Size(30f, 11f))
    if (stage == 2) {
        // Corazón visto de lado: aplastado igual que la superficie.
        scale(1f, .5f, Offset(44f, 70f)) {
            drawPath(Path().apply {
                moveTo(44f, 62f); cubicTo(38f, 48f, 18f, 54f, 25f, 69f); cubicTo(29f, 77f, 39f, 82f, 44f, 87f)
                cubicTo(49f, 82f, 59f, 77f, 63f, 69f); cubicTo(70f, 54f, 50f, 48f, 44f, 62f); close()
            }, Liquid.Foam.color)
        }
    }
    drawOval(p.cup, Offset(14f, 61f), Size(60f, 19f), style = Stroke(2f))
    line(Liquid.Foam.color, if (stage == 1) 5f else 2.6f, spout.x, spout.y, spout.x, 70f)
    line(p.cup.copy(alpha = .5f), .8f, spout.x + if (stage == 1) 3f else 1.8f, spout.y, spout.x + if (stage == 1) 3f else 1.8f, 69f)
    translate(spout.x, spout.y) {
        rotate(-52f, Offset.Zero) {
            drawPath(Path().apply { moveTo(35f, 10f); cubicTo(50f, 10f, 50f, 30f, 38f, 30f) }, p.cup, style = Stroke(3f))
            metal(poly(0f, 0f, 8f, 6f, 4f, 36f, 40f, 36f, 34f, 2f), p)
        }
    }
    when (stage) {
        0 -> { arrow(p.acc, 26f, 44f, 26f, 28f); arrow(p.acc, 26f, 42f, 26f, 57f) }
        1 -> arrow(p.acc, 24f, 36f, 24f, 55f)
        else -> arrow(p.acc, 24f, 54f, 24f, 34f)
    }
}

// ---------- Limpieza ----------

/** Grupo sin portafiltro soltando agua. */
internal fun DrawScope.drawFlush(p: Palette) {
    for (x in listOf(34f, 42f, 50f, 58f, 66f)) line(WaterBlue, 2.2f, x, 34f, x, if (x == 50f) 80f else 74f)
    metalRect(p, 20f, 8f, 60f, 16f, 4f)
    metalRect(p, 28f, 24f, 44f, 8f)
    drawOval(WaterBlue.copy(alpha = .5f), Offset(24f, 80f), Size(52f, 11f))
    line(p.cup, 2.4f, 12f, 92f, 88f, 92f)
}

/** Paño húmedo alrededor de la lanceta. */
internal fun DrawScope.drawWipe(p: Palette) {
    line(p.cup, 9f, 66f, 6f, 44f, 88f)
    line(p.saucer, 5f, 66f, 6f, 44f, 88f)
    drawCircle(p.cup, 6f, Offset(44f, 88f))
    val cloth = Path().apply {
        moveTo(34f, 40f); quadraticTo(56f, 30f, 76f, 42f); quadraticTo(70f, 54f, 80f, 70f)
        quadraticTo(66f, 66f, 56f, 74f); quadraticTo(44f, 64f, 28f, 68f); quadraticTo(38f, 54f, 34f, 40f); close()
    }
    drawPath(cloth, WaterBlue)
    outline(cloth, p)
    for (d in listOf(0f, 9f)) drawPath(Path().apply { moveTo(44f + d, 44f); quadraticTo(50f + d, 54f, 46f + d, 63f) }, p.surf.copy(alpha = .7f), style = Stroke(1.6f, cap = StrokeCap.Round))
    arrow(p.acc, 22f, 44f, 16f, 66f)
}

/** Retrolavado: la canasta ciega no deja salir el agua, que vuelve por el grupo. */
internal fun DrawScope.drawBackflush(p: Palette) {
    val bowl = poly(22f, 34f, 70f, 34f, 65f, 78f, 27f, 78f)
    clipPath(bowl) {
        drawRect(WaterBlue.copy(alpha = .55f), Offset(16f, 34f), Size(60f, 50f))
        for ((x, y, r) in listOf(Triple(31f, 42f, 3f), Triple(46f, 40f, 2.2f), Triple(61f, 43f, 3.2f), Triple(37f, 70f, 2.2f), Triple(57f, 66f, 2.6f))) drawCircle(Color.White.copy(alpha = .8f), r, Offset(x, y))
    }
    outline(bowl, p)
    line(p.cup, 6f, 28f, 79f, 64f, 79f) // el fondo sin agujeros
    line(p.cup, 8f, 74f, 46f, 94f, 48f)
    metalRect(p, 14f, 10f, 64f, 14f, 4f)
    metalRect(p, 20f, 24f, 52f, 8f)
    drawPath(Path().apply { moveTo(38f, 46f); lineTo(38f, 58f); quadraticTo(46f, 72f, 54f, 58f) }, p.surf, style = Stroke(2.4f, cap = StrokeCap.Round))
    arrow(p.surf, 54f, 58f, 54f, 46f)
}

// ---------- Café sin máquina ----------

/** Dos montones de café: grueso a la izquierda y medio-fino a la derecha. */
internal fun DrawScope.drawTwoGrinds(p: Palette) {
    for ((x0, r) in listOf(27f to 3.6f, 74f to 1.7f)) {
        val gap = r * 2.2f
        val pile = Path().apply { moveTo(x0 - 23f, 84f); quadraticTo(x0 - 8f, 78f, x0, 42f); quadraticTo(x0 + 8f, 78f, x0 + 23f, 84f); close() }
        drawPath(pile, Ground.copy(alpha = .35f))
        clipPath(pile) {
            var row = 0
            var y = 84f - r
            while (y > 40f) {
                var x = x0 - 24f + if (row % 2 == 0) 0f else gap / 2f
                while (x < x0 + 24f) { drawCircle(Ground, r, Offset(x, y)); x += gap }
                y -= gap * .87f; row++
            }
        }
    }
    line(p.cup, 2f, 3f, 86f, 97f, 86f)
}

/** Hervidor de cuello de cisne con vapor. */
internal fun DrawScope.drawKettle(p: Palette) {
    drawPath(Path().apply { moveTo(34f, 80f); cubicTo(12f, 78f, 22f, 44f, 6f, 40f) }, p.cup, style = Stroke(5f, cap = StrokeCap.Round))
    drawPath(Path().apply { moveTo(70f, 46f); cubicTo(98f, 40f, 98f, 82f, 76f, 80f) }, p.cup, style = Stroke(5f, cap = StrokeCap.Round))
    metal(poly(36f, 44f, 70f, 44f, 78f, 90f, 28f, 90f), p)
    metalRect(p, 34f, 38f, 38f, 6f)
    drawCircle(p.acc, 4f, Offset(53f, 34f))
    for (x in listOf(42f, 53f, 64f)) drawPath(Path().apply { moveTo(x, 26f); quadraticTo(x - 5f, 20f, x, 14f); quadraticTo(x + 5f, 8f, x, 3f) }, p.steam, style = Stroke(2f, cap = StrokeCap.Round))
}

/** Balanza con la jarra y el agua ya medida. */
internal fun DrawScope.drawRatio(p: Palette) {
    val jug = poly(30f, 10f, 70f, 10f, 76f, 58f, 24f, 58f)
    clipPath(jug) {
        drawRect(Liquid.Brewed.color, Offset(20f, 26f), Size(60f, 40f))
        drawRect(Liquid.Crema.color, Offset(20f, 26f), Size(60f, 2.5f))
    }
    outline(jug, p)
    metalRect(p, 16f, 60f, 68f, 5f)
    metalRect(p, 12f, 67f, 76f, 24f, 5f)
    drawRoundRect(p.band, Offset(29f, 71f), Size(42f, 16f), CornerRadius(3f))
    val paint = android.graphics.Paint().apply {
        isAntiAlias = true; textSize = 11f; textAlign = android.graphics.Paint.Align.CENTER; color = p.bandInk.toArgb()
    }
    drawContext.canvas.nativeCanvas.drawText("250 g", 50f, 83f, paint)
}
