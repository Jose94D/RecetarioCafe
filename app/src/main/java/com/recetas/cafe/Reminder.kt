/*
 * Recordatorio del cold brew: avisa con una notificación cuando termina el reposo, aunque la app esté cerrada.
 */
package com.recetas.cafe

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.edit
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.delay

/** Id de la receta que tiene recordatorio. */
const val COLD_BREW = "cold-brew"

/** Horas de reposo hasta el aviso: el mínimo que indica la receta. */
const val REST_HOURS = 12

/**
 * Programa, cancela y entrega el aviso. La hora se guarda en las preferencias, porque Android olvida las alarmas
 * al reiniciar el teléfono; [ReminderReceiver] la vuelve a programar.
 */
object Reminder {
    private const val KEY = "aviso-$COLD_BREW"
    private const val CHANNEL = "avisos"
    private const val NOTIFICATION = 1

    private fun prefs(context: Context) = context.getSharedPreferences("pasos", Context.MODE_PRIVATE)

    /** Hay dos alarmas, la 0 y la 1 (ver [sync]). */
    private fun alarm(context: Context, n: Int) = PendingIntent.getBroadcast(
        context, n, Intent(context, ReminderReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /** Avisa dentro de [REST_HOURS] horas. Devuelve esa hora, en milisegundos. */
    fun start(context: Context): Long {
        prefs(context).edit { putLong(KEY, System.currentTimeMillis() + REST_HOURS * DateUtils.HOUR_IN_MILLIS) }
        NotificationManagerCompat.from(context).cancel(NOTIFICATION) // el de una tanda anterior
        return sync(context)
    }

    fun cancel(context: Context) {
        prefs(context).edit { remove(KEY) }
        val manager = context.getSystemService(AlarmManager::class.java)
        for (n in 0..1) manager.cancel(alarm(context, n))
    }

    /** Si la hora ya llegó, avisa; si falta, deja programadas las alarmas. Devuelve la hora pendiente, o 0 si no hay. */
    fun sync(context: Context): Long {
        val at = prefs(context).getLong(KEY, 0L)
        if (at == 0L) return 0L
        if (System.currentTimeMillis() < at) {
            // Ninguna es exacta, para no pedir un permiso especial. La primera llega con 10 minutos de margen, pero no
            // despierta a un teléfono en reposo profundo; la segunda sí, con hasta una hora. La que llega última no hace nada.
            val manager = context.getSystemService(AlarmManager::class.java)
            manager.setWindow(AlarmManager.RTC_WAKEUP, at, 10 * DateUtils.MINUTE_IN_MILLIS, alarm(context, 0))
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, alarm(context, 1))
            return at
        }
        prefs(context).edit { remove(KEY) }
        notify(localized(context))
        return 0L
    }

    @SuppressLint("MissingPermission") // sin el permiso, Android no muestra nada y no falla
    private fun notify(context: Context) {
        val manager = NotificationManagerCompat.from(context)
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL, NotificationManagerCompat.IMPORTANCE_DEFAULT).setName(context.getString(R.string.reminder_channel)).build(),
        )
        val open = Intent(context, MainActivity::class.java).setAction("com.recetas.cafe.COLD_BREW")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        manager.notify(
            NOTIFICATION,
            NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(context.getString(R.string.reminder_ready))
                .setContentText(context.getString(R.string.reminder_ready_detail))
                .setContentIntent(PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
                .setAutoCancel(true)
                .build(),
        )
    }
}

/** Recibe la alarma y también el reinicio del teléfono y la actualización de la app, que borran las alarmas. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) { Reminder.sync(context) }
}

/** Tarjeta para pedir el aviso, ver a qué hora llega y cancelarlo. Pide el permiso de notificaciones solo al tocar el botón. */
@Composable
fun ReminderCard(modifier: Modifier) {
    val p = LocalPalette.current
    val context = LocalContext.current
    var at by remember { mutableLongStateOf(0L) }
    var blocked by remember { mutableStateOf(false) }
    fun allowed() = NotificationManagerCompat.from(context).areNotificationsEnabled()
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) at = Reminder.start(context) else blocked = true
    }
    // Al volver a la pantalla se revisa todo: pudo llegar la hora o cambiar el permiso en los ajustes.
    LifecycleResumeEffect(Unit) {
        at = Reminder.sync(context)
        blocked = blocked && !allowed()
        onPauseOrDispose {}
    }
    LaunchedEffect(at) {
        if (at == 0L) return@LaunchedEffect
        delay(at - System.currentTimeMillis())
        at = Reminder.sync(context)
    }
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = p.surf, border = BorderStroke(1.dp, p.line)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
            Text(stringResource(R.string.reminder_title), fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, color = p.ink, modifier = Modifier.semantics { heading() })
            val status = when {
                at > 0L && !allowed() -> stringResource(R.string.reminder_blocked)
                at > 0L -> stringResource(R.string.reminder_set, DateUtils.formatDateTime(context, at, DateUtils.FORMAT_SHOW_WEEKDAY or DateUtils.FORMAT_SHOW_TIME))
                blocked -> stringResource(R.string.reminder_blocked)
                else -> stringResource(R.string.reminder_idle)
            }
            Text(status, fontSize = 15.sp, lineHeight = 22.sp, color = p.ink, modifier = Modifier.padding(top = 4.dp).semantics { liveRegion = LiveRegionMode.Polite })
            Spacer(Modifier.height(12.dp))
            when {
                at > 0L -> PillButton(stringResource(R.string.reminder_cancel)) { Reminder.cancel(context); at = 0L }
                blocked -> PillButton(stringResource(R.string.reminder_settings)) {
                    runCatching { context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)) }
                }
                else -> PillButton(stringResource(R.string.reminder_start, REST_HOURS), true) {
                    when {
                        allowed() -> at = Reminder.start(context)
                        Build.VERSION.SDK_INT >= 33 -> ask.launch(Manifest.permission.POST_NOTIFICATIONS)
                        else -> blocked = true
                    }
                }
            }
        }
    }
}
