package io.jeiel85.dockmode.data.calendar

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import io.jeiel85.dockmode.domain.model.CalendarEventSummary
import io.jeiel85.dockmode.util.CalendarFilters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone

class CalendarRepository(private val context: Context) {
    fun hasReadPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR,
        ) == PackageManager.PERMISSION_GRANTED

    suspend fun loadTodayEvents(nowMillis: Long = System.currentTimeMillis()): Result<List<CalendarEventSummary>> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (!hasReadPermission()) {
                    return@runCatching emptyList()
                }
                val (start, end) = todayRangeMillis(nowMillis)
                queryEvents(start, end, nowMillis)
            }
        }

    private fun queryEvents(rangeStart: Long, rangeEnd: Long, nowMillis: Long): List<CalendarEventSummary> {
        // Instances expands recurring events (RRULE) into concrete occurrences and only returns
        // occurrences overlapping the requested window. The window is widened by one day on both
        // sides because all-day instances are stored as UTC midnight bounds; the exact local-day
        // match is applied afterwards by CalendarFilters.occursOnLocalDay.
        val uri = CalendarContract.Instances.CONTENT_URI.buildUpon().also {
            ContentUris.appendId(it, rangeStart - DAY_MILLIS)
            ContentUris.appendId(it, rangeEnd + DAY_MILLIS)
        }.build()
        val projection = arrayOf(
            CalendarContract.Instances._ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY,
        )
        val sort = "${CalendarContract.Instances.BEGIN} ASC"
        val events = context.contentResolver.query(
            uri,
            projection,
            null,
            null,
            sort,
        )?.use(::mapCursor).orEmpty()
        return events.filter { CalendarFilters.occursOnLocalDay(it, nowMillis) }
    }

    private fun mapCursor(cursor: Cursor): List<CalendarEventSummary> {
        val idIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances._ID)
        val titleIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.TITLE)
        val startIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.BEGIN)
        val endIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.END)
        val allDayIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.ALL_DAY)

        val results = mutableListOf<CalendarEventSummary>()
        while (cursor.moveToNext()) {
            val start = cursor.getLong(startIndex)
            val rawEnd = if (cursor.isNull(endIndex)) 0L else cursor.getLong(endIndex)
            val end = if (rawEnd > 0L) rawEnd else start
            results += CalendarEventSummary(
                id = cursor.getLong(idIndex),
                title = cursor.getString(titleIndex).orEmpty(),
                startsAtMillis = start,
                endsAtMillis = end,
                allDay = cursor.getInt(allDayIndex) == 1,
            )
        }
        return results
    }

    companion object {
        private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

        internal fun todayRangeMillis(
            nowMillis: Long,
            timeZone: TimeZone = TimeZone.getDefault(),
        ): Pair<Long, Long> {
            val calendar = Calendar.getInstance(timeZone)
            calendar.timeInMillis = nowMillis
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val start = calendar.timeInMillis
            calendar.add(Calendar.DAY_OF_MONTH, 1)
            val end = calendar.timeInMillis
            return start to end
        }
    }
}
