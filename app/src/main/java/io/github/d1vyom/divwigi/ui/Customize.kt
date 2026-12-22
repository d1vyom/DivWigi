package io.github.d1vyom.divwigi.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.d1vyom.divwigi.R
import io.github.d1vyom.divwigi.catalog.*
import io.github.d1vyom.divwigi.store.*
import androidx.activity.compose.BackHandler
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Customize(
    initial: Style,
    onSave: (Style) -> Unit,
    onCancel: () -> Unit,
    saveLabel: String = stringResource(R.string.save),
) {
    BackHandler(onBack = onCancel)
    val preset = catalog(null).first { it.id == initial.preset }
    var tint by rememberSaveable(initial) { mutableStateOf(initial.tint) }
    var opacity by rememberSaveable(initial) { mutableIntStateOf(initial.opacity) }
    var radius by rememberSaveable(initial) { mutableIntStateOf(initial.radius) }
    val draft = initial.copy(tint = tint, opacity = opacity, radius = radius)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(preset.nameRes), Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineLarge)
        Preview(preset, draft, expanded = true)
        Text(stringResource(R.string.tint), fontWeight = FontWeight.SemiBold)
        FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (option in Tint.entries) {
                val label = when (option) {
                    Tint.FROST -> R.string.frost
                    Tint.SKY -> R.string.sky
                    Tint.MINT -> R.string.mint
                }
                Choice(stringResource(label), option == tint) { tint = option }
            }
        }
        val label = stringResource(R.string.opacity)
        val percent = stringResource(R.string.percent, opacity)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            Text(percent, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = opacity.toFloat(),
            onValueChange = { opacity = (it / 5).roundToInt().coerceIn(8, 18) * 5 },
            valueRange = 40f..90f, steps = 9,
            modifier = Modifier.testTag("opacity").semantics {
                contentDescription = label
                stateDescription = percent
            },
        )
        Text(stringResource(R.string.corners), fontWeight = FontWeight.SemiBold)
        FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (value in listOf(16, 24, 32)) {
                Choice(stringResource(R.string.radius, value), value == radius) { radius = value }
            }
        }
        Button(onClick = { onSave(draft) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text(saveLabel)
        }
        TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(stringResource(R.string.cancel))
        }
    }
}
