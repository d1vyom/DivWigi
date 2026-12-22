package io.github.d1vyom.divwigi

import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import io.github.d1vyom.divwigi.widget.requestPin
import io.github.d1vyom.divwigi.widget.refreshAll
import kotlinx.coroutines.launch
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.d1vyom.divwigi.catalog.Family
import io.github.d1vyom.divwigi.catalog.catalog
import io.github.d1vyom.divwigi.ui.DivWigiTheme
import io.github.d1vyom.divwigi.ui.WidgetBrowser

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch { refreshAll(this@MainActivity) }
        setContent {
            DivWigiTheme {
                WidgetBrowser(catalog(Family.CLOCK)) {
                    val style = it
                    lifecycleScope.launch {
                        val requested = requestPin(this@MainActivity, style)
                        val message = if (requested) R.string.check_home else R.string.placement
                        Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
}
