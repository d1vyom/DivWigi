package io.github.d1vyom.divwigi.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.*
import androidx.core.net.toUri
import android.os.Build
import io.github.d1vyom.divwigi.catalog.catalog
import io.github.d1vyom.divwigi.store.Style
import io.github.d1vyom.divwigi.store.Styles
import java.time.Instant

suspend fun requestPin(context: Context, style: Style): Boolean {
    val family = catalog(null).first { it.id == style.preset }.family
    val provider = ComponentName(context, providerClasses.getValue(family))
    val manager = AppWidgetManager.getInstance(context)
    if (!manager.isRequestPinAppWidgetSupported) return false
    val drafts = PinDrafts.get(context)
    val token = drafts.create(style, Instant.now())
    val callback = Intent(context, PinReceiver::class.java).setData("divwigi://pin/$token".toUri())
    // Android supplies EXTRA_APPWIDGET_ID via fillIn, so this explicit callback must be mutable.
    val mutable = if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
    val result = PendingIntent.getBroadcast(context, 0, callback, mutable or PendingIntent.FLAG_ONE_SHOT)
    val requested = try {
        manager.requestPinAppWidget(provider, null, result)
    } catch (_: IllegalStateException) {
        false
    }
    if (!requested) {
        result.cancel()
        drafts.consume(token, Instant.now())
    }
    return requested
}

class PinReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val token = intent.data?.lastPathSegment ?: return
        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0)
        val family = owner(context, id) ?: return
        receiveAsync {
            val draft = PinDrafts.get(context).consume(token, Instant.now())
            if (draft != null && catalog(family).any { it.id == draft.preset } && owner(context, id) == family) {
                Styles.get(context).saveIfAbsent(id, draft)
            }
            render(context, id, family)
        }
    }
}
