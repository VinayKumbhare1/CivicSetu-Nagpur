package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.CivicCategoryType
import com.example.model.LocalizedStrings
import com.example.ui.screens.FileComplaintScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MapScreen
import com.example.ui.screens.TrackerScreen
import com.example.ui.screens.ZonalDirectoryScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CivicViewModel

enum class ScreenTab(
    val titleKey: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    FILE_COMPLAINT("file_complaint", Icons.Filled.AddCircle, Icons.Outlined.AddCircleOutline, "nav_file_complaint"),
    MAP("nagpur_map", Icons.Filled.Map, Icons.Outlined.Map, "nav_map"),
    TRACKER("track_complaint", Icons.Filled.TrackChanges, Icons.Outlined.TrackChanges, "nav_tracker"),
    DIRECTORY("nmc_directory", Icons.Filled.LocationCity, Icons.Outlined.LocationCity, "nav_directory")
}

class MainActivity : ComponentActivity() {
    private val viewModel: CivicViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val complaints by viewModel.complaintsList.collectAsStateWithLifecycle()
                val allComplaints by viewModel.allComplaintsRaw.collectAsStateWithLifecycle()

                var currentTab by remember { mutableStateOf(ScreenTab.HOME) }
                var selectedCategoryForFile by remember { mutableStateOf<CivicCategoryType?>(null) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        Surface(
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                            shadowElevation = 8.dp
                        ) {
                            NavigationBar(
                                modifier = Modifier
                                    .navigationBarsPadding()
                                    .testTag("main_bottom_nav"),
                                containerColor = Color.White,
                                tonalElevation = 0.dp
                            ) {
                                ScreenTab.values().forEach { tab ->
                                    val isSelected = currentTab == tab
                                    val label = LocalizedStrings.get(tab.titleKey, uiState.language)
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = label,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 10.sp
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Color(0xFF2563EB),
                                            selectedTextColor = Color(0xFF2563EB),
                                            indicatorColor = Color(0xFFEFF6FF),
                                            unselectedIconColor = Color(0xFF94A3B8),
                                            unselectedTextColor = Color(0xFF94A3B8)
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        modifier = Modifier.padding(innerPadding),
                        label = "screen_transition"
                    ) { tab ->
                        when (tab) {
                            ScreenTab.HOME -> {
                                HomeScreen(
                                    uiState = uiState,
                                    recentComplaints = allComplaints,
                                    onLanguageChange = { viewModel.setLanguage(it) },
                                    onVoiceInputProcessed = { viewModel.processVoiceOrTextInput(it) },
                                    onStartListening = { viewModel.startListeningSimulation() },
                                    onStopListening = { viewModel.stopListening() },
                                    onSubmitDraft = { viewModel.submitDraftGrievance() },
                                    onUpvote = { viewModel.toggleUpvote(it) },
                                    onNavigateToFileComplaint = { currentTab = ScreenTab.FILE_COMPLAINT },
                                    onNavigateToMap = { currentTab = ScreenTab.MAP },
                                    onNavigateToTracker = { currentTab = ScreenTab.TRACKER },
                                    onCategoryClick = { cat ->
                                        selectedCategoryForFile = cat
                                        currentTab = ScreenTab.FILE_COMPLAINT
                                    }
                                )
                            }
                            ScreenTab.FILE_COMPLAINT -> {
                                FileComplaintScreen(
                                    language = uiState.language,
                                    initialCategory = selectedCategoryForFile,
                                    onVoiceAssistClick = {
                                        currentTab = ScreenTab.HOME
                                        viewModel.startListeningSimulation()
                                    },
                                    onSubmitComplaint = { title, desc, catId, zoneNum, ward, addr, urg, photo ->
                                        viewModel.submitDraftGrievance(
                                            titleOverride = title,
                                            descOverride = desc,
                                            categoryOverride = catId,
                                            zoneOverride = zoneNum,
                                            wardOverride = ward,
                                            addressOverride = addr,
                                            urgencyOverride = urg
                                        )
                                        currentTab = ScreenTab.TRACKER
                                    }
                                )
                            }
                            ScreenTab.MAP -> {
                                MapScreen(
                                    complaints = allComplaints,
                                    language = uiState.language,
                                    onNavigateToFileComplaint = { currentTab = ScreenTab.FILE_COMPLAINT }
                                )
                            }
                            ScreenTab.TRACKER -> {
                                TrackerScreen(
                                    complaints = complaints,
                                    language = uiState.language,
                                    searchQuery = uiState.searchQuery,
                                    onSearchChange = { viewModel.setSearchQuery(it) },
                                    selectedStatus = uiState.selectedStatusFilter,
                                    onStatusFilterChange = { viewModel.setStatusFilter(it) },
                                    onUpvote = { viewModel.toggleUpvote(it) }
                                )
                            }
                            ScreenTab.DIRECTORY -> {
                                ZonalDirectoryScreen(
                                    language = uiState.language,
                                    userPoints = uiState.citizenGuardianPoints
                                )
                            }
                        }
                    }

                    // Success Grievance Registration Dialog
                    if (uiState.showSuccessDialog && uiState.lastRegisteredId != null) {
                        AlertDialog(
                            onDismissRequest = { viewModel.dismissSuccessDialog() },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        viewModel.dismissSuccessDialog()
                                        currentTab = ScreenTab.TRACKER
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                                ) {
                                    Text("View in Civic Wall", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            },
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Success",
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Grievance Registered!",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            },
                            text = {
                                Column {
                                    Text(
                                        text = "Your civic complaint has been officially registered in the NMC Portal.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFEFF6FF),
                                        border = BorderStroke(1.dp, Color(0xFFDBEAFE)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = "Tracking Token ID:",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF1E3A8A)
                                            )
                                            Text(
                                                text = uiState.lastRegisteredId!!,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFF2563EB)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "+50 Civic Guardian Points awarded!",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFEA580C)
                                            )
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            containerColor = Color.White
                        )
                    }
                }
            }
        }
    }
}
