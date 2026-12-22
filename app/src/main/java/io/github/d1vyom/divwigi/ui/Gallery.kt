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
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.platform.LocalDensity

@Composable
fun WidgetBrowser(presets: List<Preset>, onAdd: (Style) -> Unit) {
    val holder = rememberSaveableStateHolder()
    var id by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = presets.find { it.id == id }
    if (selected == null) {
        holder.SaveableStateProvider("gallery") {
            Gallery(presets) { id = it.id }
        }
    } else {
        Customize(
            defaultStyle(selected.family).copy(preset = selected.id),
            onAdd, { id = null }, stringResource(R.string.add),
        )
    }
}

@Composable
fun Gallery(presets: List<Preset>, onSelect: (Preset) -> Unit) {
    var filter by rememberSaveable { mutableStateOf<Family?>(null) }
    val state = rememberLazyGridState()
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.widgets), Modifier.padding(top = 20.dp).semantics { heading() },
            style = MaterialTheme.typography.headlineLarge)
        Row(Modifier.horizontalScroll(rememberScrollState()).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val filters = listOf(null) + presets.map { it.family }.distinct()
            for (family in filters) {
                val label = when (family) {
                    null -> R.string.all
                    Family.CLOCK -> R.string.clock
                    Family.CALENDAR -> R.string.calendar
                    Family.BATTERY -> R.string.battery
                }
                Choice(stringResource(label), filter == family) {
                    filter = family
                    state.requestScrollToItem(0)
                }
            }
        }
        BoxWithConstraints {
            val columns = gridColumns(maxWidth.value.toInt() + 40, LocalDensity.current.fontScale)
            val visible = presets.filter { filter == null || it.family == filter }
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns), state = state, modifier = Modifier.testTag("grid"),
                contentPadding = PaddingValues(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(visible, key = { _, item -> item.id },
                    span = { index, item ->
                        val alone = maxCurrentLineSpan == maxLineSpan &&
                            visible.getOrNull(index + 1)?.columns != 2
                        GridItemSpan(if (item.columns == 4 || alone) maxLineSpan else 1)
                    }) { _, preset ->
                    Column(Modifier.testTag("preset").clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable(role = Role.Button) { onSelect(preset) }.padding(8.dp)) {
                        Preview(preset, defaultStyle(preset.family).copy(preset = preset.id))
                        Column(Modifier.padding(6.dp)) {
                            Text(stringResource(preset.nameRes), fontWeight = FontWeight.Medium)
                            Text(stringResource(R.string.preferred, preset.columns, preset.rows),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun Choice(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    Box(Modifier.heightIn(min = 48.dp).clip(shape)
        .background(if (selected) colors.primary.copy(alpha = .15f) else colors.surface)
        .then(if (selected) Modifier.border(1.dp, colors.primary, shape) else Modifier)
        .selectable(selected, role = Role.RadioButton, onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
        Text(label, color = if (selected) colors.primary else colors.onSurface,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}
