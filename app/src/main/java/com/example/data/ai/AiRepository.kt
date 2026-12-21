package com.example.data.ai

import com.example.data.DiscoveryCategory
import com.example.data.OcrTargetLanguage
import com.example.data.ReferenceLink
import com.example.data.ScanMode
import com.example.data.local.ChatMessageEntity
import com.example.data.local.DiscoveryEntity

data class DiscoveryAnalysisPayload(
    val title: String,
    val englishName: String,
    val category: DiscoveryCategory,
    val scanMode: ScanMode,
    val summary: String,
    val historyText: String,
    val usesText: String,
    val characteristics: List<String>,
    val funFacts: List<String>,
    val extractedText: String,
    val translatedText: String,
    val ocrNotes: String,
    val confidencePercent: Int,
    val confidenceLabel: String,
    val uncertaintyNote: String,
    val references: List<ReferenceLink>,
    val suggestedQuestions: List<String>,
    val isSampleResponse: Boolean
)

/**
 * Single AI gateway interface for all visual discovery, OCR, and follow-up assistant operations.
 * Backed by [PlaceholderAiRepository] while Firebase AI Logic is disabled.
 */
interface AiRepository {
    val isLiveAiEnabled: Boolean

    suspend fun analyzeImage(
        imageRef: String,
        mode: ScanMode,
        targetLanguage: OcrTargetLanguage
    ): Result<DiscoveryAnalysisPayload>

    suspend fun askFollowUp(
        discovery: DiscoveryEntity,
        history: List<ChatMessageEntity>,
        question: String
    ): Result<String>
}
