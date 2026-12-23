/*
 * Las pantallas de la app y la navegación entre ellas.
 *
 * Orden del archivo: App (estado y navegación), menú, receta, técnicas y piezas compartidas.
 */
package com.recetas.cafe

import android.content.Context
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.core.content.edit
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableLongState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Lo que necesita un elemento compartido entre dos pantallas: el contenedor y la pantalla que entra o sale. */
class Shared(val layout: SharedTransitionScope, val screen: AnimatedVisibilityScope)

/** Acceso a [Shared] desde cualquier pieza de una pantalla; null si no hay transiciones. */
val LocalShared = compositionLocalOf<Shared?> { null }

/** Une la taza del menú con la de la receta (mismo [id]), para que una crezca hasta ser la otra. */
@Composable
private fun Modifier.cupBounds(id: String, corner: Dp): Modifier {
    val sh = LocalShared.current ?: return this
    return with(sh.layout) {
        this@cupBounds.sharedBounds(
            rememberSharedContentState("taza-$id"),
            sh.screen,
            boundsTransform = { _, _ -> tween(650, easing = Gentle) },
            clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(corner)),
        )
    }
}

/**
 * Raíz de la app: guarda el estado y decide qué pantalla se ve.
 *
 * La navegación es una sola variable, `selected`: null es el menú; [TECHNIQUES_LIST], la lista de técnicas;
 * [ABOUT], la pantalla "Acerca de"; y cualquier otro valor es el id de una receta o de una técnica.
 *
 * [start] es la primera pantalla cuando se abre desde un atajo del ícono. Con null se muestra la
 * animación de inicio y después el menú.
 */
@Composable
fun App(start: String? = null) {
    val p = LocalPalette.current
    var selected by rememberSaveable { mutableStateOf(start) }
    var filter by rememberSaveable { mutableStateOf<Family?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyGridState()
    // Lo que se conserva al cerrar la app está en SharedPreferences ("pasos"): los pasos marcados, con el id de la
    // receta o técnica como clave, y los favoritos, con la clave "favoritos".
    // La nota de cada receta también está ahí, pero la maneja su tarjeta ([NoteCard]).
    val prefs = LocalContext.current.getSharedPreferences("pasos", Context.MODE_PRIVATE)
    // Pasos marcados de cada receta o técnica, contados desde 0.
    val done = remember {
        mutableStateMapOf<String, Set<Int>>().apply {
            (recipes.map { it.id } + techniques.map { it.id }).forEach { id -> prefs.getStringSet(id, null)?.let { s -> put(id, s.mapNotNull { it.toIntOrNull() }.toSet()) } }
        }
    }
    /** Guarda qué pasos están marcados, en memoria y en el teléfono. */
    fun save(id: String, steps: Set<Int>) {
        done[id] = steps
        prefs.edit().putStringSet(id, steps.map { it.toString() }.toSet()).apply()
    }

    var favs by remember { mutableStateOf(prefs.getStringSet("favoritos", null).orEmpty().toSet()) }
    var onlyFavs by rememberSaveable { mutableStateOf(false) }
    /** Agrega o quita un favorito y lo guarda. */
    fun toggleFav(id: String) {
        favs = if (id in favs) favs - id else favs + id
        prefs.edit().putStringSet("favoritos", favs).apply()
    }

    // Desde dónde se abrió la técnica actual, para volver ahí: una receta, la lista de técnicas o el menú (null).
    var origin by rememberSaveable { mutableStateOf<String?>(null) }
    // Conserva la posición y la dosis de una receta mientras se mira una de sus técnicas.
    val states = rememberSaveableStateHolder()
    /** Abre una pantalla. Si es una técnica, recuerda desde dónde se llegó. */
    fun open(id: String) {
        if (techniques.any { it.id == id }) origin = selected
        selected = id
    }
    /** Vuelve atrás: una técnica regresa a su origen; lo demás, al menú. */
    fun back() {
        val leaving = selected ?: return
        selected = if (techniques.any { it.id == leaving }) origin else null
        states.removeState(leaving)
    }
    /** Marca o desmarca el paso [k] de una receta o técnica. */
    fun toggle(id: String, k: Int) {
        val cur = done[id] ?: emptySet()
        save(id, if (k in cur) cur - k else cur + k)
    }

    BackHandler(enabled = selected != null) { back() }

    // Se muestra una vez por apertura; girar el teléfono no la repite.
    var intro by rememberSaveable { mutableStateOf(start == null) }
    if (intro) {
        Intro { intro = false }
        return
    }

    SharedTransitionLayout(Modifier.fillMaxSize().background(p.bg)) {
        val sharedScope = this
        AnimatedContent(
            targetState = selected,
            // La pantalla anterior se va rápido y la nueva llega un instante después,
            // para que la taza viaje sola sobre un fondo limpio.
            transitionSpec = {
                fadeIn(tween(420, delayMillis = 180, easing = Gentle)) togetherWith fadeOut(tween(180))
            },
            label = "navegacion",
        ) { id ->
            CompositionLocalProvider(LocalShared provides Shared(sharedScope, this)) {
            states.SaveableStateProvider(id ?: "menu") {
            // El id decide la pantalla: receta, técnica, lista de técnicas o, si no calza, el menú.
            val c = recipes.firstOrNull { it.id == id }
            val t = techniques.firstOrNull { it.id == id }
            when {
                c != null -> DetailScreen(c, c.id in favs, { toggleFav(c.id) }, done[c.id] ?: emptySet(), { toggle(c.id, it) }, { save(c.id, emptySet()) }, ::open, ::back)
                t != null -> TechniqueScreen(t, origin, done[t.id] ?: emptySet(), { toggle(t.id, it) }, { save(t.id, emptySet()) }, ::back)
                id == TECHNIQUES_LIST -> TechniquesScreen(::open, ::back)
                id == ABOUT -> AboutScreen(::back)
                else -> MenuScreen(filter, { filter = it; onlyFavs = false }, favs, ::toggleFav, onlyFavs, { onlyFavs = true; filter = null }, query, { query = it }, listState, ::open)
            }
            }
            }
        }
        // Franja café detrás de la barra de estado, para que el contenido no pase bajo el reloj.
        Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(p.band))
    }
}

// ---------- Menú ----------

/**
 * Menú: buscador, filtros y bebidas agrupadas por familia.
 *
 * Su estado vive en [App]: recibe los valores y avisa los cambios con las funciones `on…`.
 * El buscador también encuentra técnicas, salvo con el filtro de favoritos.
 */
@Composable
private fun MenuScreen(filter: Family?, onFilter: (Family?) -> Unit, favs: Set<String>, onFav: (String) -> Unit, onlyFavs: Boolean, onOnlyFavs: () -> Unit, query: String, onQuery: (String) -> Unit, listState: LazyGridState, onOpen: (String) -> Unit) {
    val p = LocalPalette.current
    // Bebidas que pasan el filtro, los favoritos y la búsqueda a la vez.
    val shown = recipes.filter { (filter == null || it.family == filter) && (!onlyFavs || it.id in favs) && it.matches(query) }
    val families = Family.entries.filter { f -> shown.any { it.family == f } }
    val foundTechniques = if (query.isBlank() || onlyFavs) emptyList() else techniques.filter { it.matches(query) }
    // Posición de cada bebida en la lista visible, para que entren en cascada.
    val order = families.flatMap { f -> shown.filter { it.family == f } }.withIndex().associate { it.value.id to it.index }
    // Una columna en teléfonos; en tabletas o en horizontal, tantas columnas de 380 dp como quepan.
    LazyVerticalGrid(
        GridCells.Adaptive(380.dp), Modifier.fillMaxSize().imePadding(), state = listState,
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Band {
                Row(verticalAlignment = Alignment.Top) {
                    Text(stringResource(R.string.app_name), fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 46.sp, lineHeight = 46.sp, color = p.bandInk, modifier = Modifier.weight(1f).semantics { heading() })
                    InfoButton { onOpen(ABOUT) }
                }
                Text(pluralStringResource(R.plurals.menu_subtitle, recipes.size, recipes.size), fontSize = 15.sp, color = p.bandInk2, modifier = Modifier.padding(top = 6.dp))
                SearchField(query, onQuery)
                Row(
                    Modifier.padding(top = 18.dp).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Chip(stringResource(R.string.filter_all), filter == null && !onlyFavs) { onFilter(null) }
                    Chip(stringResource(R.string.filter_favorites), onlyFavs, onOnlyFavs)
                    Family.entries.forEach { f -> Chip(f.title, filter == f) { onFilter(f) } }
                }
            }
        }
        if (query.isBlank() && !onlyFavs) item(key = "tecnicas", span = { GridItemSpan(maxLineSpan) }) {
            LinkRow(stringResource(R.string.techniques_title), stringResource(R.string.techniques_entry), Modifier.padding(top = 16.dp)) { onOpen(TECHNIQUES_LIST) }
        }
        families.forEach { fam ->
            item(key = "h-${fam.name}", span = { GridItemSpan(maxLineSpan) }) {
                SectionTitle(fam.title)
            }
            val list = shown.filter { it.family == fam }
            items(list, key = { it.id }) { c ->
                FadeUp(key = "${if (onlyFavs) "fav" else filter?.name}-${c.id}", order = order[c.id] ?: 0) {
                    CoffeeRow(c, c.id in favs, { onFav(c.id) }) { onOpen(c.id) }
                }
            }
        }
        if (foundTechniques.isNotEmpty()) {
            item(key = "h-tecnicas", span = { GridItemSpan(maxLineSpan) }) { SectionTitle(stringResource(R.string.techniques_section)) }
            items(foundTechniques, key = { it.id }) { t -> LinkRow(t.name, t.tagline) { onOpen(t.id) } }
        }
        if (shown.isEmpty() && foundTechniques.isEmpty()) item(key = "vacio", span = { GridItemSpan(maxLineSpan) }) {
            Text(
                if (query.isBlank()) stringResource(R.string.favorites_empty) else stringResource(R.string.search_empty, query.trim()),
                fontSize = 16.sp, lineHeight = 23.sp, color = p.ink2,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 32.dp),
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                stringResource(R.string.menu_footer),
                fontSize = 13.sp, color = p.ink2,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 32.dp),
            )
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

/** Buscador de la franja superior, con su lupa dibujada y la ✕ para borrar. */
@Composable
private fun SearchField(query: String, onQuery: (String) -> Unit) {
    val p = LocalPalette.current
    val keyboard = LocalSoftwareKeyboardController.current
    BasicTextField(
        query, onQuery, singleLine = true,
        textStyle = TextStyle(fontSize = 16.sp, color = p.bandInk),
        cursorBrush = SolidColor(p.bandInk),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
        modifier = Modifier.padding(top = 18.dp).widthIn(max = 560.dp).fillMaxWidth(),
        decorationBox = { field ->
            Row(
                Modifier.border(1.dp, p.bandLine, CircleShape).heightIn(min = 48.dp).padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Canvas(Modifier.size(16.dp)) {
                    val r = size.width * .34f
                    val st = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round)
                    drawCircle(p.bandInk2, r, Offset(r + 1f, r + 1f), style = st)
                    drawLine(p.bandInk2, Offset(r * 1.75f, r * 1.75f), Offset(size.width - 1f, size.height - 1f), st.width, StrokeCap.Round)
                }
                Box(Modifier.weight(1f).padding(start = 10.dp)) {
                    if (query.isEmpty()) Text(stringResource(R.string.search_hint), fontSize = 16.sp, color = p.bandInk2)
                    field()
                }
                if (query.isNotEmpty()) {
                    Text(
                        "✕", fontSize = 15.sp, color = p.bandInk2,
                        modifier = Modifier.clip(CircleShape).clickable(onClickLabel = stringResource(R.string.search_clear)) { onQuery("") }.padding(14.dp),
                    )
                }
            }
        },
    )
}

/** Botón de filtro; se rellena cuando está elegido. */
@Composable
private fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    val bg by animateColorAsState(if (selected) p.bandInk else p.band, tween(350), label = "chipBg")
    val fg by animateColorAsState(if (selected) p.band else p.bandInk, tween(350), label = "chipFg")
    Surface(
        selected = selected,
        onClick = onClick,
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.dp, if (selected) p.bandInk else p.bandLine),
        modifier = Modifier.heightIn(min = 40.dp),
    ) {
        Box(Modifier.padding(horizontal = 16.dp, vertical = 9.dp), contentAlignment = Alignment.Center) {
            Text(text, fontSize = 15.sp, color = fg)
        }
    }
}

/** Fila de una bebida en el menú: taza, nombre, volumen y estrella. Se encoge un poco al presionarla. */
@Composable
private fun CoffeeRow(c: Coffee, fav: Boolean, onFav: () -> Unit, onClick: () -> Unit) {
    val p = LocalPalette.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .985f else 1f, tween(250, easing = Gentle), label = "press")
    // Con letra grande, el volumen baja a otra línea para no quitarle espacio al nombre.
    val bigText = LocalDensity.current.fontScale > 1.3f
    Surface(
        onClick = onClick,
        interactionSource = source,
        shape = RoundedCornerShape(16.dp),
        color = p.surf,
        border = BorderStroke(1.dp, if (pressed) p.acc else p.line),
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale },
    ) {
        Row(Modifier.padding(start = 10.dp, end = 4.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.cupBounds(c.id, 12.dp).size(60.dp).clip(RoundedCornerShape(12.dp)).background(p.bg).padding(4.dp)) { CupIcon(c) }
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(c.name, fontFamily = Display, fontWeight = FontWeight.SemiBold, style = TextStyle(fontFeatureSettings = "lnum"), fontSize = 25.sp, lineHeight = 27.sp, color = p.ink)
                Text(c.tagline, fontSize = 14.sp, lineHeight = 19.sp, color = p.ink2)
                if (bigText) Text(c.size, fontSize = 13.sp, color = p.ink2, modifier = Modifier.padding(top = 4.dp))
            }
            if (!bigText) Text(c.size, fontSize = 13.sp, color = p.ink2, maxLines = 1, softWrap = false)
            Star(c, fav, p.acc, onFav)
        }
    }
}

// ---------- Receta ----------

/**
 * Pantalla de una receta: taza, cronómetro, ingredientes, pasos, técnicas y consejos.
 *
 * La dosis y la cantidad se eligen aquí. La dosis cambia ingredientes y pasos; la cantidad, solo ingredientes.
 */
@Composable
private fun DetailScreen(c: Coffee, fav: Boolean, onFav: () -> Unit, done: Set<Int>, onToggle: (Int) -> Unit, onReset: () -> Unit, onOpen: (String) -> Unit, onBack: () -> Unit) {
    val p = LocalPalette.current
    var double by rememberSaveable(c.id) { mutableStateOf(c.startDouble) }
    var count by rememberSaveable(c.id) { mutableStateOf(1) }
    val timer = rememberShotTimer()
    // La pantalla no se apaga: quien prepara el café tiene las manos ocupadas. Y el teclado no tapa la nota.
    Column(Modifier.fillMaxSize().keepScreenOn().imePadding().verticalScroll(rememberScrollState())) {
        Band {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BackLink(stringResource(R.string.back), stringResource(R.string.back_action), onBack)
                Spacer(Modifier.weight(1f))
                Star(c, fav, p.bandInk, onFav)
            }
            Text(c.name, fontFamily = Display, fontWeight = FontWeight.SemiBold, style = TextStyle(fontFeatureSettings = "lnum"), fontSize = 48.sp, lineHeight = 48.sp, color = p.bandInk, modifier = Modifier.semantics { heading() })
            Text(c.tagline, fontSize = 15.sp, color = p.bandInk2, modifier = Modifier.padding(top = 6.dp))
            FlowRow(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(if (c.brewer != null) c.size else stringResource(R.string.vessel_size, c.vessel.title, c.size))
                Pill(c.family.title)
                Pill(pluralStringResource(R.plurals.steps_count, c.steps.size, c.steps.size))
            }
        }
        // Ancho máximo y centrado, para que se lea bien en pantallas muy anchas. Desde 760 dp usa dos columnas.
        BoxWithConstraints(Modifier.align(Alignment.CenterHorizontally).widthIn(max = 1200.dp).padding(16.dp)) {
            if (maxWidth >= 760.dp) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        FigureCard(c, Modifier.fillMaxWidth())
                        c.shot?.let { TimerCard(it, timer, Modifier.fillMaxWidth()) }
                        if (c.stages.isNotEmpty()) BrewTimerCard(c.stages, timer, Modifier.fillMaxWidth())
                    }
                    Column(Modifier.weight(1.1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        IngredientsCard(c, double, { double = it }, count, { count = it }, Modifier.fillMaxWidth())
                        NoteCard(c.id, Modifier.fillMaxWidth())
                        StepsCard(c.id, c.steps, c.note, double, done, onToggle, onReset, Modifier.fillMaxWidth(), count, jugs(c, double, count))
                        if (c.id == COLD_BREW) ReminderCard(Modifier.fillMaxWidth())
                        TechniqueLinks(c, onOpen, Modifier.fillMaxWidth())
                        if (c.tips.isNotEmpty()) TipsCard(c.id, c.tips, c.steps.size + 2, Modifier.fillMaxWidth())
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FigureCard(c, Modifier.fillMaxWidth())
                    c.shot?.let { TimerCard(it, timer, Modifier.fillMaxWidth()) }
                    if (c.stages.isNotEmpty()) BrewTimerCard(c.stages, timer, Modifier.fillMaxWidth())
                    IngredientsCard(c, double, { double = it }, count, { count = it }, Modifier.fillMaxWidth())
                    NoteCard(c.id, Modifier.fillMaxWidth())
                    StepsCard(c.id, c.steps, c.note, double, done, onToggle, onReset, Modifier.fillMaxWidth(), count, jugs(c, double, count))
                    if (c.id == COLD_BREW) ReminderCard(Modifier.fillMaxWidth())
                    TechniqueLinks(c, onOpen, Modifier.fillMaxWidth())
                    if (c.tips.isNotEmpty()) TipsCard(c.id, c.tips, c.steps.size + 2, Modifier.fillMaxWidth())
                }
            }
        }
        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}

/** Tarjeta con la taza grande. */
@Composable
private fun FigureCard(c: Coffee, modifier: Modifier) {
    val p = LocalPalette.current
    Surface(modifier.cupBounds(c.id, 20.dp), shape = RoundedCornerShape(20.dp), color = p.surf, border = BorderStroke(1.dp, p.line)) {
        CupFigure(c, Modifier.padding(horizontal = 8.dp, vertical = 12.dp).widthIn(max = 420.dp))
    }
}

/**
 * Estado del cronómetro. Se crea en la pantalla y no en la tarjeta, porque al girar el teléfono la receta
 * puede pasar de una columna a dos, y la tarjeta cambia de lugar y perdería lo guardado.
 */
private class ShotTimer(ms: MutableLongState, startedAt: MutableLongState, buzzed: MutableIntState) {
    /** Tiempo transcurrido, en milisegundos. */
    var ms by ms
    /** Momento en que se inició, según el reloj del sistema; 0 si está detenido. */
    var startedAt by startedAt
    /** Último tramo por el que ya se vibró, para no repetir al girar. */
    var buzzed by buzzed
    val running get() = startedAt != 0L
}

@Composable
private fun rememberShotTimer() = ShotTimer(
    rememberSaveable { mutableLongStateOf(0L) }, rememberSaveable { mutableLongStateOf(0L) }, rememberSaveable { mutableIntStateOf(0) },
)

/**
 * Lo que comparten los dos cronómetros: el conteo, la vibración, el anillo, el título y el botón.
 *
 * Se detiene solo a los [limit] segundos. Vibra cada vez que [mark] avanza, para no tener que mirar el teléfono.
 * [ring] pinta sobre el anillo de fondo y [content] va bajo el título.
 */
@Composable
private fun TimerFrame(
    timer: ShotTimer, limit: Int, mark: Int, title: String, reading: String, unit: String, spoken: String, modifier: Modifier,
    ring: DrawScope.(width: Float, topLeft: Offset, size: Size) -> Unit, content: @Composable () -> Unit,
) {
    val p = LocalPalette.current
    val haptic = LocalHapticFeedback.current
    val end = limit * 1000L
    LaunchedEffect(timer.running) {
        // Cuenta desde el inicio real, así no pierde tiempo mientras la pantalla gira.
        while (timer.running) withFrameMillis {
            if (!timer.running) return@withFrameMillis // se detuvo justo antes de este cuadro
            timer.ms = (SystemClock.elapsedRealtime() - timer.startedAt).coerceIn(0L, end)
            if (timer.ms == end) timer.startedAt = 0L
        }
    }
    LaunchedEffect(mark) {
        if (timer.ms > 0 && mark > timer.buzzed) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        timer.buzzed = mark
    }
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = p.surf, border = BorderStroke(1.dp, p.line)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(132.dp).clearAndSetSemantics { contentDescription = spoken }, contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val w = 7.dp.toPx()
                    val inset = w * 1.2f
                    val tl = Offset(inset, inset)
                    val sz = Size(size.width - 2 * inset, size.height - 2 * inset)
                    drawArc(p.line, 0f, 360f, false, tl, sz, style = Stroke(w))
                    ring(w, tl, sz)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val big = if (reading.length > 2) 40.sp else 48.sp
                    Text(reading, fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = big, style = TextStyle(fontFeatureSettings = "lnum, tnum"), lineHeight = big, color = p.ink)
                    Text(unit, fontSize = 12.sp, color = p.ink2)
                }
            }
            Column(Modifier.padding(start = 16.dp).weight(1f)) {
                Text(title, fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, color = p.ink, modifier = Modifier.semantics { heading() })
                content()
                val idle = !timer.running && timer.ms == 0L
                Text(
                    stringResource(when { timer.running -> R.string.timer_stop; timer.ms > 0 -> R.string.timer_reset; else -> R.string.timer_start }),
                    fontSize = 15.sp, color = if (idle) p.surf else p.ink2,
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .clip(CircleShape)
                        .background(if (idle) p.acc else p.surf)
                        .border(1.dp, if (idle) p.acc else p.line, CircleShape)
                        .clickable(role = Role.Button) {
                            when { timer.running -> timer.startedAt = 0L; timer.ms > 0 -> timer.ms = 0L; else -> timer.startedAt = SystemClock.elapsedRealtime() }
                        }
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                )
            }
        }
    }
}

/**
 * Cronómetro de extracción: un anillo que se llena, con el rango objetivo [shot] sombreado.
 * La vuelta completa dura 15 s más que el objetivo, para que se note cuando uno se pasa.
 */
@Composable
private fun TimerCard(shot: IntRange, timer: ShotTimer, modifier: Modifier) {
    val p = LocalPalette.current
    val ms = timer.ms
    val s = (ms / 1000).toInt()
    // 0: falta tiempo. 1: en el rango. 2: se pasó.
    val zone = when { s < shot.first -> 0; s <= shot.last -> 1; else -> 2 }
    val color by animateColorAsState(if (zone == 2) p.ink2 else p.acc, tween(450), label = "anillo")
    val total = shot.last + 15f
    val status = when {
        ms == 0L -> R.string.timer_idle
        timer.running -> listOf(R.string.timer_running, R.string.timer_in_window, R.string.timer_over)[zone]
        else -> listOf(R.string.timer_short, R.string.timer_good, R.string.timer_long)[zone]
    }.let { stringResource(it) }
    TimerFrame(
        timer, 90, zone, stringResource(R.string.timer_title), "$s", stringResource(R.string.timer_unit), pluralStringResource(R.plurals.timer_seconds, s, s), modifier,
        ring = { w, tl, sz ->
            drawArc(p.acc.copy(alpha = .25f), -90f + 360f * shot.first / total, 360f * (shot.last - shot.first) / total, false, tl, sz, style = Stroke(w * 2.2f))
            val sweep = 360f * (ms / 1000f / total).coerceAtMost(1f)
            if (sweep > 0f) drawArc(color, -90f, sweep, false, tl, sz, style = Stroke(w, cap = StrokeCap.Round))
        },
    ) {
        Text(stringResource(R.string.timer_target, shot.first, shot.last), fontSize = 14.sp, color = p.ink2)
        Text(status, fontSize = 15.sp, lineHeight = 21.sp, color = if (zone == 1 && ms > 0) p.acc else p.ink, modifier = Modifier.padding(top = 8.dp).semantics { liveRegion = LiveRegionMode.Polite })
    }
}

/** Cronómetro guiado de los métodos sin máquina: dice qué hacer ahora, qué viene después y cuánto falta. */
@Composable
private fun BrewTimerCard(stages: List<Stage>, timer: ShotTimer, modifier: Modifier) {
    val p = LocalPalette.current
    val total = stages.last().at
    val s = (timer.ms / 1000).toInt()
    val now = stageAt(stages, s)
    val next = stages.getOrNull(now + 1)
    val idle = timer.ms == 0L && !timer.running
    TimerFrame(
        timer, total, now, stringResource(R.string.shortcut_timer), clock(s), stringResource(R.string.brew_total, clock(total)),
        pluralStringResource(R.plurals.timer_seconds, s, s), modifier,
        ring = { w, tl, sz ->
            val sweep = 360f * timer.ms / 1000f / total
            if (sweep > 0f) drawArc(p.acc, -90f, sweep, false, tl, sz, style = Stroke(w, cap = StrokeCap.Round))
            // Un punto donde empieza cada etapa.
            for (stage in stages.dropLast(1)) {
                val angle = (2 * PI * stage.at / total - PI / 2).toFloat()
                val at = Offset(tl.x + sz.width / 2 * (1 + cos(angle)), tl.y + sz.height / 2 * (1 + sin(angle)))
                drawCircle(p.surf, w * .75f, at)
                drawCircle(p.acc, w * .5f, at)
            }
        },
    ) {
        Text(
            if (idle) stringResource(R.string.brew_idle) else stages[now].text,
            fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium, color = if (idle) p.ink else p.acc,
            modifier = Modifier.padding(top = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
        )
        // Antes de iniciar muestra la primera etapa, para tener lista el agua.
        val coming = if (idle) stages[0].text else if (timer.running && next != null) stringResource(R.string.brew_next, clock(next.at - s), next.text) else null
        if (coming != null) {
            Text(coming, fontSize = 14.sp, lineHeight = 20.sp, color = p.ink2, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

/**
 * Pasos que se marcan al avanzar, con su barra de progreso. Sirve para recetas y técnicas.
 * [done] son los pasos marcados, contados desde 0. Con [count] mayor que 1 se multiplica lo que se prepara junto,
 * se explica qué se repite y, si la leche no cabe en una, en cuántas jarras ([jugs]) vaporizarla.
 */
@Composable
private fun StepsCard(id: String, steps: List<String>, note: String?, double: Boolean, done: Set<Int>, onToggle: (Int) -> Unit, onReset: () -> Unit, modifier: Modifier, count: Int = 1, jugs: Int = 0) {
    val p = LocalPalette.current
    val progress by animateFloatAsState(done.size / steps.size.toFloat(), tween(600, easing = Gentle), label = "progreso")
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = p.surf, border = BorderStroke(1.dp, p.line)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(stringResource(R.string.steps_title), fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, color = p.ink, modifier = Modifier.weight(1f).semantics { heading() })
                Text(pluralStringResource(R.plurals.steps_done, steps.size, done.size, steps.size), fontSize = 13.sp, color = p.ink2)
            }
            Box(Modifier.padding(top = 10.dp, bottom = 6.dp).fillMaxWidth().height(3.dp).clip(CircleShape).background(p.line)) {
                Box(Modifier.fillMaxWidth(progress).height(3.dp).clip(CircleShape).background(p.acc))
            }
            if (count > 1) {
                val hint = stringResource(if (jugs > 0) R.string.steps_shared else R.string.steps_repeat, count)
                val batches = if (jugs > 1) " " + stringResource(R.string.steps_jugs, jugs, JUG) else ""
                Text(hint + batches, fontSize = 14.sp, lineHeight = 20.sp, color = p.ink2, modifier = Modifier.padding(vertical = 8.dp))
            }
            steps.forEachIndexed { k, s ->
                FadeUp(key = "$id-$k", order = k + 2) {
                    StepRow(k + 1, scaled(pick(s, double), count), k in done, last = k == steps.lastIndex) { onToggle(k) }
                }
            }
            note?.let { Text(it, fontSize = 14.sp, color = p.ink2, modifier = Modifier.padding(top = 12.dp)) }
            Text(
                stringResource(R.string.steps_reset), fontSize = 15.sp, color = p.ink2,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .clip(CircleShape)
                    .border(1.dp, p.line, CircleShape)
                    .clickable(role = Role.Button, onClickLabel = stringResource(R.string.steps_reset_action)) { onReset() }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
        }
    }
}

/** Un paso: se marca o desmarca al tocar cualquier parte de la fila. */
@Composable
private fun StepRow(n: Int, text: String, checked: Boolean, last: Boolean, onToggle: () -> Unit) {
    val p = LocalPalette.current
    val circle by animateColorAsState(if (checked) p.acc else p.surf, tween(450), label = "circulo")
    val num by animateColorAsState(if (checked) p.surf else p.acc, tween(450), label = "numero")
    val ink by animateColorAsState(if (checked) p.ink2 else p.ink, tween(450), label = "texto")
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() })
                .heightIn(min = 48.dp)
                .padding(vertical = 12.dp, horizontal = 2.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                Modifier.size(32.dp).clip(CircleShape).background(circle).border(1.5.dp, p.acc, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Text("$n", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = num) }
            // Al cambiar entre simple y doble, el texto se funde suavemente.
            Crossfade(text, animationSpec = tween(350), label = "paso") {
                Text(it, fontSize = 16.sp, lineHeight = 23.sp, color = ink, modifier = Modifier.padding(start = 12.dp, top = 4.dp))
            }
        }
        if (!last) Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
    }
}

/** Consejos del barista. [order] hace que entren después de los pasos. */
@Composable
private fun TipsCard(id: String, tips: List<String>, order: Int, modifier: Modifier) {
    val p = LocalPalette.current
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = p.surf, border = BorderStroke(1.dp, p.line)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
            Text(stringResource(R.string.tips_title), fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, color = p.ink, modifier = Modifier.semantics { heading() })
            tips.forEachIndexed { k, tip ->
                FadeUp(key = "$id-tip-$k", order = order + k) {
                    Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.Top) {
                        Bean(p.acc, Modifier.padding(top = 5.dp).size(10.dp, 13.dp))
                        Text(tip, fontSize = 15.sp, lineHeight = 22.sp, color = p.ink, modifier = Modifier.padding(start = 12.dp))
                    }
                }
            }
        }
    }
}

/** Ingredientes, con el selector de dosis y el de cantidad cuando corresponden. */
@Composable
private fun IngredientsCard(c: Coffee, double: Boolean, onDouble: (Boolean) -> Unit, count: Int, onCount: (Int) -> Unit, modifier: Modifier) {
    val p = LocalPalette.current
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = p.surf, border = BorderStroke(1.dp, p.line)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
            Text(stringResource(R.string.ingredients), fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, color = p.ink, modifier = Modifier.semantics { heading() })
            // El selector solo aparece si hay opciones {simple|doble}; cambia ingredientes y pasos.
            if ((c.ingredients + c.steps).any { '{' in it }) DoseToggle(double, onDouble)
            if (c.perDrink) CountStepper(count, onCount)
            c.ingredients.forEach { item ->
                Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.Top) {
                    Box(Modifier.padding(top = 8.dp).size(6.dp).clip(CircleShape).background(p.acc))
                    Crossfade(times(pick(item, double), count), animationSpec = tween(350), label = "ingrediente") {
                        Text(it, fontSize = 15.sp, lineHeight = 22.sp, color = p.ink, modifier = Modifier.padding(start = 12.dp))
                    }
                }
            }
            if (count > 1) Text(stringResource(R.string.count_note), fontSize = 14.sp, lineHeight = 20.sp, color = p.ink2, modifier = Modifier.padding(top = 12.dp))
        }
    }
}

/** Largo máximo de una nota: alcanza para un ajuste, no para un diario. */
private const val NOTE_MAX = 200

/**
 * Nota personal de una receta, como "molino en 12, 18,5 g". Vacía es solo un botón para escribirla.
 * Se guarda en el teléfono con cada letra, con la clave "nota-" y el [id] de la receta.
 */
@Composable
private fun NoteCard(id: String, modifier: Modifier) {
    val p = LocalPalette.current
    val prefs = LocalContext.current.getSharedPreferences("pasos", Context.MODE_PRIVATE)
    var note by remember(id) { mutableStateOf(prefs.getString("nota-$id", null).orEmpty()) }
    var writing by rememberSaveable(id) { mutableStateOf(false) }
    if (note.isEmpty() && !writing) {
        Text(
            stringResource(R.string.note_add), fontSize = 15.sp, color = p.ink2,
            modifier = Modifier.clip(CircleShape).background(p.surf).border(1.dp, p.line, CircleShape)
                .clickable(role = Role.Button) { writing = true }.padding(horizontal = 18.dp, vertical = 14.dp),
        )
        return
    }
    val title = stringResource(R.string.note_title)
    val focus = LocalFocusManager.current
    val field = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    // Solo al tocar el botón: abrir una receta que ya tiene nota no debe sacar el teclado.
    LaunchedEffect(Unit) { if (writing) field.requestFocus() }
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = p.surf, border = BorderStroke(1.dp, p.line)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
            Text(title, fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, color = p.ink, modifier = Modifier.semantics { heading() })
            BasicTextField(
                note,
                {
                    note = it.replace('\n', ' ').take(NOTE_MAX)
                    prefs.edit { if (note.isBlank()) remove("nota-$id") else putString("nota-$id", note) }
                },
                textStyle = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, color = p.ink),
                cursorBrush = SolidColor(p.acc),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
                modifier = Modifier.fillMaxWidth().focusRequester(field)
                    .onFocusChanged {
                        // Al aparecer también avisa que no tiene foco: solo cuenta si antes lo tuvo.
                        if (!it.isFocused && focused) { writing = false; note = note.trim() } // si quedó vacía, vuelve el botón
                        if (it.isFocused) writing = true
                        focused = it.isFocused
                    }
                    .semantics { contentDescription = title },
                decorationBox = { inner ->
                    Box(Modifier.heightIn(min = 48.dp).padding(vertical = 8.dp), contentAlignment = Alignment.CenterStart) {
                        if (note.isEmpty()) Text(stringResource(R.string.note_hint), fontSize = 15.sp, lineHeight = 22.sp, color = p.ink2)
                        inner()
                    }
                },
            )
        }
    }
}

/** Cuántas bebidas preparar, de 1 a 12. Multiplica los ingredientes. */
@Composable
private fun CountStepper(count: Int, onCount: (Int) -> Unit) {
    val p = LocalPalette.current
    @Composable
    fun Step(sign: String, label: Int, next: Int) {
        val spoken = stringResource(label)
        val enabled = next in 1..12
        Box(
            Modifier.size(48.dp).clip(CircleShape).border(1.dp, p.line, CircleShape)
                .clickable(enabled = enabled, role = Role.Button) { onCount(next) },
            contentAlignment = Alignment.Center,
        ) { Text(sign, fontSize = 20.sp, color = if (enabled) p.acc else p.ink2.copy(alpha = .4f), modifier = Modifier.clearAndSetSemantics { contentDescription = spoken }) }
    }
    val spoken = pluralStringResource(R.plurals.count_spoken, count, count)
    FlowRow(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), itemVerticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.count_label), fontSize = 15.sp, color = p.ink, modifier = Modifier.padding(end = 12.dp))
        Step("−", R.string.count_less, count - 1)
        Text(
            "$count", fontSize = 17.sp, fontWeight = FontWeight.Medium, color = p.ink, textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 40.dp).clearAndSetSemantics { contentDescription = spoken; liveRegion = LiveRegionMode.Polite },
        )
        Step("+", R.string.count_more, count + 1)
    }
}

/** Grano de café pequeño: un óvalo con su surco. */
@Composable
private fun Bean(color: Color, modifier: Modifier) {
    Canvas(modifier) {
        drawOval(color)
        val crease = Path().apply {
            moveTo(size.width * .5f, size.height * .12f)
            cubicTo(size.width * .2f, size.height * .4f, size.width * .8f, size.height * .6f, size.width * .5f, size.height * .88f)
        }
        drawPath(crease, Color.White.copy(alpha = .85f), style = Stroke(1.2.dp.toPx(), cap = StrokeCap.Round))
    }
}

/** Selector simple / doble; el fondo de color se desliza hacia la opción elegida. */
@Composable
private fun DoseToggle(double: Boolean, onChange: (Boolean) -> Unit) {
    val p = LocalPalette.current
    val x by animateFloatAsState(if (double) 1f else 0f, tween(380, easing = Gentle), label = "carga")
    Box(Modifier.padding(top = 14.dp).width(232.dp).height(48.dp).clip(CircleShape).border(1.dp, p.line, CircleShape)) {
        Box(
            Modifier.fillMaxHeight().fillMaxWidth(.5f)
                .graphicsLayer { translationX = x * size.width }
                .padding(4.dp).clip(CircleShape).background(p.acc),
        )
        Row(Modifier.fillMaxSize().selectableGroup()) {
            listOf(false to stringResource(R.string.dose_single), true to stringResource(R.string.dose_double)).forEach { (v, label) ->
                val ink by animateColorAsState(if (v == double) p.surf else p.ink2, tween(380), label = label)
                Box(
                    Modifier.weight(1f).fillMaxHeight().clip(CircleShape)
                        .selectable(selected = v == double, role = Role.RadioButton, onClick = { onChange(v) }),
                    contentAlignment = Alignment.Center,
                ) { Text(label, fontSize = 15.sp, color = ink) }
            }
        }
    }
}

// ---------- Técnicas ----------

/** Id de la pantalla con la lista de técnicas. Los de cada técnica empiezan con "tec-". */
const val TECHNIQUES_LIST = "tecnicas"

/** Lista de técnicas y, debajo, el glosario. */
@Composable
private fun TechniquesScreen(onOpen: (String) -> Unit, onBack: () -> Unit) {
    val p = LocalPalette.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Band {
            BackLink(stringResource(R.string.back), stringResource(R.string.back_action), onBack)
            Text(stringResource(R.string.techniques_title), fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 46.sp, lineHeight = 46.sp, color = p.bandInk, modifier = Modifier.semantics { heading() })
            Text(stringResource(R.string.techniques_subtitle), fontSize = 15.sp, color = p.bandInk2, modifier = Modifier.padding(top = 6.dp))
        }
        Column(Modifier.align(Alignment.CenterHorizontally).widthIn(max = 760.dp).padding(top = 12.dp)) {
            techniques.forEachIndexed { k, t ->
                FadeUp(key = "lista-${t.id}", order = k) { LinkRow(t.name, t.tagline) { onOpen(t.id) } }
            }
            SectionTitle(stringResource(R.string.terms_title))
            Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                terms.forEach { (group, terms) -> TermsCard(group, terms, Modifier.fillMaxWidth()) }
            }
        }
        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}

/** Pantalla de una técnica. [from] es desde dónde se abrió y define el texto del botón para volver. */
@Composable
private fun TechniqueScreen(t: Technique, from: String?, done: Set<Int>, onToggle: (Int) -> Unit, onReset: () -> Unit, onBack: () -> Unit) {
    val p = LocalPalette.current
    // La pantalla no se apaga: quien prepara el café tiene las manos ocupadas.
    Column(Modifier.fillMaxSize().keepScreenOn().verticalScroll(rememberScrollState())) {
        Band {
            val recipe = recipes.firstOrNull { it.id == from }
            when {
                recipe != null -> BackLink(stringResource(R.string.back_recipe, recipe.name), stringResource(R.string.back_recipe_action, recipe.name), onBack)
                from == TECHNIQUES_LIST -> BackLink(stringResource(R.string.back_techniques), stringResource(R.string.back_techniques_action), onBack)
                else -> BackLink(stringResource(R.string.back), stringResource(R.string.back_action), onBack)
            }
            Text(t.name, fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 44.sp, lineHeight = 46.sp, color = p.bandInk, modifier = Modifier.semantics { heading() })
            Text(t.tagline, fontSize = 15.sp, color = p.bandInk2, modifier = Modifier.padding(top = 6.dp))
        }
        Column(
            Modifier.align(Alignment.CenterHorizontally).widthIn(max = 760.dp).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PanelsCard(t.panels, Modifier.fillMaxWidth())
            if (t.cups.isNotEmpty()) ArtCard(t.cups, Modifier.fillMaxWidth())
            t.shot?.let {
                RatioCard(it, Modifier.fillMaxWidth())
                TimerCard(it, rememberShotTimer(), Modifier.fillMaxWidth())
            }
            StepsCard(t.id, t.steps, null, false, done, onToggle, onReset, Modifier.fillMaxWidth())
            TipsCard(t.id, t.tips, t.steps.size + 2, Modifier.fillMaxWidth())
        }
        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}

/** Dibujos que explican la técnica, lado a lado para compararlos; con letra grande, uno bajo otro. */
@Composable
private fun PanelsCard(panels: List<Panel>, modifier: Modifier) {
    val p = LocalPalette.current
    @Composable
    fun Caption(panel: Panel, align: TextAlign) {
        Text(panel.title, fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 22.sp, color = p.ink, textAlign = align, style = TextStyle(fontFeatureSettings = "lnum"))
        Text(panel.detail, fontSize = 13.sp, lineHeight = 18.sp, color = p.ink2, textAlign = align, modifier = Modifier.padding(top = 2.dp))
    }
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = p.surf, border = BorderStroke(1.dp, p.line)) {
        if (LocalDensity.current.fontScale > 1.3f) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                panels.forEach { panel ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PanelFigure(panel, Modifier.size(104.dp))
                        Column(Modifier.padding(start = 16.dp)) { Caption(panel, TextAlign.Start) }
                    }
                }
            }
        } else {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                panels.forEach { panel ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        PanelFigure(panel, Modifier.widthIn(max = 140.dp).fillMaxWidth().aspectRatio(1f))
                        Spacer(Modifier.height(10.dp))
                        Caption(panel, TextAlign.Center)
                    }
                }
            }
        }
    }
}

/** Un grupo del glosario: término a la izquierda y definición a la derecha; con letra grande, una bajo otra. */
@Composable
private fun TermsCard(group: String, terms: List<Pair<String, String>>, modifier: Modifier) {
    val p = LocalPalette.current
    val bigText = LocalDensity.current.fontScale > 1.3f
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = p.surf, border = BorderStroke(1.dp, p.line)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(group, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = p.acc, modifier = Modifier.padding(bottom = 6.dp).semantics { heading() })
            terms.forEachIndexed { k, (term, meaning) ->
                if (k > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
                val name = @Composable { m: Modifier -> Text(term, fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 22.sp, color = p.ink, modifier = m) }
                val text = @Composable { m: Modifier -> Text(meaning, fontSize = 14.sp, lineHeight = 20.sp, color = p.ink2, modifier = m) }
                // Se leen juntos en el lector de pantalla.
                if (bigText) Column(Modifier.padding(vertical = 12.dp).semantics(mergeDescendants = true) {}) { name(Modifier); text(Modifier.padding(top = 2.dp)) }
                else Row(Modifier.padding(vertical = 12.dp).semantics(mergeDescendants = true) {}) { name(Modifier.width(124.dp).alignByBaseline()); text(Modifier.weight(1f).alignByBaseline()) }
            }
        }
    }
}

/** Calculadora 1:2: se elige el café molido e indica cuánto espresso debe caer. */
@Composable
private fun RatioCard(shot: IntRange, modifier: Modifier) {
    val p = LocalPalette.current
    var dose by rememberSaveable { mutableStateOf(18f) }
    val label = stringResource(R.string.ratio_dose)
    val spoken = stringResource(R.string.ratio_spoken, grams(dose), grams(dose * 2))
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = p.surf, border = BorderStroke(1.dp, p.line)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
            Text(stringResource(R.string.ratio_title), fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, color = p.ink, style = TextStyle(fontFeatureSettings = "lnum"), modifier = Modifier.semantics { heading() })
            Row(Modifier.padding(top = 10.dp).clearAndSetSemantics { contentDescription = spoken }) {
                listOf(Triple(label, dose, p.ink), Triple(stringResource(R.string.ratio_yield), dose * 2, p.acc)).forEach { (name, value, color) ->
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.ratio_grams, grams(value)), fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 40.sp, lineHeight = 44.sp, color = color, style = TextStyle(fontFeatureSettings = "lnum, tnum"))
                        Text(name, fontSize = 14.sp, lineHeight = 19.sp, color = p.ink2)
                    }
                }
            }
            // De 6 a 24 g, de medio en medio gramo: `steps` son las 35 paradas entre ambos extremos.
            Slider(
                value = dose, onValueChange = { dose = (it * 2).roundToInt() / 2f }, valueRange = 6f..24f, steps = 35,
                colors = SliderDefaults.colors(
                    thumbColor = p.acc, activeTrackColor = p.acc, inactiveTrackColor = p.line,
                    activeTickColor = Color.Transparent, inactiveTickColor = Color.Transparent,
                ),
                modifier = Modifier.padding(top = 8.dp).semantics { contentDescription = label; stateDescription = spoken },
            )
            Text(stringResource(R.string.ratio_time, shot.first, shot.last), fontSize = 15.sp, lineHeight = 21.sp, color = p.ink, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

/** Escribe los gramos con coma y sin decimales de más: 18 da "18"; 18.5 da "18,5". */
private fun grams(g: Float) = if (g % 1f == 0f) "${g.toInt()}" else if (english) "$g" else "$g".replace('.', ',')

/** Enlaces de una receta a las técnicas que usa. Si no usa ninguna, no muestra nada. */
@Composable
private fun TechniqueLinks(c: Coffee, onOpen: (String) -> Unit, modifier: Modifier) {
    val p = LocalPalette.current
    val links = c.techniques()
    if (links.isEmpty()) return
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = p.surf, border = BorderStroke(1.dp, p.line)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
            Text(stringResource(R.string.recipe_techniques), fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, color = p.ink, modifier = Modifier.padding(bottom = 4.dp).semantics { heading() })
            links.forEachIndexed { k, t ->
                if (k > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button) { onOpen(t.id) }
                        .heightIn(min = 52.dp).padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(t.name, fontSize = 16.sp, lineHeight = 23.sp, color = p.ink, modifier = Modifier.weight(1f))
                    Text("›", fontSize = 22.sp, color = p.acc, modifier = Modifier.padding(start = 8.dp).clearAndSetSemantics {})
                }
            }
        }
    }
}

/** Los dibujos de espuma lado a lado, cada uno en la bebida que suele llevarlo. */
@Composable
private fun ArtCard(ids: List<String>, modifier: Modifier) {
    val p = LocalPalette.current
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = p.surf, border = BorderStroke(1.dp, p.line)) {
        Row(Modifier.padding(vertical = 16.dp, horizontal = 8.dp)) {
            recipes.filter { it.id in ids }.forEach { c ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(96.dp)) { CupIcon(c) }
                    Text(c.art.label, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = p.ink, modifier = Modifier.padding(top = 6.dp))
                    Text(c.name, fontSize = 13.sp, color = p.ink2)
                }
            }
        }
    }
}

/** Tarjeta que se toca, con título y descripción. Se usa para las técnicas. */
@Composable
private fun LinkRow(title: String, detail: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = p.surf,
        border = BorderStroke(1.dp, p.line),
        modifier = modifier.padding(horizontal = 16.dp, vertical = 5.dp).fillMaxWidth(),
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Bean(p.acc, Modifier.size(12.dp, 16.dp))
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(title, fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 23.sp, lineHeight = 26.sp, color = p.ink)
                Text(detail, fontSize = 14.sp, lineHeight = 19.sp, color = p.ink2)
            }
            Text("›", fontSize = 22.sp, color = p.acc)
        }
    }
}

// ---------- Piezas compartidas ----------

/** Enlace para volver. [action] es lo que anuncia el lector de pantalla. */
@Composable
internal fun BackLink(label: String, action: String, onBack: () -> Unit) {
    Text(
        label, fontSize = 15.sp, color = LocalPalette.current.bandInk2,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClickLabel = action) { onBack() }
            .padding(vertical = 14.dp, horizontal = 2.dp),
    )
}

/** Botón "i" del menú, que abre [AboutScreen]. */
@Composable
private fun InfoButton(onClick: () -> Unit) {
    val color = LocalPalette.current.bandInk2
    val label = stringResource(R.string.about_title)
    Box(
        Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(22.dp)) {
            val w = 1.6.dp.toPx()
            drawCircle(color, size.width / 2f - w / 2f, style = Stroke(w))
            drawLine(color, Offset(center.x, size.height * .46f), Offset(center.x, size.height * .72f), w, StrokeCap.Round)
            drawCircle(color, w * .7f, Offset(center.x, size.height * .3f))
        }
    }
}

/** Botón de favorito: estrella llena si [on], vacía si no. */
@Composable
private fun Star(c: Coffee, on: Boolean, color: Color, onToggle: () -> Unit) {
    val label = stringResource(R.string.favorite, c.name)
    Box(
        Modifier.size(48.dp).clip(CircleShape)
            .toggleable(value = on, role = Role.Switch, onValueChange = { onToggle() }),
        contentAlignment = Alignment.Center,
    ) { Text(if (on) "★" else "☆", fontSize = 22.sp, color = color, modifier = Modifier.clearAndSetSemantics { contentDescription = label }) }
}

/** Título de una sección. */
@Composable
private fun SectionTitle(text: String) {
    Text(
        text, fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 29.sp, color = LocalPalette.current.ink,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 8.dp).semantics { heading() },
    )
}

/** Franja café de la parte superior de cada pantalla. */
@Composable
internal fun Band(content: @Composable () -> Unit) {
    val p = LocalPalette.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(p.band)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 26.dp),
    ) { content() }
}

/** Dato corto en una cápsula, como el volumen o la familia. */
@Composable
private fun Pill(text: String) {
    val p = LocalPalette.current
    Text(
        text, fontSize = 13.sp, color = p.bandInk, maxLines = 1, softWrap = false,
        modifier = Modifier.border(1.dp, p.bandLine, CircleShape).padding(horizontal = 12.dp, vertical = 3.dp),
    )
}

/** Elementos que ya hicieron su entrada; al volver al menú no la repiten. Dura mientras la app siga abierta. */
private val seenEntrances = mutableSetOf<String>()

/** Entrada suave: el elemento aparece subiendo. [order] retrasa cada uno para que entren en cascada. */
@Composable
private fun FadeUp(key: String, order: Int, content: @Composable () -> Unit) {
    val a = remember(key) { Animatable(if (seenEntrances.add(key)) 0f else 1f) }
    val rise = with(LocalDensity.current) { 12.dp.toPx() }
    LaunchedEffect(key) {
        delay(order * 45L)
        a.animateTo(1f, tween(700, easing = Gentle))
    }
    Box(Modifier.graphicsLayer { alpha = a.value; translationY = (1f - a.value) * rise }) { content() }
}
