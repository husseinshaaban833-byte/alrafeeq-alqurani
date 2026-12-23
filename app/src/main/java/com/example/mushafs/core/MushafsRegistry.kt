package com.example.mushafs.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.mushafs.lazuli569.Lazuli569MushafPlugin
import com.example.mushafs.madaniimages.MadaniImagesMushafPlugin
import com.example.mushafs.tajweed.TajweedMushafPlugin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

private val Context.mushafsRegistryStore: DataStore<Preferences> by preferencesDataStore(
    name = "mushafs_registry_prefs"
)

/**
 * Modular Mushaf Registry.
 * Holds the built-in 604-page Madinah Mushaf metadata (read-only descriptor) plus
 * any modular MushafPlugin instances. Removing a plugin entry detaches that Mushaf cleanly.
 */
object MushafsRegistry {

    const val BUILTIN_MADINAH_ID = "madinah_text_604"

    val builtinDefinition = MushafDefinition(
        id = BUILTIN_MADINAH_ID,
        arabicTitle = "مصحف المدينة المنورة (النص التفاعلي)",
        shortArabicTitle = "مصحف المدينة ٦٠٤",
        englishTitle = "Madinah Mushaf (Interactive Text)",
        description = "المصحف التفاعلي بـ ٦٠٤ صفحات مع تلوين التجويد، التفسير الميسر والجلالين والوسيط، والتدبر الذكي.",
        totalPages = 604,
        riwayah = "حفص عن عاصم",
        scriptLabel = "نص عثماني تفاعلي (٦٠٤ صفحة)",
        sourceType = MushafSourceType.BUILTIN_TEXT,
        isRemovable = false,
        accentColorHex = 0xFF0E6B54L,
        secondaryColorHex = 0xFFC9A961L,
        badgeText = "٦٠٤ صفحة • نص تفاعلي وتفسير"
    )

    // Single modular registration point: remove a plugin entry to detach its Mushaf cleanly.
    val plugins: List<MushafPlugin> = listOf(
        TajweedMushafPlugin,
        Lazuli569MushafPlugin,
        MadaniImagesMushafPlugin
    )

    val allDefinitions: List<MushafDefinition>
        get() = listOf(builtinDefinition) + plugins.map { it.definition }

    fun findPlugin(mushafId: String): MushafPlugin? =
        plugins.firstOrNull { it.definition.id == mushafId }

    fun findDefinition(mushafId: String): MushafDefinition =
        allDefinitions.firstOrNull { it.id == mushafId } ?: builtinDefinition

    private val KEY_ACTIVE_MUSHAF_ID = stringPreferencesKey("active_mushaf_id")

    fun observeActiveMushafId(context: Context): Flow<String> =
        context.mushafsRegistryStore.data.map { prefs ->
            val saved = prefs[KEY_ACTIVE_MUSHAF_ID] ?: BUILTIN_MADINAH_ID
            if (allDefinitions.any { it.id == saved }) saved else BUILTIN_MADINAH_ID
        }

    suspend fun setActiveMushafId(context: Context, mushafId: String) {
        val valid = allDefinitions.firstOrNull { it.id == mushafId }?.id ?: BUILTIN_MADINAH_ID
        context.mushafsRegistryStore.edit { prefs ->
            prefs[KEY_ACTIVE_MUSHAF_ID] = valid
        }
    }

    fun observeAllPluginBookmarks(context: Context): Flow<List<MushafBookmarkEntry>> {
        if (plugins.isEmpty()) return flowOf(emptyList())
        return combine(plugins.map { it.observeBookmarks(context) }) { lists ->
            lists.flatMap { it }.sortedByDescending { it.updatedAtMillis }
        }
    }

    fun observeAllPluginPositions(context: Context): Flow<Map<String, MushafReadingPosition?>> {
        if (plugins.isEmpty()) return flowOf(emptyMap())
        return combine(
            plugins.map { plugin ->
                plugin.observeLastPosition(context).map { pos -> plugin.definition.id to pos }
            }
        ) { pairs ->
            pairs.toMap()
        }
    }
}
