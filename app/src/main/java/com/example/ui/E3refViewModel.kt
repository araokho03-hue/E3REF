package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AnalysisState
import com.example.data.AppTab
import com.example.data.AppThemeMode
import com.example.data.DiscoveryCategory
import com.example.data.DiscoveryRepository
import com.example.data.OcrTargetLanguage
import com.example.data.OverlayScreen
import com.example.data.ScanMode
import com.example.data.TrendingTopic
import com.example.data.UserSettings
import com.example.data.local.ChatMessageEntity
import com.example.data.local.DiscoveryEntity
import com.example.data.local.StarterDiscoveries
import com.example.data.preferences.SettingsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class E3refViewModel(
    private val discoveryRepository: DiscoveryRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val trendingTopics: List<TrendingTopic> = StarterDiscoveries.trendingTopics()

    private val _currentTab = MutableStateFlow<AppTab>(AppTab.Home)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _overlayStack = MutableStateFlow<List<OverlayScreen>>(emptyList())
    val overlayStack: StateFlow<List<OverlayScreen>> = _overlayStack.asStateFlow()

    private val _scanMode = MutableStateFlow(ScanMode.OBJECT)
    val scanMode: StateFlow<ScanMode> = _scanMode.asStateFlow()

    private val _analysisState = MutableStateFlow<AnalysisState>(AnalysisState.Idle)
    val analysisState: StateFlow<AnalysisState> = _analysisState.asStateFlow()

    private val _historyQuery = MutableStateFlow("")
    val historyQuery: StateFlow<String> = _historyQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(DiscoveryCategory.ALL)
    val selectedCategory: StateFlow<DiscoveryCategory> = _selectedCategory.asStateFlow()

    private val _favoritesQuery = MutableStateFlow("")
    val favoritesQuery: StateFlow<String> = _favoritesQuery.asStateFlow()

    private val _transientDiscovery = MutableStateFlow<DiscoveryEntity?>(null)

    private val _isChatSending = MutableStateFlow(false)
    val isChatSending: StateFlow<Boolean> = _isChatSending.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    val isLiveAiEnabled: Boolean = discoveryRepository.aiRepository.isLiveAiEnabled

    val settings: StateFlow<UserSettings> = settingsRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    val allDiscoveries: StateFlow<List<DiscoveryEntity>> = discoveryRepository.allDiscoveries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favoriteDiscoveries: StateFlow<List<DiscoveryEntity>> = discoveryRepository.favoriteDiscoveries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val filteredHistory: StateFlow<List<DiscoveryEntity>> = combine(
        allDiscoveries,
        _historyQuery,
        _selectedCategory
    ) { items, query, category ->
        val trimmed = query.trim().lowercase()
        items.filter { item ->
            val categoryMatch = category == DiscoveryCategory.ALL || item.categoryId == category.id
            val queryMatch = trimmed.isEmpty() ||
                item.title.lowercase().contains(trimmed) ||
                item.englishName.lowercase().contains(trimmed) ||
                item.summary.lowercase().contains(trimmed) ||
                item.extractedText.lowercase().contains(trimmed)
            categoryMatch && queryMatch
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filteredFavorites: StateFlow<List<DiscoveryEntity>> = combine(
        favoriteDiscoveries,
        _favoritesQuery
    ) { items, query ->
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) items else items.filter { item ->
            item.title.lowercase().contains(trimmed) ||
                item.englishName.lowercase().contains(trimmed) ||
                item.summary.lowercase().contains(trimmed)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val activeOverlayDiscoveryId: StateFlow<Long?> = _overlayStack
        .combine(_transientDiscovery) { stack, transient ->
            when (val top = stack.lastOrNull()) {
                is OverlayScreen.Result -> top.discoveryId
                is OverlayScreen.AssistantChat -> top.discoveryId
                null -> transient?.let { null }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val activeDiscovery: StateFlow<DiscoveryEntity?> = activeOverlayDiscoveryId
        .flatMapLatest { id ->
            when {
                id == null -> flowOf(null)
                id < 0L -> combine(_transientDiscovery) { it.firstOrNull() }
                else -> discoveryRepository.observeDiscovery(id)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val activeChatMessages: StateFlow<List<ChatMessageEntity>> = activeOverlayDiscoveryId
        .flatMapLatest { id ->
            if (id != null && id > 0L) discoveryRepository.observeChat(id)
            else flowOf(emptyList())
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            discoveryRepository.seedStarterDataIfEmpty()
        }
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun openCamera(mode: ScanMode = ScanMode.OBJECT) {
        _scanMode.value = mode
        _overlayStack.value = emptyList()
        _currentTab.value = AppTab.Camera
    }

    fun setScanMode(mode: ScanMode) {
        _scanMode.value = mode
    }

    fun openDiscovery(id: Long) {
        _overlayStack.value = listOf(OverlayScreen.Result(id))
    }

    fun openTrendingTopic(topic: TrendingTopic) {
        if (topic.scanMode == ScanMode.OCR) {
            val match = allDiscoveries.value.firstOrNull { it.scanModeId == ScanMode.OCR.id }
            if (match != null) {
                openDiscovery(match.id)
            } else {
                openCamera(ScanMode.OCR)
            }
            return
        }
        val match = allDiscoveries.value.firstOrNull {
            it.categoryId == topic.category.id || it.title.contains(topic.title.substringBefore(" "))
        }
        if (match != null) {
            openDiscovery(match.id)
        } else {
            openCamera(topic.scanMode)
        }
    }

    fun openAssistantChat(discovery: DiscoveryEntity) {
        viewModelScope.launch {
            val targetId = if (discovery.id < 0L) {
                val persistedId = discoveryRepository.saveDiscovery(discovery)
                val persisted = discovery.copy(id = persistedId)
                _transientDiscovery.value = null
                _overlayStack.value = listOf(
                    OverlayScreen.Result(persistedId),
                    OverlayScreen.AssistantChat(persistedId)
                )
                persistedId
            } else {
                _overlayStack.value = _overlayStack.value + OverlayScreen.AssistantChat(discovery.id)
                discovery.id
            }
            if (targetId < 0L) {
                _toastMessage.emit("تعذّر فتح المساعد لهذا العنصر")
            }
        }
    }

    fun popOverlay() {
        val stack = _overlayStack.value
        if (stack.isNotEmpty()) {
            _overlayStack.value = stack.dropLast(1)
        }
    }

    fun clearOverlays() {
        _overlayStack.value = emptyList()
    }

    fun createCaptureOutputFile(): File = discoveryRepository.createCaptureOutputFile()

    fun analyzeGalleryImage(uri: Uri, mode: ScanMode = _scanMode.value) {
        viewModelScope.launch {
            _analysisState.value = AnalysisState.Analyzing(mode, uri.toString())
            val persisted = discoveryRepository.persistGalleryImage(uri)
            val imageRef = persisted.getOrElse { err ->
                _analysisState.value = AnalysisState.Error(
                    err.localizedMessage ?: "تعذّر تحميل الصورة من المعرض"
                )
                return@launch
            }
            runAnalysis(imageRef, mode)
        }
    }

    fun analyzeCapturedFile(file: File, mode: ScanMode = _scanMode.value) {
        viewModelScope.launch {
            val ref = Uri.fromFile(file).toString()
            _analysisState.value = AnalysisState.Analyzing(mode, ref)
            runAnalysis(ref, mode)
        }
    }

    fun analyzeSampleFrame(mode: ScanMode = _scanMode.value) {
        viewModelScope.launch {
            val sampleRef = if (mode == ScanMode.OCR) {
                "drawable://img_hero_discover"
            } else {
                "drawable://img_sample_astrolabe"
            }
            _analysisState.value = AnalysisState.Analyzing(mode, sampleRef)
            runAnalysis(sampleRef, mode)
        }
    }

    private suspend fun runAnalysis(imageRef: String, mode: ScanMode) {
        val currentSettings = settings.value
        val result = discoveryRepository.analyzeAndSave(
            imageRef = imageRef,
            mode = mode,
            targetLanguage = currentSettings.ocrTargetLanguage,
            autoSave = currentSettings.autoSaveScans
        )
        result.onSuccess { entity ->
            _analysisState.value = AnalysisState.Idle
            if (entity.id < 0L) {
                _transientDiscovery.value = entity
            } else {
                _transientDiscovery.value = null
            }
            _overlayStack.value = listOf(OverlayScreen.Result(entity.id))
        }.onFailure { err ->
            _analysisState.value = AnalysisState.Error(
                err.localizedMessage ?: "فشل التحليل، يرجى التحقق من الاتصال والمحاولة مجدداً."
            )
        }
    }

    fun dismissAnalysisError() {
        _analysisState.value = AnalysisState.Idle
    }

    fun saveTransientDiscovery(entity: DiscoveryEntity) {
        viewModelScope.launch {
            val savedId = discoveryRepository.saveDiscovery(entity)
            _transientDiscovery.value = null
            _overlayStack.value = listOf(OverlayScreen.Result(savedId))
            _toastMessage.emit("تم حفظ الاكتشاف في السجل")
        }
    }

    fun toggleFavorite(discovery: DiscoveryEntity) {
        viewModelScope.launch {
            if (discovery.id < 0L) {
                val savedId = discoveryRepository.saveDiscovery(discovery.copy(isFavorite = true))
                _transientDiscovery.value = null
                _overlayStack.value = listOf(OverlayScreen.Result(savedId))
                _toastMessage.emit("تم الحفظ وإضافة العنصر إلى المفضلة")
            } else {
                discoveryRepository.toggleFavorite(discovery.id, discovery.isFavorite)
                val msg = if (!discovery.isFavorite) "أُضيف إلى المفضلة" else "أُزيل من المفضلة"
                _toastMessage.emit(msg)
            }
        }
    }

    fun deleteDiscovery(id: Long) {
        viewModelScope.launch {
            discoveryRepository.deleteDiscovery(id)
            if (_overlayStack.value.any { (it is OverlayScreen.Result && it.discoveryId == id) || (it is OverlayScreen.AssistantChat && it.discoveryId == id) }) {
                _overlayStack.value = emptyList()
            }
            _toastMessage.emit("تم حذف الاكتشاف من السجل")
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            discoveryRepository.clearAllHistory()
            _overlayStack.value = emptyList()
            _toastMessage.emit("تم مسح سجل الاكتشافات")
        }
    }

    fun restoreStarterExamples() {
        viewModelScope.launch {
            discoveryRepository.seedStarterDataIfEmpty()
            _toastMessage.emit("تمت استعادة الأمثلة التوضيحية")
        }
    }

    fun sendChatMessage(discovery: DiscoveryEntity, question: String) {
        val cleaned = question.trim()
        if (cleaned.isEmpty() || _isChatSending.value) return
        viewModelScope.launch {
            _isChatSending.value = true
            val result = discoveryRepository.sendChatQuestion(
                discovery = discovery,
                history = activeChatMessages.value,
                question = cleaned
            )
            result.onFailure {
                _toastMessage.emit("تعذّر إرسال السؤال، يرجى المحاولة مرة أخرى")
            }
            _isChatSending.value = false
        }
    }

    fun updateHistoryQuery(query: String) {
        _historyQuery.value = query
    }

    fun selectCategory(category: DiscoveryCategory) {
        _selectedCategory.value = category
    }

    fun updateFavoritesQuery(query: String) {
        _favoritesQuery.value = query
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            settingsRepository.updateDisplayName(name)
            _toastMessage.emit("تم تحديث الاسم الشخصي")
        }
    }

    fun updateThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { settingsRepository.updateThemeMode(mode) }
    }

    fun updateOcrLanguage(language: OcrTargetLanguage) {
        viewModelScope.launch { settingsRepository.updateOcrLanguage(language) }
    }

    fun updateAutoSave(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateAutoSave(enabled) }
    }

    fun updateConfidenceWarnings(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateConfidenceWarnings(enabled) }
    }

    class Factory(
        private val context: Context,
        private val discoveryRepository: DiscoveryRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return E3refViewModel(discoveryRepository, settingsRepository) as T
        }
    }
}
