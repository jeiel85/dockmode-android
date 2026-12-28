package io.jeiel85.dockmode.permission

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import io.jeiel85.dockmode.R

private const val TAG = "SystemRequests"
private const val NO_DIALOG_MILLIS = 400L
private const val MAX_PICK = 50
private const val MAX_PHOTOS = 200

class CalendarRequest(val request: () -> Unit)

/**
 * Asks for calendar access. When the system no longer shows the dialog (denied twice), it answers at once;
 * the app settings open then, so the button always does something.
 */
@Composable
fun rememberCalendarRequest(onChanged: () -> Unit): CalendarRequest {
    val context = LocalContext.current
    val changed = rememberUpdatedState(onChanged)
    var askedAt by remember { mutableLongStateOf(0L) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val answeredAtOnce = SystemClock.elapsedRealtime() - askedAt < NO_DIALOG_MILLIS
        if (!granted && answeredAtOnce) openAppSettings(context)
        changed.value()
    }
    return CalendarRequest {
        askedAt = SystemClock.elapsedRealtime()
        launcher.launch(Manifest.permission.READ_CALENDAR)
    }
}

class PhotoPicker(val pick: () -> Unit, val clear: () -> Unit)

/**
 * The system photo picker: the app only ever sees the photos that were picked and needs no storage permission.
 * Access to each photo is kept across restarts.
 */
@Composable
fun rememberPhotoPicker(photos: List<String>, onChange: (List<String>) -> Unit): PhotoPicker {
    val context = LocalContext.current
    val current = rememberUpdatedState(photos)
    val contract = ActivityResultContracts.PickMultipleVisualMedia(MAX_PICK)
    val launcher = rememberLauncherForActivityResult(contract) { picked ->
        val kept = picked.filter { uri -> context.keepAccess(uri) }.map(Uri::toString)
        if (kept.isNotEmpty()) {
            val all = (current.value + kept).distinct()
            all.dropLast(MAX_PHOTOS).forEach { context.releaseAccess(it) }
            onChange(all.takeLast(MAX_PHOTOS))
        } else if (picked.isNotEmpty()) {
            Toast.makeText(context, R.string.photos_pick_failed, Toast.LENGTH_SHORT).show()
        }
    }
    return PhotoPicker(
        pick = {
            try {
                launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            } catch (error: ActivityNotFoundException) {
                Log.w(TAG, "No photo picker on this device", error)
                Toast.makeText(context, R.string.photos_pick_failed, Toast.LENGTH_SHORT).show()
            }
        },
        clear = {
            current.value.forEach { context.releaseAccess(it) }
            onChange(emptyList())
        },
    )
}

private fun Context.keepAccess(uri: Uri): Boolean = try {
    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
    true
} catch (error: SecurityException) {
    Log.w(TAG, "Photo access cannot be kept", error)
    false
}

private fun Context.releaseAccess(uri: String) {
    try {
        contentResolver.releasePersistableUriPermission(Uri.parse(uri), Intent.FLAG_GRANT_READ_URI_PERMISSION)
    } catch (error: SecurityException) {
        // Already gone, for example because the photo was deleted.
        Log.i(TAG, "Photo access was already released", error)
    }
}

fun openAppSettings(context: Context) {
    context.startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
}

fun openScreenSaverSettings(context: Context) {
    try {
        context.startActivity(Intent(Settings.ACTION_DREAM_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (error: ActivityNotFoundException) {
        Log.w(TAG, "No screen saver settings on this device", error)
        Toast.makeText(context, R.string.auto_start_unavailable, Toast.LENGTH_LONG).show()
    }
}
