package io.github.d1vyom.divwigi.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.*
import org.junit.Test

class PlacementTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test fun pickerOffersResizableClockAndConfiguration() {
        val info = AppWidgetManager.getInstance(context).installedProviders.single {
            it.provider == ComponentName(context, ClockProvider::class.java)
        }
        assertEquals(ComponentName(context, ConfigureActivity::class.java), info.configure)
        assertEquals(AppWidgetProviderInfo.RESIZE_BOTH, info.resizeMode)
        assertNull(owner(context, AppWidgetManager.INVALID_APPWIDGET_ID))
    }
}
