package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.CivicTriageService
import com.example.ai.TtsSpeechManager
import com.example.data.AppDatabase
import com.example.data.ComplaintRepository
import com.example.model.AppLanguage
import com.example.model.AvatarGestureState
import com.example.model.ChatMessage
import com.example.model.CivicCategoryType
import com.example.model.CivicComplaint
import com.example.model.ComplaintStatus
import com.example.model.ComplaintUrgency
import com.example.model.LocalizedStrings
import com.example.model.MessageSender
import com.example.model.NagpurZoneInfo
import com.example.model.NagpurZonesData
import com.example.model.StructuredComplaintDraft
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

data class CivicUiState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val avatarState: AvatarGestureState = AvatarGestureState.IDLE,
    val currentSpeechSnippet: String? = null,
    val isListeningToMic: Boolean = false,
    val selectedCategoryFilter: String? = null,
    val selectedZoneFilter: Int? = null,
    val selectedStatusFilter: ComplaintStatus? = null,
    val searchQuery: String = "",
    val activeDraft: StructuredComplaintDraft? = null,
    val citizenGuardianPoints: Int = 180,
    val lastRegisteredId: String? = null,
    val chatHistory: List<ChatMessage> = emptyList(),
    val isPinDropMode: Boolean = false,
    val currentSelectedLocation: Pair<Double, Double> = NagpurZonesData.nagpurCoordinates,
    val currentSelectedAddress: String = "Zero Mile Stone, Dhantoli Zone, Nagpur",
    val showSuccessDialog: Boolean = false
)

class CivicViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ComplaintRepository
    private val ttsManager: TtsSpeechManager = TtsSpeechManager(application)

    private val _uiState = MutableStateFlow(CivicUiState())
    val uiState: StateFlow<CivicUiState> = _uiState.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = ComplaintRepository(database.complaintDao())

        ttsManager.setSpeechListener { isSpeaking ->
            _uiState.value = _uiState.value.copy(
                avatarState = if (isSpeaking) AvatarGestureState.SPEAKING else AvatarGestureState.IDLE
            )
        }

        // Add initial welcoming message
        val welcomeMsg = ChatMessage(
            sender = MessageSender.ASSISTANT,
            text = LocalizedStrings.get("assistant_greeting", _uiState.value.language)
        )
        _uiState.value = _uiState.value.copy(chatHistory = listOf(welcomeMsg))
    }

    val complaintsList: StateFlow<List<CivicComplaint>> = repository.allComplaints
        .combine(_uiState) { complaints, state ->
            complaints.filter { complaint ->
                val matchesCategory = state.selectedCategoryFilter == null || complaint.categoryId == state.selectedCategoryFilter
                val matchesZone = state.selectedZoneFilter == null || complaint.zoneNumber == state.selectedZoneFilter
                val matchesStatus = state.selectedStatusFilter == null || complaint.status == state.selectedStatusFilter
                val matchesSearch = state.searchQuery.isBlank() ||
                    complaint.title.contains(state.searchQuery, ignoreCase = true) ||
                    complaint.description.contains(state.searchQuery, ignoreCase = true) ||
                    complaint.wardName.contains(state.searchQuery, ignoreCase = true) ||
                    complaint.address.contains(state.searchQuery, ignoreCase = true)
                matchesCategory && matchesZone && matchesStatus && matchesSearch
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allComplaintsRaw: StateFlow<List<CivicComplaint>> = repository.allComplaints
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setLanguage(language: AppLanguage) {
        _uiState.value = _uiState.value.copy(language = language)
        val welcomeText = LocalizedStrings.get("assistant_greeting", language)
        speakText(welcomeText)
    }

    fun speakText(text: String) {
        _uiState.value = _uiState.value.copy(
            currentSpeechSnippet = text,
            avatarState = AvatarGestureState.SPEAKING
        )
        ttsManager.speak(text, _uiState.value.language)
    }

    fun stopSpeaking() {
        ttsManager.stop()
        _uiState.value = _uiState.value.copy(avatarState = AvatarGestureState.IDLE)
    }

    fun startListeningSimulation() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isListeningToMic = true,
                avatarState = AvatarGestureState.LISTENING,
                currentSpeechSnippet = LocalizedStrings.get("assistant_listening", _uiState.value.language)
            )
        }
    }

    fun stopListening() {
        _uiState.value = _uiState.value.copy(
            isListeningToMic = false,
            avatarState = AvatarGestureState.IDLE
        )
    }

    fun processVoiceOrTextInput(input: String) {
        if (input.isBlank()) return

        viewModelScope.launch {
            // 1. Add User Message
            val userMsg = ChatMessage(sender = MessageSender.USER, text = input)
            _uiState.value = _uiState.value.copy(
                chatHistory = _uiState.value.chatHistory + userMsg,
                isListeningToMic = false,
                avatarState = AvatarGestureState.THINKING,
                currentSpeechSnippet = LocalizedStrings.get("assistant_thinking", _uiState.value.language)
            )

            // Simulate AI cognitive processing
            delay(1000)

            // 2. Perform Intelligent Triage
            val triage = CivicTriageService.triageCitizenVoiceInput(input, _uiState.value.language)

            // 3. Update Draft & Assistant response
            val assistantMsg = ChatMessage(
                sender = MessageSender.ASSISTANT,
                text = triage.spokenResponse,
                structuredComplaintDraft = triage.draft
            )

            _uiState.value = _uiState.value.copy(
                chatHistory = _uiState.value.chatHistory + assistantMsg,
                activeDraft = triage.draft,
                currentSpeechSnippet = triage.spokenResponse,
                avatarState = AvatarGestureState.SPEAKING
            )

            // 4. Synthesize voice response
            ttsManager.speak(triage.spokenResponse, _uiState.value.language)
        }
    }

    fun submitDraftGrievance(
        titleOverride: String? = null,
        descOverride: String? = null,
        categoryOverride: String? = null,
        zoneOverride: Int? = null,
        wardOverride: String? = null,
        addressOverride: String? = null,
        urgencyOverride: ComplaintUrgency? = null,
        photoUri: String? = null
    ) {
        val draft = _uiState.value.activeDraft
        val categoryId = categoryOverride ?: draft?.categoryId ?: "ROADS"
        val category = CivicCategoryType.values().firstOrNull { it.id == categoryId } ?: CivicCategoryType.ROADS
        val zoneNum = zoneOverride ?: draft?.zoneNumber ?: 1
        val zone = NagpurZonesData.zones.firstOrNull { it.zoneNumber == zoneNum } ?: NagpurZonesData.zones[0]

        val randId = "NMC-2026-WZ-${Random.nextInt(1050, 9999)}"
        val title = titleOverride ?: draft?.title ?: "${category.titleEn} issue in ${zone.zoneNameEn}"
        val desc = descOverride ?: draft?.description ?: "Reported civic issue requiring NMC intervention."
        val ward = wardOverride ?: draft?.wardName ?: zone.wards.first()
        val address = addressOverride ?: draft?.address ?: "${zone.prominentLandmarks.first()}, $ward, ${zone.zoneNameEn}, Nagpur"
        val urgency = urgencyOverride ?: draft?.urgency ?: ComplaintUrgency.HIGH

        val newComplaint = CivicComplaint(
            id = randId,
            title = title,
            description = desc,
            categoryId = category.id,
            department = category.departmentEn,
            zoneNumber = zone.zoneNumber,
            zoneName = "${zone.zoneNameEn} (Zone ${zone.zoneNumber})",
            wardName = ward,
            address = address,
            latitude = zone.centerLat + (Random.nextDouble(-0.005, 0.005)),
            longitude = zone.centerLng + (Random.nextDouble(-0.005, 0.005)),
            urgency = urgency,
            status = ComplaintStatus.SUBMITTED,
            assignedOfficer = "Er. ${zone.assistantCommissioner.substringAfter("Mr. ").substringAfter("Mrs. ").substringAfter("Shri. ")} (NMC Ward Inspector)",
            officerPhone = zone.contactPhone,
            slaHoursTotal = category.slaHours,
            createdAt = System.currentTimeMillis(),
            estimatedResolutionTime = System.currentTimeMillis() + (category.slaHours * 3600 * 1000L),
            upvotes = 1,
            isUpvotedByMe = true,
            photoUri = photoUri,
            statusUpdates = "Complaint registered via CivicSetu. Assigned to ${category.departmentEn}."
        )

        viewModelScope.launch {
            repository.insertComplaint(newComplaint)

            val successMsg = when (_uiState.value.language) {
                AppLanguage.ENGLISH -> "Thank you! Grievance registered under Token $randId. Assigned to ${category.departmentEn} with ${category.slaHours}h target!"
                AppLanguage.MARATHI -> "धन्यवाद! आपली तक्रार क्रमांक $randId दाखल झाली आहे. ${category.departmentMr} कडे ${category.slaHours} तासांत निवारणासाठी पाठवली आहे!"
                AppLanguage.HINDI -> "धन्यवाद! आपकी शिकायत टोकन $randId के साथ दर्ज हो गई है। ${category.departmentHi} को ${category.slaHours} घंटे के लक्ष्य के साथ सौंपी गई है!"
            }

            _uiState.value = _uiState.value.copy(
                activeDraft = null,
                lastRegisteredId = randId,
                citizenGuardianPoints = _uiState.value.citizenGuardianPoints + 50,
                avatarState = AvatarGestureState.CELEBRATING,
                currentSpeechSnippet = successMsg,
                showSuccessDialog = true
            )

            ttsManager.speak(successMsg, _uiState.value.language)
        }
    }

    fun dismissSuccessDialog() {
        _uiState.value = _uiState.value.copy(showSuccessDialog = false)
    }

    fun toggleUpvote(complaint: CivicComplaint) {
        viewModelScope.launch {
            repository.toggleUpvote(complaint)
            val pointDelta = if (complaint.isUpvotedByMe) -10 else 10
            _uiState.value = _uiState.value.copy(
                citizenGuardianPoints = (_uiState.value.citizenGuardianPoints + pointDelta).coerceAtLeast(0)
            )
        }
    }

    fun setCategoryFilter(categoryId: String?) {
        _uiState.value = _uiState.value.copy(selectedCategoryFilter = categoryId)
    }

    fun setZoneFilter(zoneNumber: Int?) {
        _uiState.value = _uiState.value.copy(selectedZoneFilter = zoneNumber)
    }

    fun setStatusFilter(status: ComplaintStatus?) {
        _uiState.value = _uiState.value.copy(selectedStatusFilter = status)
    }

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun setDroppedLocation(lat: Double, lng: Double, address: String) {
        _uiState.value = _uiState.value.copy(
            currentSelectedLocation = lat to lng,
            currentSelectedAddress = address
        )
    }

    fun togglePinDropMode(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(isPinDropMode = enabled)
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
