package com.example.data

import androidx.annotation.DrawableRes
import com.example.R
import org.json.JSONArray
import org.json.JSONObject

enum class ScanMode(val id: String, val labelAr: String, val hintAr: String) {
    OBJECT("OBJECT", "تعرّف ذكي", "وجّه الكاميرا نحو أي شيء، نبات، معلم أو منتج"),
    OCR("OCR", "قراءة نص OCR", "صوّر أي لافتة، كتاب، قائمة أو مستند لاستخراجه وشرحه")
}

enum class DiscoveryCategory(val id: String, val labelAr: String) {
    ALL("ALL", "الكل"),
    LANDMARK("LANDMARK", "معالم"),
    HISTORY("HISTORY", "تاريخ"),
    NATURE("NATURE", "نباتات"),
    ART("ART", "فنون"),
    OCR("OCR", "نصوص"),
    SCIENCE("SCIENCE", "علوم وتقنية"),
    FOOD("FOOD", "أطعمة");

    companion object {
        fun fromId(id: String): DiscoveryCategory =
            entries.firstOrNull { it.id == id } ?: SCIENCE
    }
}

enum class AppThemeMode(val id: String, val labelAr: String) {
    SYSTEM("SYSTEM", "تلقائي"),
    LIGHT("LIGHT", "فاتح"),
    DARK("DARK", "داكن");

    companion object {
        fun fromId(id: String): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class OcrTargetLanguage(val code: String, val labelAr: String) {
    AR("ar", "العربية"),
    EN("en", "الإنجليزية"),
    FR("fr", "الفرنسية");

    companion object {
        fun fromCode(code: String): OcrTargetLanguage =
            entries.firstOrNull { it.code == code } ?: AR
    }
}

data class ReferenceLink(
    val title: String,
    val url: String,
    val sourceName: String
)

data class TrendingTopic(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: DiscoveryCategory,
    @DrawableRes val imageRes: Int,
    val scanMode: ScanMode = ScanMode.OBJECT
)

data class UserSettings(
    val displayName: String = "مستكشف اعرف",
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val ocrTargetLanguage: OcrTargetLanguage = OcrTargetLanguage.AR,
    val autoSaveScans: Boolean = true,
    val showConfidenceWarnings: Boolean = true
)

sealed interface AppTab {
    data object Home : AppTab
    data object History : AppTab
    data object Camera : AppTab
    data object Favorites : AppTab
    data object Settings : AppTab
}

sealed interface OverlayScreen {
    data class Result(val discoveryId: Long) : OverlayScreen
    data class AssistantChat(val discoveryId: Long) : OverlayScreen
}

sealed interface AnalysisState {
    data object Idle : AnalysisState
    data class Analyzing(val mode: ScanMode, val imageUri: String?) : AnalysisState
    data class Error(val message: String) : AnalysisState
}

object JsonListCodec {
    fun encodeStrings(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }

    fun decodeStrings(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    fun encodeReferences(items: List<ReferenceLink>): String {
        val arr = JSONArray()
        items.forEach { link ->
            val obj = JSONObject()
                .put("title", link.title)
                .put("url", link.url)
                .put("sourceName", link.sourceName)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decodeReferences(raw: String): List<ReferenceLink> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { index ->
                val obj = arr.optJSONObject(index) ?: return@mapNotNull null
                val title = obj.optString("title")
                val url = obj.optString("url")
                val source = obj.optString("sourceName")
                if (url.isBlank()) null else ReferenceLink(title, url, source)
            }
        }.getOrDefault(emptyList())
    }
}

fun resolveBundledDrawable(imageRef: String?): Int? {
    return when (imageRef) {
        "drawable://img_sample_petra" -> R.drawable.img_sample_petra
        "drawable://img_sample_astrolabe" -> R.drawable.img_sample_astrolabe
        "drawable://img_sample_lotus" -> R.drawable.img_sample_lotus
        "drawable://img_hero_discover" -> R.drawable.img_hero_discover
        else -> null
    }
}
