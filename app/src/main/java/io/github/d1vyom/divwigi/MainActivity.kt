package io.github.d1vyom.divwigi

import android.os.Bundle
import android.widget.Toast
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
        setContent {
            DivWigiTheme {
                WidgetBrowser(catalog(Family.CLOCK)) {
                    Toast.makeText(this, R.string.placement, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
