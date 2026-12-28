package io.jeiel85.dockmode.standby

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.domain.model.BatteryStatus
import io.jeiel85.dockmode.domain.model.ChargingState
import io.jeiel85.dockmode.domain.model.StandbyPage
import io.jeiel85.dockmode.standby.draw.BatteryGlyph
import io.jeiel85.dockmode.ui.theme.Good
import io.jeiel85.dockmode.ui.theme.Paper
import io.jeiel85.dockmode.ui.theme.PaperDim
import kotlinx.coroutines.delay

private val Glass = Color(0xFA1B1B1E)
private val GlassEdge = Color(0x1FFFFFFF)

@Composable
internal fun ControlBar(
    page: StandbyPage,
    onPage: (StandbyPage) -> Unit,
    onEdit: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .clip(CircleShape)
            .background(Glass)
            .border(1.dp, GlassEdge, CircleShape)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PageButton(Icons.Rounded.Widgets, R.string.page_widgets, StandbyPage.Widgets, page, onPage)
        PageButton(Icons.Rounded.Image, R.string.page_photos, StandbyPage.Photos, page, onPage)
        PageButton(Icons.Rounded.Schedule, R.string.page_clock, StandbyPage.Clock, page, onPage)
        Box(Modifier.padding(horizontal = 6.dp).size(1.dp, 24.dp).background(GlassEdge))
        BarButton(Icons.Rounded.Tune, stringResource(R.string.action_edit), false, onEdit)
        BarButton(
            Icons.Rounded.Close,
            stringResource(R.string.action_close_standby),
            false,
            onExit,
            Modifier.testTag("standby_close"),
        )
    }
}

@Composable
private fun PageButton(
    icon: ImageVector,
    @StringRes label: Int,
    target: StandbyPage,
    current: StandbyPage,
    onPage: (StandbyPage) -> Unit,
) = BarButton(icon, stringResource(label), target == current, { onPage(target) })

@Composable
private fun BarButton(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (selected) Paper else Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, label, Modifier.size(22.dp), tint = if (selected) Color.Black else PaperDim)
    }
}

/** Short confirmation when the charger is connected while the screen is on. */
@Composable
internal fun ChargeToast(battery: BatteryStatus, modifier: Modifier = Modifier) {
    val level = battery.levelPercent
    val charging = battery.chargingState == ChargingState.Charging
    var wasCharging by remember { mutableStateOf(charging) }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(charging) {
        if (charging && !wasCharging) {
            visible = true
            wasCharging = true
            delay(3_200L)
        }
        wasCharging = charging
        visible = false
    }
    AnimatedVisibility(
        visible = visible && level != null,
        modifier = modifier,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
    ) {
        Row(
            Modifier
                .padding(top = 20.dp)
                .clip(CircleShape)
                .background(Glass)
                .border(1.dp, GlassEdge, CircleShape)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BatteryGlyph(level ?: 0, charging = true, color = Good, height = 15.dp)
            Text(
                stringResource(R.string.charge_toast, level ?: 0),
                style = MaterialTheme.typography.titleSmall,
                color = Paper,
            )
        }
    }
}
