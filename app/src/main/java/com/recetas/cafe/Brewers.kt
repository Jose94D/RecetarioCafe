/*
 * Dibujo de los aparatos para preparar café sin máquina: prensa francesa, V60, AeroPress y moka.
 * Ocupan el lugar de la taza en el menú y en la receta; Cup.kt los llena capa por capa.
 */
package com.recetas.cafe

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/*
 * Todo se mide en un espacio de 100 × 100, con la base en y = 100. Una capa que llega a la fracción f
 * de la altura queda en y = 100 - 100 f.
 */

private val Dripper = poly(20f, 14f, 80f, 14f, 56f, 56f, 44f, 56f)
private val Pot = poly(26f, 20f, 74f, 20f, 68f, 54f, 32f, 54f)

/** Dónde se ven los líquidos. Lo que una capa pinte fuera de aquí se recorta. */
fun Brewer.inside(): Path = when (this) {
    Brewer.Press -> poly(28f, 22f, 70f, 22f, 70f, 94f, 28f, 94f)
    Brewer.V60 -> Path().apply { addPath(poly(30f, 72f, 70f, 72f, 76f, 96f, 24f, 96f)); addPath(Dripper) }
    Brewer.AeroPress -> Path().apply { addPath(poly(29f, 80f, 71f, 80f, 68f, 97f, 32f, 97f)); addPath(poly(36f, 16f, 64f, 16f, 64f, 60f, 36f, 60f)) }
    Brewer.Moka -> Path().apply { addPath(poly(28f, 70f, 72f, 70f, 76f, 96f, 24f, 96f)); addPath(poly(38f, 58f, 62f, 58f, 59f, 70f, 41f, 70f)); addPath(Pot) }
}

/** Hasta dónde llega el dibujo a la derecha; de ahí parten las etiquetas. */
val Brewer.right get() = if (this == Brewer.AeroPress) 74f else 92f

/** Asa del lado derecho, de ([x1], [y1]) a ([x2], [y2]). */
private fun DrawScope.handle(p: Palette, x1: Float, y1: Float, x2: Float, y2: Float) =
    drawPath(Path().apply { moveTo(x1, y1); cubicTo(x1 + 22f, y1, x1 + 20f, y2, x2, y2) }, p.cup, style = Stroke(4f, cap = StrokeCap.Round))

/** Las piezas del aparato, que van sobre los líquidos. */
fun DrawScope.drawBrewer(b: Brewer, p: Palette) {
    when (b) {
        Brewer.Press -> {
            line(p.cup, 1.8f, 49f, 6f, 49f, 80f)
            metalRect(p, 29f, 80f, 40f, 4f, 1f) // el filtro, ya abajo
            outline(b.inside(), p, 1.4f)
            metalRect(p, 25f, 15f, 48f, 7f)
            drawCircle(p.acc, 4f, Offset(49f, 6f))
            handle(p, 72f, 30f, 72f, 78f)
            line(p.cup, 2.4f, 24f, 96f, 74f, 96f)
        }
        Brewer.V60 -> {
            handle(p, 76f, 23f, 64f, 45f)
            outline(Dripper, p, 1.4f)
            metalRect(p, 32f, 56f, 36f, 5f)
            outline(poly(33f, 61f, 67f, 61f, 76f, 96f, 24f, 96f), p, 1.4f)
            drops(Liquid.Brewed.color, 50f, 64f)
        }
        Brewer.AeroPress -> {
            metalRect(p, 39f, 5f, 22f, 20f, 1f) // el émbolo
            metalRect(p, 33f, 2f, 34f, 4f, 1f)
            drawRect(p.cup, Offset(36.5f, 25f), Size(27f, 5f))
            outline(poly(36f, 16f, 64f, 16f, 64f, 60f, 36f, 60f), p, 1.4f)
            metalRect(p, 28f, 61f, 44f, 3f, 1f)
            metalRect(p, 34f, 57f, 32f, 7f)
            outline(poly(27f, 66f, 73f, 66f, 68f, 97f, 32f, 97f), p, 1.4f)
        }
        Brewer.Moka -> {
            line(p.cup, 3f, 50f, 30f, 50f, 54f) // la columna por donde sube el café
            outline(poly(30f, 59f, 70f, 59f, 76f, 96f, 24f, 96f), p, 1.4f)
            outline(poly(38f, 58f, 62f, 58f, 59f, 70f, 41f, 70f), p, 1.2f)
            outline(Pot, p, 1.4f)
            metal(poly(26f, 20f, 17f, 20f, 28f, 32f), p)
            metalRect(p, 28f, 54f, 44f, 5f)
            metal(poly(24f, 20f, 76f, 20f, 50f, 10f), p)
            drawCircle(p.acc, 3.6f, Offset(50f, 8f))
            handle(p, 75f, 26f, 71f, 48f)
        }
    }
}
