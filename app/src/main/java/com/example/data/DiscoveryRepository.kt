package com.example.data

import android.content.Context
import android.net.Uri
import com.example.data.ai.AiRepository
import com.example.data.ai.DiscoveryAnalysisPayload
import com.example.data.local.ChatMessageEntity
import com.example.data.local.DiscoveryDao
import com.example.data.local.DiscoveryEntity
import com.example.data.local.StarterDiscoveries
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class DiscoveryRepository(
    private val context: Context,
    private val dao: DiscoveryDao,
    val aiRepository: AiRepository
) {
    val allDiscoveries: Flow<List<DiscoveryEntity>> = dao.observeAll()
    val favoriteDiscoveries: Flow<List<DiscoveryEntity>> = dao.observeFavorites()

    fun observeDiscovery(id: Long): Flow<DiscoveryEntity?> = dao.observeById(id)

    fun observeChat(discoveryId: Long): Flow<List<ChatMessageEntity>> =
        dao.observeChatForDiscovery(discoveryId)

    suspend fun seedStarterDataIfEmpty() {
        withContext(Dispatchers.IO) {
            if (dao.countAll() == 0) {
                dao.insertAll(StarterDiscoveries.initialEntities())
            }
        }
    }

    suspend fun persistGalleryImage(sourceUri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "captures").apply { mkdirs() }
            val destination = File(dir, "e3ref_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destination).use { output ->
                    input.copyTo(output)
                }
            } ?: error("تعذّر قراءة الصورة المحددة.")
            Uri.fromFile(destination).toString()
        }
    }

    fun createCaptureOutputFile(): File {
        val dir = File(context.filesDir, "captures").apply { mkdirs() }
        return File(dir, "e3ref_cam_${UUID.randomUUID()}.jpg")
    }

    suspend fun analyzeAndSave(
        imageRef: String,
        mode: ScanMode,
        targetLanguage: OcrTargetLanguage,
        autoSave: Boolean
    ): Result<DiscoveryEntity> {
        val result = aiRepository.analyzeImage(
            imageRef = imageRef,
            mode = mode,
            targetLanguage = targetLanguage
        )
        return result.map { payload ->
            val entity = payload.toEntity(imageRef)
            if (autoSave) {
                val savedId = dao.insert(entity)
                entity.copy(id = savedId)
            } else {
                entity.copy(id = -System.currentTimeMillis())
            }
        }
    }

    suspend fun saveDiscovery(entity: DiscoveryEntity): Long {
        val clean = if (entity.id < 0L) entity.copy(id = 0L) else entity
        return dao.insert(clean)
    }

    suspend fun toggleFavorite(id: Long, current: Boolean) {
        dao.setFavorite(id, !current)
    }

    suspend fun deleteDiscovery(id: Long) {
        dao.deleteById(id)
    }

    suspend fun clearAllHistory() {
        dao.deleteAll()
    }

    suspend fun sendChatQuestion(
        discovery: DiscoveryEntity,
        history: List<ChatMessageEntity>,
        question: String
    ): Result<Unit> {
        val cleaned = question.trim()
        if (cleaned.isEmpty()) return Result.success(Unit)
        dao.insertChatMessage(
            ChatMessageEntity(
                discoveryId = discovery.id,
                isUser = true,
                message = cleaned,
                isSampleResponse = false
            )
        )
        return aiRepository.askFollowUp(discovery, history, cleaned).map { answer ->
            dao.insertChatMessage(
                ChatMessageEntity(
                    discoveryId = discovery.id,
                    isUser = false,
                    message = answer,
                    isSampleResponse = !aiRepository.isLiveAiEnabled
                )
            )
        }
    }

    private fun DiscoveryAnalysisPayload.toEntity(imageRef: String): DiscoveryEntity {
        return DiscoveryEntity(
            title = title,
            englishName = englishName,
            categoryId = category.id,
            scanModeId = scanMode.id,
            summary = summary,
            historyText = historyText,
            usesText = usesText,
            characteristicsJson = JsonListCodec.encodeStrings(characteristics),
            funFactsJson = JsonListCodec.encodeStrings(funFacts),
            extractedText = extractedText,
            translatedText = translatedText,
            ocrNotes = ocrNotes,
            confidencePercent = confidencePercent,
            confidenceLabel = confidenceLabel,
            uncertaintyNote = uncertaintyNote,
            referencesJson = JsonListCodec.encodeReferences(references),
            suggestedQuestionsJson = JsonListCodec.encodeStrings(suggestedQuestions),
            imageRef = imageRef,
            isFavorite = false,
            isSampleResponse = isSampleResponse,
            createdAt = System.currentTimeMillis()
        )
    }
}
