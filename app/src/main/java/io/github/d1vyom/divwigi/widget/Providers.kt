package io.github.d1vyom.divwigi.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetManager.*
import android.appwidget.AppWidgetProvider
import android.content.*
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Log
import io.github.d1vyom.divwigi.R
import io.github.d1vyom.divwigi.catalog.Family
import io.github.d1vyom.divwigi.store.Styles
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

val providerClasses = mapOf(Family.CLOCK to ClockProvider::class.java)

class ClockProvider : WidgetProvider(Family.CLOCK)

fun owner(context: Context, id: Int): Family? {
    if (id <= 0) return null
    val component = AppWidgetManager.getInstance(context).getAppWidgetInfo(id)?.provider
    return providerClasses.entries.find { ComponentName(context, it.value) == component }?.key
}

private val updates = Mutex()

// Keep restore, deletion and confirmation in delivery order across DataStore suspensions.
internal fun BroadcastReceiver.receiveAsync(block: suspend () -> Unit) {
    val pending = goAsync()
    CoroutineScope(Dispatchers.Main.immediate).launch {
        try {
            updates.withLock { block() }
        } catch (error: Exception) {
            Log.e("DivWigi", "Widget update failed", error)
        } finally {
            pending.finish()
        }
    }
}

abstract class WidgetProvider(private val family: Family) : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        val ids = intent.getIntArrayExtra(EXTRA_APPWIDGET_IDS) ?: intArrayOf()
        val id = intent.getIntExtra(EXTRA_APPWIDGET_ID, INVALID_APPWIDGET_ID)
        receiveAsync {
            val styles = Styles.get(context)
            when (intent.action) {
                ACTION_APPWIDGET_DELETED -> styles.remove(id)
                ACTION_APPWIDGET_RESTORED -> {
                    val old = intent.getIntArrayExtra(EXTRA_APPWIDGET_OLD_IDS) ?: return@receiveAsync
                    if (old.size != ids.size) return@receiveAsync
                    val mapping = old.zip(ids).filter { (source, target) ->
                        source > 0 && owner(context, target) == family
                    }.toMap()
                    styles.restore(mapping)
                    val manager = AppWidgetManager.getInstance(context)
                    mapping.values.forEach { target ->
                        if (Build.VERSION.SDK_INT >= 30) {
                            manager.updateAppWidgetOptions(target, Bundle().apply {
                                putBoolean(OPTION_APPWIDGET_RESTORE_COMPLETED, true)
                            })
                        }
                        render(context, target, family)
                    }
                }
                ACTION_APPWIDGET_OPTIONS_CHANGED -> render(context, id, family)
                ACTION_APPWIDGET_UPDATE -> ids.forEach { render(context, it, family) }
                Intent.ACTION_LOCALE_CHANGED, Intent.ACTION_TIMEZONE_CHANGED,
                Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_MY_PACKAGE_REPLACED, Intent.ACTION_BOOT_COMPLETED -> refreshAll(context)
            }
        }
    }
}

suspend fun refreshAll(context: Context) {
    val manager = AppWidgetManager.getInstance(context)
    providerClasses.forEach { (family, provider) ->
        manager.getAppWidgetIds(ComponentName(context, provider)).forEach { render(context, it, family) }
    }
}

suspend fun render(context: Context, id: Int, family: Family) {
    if (owner(context, id) != family) return
    val manager = AppWidgetManager.getInstance(context)
    val options = manager.getAppWidgetOptions(id)
    val landscape = context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val width = options.getInt(if (landscape) OPTION_APPWIDGET_MAX_WIDTH else OPTION_APPWIDGET_MIN_WIDTH, 150)
    val height = options.getInt(if (landscape) OPTION_APPWIDGET_MIN_HEIGHT else OPTION_APPWIDGET_MAX_HEIGHT, 150)
    val size = footprint(width, height)
    val style = Styles.get(context).read(id, family)
    val views = when (family) {
        Family.CLOCK -> clockViews(context, style, size, width, height)
        else -> return
    }
    val edit = Intent(context, ConfigureActivity::class.java).putExtra(EXTRA_APPWIDGET_ID, id)
    views.setOnClickPendingIntent(R.id.widget_root,
        PendingIntent.getActivity(context, id, edit, PendingIntent.FLAG_IMMUTABLE))
    manager.updateAppWidget(id, views)
}
