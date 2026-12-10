package com.nura.calendar.data.occasions

import android.content.Context
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.data.settings.AppLanguage
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap

@Serializable
data class OccasionSourceMetadata(
    val authorityFa: String,
    val authorityEn: String,
    val officialUrl: String,
    val equinox: String = ""
)

@Serializable
data class OccasionEntry(
    val month: Int,
    val day: Int,
    val titleFa: String,
    val titleEn: String,
    val isHoliday: Boolean
) {
    fun localizedTitle(language: AppLanguage): String = when (language) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.ENGLISH -> titleEn.ifBlank { titleFa }
    }
}

@Serializable
data class YearOccasionsFile(
    val schemaVersion: Int,
    val shamsiYear: Int,
    val source: OccasionSourceMetadata,
    val occasions: List<OccasionEntry>
)

class OccasionRepository(
    private val streamOpener: (String) -> InputStream?
) {

    constructor(context: Context) : this(
        streamOpener = { assetPath ->
            runCatching { context.assets.open(assetPath) }.getOrNull()
        }
    )

    private val json = Json { ignoreUnknownKeys = true }
    private val yearCache = ConcurrentHashMap<Int, YearOccasionsFile>()
    private val missingYears = ConcurrentHashMap.newKeySet<Int>()

    val supportedYears: Set<Int> = setOf(1405, 1406)

    fun getYearFile(shamsiYear: Int): YearOccasionsFile? {
        yearCache[shamsiYear]?.let { return it }
        if (shamsiYear in missingYears) return null

        val path = "occasions/$shamsiYear.json"
        val stream = streamOpener(path)
        if (stream == null) {
            missingYears.add(shamsiYear)
            return null
        }
        val parsed = stream.bufferedReader(Charsets.UTF_8).use { reader ->
            json.decodeFromString<YearOccasionsFile>(reader.readText())
        }
        yearCache[shamsiYear] = parsed
        return parsed
    }

    fun isYearVerified(shamsiYear: Int): Boolean = getYearFile(shamsiYear) != null

    fun getOccasionsForDate(date: ShamsiDate): List<OccasionEntry> {
        val file = getYearFile(date.year) ?: return emptyList()
        return file.occasions.filter { it.month == date.month && it.day == date.day }
    }

    fun isOfficialHoliday(date: ShamsiDate): Boolean =
        getOccasionsForDate(date).any { it.isHoliday }

    fun getHolidayDaysInMonth(shamsiYear: Int, shamsiMonth: Int): Set<Int> {
        val file = getYearFile(shamsiYear) ?: return emptySet()
        return file.occasions
            .asSequence()
            .filter { it.month == shamsiMonth && it.isHoliday }
            .map { it.day }
            .toSet()
    }
}
