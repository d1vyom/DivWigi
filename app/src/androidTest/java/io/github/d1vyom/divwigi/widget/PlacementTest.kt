package io.github.d1vyom.divwigi.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.app.Activity
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.*
import org.junit.Test

class PlacementTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test fun canceledConfigurationReturnsRequestedId() {
        val id = Int.MAX_VALUE
        val intent = Intent(context, ConfigureActivity::class.java)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
        ActivityScenario.launchActivityForResult<ConfigureActivity>(intent).use { scenario ->
            val result = scenario.result
            assertEquals(Activity.RESULT_CANCELED, result.resultCode)
            assertEquals(id, result.resultData?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0))
        }
    }

    @Test fun pickerOffersResizableClockAndConfiguration() {
        val info = AppWidgetManager.getInstance(context).installedProviders.single {
            it.provider == ComponentName(context, ClockProvider::class.java)
        }
        assertEquals(ComponentName(context, ConfigureActivity::class.java), info.configure)
        assertEquals(AppWidgetProviderInfo.RESIZE_BOTH, info.resizeMode)
        assertNull(owner(context, AppWidgetManager.INVALID_APPWIDGET_ID))
    }
}
