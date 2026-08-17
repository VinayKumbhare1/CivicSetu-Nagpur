package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.CivicComplaint
import com.example.model.ComplaintStatus
import com.example.model.LocalizedStrings
import com.example.ui.components.CivicComplaintCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TrackerScreen(
    complaints: List<CivicComplaint>,
    language: AppLanguage,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedStatus: ComplaintStatus?,
    onStatusFilterChange: (ComplaintStatus?) -> Unit,
    onUpvote: (CivicComplaint) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedComplaintForModal by remember { mutableStateOf<CivicComplaint?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("tracker_screen")
    ) {
        // Search & Filter Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Nagpur Civic Wall • Live Grievance Tracking",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search by locality, token ID, or issue...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_tracker_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Status Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedStatus == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { onStatusFilterChange(null) }
                        ) {
                            Text(
                                text = "All Grievances (${complaints.size})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedStatus == null) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    items(ComplaintStatus.values()) { status ->
                        val isSelected = selectedStatus == status
                        val statusLabel = when (status) {
                            ComplaintStatus.SUBMITTED -> LocalizedStrings.get("status_submitted", language)
                            ComplaintStatus.OFFICER_ASSIGNED -> LocalizedStrings.get("status_assigned", language)
                            ComplaintStatus.IN_PROGRESS -> LocalizedStrings.get("status_in_progress", language)
                            ComplaintStatus.RESOLVED -> LocalizedStrings.get("status_resolved", language)
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) Color(status.colorHex) else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { onStatusFilterChange(status) }
                        ) {
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Complaints List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (complaints.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 60.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "No items",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No civic grievances found for this filter.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(complaints) { complaint ->
                    CivicComplaintCard(
                        complaint = complaint,
                        language = language,
                        onUpvoteClick = { onUpvote(complaint) },
                        onCardClick = { selectedComplaintForModal = complaint }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    // Detailed Timeline Modal
    selectedComplaintForModal?.let { complaint ->
        AlertDialog(
            onDismissRequest = { selectedComplaintForModal = null },
            confirmButton = {
                TextButton(onClick = { selectedComplaintForModal = null }) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            },
            title = {
                Column {
                    Text(
                        text = "NMC Grievance Lifecycle",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Token: ${complaint.id}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = complaint.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "📍 ${complaint.address}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Real-time Resolution Progress:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Step 1: Lodged
                    TimelineStepItem(
                        title = "1. Grievance Lodged",
                        detail = "Recorded on NMC Civic Portal by ${complaint.citizenName}",
                        isCompleted = true,
                        isCurrent = complaint.status == ComplaintStatus.SUBMITTED
                    )

                    // Step 2: Assigned
                    TimelineStepItem(
                        title = "2. Assigned to Ward Officer",
                        detail = complaint.assignedOfficer,
                        isCompleted = complaint.status.stepIndex >= 1,
                        isCurrent = complaint.status == ComplaintStatus.OFFICER_ASSIGNED
                    )

                    // Step 3: Work in progress
                    TimelineStepItem(
                        title = "3. Work Crew Dispatched",
                        detail = complaint.statusUpdates,
                        isCompleted = complaint.status.stepIndex >= 2,
                        isCurrent = complaint.status == ComplaintStatus.IN_PROGRESS
                    )

                    // Step 4: Resolved
                    TimelineStepItem(
                        title = "4. Verified & Resolved",
                        detail = complaint.resolutionRemarks ?: "Pending field verification by Junior Engineer",
                        isCompleted = complaint.status == ComplaintStatus.RESOLVED,
                        isCurrent = complaint.status == ComplaintStatus.RESOLVED
                    )
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
fun TimelineStepItem(
    title: String,
    detail: String,
    isCompleted: Boolean,
    isCurrent: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = if (isCompleted) Color(0xFF10B981) else if (isCurrent) Color(0xFFE65100) else Color(0xFFCBD5E1),
            modifier = Modifier.size(20.dp)
        ) {
            Icon(
                imageVector = if (isCompleted) Icons.Default.Check else Icons.Default.AccessTime,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.padding(3.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (isCurrent || isCompleted) FontWeight.Bold else FontWeight.Normal,
                color = if (isCompleted) Color(0xFF065F46) else if (isCurrent) Color(0xFFE65100) else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }
    }
}
