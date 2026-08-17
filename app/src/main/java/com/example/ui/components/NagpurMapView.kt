package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.CivicComplaint
import com.example.model.NagpurZoneInfo
import com.example.model.NagpurZonesData
import kotlin.math.roundToInt

@Composable
fun NagpurMapView(
    complaints: List<CivicComplaint>,
    selectedZone: NagpurZoneInfo?,
    language: AppLanguage,
    onComplaintSelected: (CivicComplaint) -> Unit,
    onZoneSelected: (NagpurZoneInfo) -> Unit,
    modifier: Modifier = Modifier,
    isPinDropMode: Boolean = false,
    onLocationDropped: ((lat: Double, lng: Double, address: String) -> Unit)? = null
) {
    // Map pan & zoom state
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    var selectedComplaintForSheet by remember { mutableStateOf<CivicComplaint?>(null) }
    var droppedPinPosition by remember { mutableStateOf<Offset?>(null) }
    var showZoneBoundaries by remember { mutableStateOf(true) }

    val transformState = rememberTransformableState { zoomChange, offsetChange, _ ->
        scale = (scale * zoomChange).coerceIn(0.6f, 3.5f)
        offset += offsetChange
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nagpur_map_container")
            .background(Color(0xFFE2E8F0)) // Light asphalt map tone
    ) {
        // Dynamic Vector Map Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
                .transformable(state = transformState)
                .pointerInput(isPinDropMode) {
                    detectTapGestures { tapOffset ->
                        if (isPinDropMode) {
                            droppedPinPosition = tapOffset
                            // Calculate approximate Nagpur Lat Lng from coordinate relative to center
                            val relX = (tapOffset.x - size.width / 2f) / size.width
                            val relY = (tapOffset.y - size.height / 2f) / size.height
                            val droppedLat = 21.1458 - (relY * 0.09)
                            val droppedLng = 79.0882 + (relX * 0.12)
                            onLocationDropped?.invoke(
                                droppedLat,
                                droppedLng,
                                "Custom Pin at Nagpur ($selectedZone?.zoneNameEn ?: City Center)"
                            )
                        }
                    }
                }
        ) {
            val width = size.width
            val height = size.height
            val center = Offset(width / 2f, height / 2f)

            // Draw Nagpur Metro Lines & Major Arterial Roads
            // 1. East-West CA Road (Central Avenue)
            drawLine(
                color = Color(0xFF94A3B8),
                start = Offset(0f, height * 0.48f),
                end = Offset(width, height * 0.48f),
                strokeWidth = 14f
            )

            // 2. North-South Wardha Road & Koradi Road
            drawLine(
                color = Color(0xFF94A3B8),
                start = Offset(width * 0.52f, 0f),
                end = Offset(width * 0.48f, height),
                strokeWidth = 16f
            )

            // 3. Ring Road (Outer circular loop)
            drawOval(
                color = Color(0xFFCBD5E1),
                topLeft = Offset(width * 0.08f, height * 0.12f),
                size = androidx.compose.ui.geometry.Size(width * 0.84f, height * 0.76f),
                style = Stroke(width = 12f)
            )

            // 4. Futala Lake & Ambazari Lake Water Bodies (Cyan / Deep Blue)
            drawCircle(
                color = Color(0xFF38BDF8),
                radius = 38f,
                center = Offset(width * 0.28f, height * 0.42f) // Futala Lake
            )
            drawCircle(
                color = Color(0xFF0284C7),
                radius = 48f,
                center = Offset(width * 0.24f, height * 0.62f) // Ambazari Lake
            )
            drawCircle(
                color = Color(0xFF38BDF8),
                radius = 32f,
                center = Offset(width * 0.68f, height * 0.46f) // Gandhi Sagar / Shukrawari Lake
            )

            // Draw Zone Outlines / Grid if enabled
            if (showZoneBoundaries) {
                for (zone in NagpurZonesData.zones) {
                    val normX = ((zone.centerLng - 79.02) / 0.14).toFloat().coerceIn(0.1f, 0.9f)
                    val normY = (1f - ((zone.centerLat - 21.08) / 0.12).toFloat()).coerceIn(0.1f, 0.9f)
                    val zoneCenter = Offset(normX * width, normY * height)

                    val isSelected = selectedZone?.zoneNumber == zone.zoneNumber
                    drawCircle(
                        color = if (isSelected) Color(0xFFE65100).copy(alpha = 0.25f) else Color(0xFF3B82F6).copy(alpha = 0.08f),
                        radius = if (isSelected) 75f else 55f,
                        center = zoneCenter
                    )
                    drawCircle(
                        color = if (isSelected) Color(0xFFE65100) else Color(0xFF94A3B8),
                        radius = if (isSelected) 75f else 55f,
                        center = zoneCenter,
                        style = Stroke(width = if (isSelected) 4f else 2f)
                    )
                }
            }

            // Zero Mile Monument Landmark Pin (Center of Nagpur & India)
            val zeroMileCenter = Offset(width * 0.51f, height * 0.47f)
            drawCircle(color = Color(0xFFE65100), radius = 10f, center = zeroMileCenter)
            drawCircle(color = Color.White, radius = 5f, center = zeroMileCenter)
        }

        // Zone Badge Overlay Pins on Map
        NagpurZonesData.zones.forEach { zone ->
            val normX = ((zone.centerLng - 79.02) / 0.14).toFloat().coerceIn(0.1f, 0.9f)
            val normY = (1f - ((zone.centerLat - 21.08) / 0.12).toFloat()).coerceIn(0.1f, 0.9f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    )
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (selectedZone?.zoneNumber == zone.zoneNumber) Color(0xFFE65100) else Color(0xFF1E3A8A).copy(alpha = 0.9f),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset {
                            IntOffset(
                                (normX * 1000).roundToInt() - 50,
                                (normY * 1600).roundToInt() - 30
                            )
                        }
                        .clickable { onZoneSelected(zone) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Z${zone.zoneNumber}: ${zone.zoneNameEn.take(9)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Complaint Issue Markers
        complaints.forEach { complaint ->
            val normX = ((complaint.longitude - 79.02) / 0.14).toFloat().coerceIn(0.12f, 0.88f)
            val normY = (1f - ((complaint.latitude - 21.08) / 0.12).toFloat()).coerceIn(0.12f, 0.88f)
            val markerColor = Color(complaint.status.colorHex)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    )
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset {
                            IntOffset(
                                (normX * 1000).roundToInt() - 16,
                                (normY * 1600).roundToInt() - 32
                            )
                        }
                        .size(32.dp)
                        .clickable {
                            selectedComplaintForSheet = complaint
                            onComplaintSelected(complaint)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = markerColor,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(26.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = complaint.title,
                            tint = Color.White,
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                }
            }
        }

        // Custom Dropped Pin if in pin-drop mode
        if (isPinDropMode && droppedPinPosition != null) {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            droppedPinPosition!!.x.roundToInt() - 20,
                            droppedPinPosition!!.y.roundToInt() - 40
                        )
                    }
                    .size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Dropped Pin",
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Map Control Floating Buttons (Top Right & Bottom Right)
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SmallFloatingActionButton(
                onClick = { showZoneBoundaries = !showZoneBoundaries },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Layers, contentDescription = "Toggle Zones")
            }

            SmallFloatingActionButton(
                onClick = {
                    // Reset to Zero Mile Center
                    scale = 1f
                    offset = Offset.Zero
                },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "Recenter Nagpur")
            }
        }

        // Pin drop helper toast banner if active
        if (isPinDropMode) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AddLocationAlt,
                        contentDescription = "Pin Mode",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tap on map to set grievance location in Nagpur",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Bottom Selected Issue Preview Card
        AnimatedVisibility(
            visible = selectedComplaintForSheet != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            selectedComplaintForSheet?.let { complaint ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = complaint.id,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { selectedComplaintForSheet = null },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = complaint.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "📍 ${complaint.address}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Status: ${complaint.status.displayName} • ${complaint.urgency.title}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(complaint.status.colorHex)
                            )
                            Text(
                                text = "Officer: ${complaint.assignedOfficer.take(18)}...",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
