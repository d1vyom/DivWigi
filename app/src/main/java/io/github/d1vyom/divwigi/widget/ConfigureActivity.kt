package io.github.d1vyom.divwigi.widget

import android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.lifecycleScope
import io.github.d1vyom.divwigi.catalog.catalog
import io.github.d1vyom.divwigi.store.Styles
import io.github.d1vyom.divwigi.ui.*
import kotlinx.coroutines.launch

class ConfigureActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        val id = intent.getIntExtra(EXTRA_APPWIDGET_ID, 0)
        val family = owner(this, id) ?: return finish()
        enableEdgeToEdge()
        lifecycleScope.launch {
            val styles = Styles.get(this@ConfigureActivity)
            val initial = styles.read(id, family)
            val existing = styles.has(id)
            setContent {
                DivWigiTheme {
                    var preset by rememberSaveable { mutableStateOf(initial.preset.takeIf { existing }) }
                    val selected = preset
                    if (selected == null) {
                        Gallery(catalog(family)) { preset = it.id }
                    } else {
                        Customize(initial.copy(preset = selected), onSave = { style ->
                            lifecycleScope.launch {
                                if (owner(this@ConfigureActivity, id) == family) {
                                    styles.save(id, style)
                                    render(this@ConfigureActivity, id, family)
                                    setResult(RESULT_OK, Intent().putExtra(EXTRA_APPWIDGET_ID, id))
                                }
                                finish()
                            }
                        }, onCancel = { finish() })
                    }
                }
            }
        }
    }
}
