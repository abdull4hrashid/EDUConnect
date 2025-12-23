package com.example.edu_connect.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.edu_connect.ui.MainViewModel
import com.example.edu_connect.ui.components.TabItem
import com.example.edu_connect.ui.components.CustomBottomNav
import com.example.edu_connect.ui.theme.*

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToLobby: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    
    val tabs = listOf(
        TabItem("Groups", Icons.Outlined.Group, Icons.Filled.Group),
        TabItem("Files", Icons.Outlined.Folder, Icons.Filled.Folder),
        TabItem("Profile", Icons.Outlined.Person, Icons.Filled.Person)
    )

    Scaffold(
        bottomBar = {
            CustomBottomNav(
                tabs = tabs,
                selectedIndex = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(DarkBackground)
        ) {
            when (selectedTab) {
                0 -> DiscoveryScreen(
                    viewModel = viewModel,
                    onNavigateToLobby = onNavigateToLobby,
                    onNavigateToProfile = { selectedTab = 2 }
                )
                1 -> FilesScreen(viewModel = viewModel) // This shows session files. For history we'd need a new screen.
                2 -> ProfileScreen(
                    viewModel = viewModel,
                    onNavigateBack = { selectedTab = 0 },
                    onLogout = onLogout
                )
            }
        }
    }
}


