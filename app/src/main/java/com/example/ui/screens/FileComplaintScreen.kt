package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.CivicCategoryType
import com.example.model.ComplaintUrgency
import com.example.model.LocalizedStrings
import com.example.model.NagpurZonesData

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FileComplaintScreen(
    language: AppLanguage,
    initialCategory: CivicCategoryType? = null,
    onVoiceAssistClick: () -> Unit,
    onSubmitComplaint: (
        title: String,
        desc: String,
        categoryId: String,
        zoneNum: Int,
        ward: String,
        address: String,
        urgency: ComplaintUrgency,
        photoAttached: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(initialCategory ?: CivicCategoryType.ROADS) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedZone by remember { mutableStateOf(NagpurZonesData.zones[0]) }
    var selectedWard by remember { mutableStateOf(NagpurZonesData.zones[0].wards[0]) }
    var address by remember { mutableStateOf(NagpurZonesData.zones[0].prominentLandmarks[0] + ", Nagpur") }
    var urgency by remember { mutableStateOf(ComplaintUrgency.HIGH) }
    var hasPhoto by remember { mutableStateOf(false) }

    var zoneDropdownExpanded by remember { mutableStateOf(false) }
    var wardDropdownExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("file_complaint_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            // Header with AI Voice Assist quick banner
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = LocalizedStrings.get("file_complaint", language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Or speak your issue to Setu Mitra for instant auto-filling",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = onVoiceAssistClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("voice_autofill_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Voice Fill",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Voice AI", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Category Selector Grid
        item {
            Column {
                Text(
                    text = LocalizedStrings.get("category_label", language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CivicCategoryType.values().forEach { cat ->
                        val isSelected = cat == selectedCategory
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) Color(cat.colorHex) else MaterialTheme.colorScheme.surface,
                            shadowElevation = if (isSelected) 3.dp else 1.dp,
                            modifier = Modifier
                                .clickable { selectedCategory = cat }
                                .testTag("select_cat_${cat.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = cat.getTitle(language),
                                    tint = if (isSelected) Color.White else Color(cat.colorHex),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = cat.getTitle(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Title and Description Input
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(LocalizedStrings.get("title_label", language)) },
                    placeholder = { Text("e.g. Major pothole near Trimurti Nagar Chowk") },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("complaint_title_input")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(LocalizedStrings.get("desc_label", language)) },
                    placeholder = { Text("Describe the problem, severity, duration, and exact landmark...") },
                    shape = RoundedCornerShape(16.dp),
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("complaint_desc_input")
                )
            }
        }

        // NMC Zone & Ward Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Nagpur Municipal Corporation Zone & Ward",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                // Zone Dropdown
                ExposedDropdownMenuBox(
                    expanded = zoneDropdownExpanded,
                    onExpandedChange = { zoneDropdownExpanded = !zoneDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = "Zone ${selectedZone.zoneNumber}: ${selectedZone.zoneNameEn}",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(LocalizedStrings.get("zone_label", language)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = zoneDropdownExpanded) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .testTag("zone_picker_dropdown")
                    )

                    ExposedDropdownMenu(
                        expanded = zoneDropdownExpanded,
                        onDismissRequest = { zoneDropdownExpanded = false }
                    ) {
                        NagpurZonesData.zones.forEach { zone ->
                            DropdownMenuItem(
                                text = { Text("Zone ${zone.zoneNumber}: ${zone.zoneNameEn} (${zone.zoneNameMr})") },
                                onClick = {
                                    selectedZone = zone
                                    selectedWard = zone.wards.first()
                                    address = "${zone.prominentLandmarks.first()}, ${selectedWard}, Nagpur"
                                    zoneDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Ward Dropdown
                ExposedDropdownMenuBox(
                    expanded = wardDropdownExpanded,
                    onExpandedChange = { wardDropdownExpanded = !wardDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedWard,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(LocalizedStrings.get("ward_label", language)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = wardDropdownExpanded) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .testTag("ward_picker_dropdown")
                    )

                    ExposedDropdownMenu(
                        expanded = wardDropdownExpanded,
                        onDismissRequest = { wardDropdownExpanded = false }
                    ) {
                        selectedZone.wards.forEach { ward ->
                            DropdownMenuItem(
                                text = { Text(ward) },
                                onClick = {
                                    selectedWard = ward
                                    address = "${selectedZone.prominentLandmarks.firstOrNull() ?: ward}, $ward, Nagpur"
                                    wardDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Location / Landmark field with GPS Auto-fill
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(LocalizedStrings.get("address_label", language)) },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                address = "Near ${selectedZone.prominentLandmarks.random()}, ${selectedWard}, Nagpur (GPS Pin: 21.1458, 79.0882)"
                            },
                            modifier = Modifier.testTag("gps_autodetect_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = "Auto GPS",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("address_input_field")
                )
            }
        }

        // Photo Attachment Section
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = LocalizedStrings.get("attach_photo", language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (hasPhoto) Color(0xFF10B981).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { hasPhoto = !hasPhoto }
                                .padding(vertical = 4.dp)
                                .testTag("camera_photo_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (hasPhoto) Icons.Default.CheckCircle else Icons.Default.PhotoCamera,
                                    contentDescription = "Camera",
                                    tint = if (hasPhoto) Color(0xFF10B981) else MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (hasPhoto) LocalizedStrings.get("photo_attached", language) else "Take Photo",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { hasPhoto = true }
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = "Gallery",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Gallery",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Urgency Radio Selection
        item {
            Column {
                Text(
                    text = LocalizedStrings.get("urgency_label", language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ComplaintUrgency.values().forEach { prio ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { urgency = prio }
                        ) {
                            RadioButton(
                                selected = (urgency == prio),
                                onClick = { urgency = prio }
                            )
                            Text(
                                text = prio.title.substringBefore(" Priority"),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Submit Grievance Button
        item {
            Button(
                onClick = {
                    val finalTitle = if (title.isNotBlank()) title else "${selectedCategory.titleEn} at $selectedWard"
                    val finalDesc = if (description.isNotBlank()) description else "Civic issue reported under ${selectedCategory.departmentEn} for immediate action."
                    onSubmitComplaint(
                        finalTitle,
                        finalDesc,
                        selectedCategory.id,
                        selectedZone.zoneNumber,
                        selectedWard,
                        address,
                        urgency,
                        hasPhoto
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_complaint_full_btn"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE65100) // Nagpur saffron orange
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Submit",
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = LocalizedStrings.get("submit_complaint_btn", language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}
