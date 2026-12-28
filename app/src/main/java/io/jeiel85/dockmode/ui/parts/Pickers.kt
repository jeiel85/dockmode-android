package io.jeiel85.dockmode.ui.parts

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.domain.model.Accent
import io.jeiel85.dockmode.domain.model.NightMode
import io.jeiel85.dockmode.ui.theme.Paper
import io.jeiel85.dockmode.ui.theme.PaperDim
import io.jeiel85.dockmode.ui.theme.colors

@StringRes
fun Accent.titleRes(): Int = when (this) {
    Accent.Ivory -> R.string.accent_ivory
    Accent.Amber -> R.string.accent_amber
    Accent.Coral -> R.string.accent_coral
    Accent.Rose -> R.string.accent_rose
    Accent.Violet -> R.string.accent_violet
    Accent.Azure -> R.string.accent_azure
    Accent.Mint -> R.string.accent_mint
    Accent.Lime -> R.string.accent_lime
}

@StringRes
fun NightMode.titleRes(): Int = when (this) {
    NightMode.Off -> R.string.night_off
    NightMode.Auto -> R.string.night_auto
    NightMode.Always -> R.string.night_always
}

@Composable
fun AccentPicker(selected: Accent, onSelect: (Accent) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.horizontalScroll(rememberScrollState())) {
        Accent.entries.forEach { accent ->
            val name = stringResource(accent.titleRes())
            val on = accent == selected
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .selectable(selected = on, role = Role.RadioButton) { onSelect(accent) }
                    .semantics { contentDescription = name },
                contentAlignment = Alignment.Center,
            ) {
                if (on) Box(Modifier.size(38.dp).border(2.dp, Paper, CircleShape))
                Box(Modifier.size(28.dp).clip(CircleShape).background(accent.colors().main))
            }
        }
    }
}

/** A row of equal options of which one is chosen. */
@Composable
fun <T> Segments(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { option ->
            val on = option == selected
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (on) Paper else Color.Transparent)
                    .selectable(selected = on, role = Role.RadioButton) { onSelect(option) }
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label(option),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (on) Color.Black else PaperDim,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun PillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, primary: Boolean = false) {
    Box(
        modifier
            .heightIn(min = 44.dp)
            .clip(CircleShape)
            .background(if (primary) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.1f))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = if (primary) Color.Black else Paper)
    }
}
