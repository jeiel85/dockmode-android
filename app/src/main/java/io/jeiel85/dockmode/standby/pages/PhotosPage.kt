package io.jeiel85.dockmode.standby.pages

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import coil.compose.AsyncImage
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.standby.draw.RollingDigits
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.draw.currentLocale
import io.jeiel85.dockmode.standby.draw.displayText
import io.jeiel85.dockmode.standby.draw.pixelShift
import io.jeiel85.dockmode.standby.draw.rememberDigitGlyphs
import io.jeiel85.dockmode.standby.draw.rememberMinute
import io.jeiel85.dockmode.standby.draw.rememberMinuteTime
import io.jeiel85.dockmode.standby.draw.spokenTime
import io.jeiel85.dockmode.ui.theme.AccentColors
import io.jeiel85.dockmode.ui.theme.Ink
import io.jeiel85.dockmode.ui.theme.Paper
import io.jeiel85.dockmode.ui.theme.PaperDim
import io.jeiel85.dockmode.util.Formatters
import io.jeiel85.dockmode.util.keepWords
import kotlinx.coroutines.delay

private const val PHOTO_MILLIS = 30_000
private const val FADE_MILLIS = 1_800

@Composable
internal fun PhotosPage(photos: List<String>, clock: StandbyClock, colors: AccentColors, onPick: (() -> Unit)?) {
    // Photos that were deleted since they were picked are skipped.
    var broken by remember(photos) { mutableStateOf(emptySet<String>()) }
    val usable = remember(photos, broken) { (photos - broken).shuffled() }
    Box(Modifier.fillMaxSize().background(Ink)) {
        if (usable.isEmpty()) {
            NoPhotos(allBroken = photos.isNotEmpty(), colors, onPick)
        } else {
            Slideshow(usable) { broken = broken + it }
            PhotoClock(clock)
        }
    }
}

@Composable
private fun Slideshow(photos: List<String>, onBroken: (String) -> Unit) {
    var index by remember { mutableIntStateOf(0) }
    LaunchedEffect(photos) {
        while (true) {
            delay(PHOTO_MILLIS.toLong())
            index++
        }
    }
    val shown = photos[index % photos.size] to index
    Crossfade(shown, animationSpec = tween(FADE_MILLIS), label = "photo") { (photo, turn) ->
        val zoom = remember { Animatable(0f) }
        LaunchedEffect(Unit) { zoom.animateTo(1f, tween(PHOTO_MILLIS + FADE_MILLIS, easing = LinearEasing)) }
        AsyncImage(
            model = photo,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            onError = { onBroken(photo) },
            modifier = Modifier.fillMaxSize().clipToBounds().graphicsLayer {
                // A slow push in, then a slow pull back on the next photo.
                val t = if (turn % 2 == 0) zoom.value else 1f - zoom.value
                val scale = 1f + 0.09f * t
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(if (turn % 3 == 0) 0.3f else 0.7f, 0.4f)
            },
        )
    }
}

@Composable
private fun PhotoClock(clock: StandbyClock) {
    val time by clock.rememberMinuteTime()
    val minute by clock.rememberMinute()
    val glyphs = rememberDigitGlyphs(R.font.outfit_bold)
    BoxWithConstraints(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                0f to Color.Transparent,
                0.45f to Color.Transparent,
                1f to Color.Black.copy(alpha = 0.62f),
            ),
        ),
    ) {
        val unit = min(maxWidth, maxHeight)
        Column(
            Modifier.align(Alignment.BottomStart).pixelShift().padding(unit * 0.09f),
            verticalArrangement = Arrangement.spacedBy(unit * 0.035f),
        ) {
            Text(
                Formatters.formatDate(minute, currentLocale()),
                style = displayText(unit * 0.052f),
                color = Color.White,
            )
            RollingDigits(
                text = time.digits(clock.is24Hour),
                glyphs = glyphs,
                brush = { SolidColor(Color.White) },
                align = 0f,
                modifier = Modifier.width(unit * 0.7f).height(unit * 0.17f).spokenTime(clock),
            )
        }
    }
}

@Composable
private fun NoPhotos(allBroken: Boolean, colors: AccentColors, onPick: (() -> Unit)?) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(if (allBroken) R.string.photos_gone_title else R.string.photos_empty_title),
            style = MaterialTheme.typography.headlineMedium,
            color = Paper,
        )
        Text(
            stringResource(if (onPick == null) R.string.photos_empty_body_saver else R.string.photos_empty_body)
                .keepWords(),
            style = MaterialTheme.typography.bodyLarge,
            color = PaperDim,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 420.dp),
        )
        if (onPick != null) {
            Text(
                stringResource(R.string.photos_pick),
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .clip(CircleShape)
                    .background(colors.main)
                    .clickable(onClick = onPick)
                    .padding(horizontal = 28.dp, vertical = 14.dp),
            )
        }
    }
}
