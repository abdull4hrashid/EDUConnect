package com.example.edu_connect.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale

import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.edu_connect.data.ConnectionManager
import com.example.edu_connect.data.auth.UserPreferences
import com.example.edu_connect.ui.MainViewModel
import com.example.edu_connect.ui.components.GlassCard
import com.example.edu_connect.ui.components.GradientButton
import com.example.edu_connect.ui.components.StatusBadge
import com.example.edu_connect.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun DiscoveryScreen(
    viewModel: MainViewModel,
    onNavigateToLobby: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val context = LocalContext.current
    val userPrefs = remember { UserPreferences(context) }
    val currentUser = remember { userPrefs.getCurrentUser() }
    
    val isAdvertising by viewModel.isAdvertising.collectAsState()
    val isDiscovering by viewModel.isDiscovering.collectAsState()
    val discoveredEndpoints by viewModel.discoveredEndpoints.collectAsState()
    val connectedEndpoints by viewModel.connectedEndpoints.collectAsState()

    var showHostDialog by remember { mutableStateOf(false) }
    var groupName by remember { mutableStateOf("") }

    // Auto-navigate only if we are actively discovering/advertising and get a connection
    // But since we want to allow "Back", we should be careful.
    // For now, we'll rely on the "Return to Lobby" button if already connected.
    // But for new connections, it's nice to auto-switch.
    // We can check if we are in "connecting" state.
    
    LaunchedEffect(connectedEndpoints.size) {
        if (connectedEndpoints.isNotEmpty() && (isAdvertising || isDiscovering)) {
             onNavigateToLobby()
        }
    }

    if (showHostDialog) {
        AlertDialog(
            onDismissRequest = { showHostDialog = false },
            title = { Text("Host a Group") },
            text = {
                Column {
                    Text("Enter a name for your group:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        placeholder = { Text("e.g. Study Group A") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (groupName.isNotBlank()) {
                            viewModel.startAdvertising(groupName)
                            showHostDialog = false
                        }
                    }
                ) {
                    Text("Start Hosting")
                }
            },
            dismissButton = {
                TextButton(onClick = { showHostDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DarkBackground,
                        DarkSurface,
                        DarkSurfaceVariant
                    )
                )
            )
    ) {
        // Background glow effect (simplified for compatibility)
        Box(
            modifier = Modifier
                .size(400.dp)
                .offset(x = (-100).dp, y = (-100).dp)
                .graphicsLayer { alpha = 0.6f }
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            GradientStart.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    )
                )
        )
        
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 100.dp, y = 100.dp)
                .graphicsLayer { alpha = 0.6f }
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            SecondaryPurple.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "EduConnect",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Hello, ${currentUser?.displayName ?: "Guest"}! 👋",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                
                // Avatar
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(GradientStart, GradientEnd)
                            )
                        )
                        .clickable { onNavigateToProfile() },
                    contentAlignment = Alignment.Center
                ) {
                    val profilePic = currentUser?.profilePic
                    val bitmap = remember(profilePic) {
                        if (!profilePic.isNullOrEmpty()) {
                            try {
                                val bytes = Base64.decode(profilePic, Base64.DEFAULT)
                                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                            } catch (e: Exception) {
                                null
                            }
                        } else {
                            null
                        }
                    }

                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = "Profile Picture",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = (currentUser?.displayName?.firstOrNull() ?: 'G').uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Radar Animation Section
            Box(
                modifier = Modifier.size(220.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isAdvertising || isDiscovering) {
                    EnhancedRadarAnimation(isAdvertising = isAdvertising)
                }

                // Center Icon
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(DarkSurfaceElevated)
                        .border(2.dp, GlassBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isAdvertising) Icons.Default.WifiTethering 
                                     else if (isDiscovering) Icons.Default.Radar 
                                     else Icons.Default.Devices,
                        contentDescription = null,
                        tint = if (isAdvertising || isDiscovering) PrimaryTeal else TextMuted,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Status Badge
            StatusBadge(
                text = when {
                    isAdvertising -> "Hosting a session..."
                    isDiscovering -> "Looking for peers..."
                    connectedEndpoints.isNotEmpty() -> "Connected to ${connectedEndpoints.size} peer(s)"
                    else -> "Ready to connect"
                },
                isActive = isAdvertising || isDiscovering || connectedEndpoints.isNotEmpty()
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Return to Lobby Button
            if (connectedEndpoints.isNotEmpty()) {
                GradientButton(
                    text = "Return to Group",
                    onClick = onNavigateToLobby,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Default.Group,
                    gradientColors = listOf(SuccessGreen, GradientEnd)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                GradientButton(
                    text = "Host",
                    onClick = { 
                        showHostDialog = true
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !isAdvertising && !isDiscovering && connectedEndpoints.isEmpty(),
                    icon = Icons.Default.Podcasts,
                    gradientColors = listOf(SecondaryPurple, AccentPink)
                )
                
                GradientButton(
                    text = "Join",
                    onClick = { viewModel.startDiscovery() },
                    modifier = Modifier.weight(1f),
                    enabled = !isAdvertising && !isDiscovering && connectedEndpoints.isEmpty(),
                    icon = Icons.Default.Search
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Nearby Peers Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nearby Peers",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                
                if (discoveredEndpoints.isNotEmpty()) {
                    Text(
                        text = "${discoveredEndpoints.size} found",
                        style = MaterialTheme.typography.bodySmall,
                        color = SuccessGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (discoveredEndpoints.isEmpty()) {
                // Empty State
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isDiscovering) "Searching for nearby peers..." 
                                  else "Tap 'Join' to discover peers",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(discoveredEndpoints) { index, endpoint ->
                        var visible by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) {
                            delay(index * 100L)
                            visible = true
                        }
                        
                        AnimatedVisibility(
                            visible = visible,
                            enter = fadeIn() + slideInVertically { it / 2 }
                        ) {
                            EnhancedPeerItem(
                                endpoint = endpoint,
                                onClick = {
                                    viewModel.connectToPeer(
                                        endpoint.id, 
                                        currentUser?.displayName ?: "Student"
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun EnhancedPeerItem(
    endpoint: ConnectionManager.DiscoveredEndpoint,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(GradientStart, GradientMiddle)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = endpoint.name.firstOrNull()?.uppercase() ?: "?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = endpoint.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Tap to connect",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = PrimaryTeal,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun EnhancedRadarAnimation(isAdvertising: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "Radar")
    
    // Multiple rings for better effect
    repeat(3) { index ->
        val delay = index * 700
        val scale by infiniteTransition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2100, delayMillis = delay, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "Scale$index"
        )
        val alpha by infiniteTransition.animateFloat(
            initialValue = 0.6f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(2100, delayMillis = delay, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "Alpha$index"
        )

        val color = if (isAdvertising) SecondaryPurple else PrimaryTeal
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                }
                .border(
                    width = 2.dp,
                    color = color.copy(alpha = alpha),
                    shape = CircleShape
                )
        )
    }
}
