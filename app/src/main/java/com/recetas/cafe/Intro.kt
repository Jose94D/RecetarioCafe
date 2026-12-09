/*
 * Animación de inicio.
 */
package com.recetas.cafe

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import android.app.Activity
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Animación de inicio, vista desde arriba: se trazan el plato y la taza, se extiende el espresso con su crema,
 * se vierte una roseta y aparece el nombre. Se salta al tocarla; con las animaciones del sistema
 * desactivadas termina al instante. Al acabar llama a [onDone].
 */
@Composable
fun Intro(onDone: () -> Unit) {
    val p = LocalPalette.current
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        a.animateTo(1f, tween(3200, easing = LinearEasing))
        onDone()
    }
    // En modo claro los íconos de la barra de estado van oscuros, hasta que vuelve la franja café.
    val view = LocalView.current
    val dark = isSystemInDarkTheme()
    DisposableEffect(dark) {
        val bars = (view.context as? Activity)?.window?.let { WindowCompat.getInsetsController(it, view) }
        bars?.isAppearanceLightStatusBars = !dark
        onDispose { bars?.isAppearanceLightStatusBars = false }
    }
    // Un solo avance, t, mueve toda la escena; cada parte ocupa su tramo con `phase`.
    val t = a.value
    val rise = with(LocalDensity.current) { 10.dp.toPx() }
    val name = stringResource(R.string.app_name)
    Column(
        Modifier
            .fillMaxSize()
            .background(p.bg)
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onDone)
            .clearAndSetSemantics { contentDescription = name }
            .graphicsLayer { alpha = 1f - phase(t, .88f, .12f) },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(Modifier.size(220.dp)) { drawScene(t, p) }
        val title = phase(t, .55f, .22f)
        Text(
            name, fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 40.sp, color = p.ink,
            modifier = Modifier.padding(top = 28.dp).graphicsLayer { alpha = title; translationY = (1f - title) * rise },
        )
        val sub = phase(t, .65f, .2f)
        Text(
            stringResource(R.string.intro_tagline).uppercase(), fontSize = 12.sp, letterSpacing = 4.sp, color = p.ink2,
            modifier = Modifier.padding(top = 8.dp).graphicsLayer { alpha = sub; translationY = (1f - sub) * rise },
        )
    }
}

/** Dibuja la escena en el momento [t] (0 a 1). Casi todas las medidas son fracciones de `u`, la mitad del lienzo. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawScene(t: Float, p: Palette) {
    val u = size.minDimension / 2f
    val c = center
    val thin = Stroke(1.dp.toPx(), cap = StrokeCap.Round)
    // El plato y el borde de la taza se trazan solos, desfasados un cuarto de vuelta.
    drawArc(p.cup.copy(alpha = .45f), -90f, 360f * phase(t, 0f, .3f), false, Offset(c.x - .96f * u, c.y - .96f * u), Size(1.92f * u, 1.92f * u), style = thin)
    drawArc(p.cup, 0f, 360f * phase(t, .08f, .3f), false, Offset(c.x - .7f * u, c.y - .7f * u), Size(1.4f * u, 1.4f * u), style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round))
    val handle = phase(t, .3f, .12f)
    if (handle > 0f) drawRoundRect(
        p.cup.copy(alpha = handle), Offset(c.x + .7f * u, c.y - .06f * u), Size(.26f * u, .12f * u),
        androidx.compose.ui.geometry.CornerRadius(.06f * u), style = Stroke(1.6.dp.toPx()),
    )
    // El espresso se extiende desde el centro y luego aparece su crema.
    val r = .64f * u
    val fill = phase(t, .22f, .25f)
    if (fill > 0f) drawCircle(Liquid.Esp.color, r * fill, c)
    val crema = phase(t, .36f, .2f)
    if (crema > 0f) drawCircle(
        Brush.radialGradient(listOf(Liquid.Crema.color, Liquid.Crema.color, Liquid.Esp.color), c, r),
        r * fill, c, alpha = crema,
    )
    // Una onda suave donde cae la leche.
    val ripple = phase(t, .46f, .22f)
    if (ripple in .01f..0.99f) drawCircle(Liquid.Foam.color.copy(alpha = .35f * (1f - ripple)), r * (.2f + .7f * ripple), c, style = thin)
    // Roseta: las hojas se apilan de abajo hacia arriba y al final una línea las corta.
    val foam = Liquid.Foam.color
    val leaf = r * .78f
    for (k in 0..5) {
        val s = phase(t, .48f + k * .045f, .16f)
        if (s <= 0f) continue
        val yk = c.y + leaf * (.62f - k * .24f)
        val wk = leaf * (.8f - k * .1f) * s
        drawPath(Path().apply {
            moveTo(c.x - wk, yk - .1f * leaf * s)
            quadraticTo(c.x, yk + .48f * leaf * s, c.x + wk, yk - .1f * leaf * s)
            quadraticTo(c.x, yk + .04f * leaf * s, c.x - wk, yk - .1f * leaf * s)
            close()
        }, foam)
    }
    val cut = phase(t, .76f, .1f)
    if (cut > 0f) drawLine(foam, Offset(c.x, c.y - .72f * leaf), Offset(c.x, c.y - .72f * leaf + cut * 1.6f * leaf), 1.6.dp.toPx(), StrokeCap.Round)
}
