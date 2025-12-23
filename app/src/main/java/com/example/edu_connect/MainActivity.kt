package com.example.edu_connect

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.edu_connect.data.auth.UserPreferences
import com.example.edu_connect.ui.MainViewModel
import com.example.edu_connect.ui.screens.*
import com.example.edu_connect.ui.theme.*
import com.example.edu_connect.ui.components.TabItem
import com.example.edu_connect.ui.components.CustomBottomNav

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            EduConnectTheme {
                val context = LocalContext.current
                val userPrefs = remember { UserPreferences(context) }
                val navController = rememberNavController()
                val viewModel: MainViewModel = viewModel()
                
                // Permission Handling
                val permissions = mutableListOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_WIFI_STATE,
                    Manifest.permission.CHANGE_WIFI_STATE
                )
                
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    permissions.add(Manifest.permission.BLUETOOTH_SCAN)
                    permissions.add(Manifest.permission.BLUETOOTH_ADVERTISE)
                    permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
                }
                
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissions.add(Manifest.permission.NEARBY_WIFI_DEVICES)
                }

                val launcher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { }

                LaunchedEffect(Unit) {
                    launcher.launch(permissions.toTypedArray())
                }
                
                // Determine start destination based on login state
                val startDestination = if (userPrefs.isLoggedIn()) "discovery" else "login"

                NavHost(
                    navController = navController,
                    startDestination = startDestination
                ) {
                    // Auth Flow
                    composable("login") {
                        LoginScreen(
                            onLoginSuccess = {
                                navController.navigate("discovery") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onNavigateToSignup = {
                                navController.navigate("signup")
                            }
                        )
                    }
                    
                    composable("signup") {
                        SignupScreen(
                            onSignupSuccess = {
                                navController.navigate("discovery") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onNavigateToLogin = {
                                navController.popBackStack()
                            }
                        )
                    }
                    
                    // Main Dashboard Screen (replaces standalone Discovery)
                    composable("discovery") {
                        DashboardScreen(
                            viewModel = viewModel,
                            onNavigateToLobby = {
                                viewModel.stopDiscovery()
                                viewModel.stopAdvertising()
                                navController.navigate("lobby")
                            },
                            onLogout = {
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                    
                    // Connected Lobby with Tabs
                    composable("lobby") {
                        LobbyScreen(
                            viewModel = viewModel,
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LobbyScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    androidx.activity.compose.BackHandler {
        onNavigateBack()
    }

    var selectedTab by remember { mutableStateOf(0) }
    
    val tabs = listOf(
        TabItem("Chat", Icons.Outlined.Chat, Icons.Filled.Chat),
        TabItem("Whiteboard", Icons.Outlined.Draw, Icons.Filled.Draw),
        TabItem("Files", Icons.Outlined.Folder, Icons.Filled.Folder),
        TabItem("Profile", Icons.Outlined.Person, Icons.Filled.Person)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Content
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> ChatScreen(viewModel = viewModel)
                1 -> WhiteboardScreen(viewModel = viewModel)
                2 -> FilesScreen(viewModel = viewModel)
                3 -> ProfileScreen(viewModel = viewModel, onNavigateBack = { selectedTab = 0 })
            }
        }
        
        // Custom Bottom Navigation
        CustomBottomNav(
            tabs = tabs,
            selectedIndex = selectedTab,
            onTabSelected = { selectedTab = it }
        )
    }
}


@Composable
fun CustomBottomNav(
    tabs: List<TabItem>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkSurface)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(DarkSurfaceVariant)
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = selectedIndex == index
                val animatedWeight by animateFloatAsState(
                    targetValue = if (isSelected) 1.5f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "weight"
                )
                
                Box(
                    modifier = Modifier
                        .weight(animatedWeight)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isSelected) {
                                Brush.linearGradient(
                                    colors = listOf(GradientStart, GradientMiddle)
                                )
                            } else {
                                Brush.linearGradient(
                                    colors = listOf(Color.Transparent, Color.Transparent)
                                )
                            }
                        )
                        .clickable { onTabSelected(index) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.title,
                            tint = if (isSelected) Color.Black else TextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        }
    }
}