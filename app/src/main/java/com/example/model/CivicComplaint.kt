package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ComplaintStatus(val displayName: String, val stepIndex: Int, val colorHex: Long) {
    SUBMITTED("Submitted", 0, 0xFF3B82F6),
    OFFICER_ASSIGNED("Officer Assigned", 1, 0xFF8B5CF6),
    IN_PROGRESS("In Progress", 2, 0xFFF59E0B),
    RESOLVED("Resolved", 3, 0xFF10B981)
}

enum class ComplaintUrgency(val title: String, val badgeColorHex: Long) {
    HIGH("High Priority", 0xFFEF4444),
    MEDIUM("Medium Priority", 0xFFF59E0B),
    LOW("Standard", 0xFF10B981)
}

@Entity(tableName = "civic_complaints")
data class CivicComplaint(
    @PrimaryKey val id: String, // e.g. NMC-2026-WZ-1049
    val title: String,
    val description: String,
    val categoryId: String, // e.g. ROADS, GARBAGE
    val department: String,
    val zoneNumber: Int,
    val zoneName: String,
    val wardName: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val urgency: ComplaintUrgency = ComplaintUrgency.MEDIUM,
    val status: ComplaintStatus = ComplaintStatus.SUBMITTED,
    val assignedOfficer: String = "Er. Deshmukh (NMC Junior Engineer)",
    val officerPhone: String = "0712-2567035",
    val slaHoursTotal: Int = 48,
    val createdAt: Long = System.currentTimeMillis(),
    val estimatedResolutionTime: Long = System.currentTimeMillis() + (48 * 3600 * 1000L),
    val upvotes: Int = 0,
    val isUpvotedByMe: Boolean = false,
    val photoUri: String? = null,
    val resolutionProofUri: String? = null,
    val resolutionRemarks: String? = null,
    val citizenName: String = "Citizen of Nagpur",
    val citizenContact: String = "+91 98230 XXXXX",
    val audioNoteDurationSec: Int = 0,
    val statusUpdates: String = "Grievance lodged in NMC Portal"
)
