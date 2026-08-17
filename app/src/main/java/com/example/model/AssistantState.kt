package com.example.model

enum class AvatarGestureState {
    IDLE,        // Calm breathing, friendly gaze, gentle floating
    LISTENING,   // Pulsing soundwaves, attentive nod, listening glow
    THINKING,    // Hand on chin gesture, spinning holographic badge, calculating
    SPEAKING,    // Lip-sync speech oscillation, animated open-palm hand gesture
    CELEBRATING  // Thumbs up, cheerful namaste hand gesture for successful complaint
}

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: MessageSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val structuredComplaintDraft: StructuredComplaintDraft? = null
)

enum class MessageSender {
    USER,
    ASSISTANT
}

data class StructuredComplaintDraft(
    val categoryId: String,
    val title: String,
    val description: String,
    val zoneNumber: Int,
    val wardName: String,
    val address: String,
    val urgency: ComplaintUrgency,
    val slaHours: Int
)
