/*
 * Dibujo de las tazas: capas, vapor, adornos y arte latte. Todo se dibuja en código, sin imágenes.
 * [CupIcon] es la taza pequeña del menú y [CupFigure], la grande de la receta.
 */
package com.recetas.cafe

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

/**
 * Geometría de la taza en un espacio virtual de 300 × 270 (la altura va de -20 a 250, hacia abajo).
 * Es un vaso que se angosta en la base; su alto y su ancho dependen de [Coffee.scale].
 * Todo el dibujo usa estas unidades y al final se escala al tamaño real.
 * Los aparatos de Brewers.kt ocupan ese mismo lugar, al doble de su tamaño original.
 */
private class CupGeom(c: Coffee) {
    val base = 226f
    val h = if (c.brewer != null) 200f else 186f * c.scale
    val w = 70f + 52f * c.scale
    val cx = 96f
    val top = base - h
    /** Mitad del ancho a la altura [y]: 100 % en el borde y 80 % en la base. */
    fun hw(y: Float) = w / 2f * (.8f + .2f * (base - y) / h)
    /** Pasa una fracción de altura (0 = fondo, 1 = borde) a coordenada vertical. */
    fun fy(f: Float) = base - h * f
    /** Contorno de la taza. */
    val path = Path().apply {
        moveTo(cx - hw(top), top)
        lineTo(cx - hw(base), base)
        lineTo(cx + hw(base), base)
        lineTo(cx + hw(top), top)
        close()
    }
}

/** Etiqueta de una capa: [edgeY] es donde nace su línea y [y], donde va el texto. */
private data class Label(val edgeY: Float, val y: Float, val text: String)

/**
 * Etiquetas de las capas, la decoración y el dibujo de espuma, de abajo hacia arriba.
 * Si dos quedan muy juntas, sube la de arriba hasta dejar al menos 16 unidades entre ellas.
 */
private fun labels(c: Coffee, g: CupGeom): List<Label> {
    val last = c.layers.last().to
    val raw = c.layers.map { g.fy((it.from + it.to) / 2f) to it.label }.toMutableList()
    when (c.deco) {
        Deco.Caramel -> raw += g.fy(last - .06f) to c.deco.label
        Deco.Cinnamon -> raw += g.fy(last - .02f) to c.deco.label
        Deco.Ice -> raw += g.fy(last * .7f) to c.deco.label
        Deco.None -> {}
    }
    if (c.art != Art.None) raw += g.fy(last) to c.art.label
    var prev = Float.MAX_VALUE
    return raw.sortedByDescending { it.first }.map { (y, t) ->
        val ly = min(y, prev - 16f)
        prev = ly
        Label(y, ly, t)
    }
}

private val ArtCrema = Color(0xFFB98457)
private val IceColor = Color(0xFFDDEEF2)

/** Suaviza un avance de 0 a 1: parte rápido y frena al final. */
internal fun ease(x: Float) = 1f - (1f - x.coerceIn(0f, 1f)).let { it * it * it }

/**
 * Progreso (0 a 1) de un tramo dentro de una animación más larga. El tramo empieza en [start] y dura [len],
 * ambos como fracción del total [t]. Ejemplo: `phase(t, .5f, .25f)` avanza mientras t va de 0,50 a 0,75.
 */
internal fun phase(t: Float, start: Float, len: Float) = ease((t - start) / len)

/**
 * Superficie de la bebida vista en perspectiva (un óvalo a la altura de la espuma) con su dibujo.
 * El dibujo se hace visto desde arriba, en un círculo, y luego se aplasta para que calce en el óvalo.
 * [t] va de 0 a 1: aparece la superficie, se vierte el dibujo y una línea final lo corta.
 */
private fun DrawScope.drawLatteArt(art: Art, g: CupGeom, surface: Float, t: Float) {
    val cx = g.cx
    val ry0 = (g.hw(surface) - 2f) * .44f
    // Baja el óvalo lo justo para que no sobresalga del borde y el dibujo se alcance a ver.
    val y = max(surface, g.top + ry0 + 2f)
    val rx = g.hw(y) - 2f
    val ry = rx * .44f
    drawOval(ArtCrema.copy(alpha = phase(t, 0f, .15f)), Offset(cx - rx, y - ry), Size(rx * 2f, ry * 2f))
    val foam = Liquid.Foam.color
    val r = rx * .78f
    withTransform({ scale(1f, ry / rx, Offset(cx, y)) }) {
        when (art) {
            Art.Heart -> {
                val s = phase(t, .15f, .55f)
                if (s > 0f) {
                    val h = r * .95f * s
                    val heart = Path().apply {
                        moveTo(cx, y + .5f * h)
                        cubicTo(cx - 1.1f * h, y - .2f * h, cx - .55f * h, y - 1f * h, cx, y - .45f * h)
                        cubicTo(cx + .55f * h, y - 1f * h, cx + 1.1f * h, y - .2f * h, cx, y + .5f * h)
                        close()
                    }
                    drawPath(heart, foam)
                }
                val q = phase(t, .75f, .25f)
                if (q > 0f) drawLine(ArtCrema, Offset(cx, y - .62f * r), Offset(cx, y - .62f * r + q * .62f * r), 1.4f, StrokeCap.Round)
            }
            Art.Rosetta -> {
                for (k in 0..4) {
                    val s = phase(t, .15f + k * .1f, .22f)
                    if (s <= 0f) continue
                    val yk = y + r * (.6f - k * .28f)
                    val wk = r * (.86f - k * .13f) * s
                    val leaf = Path().apply {
                        moveTo(cx - wk, yk - .1f * r * s)
                        quadraticTo(cx, yk + .5f * r * s, cx + wk, yk - .1f * r * s)
                        quadraticTo(cx, yk + .02f * r * s, cx - wk, yk - .1f * r * s)
                        close()
                    }
                    drawPath(leaf, foam)
                }
                val q = phase(t, .8f, .2f)
                if (q > 0f) drawLine(foam, Offset(cx, y + .82f * r), Offset(cx, y + .82f * r - q * 1.5f * r), 1.6f, StrokeCap.Round)
            }
            Art.Tulip -> {
                for (k in 0..2) {
                    val s = phase(t, .15f + k * .16f, .28f)
                    if (s <= 0f) continue
                    val rk = r * (.46f - k * .07f) * s
                    val yk = y + r * (.42f - k * .4f)
                    drawOval(foam, Offset(cx - rk, yk - rk * .62f), Size(rk * 2f, rk * 1.24f))
                    // Una línea de crema entre los pétalos, para que se distinga cada uno.
                    if (k > 0) drawOval(ArtCrema, Offset(cx - rk * .9f, yk + rk * .38f), Size(rk * 1.8f, rk * .32f))
                }
                val q = phase(t, .82f, .18f)
                if (q > 0f) drawLine(foam, Offset(cx, y + .78f * r), Offset(cx, y + .78f * r - q * 1.35f * r), 1.4f, StrokeCap.Round)
            }
            Art.None -> {}
        }
    }
}

/**
 * Dibuja la taza completa, de atrás hacia adelante: plato, vidrio, capas, decoración, dibujo de espuma,
 * asa, contorno, vapor y líneas de las etiquetas.
 *
 * [fill] da el avance (0 a 1) de cada parte. Con n capas, 0 a n-1 son las capas, n es la decoración y n+1,
 * el dibujo de espuma. [steam] es el avance del vapor, o null si no lleva.
 */
private fun DrawScope.drawCup(c: Coffee, fill: (Int) -> Float, p: Palette, steam: Float?, withLeaders: Boolean) {
    val g = CupGeom(c)
    val n = c.layers.size
    if (c.brewer != null) return drawBrewerCup(c, c.brewer, g, fill, p, withLeaders)
    if (c.vessel == Vessel.Taza) {
        val tl = Offset(g.cx - g.w * .78f, g.base - 3f)
        val sz = Size(g.w * 1.56f, 16f)
        drawOval(p.saucer, tl, sz)
        drawOval(p.cup, tl, sz, style = Stroke(1.2f))
    }
    drawPath(g.path, p.glass)
    clipPath(g.path) {
        c.layers.forEachIndexed { i, l ->
            val t = fill(i)
            if (t > 0f) {
                val yBot = g.fy(l.from)
                val hgt = (yBot - g.fy(l.to)) * t
                drawRect(l.liquid.color, Offset(g.cx - g.w, yBot - hgt - .5f), Size(g.w * 2f, hgt + .5f))
            }
        }
        // Decoración.
        val a = fill(n)
        val last = c.layers.last().to
        if (a > 0f && c.deco == Deco.Caramel) {
            val y1 = g.fy(last - .01f)
            val y2 = g.fy(last - .12f)
            val st = Stroke(3f, cap = StrokeCap.Round)
            for (k in -1..1) {
                val x = g.cx + k * g.w * .18f
                drawLine(CaramelColor.copy(alpha = a), Offset(x, y1), Offset(x, y2), 3f, StrokeCap.Round)
            }
            for (f in listOf(.04f, .09f)) {
                val y = g.fy(last - f)
                drawLine(CaramelColor.copy(alpha = a), Offset(g.cx - g.w * .34f, y), Offset(g.cx + g.w * .34f, y), st.width, StrokeCap.Round)
            }
        }
        if (a > 0f && c.deco == Deco.Ice) {
            val cube = g.w * .24f
            val corner = CornerRadius(3f)
            // Posiciones fijas, para que el hielo no salte al redibujar. Se omiten los cubos que quedarían sobre la bebida.
            listOf(Triple(-.2f, .28f, 12f), Triple(.17f, .4f, -18f), Triple(-.07f, .53f, 25f), Triple(.2f, .65f, 8f), Triple(-.19f, .74f, -10f))
                .filter { it.second < last - .06f }
                .forEach { (dx, f, deg) ->
                    val ctr = Offset(g.cx + dx * g.w, g.fy(f))
                    val tl = ctr - Offset(cube / 2f, cube / 2f)
                    rotate(deg, ctr) {
                        drawRoundRect(IceColor.copy(alpha = .5f * a), tl, Size(cube, cube), corner)
                        drawRoundRect(Color.White.copy(alpha = .9f * a), tl, Size(cube, cube), corner, style = Stroke(1.1f))
                    }
                }
        }
        if (a > 0f && c.deco == Deco.Cinnamon) {
            listOf(-.22f, -.05f, .12f, .26f, 0f).forEachIndexed { i, k ->
                drawCircle(Liquid.Crema.color.copy(alpha = a), 2f, Offset(g.cx + k * g.w, g.fy(last - .02f - (i % 2) * .025f)))
            }
        }
    }
    if (c.art != Art.None) {
        val t = fill(n + 1)
        if (t > 0f) drawLatteArt(c.art, g, g.fy(c.layers.last().to), t)
    }
    if (c.vessel == Vessel.Taza) {
        val a = g.top + g.h * .2f
        val b = g.h * .42f
        val x = g.cx + g.hw(a)
        val k = 20f + g.w * .12f
        val handle = Path().apply { moveTo(x, a); cubicTo(x + k, a, x + k, a + b, x, a + b) }
        drawPath(handle, p.cup, style = Stroke(5f, cap = StrokeCap.Round))
    }
    drawPath(g.path, p.cup, style = Stroke(2.4f, join = StrokeJoin.Round))
    if (c.vessel == Vessel.Vaso) {
        drawLine(
            Color.White.copy(alpha = .45f),
            Offset(g.cx - g.hw(g.top) + 7f, g.top + 10f), Offset(g.cx - g.hw(g.base) + 7f, g.base - 10f),
            3f, StrokeCap.Round,
        )
    }
    if (steam != null && c.deco != Deco.Ice) {
        // Tres hilos de vapor desfasados: cada uno aparece, sube y se desvanece.
        for ((i, dx) in listOf(-14f, 0f, 14f).withIndex()) {
            val ph = (steam + i / 3f) % 1f
            val alpha = if (ph < .35f) ph / .35f * .6f else (1f - ph) / .65f * .6f
            val x = g.cx + dx
            val y = g.top - 8f
            val wisp = Path().apply {
                moveTo(x, y)
                quadraticTo(x - 7f, y - 12f, x, y - 24f)
                quadraticTo(x + 7f, y - 36f, x, y - 48f)
            }
            translate(top = 8f - 24f * ph) {
                drawPath(wisp, p.steam.copy(alpha = alpha), style = Stroke(2f, cap = StrokeCap.Round))
            }
        }
    }
    if (withLeaders) {
        // En una taza, las líneas parten después del asa para no cruzarla.
        val handleEnd = if (c.vessel == Vessel.Taza) g.cx + g.hw(g.top + g.h * .2f) + .75f * (20f + g.w * .12f) + 4f else 0f
        for (l in labels(c, g)) leader(l, maxOf(g.cx + g.hw(l.edgeY) + 5f, handleEnd), p)
    }
}

/** Línea que une una capa con su etiqueta, desde [x0]. */
private fun DrawScope.leader(l: Label, x0: Float, p: Palette) {
    val bend = maxOf(176f, x0 + 2f)
    drawPath(Path().apply { moveTo(x0, l.edgeY); lineTo(bend, l.y); lineTo(bend + 6f, l.y) }, p.cup, style = Stroke(.8f))
}

/** Un aparato de Brewers.kt en el lugar de la taza, con sus capas y etiquetas. */
private fun DrawScope.drawBrewerCup(c: Coffee, brewer: Brewer, g: CupGeom, fill: (Int) -> Float, p: Palette, withLeaders: Boolean) {
    val x = g.cx - 100f
    withTransform({ translate(x, g.top); scale(2f, 2f, Offset.Zero) }) {
        val inside = brewer.inside()
        drawPath(inside, p.glass)
        clipPath(inside) {
            c.layers.forEachIndexed { i, l ->
                val hgt = (l.to - l.from) * 100f * fill(i)
                if (hgt > 0f) drawRect(l.liquid.color, Offset(0f, 100f - l.from * 100f - hgt), Size(100f, hgt + .3f))
            }
        }
        drawBrewer(brewer, p)
    }
    if (withLeaders) for (l in labels(c, g)) leader(l, x + brewer.right * 2f + 3f, p)
}

/** Describe el dibujo para los lectores de pantalla: capas de abajo hacia arriba y luego los adornos. */
@Composable
private fun describe(c: Coffee): String {
    val extras = listOf(c.deco.label, c.art.label).filter { it.isNotEmpty() }.map { it.lowercase() }
    val base = stringResource(R.string.figure_desc, c.name, c.layers.joinToString(", ") { it.label })
    if (extras.isEmpty()) return base
    return base + " " + stringResource(R.string.figure_extras, extras.joinToString(" ${stringResource(R.string.list_and)} "))
}

/** Taza pequeña y fija del menú. No lleva descripción: el texto de la fila ya nombra la bebida. */
@Composable
fun CupIcon(c: Coffee, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Canvas(modifier.fillMaxSize()) {
        val g = CupGeom(c)
        val boxW = 168f
        val boxH = g.h + 28f
        val s = min(size.width / boxW, size.height / boxH)
        withTransform({
            translate((size.width - boxW * s) / 2f - 20f * s, (size.height - boxH * s) / 2f - (g.top - 14f) * s)
            scale(s, s, Offset.Zero)
        }) { drawCup(c, { 1f }, p, steam = null, withLeaders = false) }
    }
}

/** Taza grande de la receta: se llena capa por capa, con vapor y etiquetas. */
@Composable
fun CupFigure(c: Coffee, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val n = c.layers.size
    // Un avance por cada capa, otro para la decoración y el último para el dibujo de espuma.
    val fills = remember(c.id) { List(n + 2) { Animatable(0f) } }
    LaunchedEffect(c.id) {
        fills.forEachIndexed { i, a ->
            launch {
                if (i == n + 1) {
                    // El dibujo se vierte con la taza llena. Avanza lineal porque `phase` ya suaviza cada tramo.
                    delay(250L + n * 500L + 900L)
                    a.animateTo(1f, tween(1800, easing = LinearEasing))
                } else {
                    delay(250L + i * 500L)
                    a.animateTo(1f, tween(1100, easing = Gentle))
                }
            }
        }
    }
    // El vapor se repite sin fin, un ciclo cada 4,2 segundos.
    val steam by rememberInfiniteTransition(label = "vapor")
        .animateFloat(0f, 1f, infiniteRepeatable(tween(4200, easing = LinearEasing)), label = "fase")
    val measurer = rememberTextMeasurer()
    val style = TextStyle(fontSize = 12.sp, color = p.ink2)
    // El lienzo se ajusta a esta taza más el vapor, para que las pequeñas no queden flotando.
    val g = CupGeom(c)
    val description = describe(c)
    val y0 = g.top - if (c.deco == Deco.Ice || c.brewer != null) 16f else 62f // sin vapor en las bebidas con hielo ni en los aparatos
    Canvas(modifier.fillMaxWidth().aspectRatio(300f / (g.base + 20f - y0)).semantics { contentDescription = description }) {
        val s = size.width / 300f
        withTransform({
            translate(0f, -y0 * s)
            scale(s, s, Offset.Zero)
        }) { drawCup(c, { fills[it].value }, p, steam, withLeaders = true) }
        // El texto se dibuja sin escalar, para que mida 12 sp en cualquier pantalla.
        for (l in labels(c, g)) {
            val m = measurer.measure(l.text, style)
            drawText(m, topLeft = Offset(194f * s,(l.y - y0) * s - m.size.height / 2f))
        }
    }
}
