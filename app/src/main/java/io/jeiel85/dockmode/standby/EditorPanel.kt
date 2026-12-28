package io.jeiel85.dockmode.standby

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.domain.model.ClockFace
import io.jeiel85.dockmode.domain.model.NightMode
import io.jeiel85.dockmode.domain.model.StandbyPage
import io.jeiel85.dockmode.domain.model.WidgetKind
import io.jeiel85.dockmode.domain.model.WidgetSide
import io.jeiel85.dockmode.standby.draw.LocalPixelShift
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.faces.ClockFaceView
import io.jeiel85.dockmode.standby.faces.titleRes
import io.jeiel85.dockmode.standby.faces.usesAccent
import io.jeiel85.dockmode.standby.widgets.titleRes
import io.jeiel85.dockmode.ui.parts.AccentPicker
import io.jeiel85.dockmode.ui.parts.PillButton
import io.jeiel85.dockmode.ui.parts.Segments
import io.jeiel85.dockmode.ui.parts.titleRes
import io.jeiel85.dockmode.ui.theme.AccentColors
import io.jeiel85.dockmode.ui.theme.Paper
import io.jeiel85.dockmode.ui.theme.PaperDim
import io.jeiel85.dockmode.ui.theme.colors
import io.jeiel85.dockmode.util.keepWords

/** Changes the screen that is visible behind it, live. */
@Composable
internal fun EditorPanel(
    page: StandbyPage,
    face: ClockFace,
    state: StandbyUiState,
    clock: StandbyClock,
    callbacks: StandbyCallbacks,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = state.settings
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier
            .clip(shape)
            .background(Color(0xFC161618))
            .border(1.dp, Color.White.copy(alpha = 0.1f), shape)
            // Taps between the controls must not reach the screen behind and close the panel.
            .pointerInput(Unit) { detectTapGestures {} }
            .testTag("editor_panel"),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 8.dp),
            Arrangement.SpaceBetween,
            Alignment.CenterVertically,
        ) {
            Text(
                stringResource(
                    when (page) {
                        StandbyPage.Widgets -> R.string.page_widgets
                        StandbyPage.Photos -> R.string.page_photos
                        StandbyPage.Clock -> R.string.page_clock
                    },
                ),
                style = MaterialTheme.typography.titleLarge,
                color = Paper,
            )
            IconButton(onClose) {
                Icon(Icons.Rounded.Close, stringResource(R.string.action_close_editor), tint = PaperDim)
            }
        }
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            when (page) {
                StandbyPage.Clock -> FaceGrid(face, state, clock, settings.accent.colors(), callbacks.onFace)
                StandbyPage.Widgets -> {
                    WidgetChoices(R.string.editor_left, WidgetSide.Left, state, callbacks.onToggleWidget)
                    WidgetChoices(R.string.editor_right, WidgetSide.Right, state, callbacks.onToggleWidget)
                }
                StandbyPage.Photos -> PhotoChoices(settings.photos.size, callbacks)
            }
            if (page == StandbyPage.Widgets || (page == StandbyPage.Clock && face.usesAccent)) {
                Section(R.string.editor_color) { AccentPicker(settings.accent, callbacks.onAccent) }
            }
            Section(R.string.editor_night) {
                val modes = NightMode.entries
                Segments(modes, settings.nightMode, { stringResource(it.titleRes()) }, callbacks.onNightMode)
            }
        }
    }
}

@Composable
private fun Section(title: Int, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(title), style = MaterialTheme.typography.labelMedium, color = PaperDim)
        content()
    }
}

@Composable
private fun FaceGrid(
    selected: ClockFace,
    state: StandbyUiState,
    clock: StandbyClock,
    colors: AccentColors,
    onSelect: (ClockFace) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ClockFace.entries.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { face ->
                    FaceThumb(face, face == selected, state, clock, colors, Modifier.weight(1f)) { onSelect(face) }
                }
            }
        }
    }
}

@Composable
private fun FaceThumb(
    face: ClockFace,
    selected: Boolean,
    state: StandbyUiState,
    clock: StandbyClock,
    colors: AccentColors,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier.clip(shape).selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1.9f)
                .clip(shape)
                // A picture of the face; its name below is enough to choose it by.
                .clearAndSetSemantics {}
                .border(if (selected) 2.dp else 1.dp, if (selected) Paper else Color.White.copy(alpha = 0.14f), shape),
        ) {
            // Small enough that the burn-in movement would push the picture out of its frame.
            CompositionLocalProvider(LocalPixelShift provides { IntOffset.Zero }) {
                ClockFaceView(face, clock, colors, state)
            }
        }
        Text(
            stringResource(face.titleRes()),
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Paper else PaperDim,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WidgetChoices(
    title: Int,
    side: WidgetSide,
    state: StandbyUiState,
    onToggle: (WidgetSide, WidgetKind) -> Unit,
) {
    val chosen = state.settings.widgets(side)
    Section(title) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            WidgetKind.entries.forEach { kind ->
                val on = kind in chosen
                // The last widget stays, so a side is never empty.
                val locked = on && chosen.size == 1
                Box(
                    Modifier
                        .heightIn(min = 40.dp)
                        .clip(CircleShape)
                        .background(if (on) Paper else Color.White.copy(alpha = 0.08f))
                        .toggleable(on, enabled = !locked, role = Role.Checkbox) { onToggle(side, kind) }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stringResource(kind.titleRes()),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (on) Color.Black else PaperDim,
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoChoices(count: Int, callbacks: StandbyCallbacks) {
    val pick = callbacks.onPickPhotos
    Text(
        when {
            pick == null -> stringResource(R.string.photos_empty_body_saver).keepWords()
            count == 0 -> stringResource(R.string.photos_empty_body).keepWords()
            else -> pluralStringResource(R.plurals.photos_count, count, count)
        },
        style = MaterialTheme.typography.bodyMedium,
        color = PaperDim,
    )
    if (pick != null) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val label = if (count == 0) R.string.photos_pick else R.string.photos_add
            PillButton(stringResource(label), pick, primary = true)
            if (count > 0) PillButton(stringResource(R.string.photos_clear), { callbacks.onClearPhotos?.invoke() })
        }
    }
}
