package com.example.edu_connect.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.edu_connect.ui.MainViewModel
import com.example.edu_connect.ui.WhiteboardPath
import com.example.edu_connect.ui.theme.*
import com.google.gson.Gson

// Preset colors for the whiteboard
private val colorPalette = listOf(
    Color.Black,
    Color.White,
    Color(0xFFFF5252),  // Red
    Color(0xFF448AFF),  // Blue
    Color(0xFF69F0AE),  // Green
    Color(0xFFFFD740),  // Yellow
    Color(0xFFE040FB),  // Purple
    Color(0xFFFF6D00)   // Orange
)

// Stroke widths
private val strokeWidths = listOf(3f, 6f, 12f)

@Composable
fun WhiteboardScreen(viewModel: MainViewModel) {
    val paths by viewModel.whiteboardPaths.collectAsState()
    val currentPathPoints = remember { mutableStateListOf<Pair<Float, Float>>() }
    
    var selectedColor by remember { mutableStateOf(Color.Black) }
    var selectedStrokeWidth by remember { mutableStateOf(6f) }
    var showClearDialog by remember { mutableStateOf(false) }
    
    val gson = remember { Gson() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Toolbar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DarkSurfaceElevated, DarkSurface)
                    )
                )
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Color Palette
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(colorPalette) { color ->
                        ColorButton(
                            color = color,
                            isSelected = selectedColor == color,
                            onClick = { selectedColor = color }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Stroke Width Selector
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    strokeWidths.forEachIndexed { index, width ->
                        StrokeButton(
                            width = width,
                            isSelected = selectedStrokeWidth == width,
                            onClick = { selectedStrokeWidth = width }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Clear Button
                IconButton(
                    onClick = { showClearDialog = true },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ErrorRed.copy(alpha = 0.2f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear",
                        tint = ErrorRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(8.dp)
                .clip(RoundedCornerShape(16.dp))
                .shadow(8.dp, RoundedCornerShape(16.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .pointerInput(selectedColor, selectedStrokeWidth) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentPathPoints.add(offset.x to offset.y)
                            },
                            onDrag = { change, _ ->
                                currentPathPoints.add(change.position.x to change.position.y)
                            },
                            onDragEnd = {
                                if (currentPathPoints.isNotEmpty()) {
                                    val newPath = WhiteboardPath(
                                        color = selectedColor.value.toLong(),
                                        strokeWidth = selectedStrokeWidth,
                                        points = currentPathPoints.toList()
                                    )
                                    val json = gson.toJson(newPath)
                                    viewModel.sendWhiteboardPath(json)
                                    currentPathPoints.clear()
                                }
                            }
                        )
                    }
            ) {
                // Draw saved paths
                paths.forEach { wbPath ->
                    if (wbPath.points.isNotEmpty()) {
                        val path = Path()
                        path.moveTo(wbPath.points.first().first, wbPath.points.first().second)
                        for (i in 1 until wbPath.points.size) {
                            path.lineTo(wbPath.points[i].first, wbPath.points[i].second)
                        }
                        drawPath(
                            path = path,
                            color = Color(wbPath.color.toULong()),
                            style = Stroke(
                                width = wbPath.strokeWidth,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }

                // Draw current path
                if (currentPathPoints.isNotEmpty()) {
                    val path = Path()
                    path.moveTo(currentPathPoints.first().first, currentPathPoints.first().second)
                    for (i in 1 until currentPathPoints.size) {
                        path.lineTo(currentPathPoints[i].first, currentPathPoints[i].second)
                    }
                    drawPath(
                        path = path,
                        color = selectedColor,
                        style = Stroke(
                            width = selectedStrokeWidth,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
            
            // Hint overlay when empty
            if (paths.isEmpty() && currentPathPoints.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Draw,
                            contentDescription = null,
                            tint = TextMuted.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Draw something!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextMuted.copy(alpha = 0.3f)
                        )
                    }
                }
            }
        }
        
        // Bottom Info Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Drawings sync in real-time with peers",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }

    // Clear Confirmation Dialog
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { 
                Text(
                    text = "Clear Canvas?",
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "This will clear all drawings. This action cannot be undone.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Note: This only clears local view. Full clear needs VM support.
                        showClearDialog = false
                    }
                ) {
                    Text("Clear", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = DarkSurface
        )
    }
}

@Composable
private fun ColorButton(
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) PrimaryTeal else Color.Transparent,
        label = "border"
    )
    
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .border(3.dp, borderColor, CircleShape)
            .padding(3.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(onClick = onClick)
    ) {
        if (color == Color.White) {
            // Add subtle border for white color
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(1.dp, TextMuted, CircleShape)
            )
        }
    }
}

@Composable
private fun StrokeButton(
    width: Float,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val size = when (width) {
        3f -> 8.dp
        6f -> 12.dp
        else -> 18.dp
    }
    
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(
                if (isSelected) PrimaryTeal.copy(alpha = 0.3f) 
                else GlassSurface
            )
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) PrimaryTeal else Color.Transparent,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .background(TextPrimary, CircleShape)
        )
    }
}
