/*
 * Pantalla "Acerca de" y actualización de la app desde los releases de GitHub.
 * Es lo único que usa internet, y solo al abrir esta pantalla.
 */
package com.recetas.cafe

import android.content.Context
import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.core.content.edit
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Id de esta pantalla para la navegación. */
const val ABOUT = "acerca"

private const val PROFILE = "https://github.com/Jose94D"
private const val REPO = "$PROFILE/RecetarioCafe"
private const val SITE = "https://jose94d.github.io/RecetarioCafe"
private const val LATEST = "https://api.github.com/repos/Jose94D/RecetarioCafe/releases/latest"

/** Una versión publicada: su número, la dirección del APK y el texto de sus notas. */
class Release(val version: String, val apk: String, val body: String)

/** Indica si [tag] ("v1.10") es más nueva que [current] ("1.9"). Compara número por número, no como texto. */
fun isNewer(tag: String, current: String): Boolean {
    fun parts(v: String) = v.trimStart('v', 'V').split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
    val a = parts(tag)
    val b = parts(current)
    for (i in 0 until maxOf(a.size, b.size)) {
        val d = a.getOrElse(i) { 0 } - b.getOrElse(i) { 0 }
        if (d != 0) return d > 0
    }
    return false
}

/**
 * Las novedades de un release, sin las marcas de Markdown: la primera sección o, en inglés, la titulada "What's new".
 * Las demás, como "Instalar", se omiten.
 */
fun releaseNotes(body: String): String = body.lines().map { it.trim() }
    .let { lines -> if (english) lines.drop(lines.indexOf("## What's new").coerceAtLeast(0)) else lines }
    .dropWhile { it.isEmpty() || it.startsWith("#") }
    .takeWhile { !it.startsWith("#") }
    .joinToString("\n") { it.replace("**", "").replace("`", "").replace(Regex("^[-*] "), "• ") }
    .trim()

/**
 * Busca, descarga e instala la última versión publicada en GitHub.
 * Vive fuera de la pantalla para que girar el teléfono no corte la descarga.
 *
 * Android solo acepta la actualización si está firmada con la misma llave que la versión instalada.
 */
object Updater {
    enum class Step { Checking, UpToDate, CheckFailed, Available, Downloading, DownloadFailed, Ready }

    var step by mutableStateOf(Step.Checking)
        private set
    var release by mutableStateOf<Release?>(null)
        private set
    /** Avance de la descarga, de 0 a 1. */
    var progress by mutableFloatStateOf(0f)
        private set

    private val scope = MainScope()
    private var job: Job? = null

    fun installed(context: Context) = context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""

    private fun file(context: Context) = File(context.cacheDir, "update/RecetasDeCafe.apk")

    /** Pregunta a GitHub si hay una versión nueva, salvo que ya haya una búsqueda, una descarga o un APK listo. */
    fun check(context: Context) {
        if (job?.isActive == true || step == Step.Ready) return
        val current = installed(context)
        step = Step.Checking
        job = scope.launch {
            step = withContext(Dispatchers.IO) { runCatching { latest(current) } }.fold(
                { release = it; if (it == null) Step.UpToDate else Step.Available },
                { Step.CheckFailed },
            )
        }
    }

    /** Descarga la versión nueva y abre el instalador. */
    fun download(context: Context) {
        val url = release?.apk ?: return
        if (job?.isActive == true) return
        val app = context.applicationContext
        progress = 0f
        step = Step.Downloading
        job = scope.launch {
            val ok = withContext(Dispatchers.IO) { runCatching { save(url, file(app)) }.isSuccess }
            step = if (ok) Step.Ready else Step.DownloadFailed
            if (ok) install(app)
        }
    }

    /** Abre el instalador de Android. La primera vez, Android pide permitir instalar desde esta app. */
    fun install(context: Context) {
        val apk = file(context)
        if (!apk.exists()) { step = Step.Available; return } // Android pudo vaciar la caché
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", apk)
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                    // CLEAR_TASK descarta un instalador anterior que haya quedado abierto a medias.
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
            )
        }
    }

    /** El último release si es más nuevo que [current]; null si no lo es o no hay ninguno. Lanza un error sin conexión. */
    private fun latest(current: String): Release? {
        val c = open(LATEST)
        if (c.responseCode == 404) return null // todavía no se publica ningún release
        val o = JSONObject(c.body().bufferedReader().use { it.readText() })
        val assets = o.getJSONArray("assets")
        val apk = (0 until assets.length()).map { assets.getJSONObject(it) }.firstOrNull { it.getString("name").endsWith(".apk") } ?: return null
        val tag = o.getString("tag_name")
        return if (isNewer(tag, current)) Release(tag.trimStart('v', 'V'), apk.getString("browser_download_url"), o.optString("body")) else null
    }

    private fun save(url: String, to: File) {
        val c = open(url)
        val total = c.contentLengthLong
        to.parentFile?.mkdirs()
        var done = 0L
        c.body().use { input ->
            to.outputStream().use { out ->
                val buf = ByteArray(64 * 1024)
                while (true) {
                    val n = input.read(buf)
                    if (n < 0) break
                    out.write(buf, 0, n)
                    done += n
                    if (total > 0) progress = done.toFloat() / total
                }
            }
        }
        check(total <= 0 || done == total) { "descarga incompleta" }
    }

    private fun open(url: String) = (URL(url).openConnection() as HttpURLConnection).apply { connectTimeout = 10_000; readTimeout = 20_000 }

    private fun HttpURLConnection.body() = if (responseCode in 200..299) inputStream else error("HTTP $responseCode")
}

/** Versión, idioma, actualizaciones, desarrollador, página y repositorio. */
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val p = LocalPalette.current
    val context = LocalContext.current
    val activity = LocalActivity.current
    val links = LocalUriHandler.current
    fun open(url: String) { runCatching { links.openUri(url) } } // un teléfono sin navegador no tiene con qué abrirlo
    LaunchedEffect(Unit) { Updater.check(context) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Band {
            BackLink(stringResource(R.string.back), stringResource(R.string.back_action), onBack)
            Text(stringResource(R.string.about_title), fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 46.sp, lineHeight = 46.sp, color = p.bandInk, modifier = Modifier.semantics { heading() })
        }
        Column(
            Modifier.align(Alignment.CenterHorizontally).widthIn(max = 560.dp).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.padding(top = 8.dp).size(104.dp)) { CupIcon(recipes.first { it.id == "capuchino" }) }
            Text(stringResource(R.string.app_name), fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, color = p.ink)
            Text(stringResource(R.string.intro_tagline), fontSize = 14.sp, color = p.ink2, modifier = Modifier.padding(bottom = 8.dp))
            AboutCard(stringResource(R.string.about_version), Updater.installed(context))
            AboutCard(stringResource(R.string.about_language), if (english) "English" else "Español") {
                // El botón lleva el nombre del otro idioma, escrito en ese idioma.
                PillButton(if (english) "Español" else "English") {
                    context.getSharedPreferences("pasos", Context.MODE_PRIVATE).edit { putString(LANGUAGE, if (english) "es" else "en") }
                    activity?.recreate()
                }
            }
            UpdateCard()
            AboutCard(stringResource(R.string.about_developer), "Joseph (Jose94D)") { PillButton(stringResource(R.string.about_profile)) { open(PROFILE) } }
            AboutCard(stringResource(R.string.about_site), SITE.removePrefix("https://")) { PillButton(stringResource(R.string.about_open)) { open(SITE) } }
            AboutCard(stringResource(R.string.about_repo), REPO.removePrefix("https://")) { PillButton(stringResource(R.string.about_open)) { open(REPO) } }
        }
        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}

/** Estado de la actualización y el botón que corresponde a cada momento; debajo, las novedades. */
@Composable
private fun UpdateCard() {
    val p = LocalPalette.current
    val context = LocalContext.current
    val step = Updater.step
    val version = Updater.release?.version.orEmpty()
    val status = when (step) {
        Updater.Step.Checking -> stringResource(R.string.update_checking)
        Updater.Step.UpToDate -> stringResource(R.string.update_none)
        Updater.Step.CheckFailed -> stringResource(R.string.update_check_failed)
        Updater.Step.Available -> stringResource(R.string.update_available, version)
        Updater.Step.Downloading -> stringResource(R.string.update_downloading, version)
        Updater.Step.DownloadFailed -> stringResource(R.string.update_download_failed)
        Updater.Step.Ready -> stringResource(R.string.update_ready, version)
    }
    AboutCard(
        stringResource(R.string.about_updates), status,
        below = {
            if (step == Updater.Step.Downloading) {
                Box(Modifier.padding(top = 12.dp).fillMaxWidth().height(3.dp).clip(CircleShape).background(p.line)) {
                    Box(Modifier.fillMaxWidth(Updater.progress).height(3.dp).background(p.acc))
                }
            }
            val notes = releaseNotes(Updater.release?.body.orEmpty())
            if (notes.isNotEmpty() && step >= Updater.Step.Available) {
                Text(stringResource(R.string.update_notes), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = p.acc, modifier = Modifier.padding(top = 14.dp))
                Text(notes, fontSize = 14.sp, lineHeight = 20.sp, color = p.ink2, modifier = Modifier.padding(top = 4.dp))
            }
        },
    ) {
        when (step) {
            Updater.Step.UpToDate, Updater.Step.CheckFailed -> PillButton(stringResource(R.string.update_check)) { Updater.check(context) }
            Updater.Step.Available -> PillButton(stringResource(R.string.update_do), true) { Updater.download(context) }
            Updater.Step.DownloadFailed -> PillButton(stringResource(R.string.update_retry), true) { Updater.download(context) }
            Updater.Step.Ready -> PillButton(stringResource(R.string.update_install), true) { Updater.install(context) }
            else -> {}
        }
    }
}

/** Tarjeta con un dato, un botón a la derecha y, si hace falta, algo más debajo. */
@Composable
private fun AboutCard(label: String, value: String, below: @Composable () -> Unit = {}, action: @Composable () -> Unit = {}) {
    val p = LocalPalette.current
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = p.surf, border = BorderStroke(1.dp, p.line)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(label, fontSize = 13.sp, color = p.ink2)
                    Text(value, fontSize = 16.sp, lineHeight = 22.sp, color = p.ink, modifier = Modifier.padding(top = 2.dp).semantics { liveRegion = LiveRegionMode.Polite })
                }
                action()
            }
            below()
        }
    }
}

/** Botón en cápsula; relleno si es la acción principal. */
@Composable
private fun PillButton(text: String, primary: Boolean = false, onClick: () -> Unit) {
    val p = LocalPalette.current
    Text(
        text, fontSize = 15.sp, color = if (primary) p.surf else p.ink2,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (primary) p.acc else p.surf)
            .border(1.dp, if (primary) p.acc else p.line, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
    )
}
