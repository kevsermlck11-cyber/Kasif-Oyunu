package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WorldMapData
import com.example.model.BiomeType
import com.example.model.Direction
import com.example.model.LandmarkType
import com.example.model.MapTile
import com.example.ui.GameUiState
import com.example.ui.theme.AdventureGreen
import com.example.ui.theme.BiomeForest
import com.example.ui.theme.BiomeMeadow
import com.example.ui.theme.BiomePeak
import com.example.ui.theme.BiomeSand
import com.example.ui.theme.BiomeWater
import com.example.ui.theme.NightSkyNavy
import com.example.ui.theme.TreasureAmber
import com.example.ui.theme.TreasureGold
import kotlin.math.abs

@Composable
fun ExplorationScreen(
    uiState: GameUiState,
    onMove: (Direction) -> Unit,
    onMoveToAdjacentTile: (Int, Int) -> Unit,
    onOpenMap: () -> Unit,
    onOpenBag: () -> Unit,
    onOpenInspector: () -> Unit,
    onToggleTts: () -> Unit,
    onSpeakText: (String) -> Unit,
    onDismissFeedback: () -> Unit,
    onBackHome: () -> Unit
) {
    val scrollState = rememberScrollState()
    val currentTile = uiState.currentTile
    val currentQuest = currentTile.questId?.let { WorldMapData.questById[it] }
    val canInspectCurrent = currentQuest != null ||
        (currentTile.landmark == LandmarkType.TREASURE_CHEST &&
            uiState.completedMainCount >= uiState.mainQuests.size)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Adventure HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FilledTonalIconButton(
                    onClick = onBackHome,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.back_label)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HudChip(
                        icon = Icons.Rounded.Star,
                        text = "${uiState.totalStars}",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        iconTint = TreasureAmber
                    )
                    HudChip(
                        icon = Icons.Rounded.Explore,
                        text = "İpucu ${uiState.completedMainCount}/3",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        iconTint = MaterialTheme.colorScheme.primary
                    )
                }

                FilledTonalIconButton(
                    onClick = onToggleTts,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tts_toggle_button")
                ) {
                    Icon(
                        imageVector = if (uiState.ttsEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = stringResource(
                            if (uiState.ttsEnabled) R.string.tts_on else R.string.tts_off
                        )
                    )
                }
            }

            // Current Objective Banner (tappable to read aloud)
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                        shape = MaterialTheme.shapes.medium
                    )
                    .clickable { onSpeakText(uiState.currentObjectiveText) }
                    .testTag("objective_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.currentObjectiveText,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Konum: ${currentTile.title} • Haritaya bakarak yönünü bul!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Sesli oku",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Friendly Pıtır Feedback Banner
            AnimatedVisibility(visible = uiState.feedback != null) {
                uiState.feedback?.let { fb ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (fb.isPositive) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = fb.text,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (fb.isPositive) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                },
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onDismissFeedback,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.close_label),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Close-up Local 3x3 Nature Viewport with Cardinal Labels
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    DirectionEdgeTag(text = "▲ KUZEY")
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VerticalDirectionTag(text = "B\nA\nT\nI")
                        Spacer(modifier = Modifier.width(6.dp))

                        LocalViewportGrid(
                            uiState = uiState,
                            onTileClick = onMoveToAdjacentTile,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(6.dp))
                        VerticalDirectionTag(text = "D\nO\nĞ\nU")
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    DirectionEdgeTag(text = "▼ GÜNEY")
                }
            }

            // Inspect Current Landmark Action if standing on a Quest/Treasure
            AnimatedVisibility(visible = canInspectCurrent) {
                Button(
                    onClick = onOpenInspector,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("inspect_nature_button"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (currentQuest != null) {
                            "${currentQuest.title}: Doğayı İncele"
                        } else {
                            "Büyük Hazine Sandığını Aç!"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            // Bottom Controls: Directional Walk Pad + Map & Bag Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Compass Walk Pad
                CompassWalkPad(
                    onMove = onMove,
                    modifier = Modifier.weight(1.15f)
                )

                // Map & Bag Column
                Column(
                    modifier = Modifier.weight(0.85f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PulsingMapButton(
                        onClick = onOpenMap,
                        modifier = Modifier.fillMaxWidth()
                    )

                    FilledTonalButton(
                        onClick = onOpenBag,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("open_bag_button"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Backpack,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Çanta (${uiState.completedQuestIds.size}/${WorldMapData.quests.size})",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun HudChip(
    icon: ImageVector,
    text: String,
    containerColor: Color,
    contentColor: Color,
    iconTint: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor
            )
        }
    }
}

@Composable
private fun DirectionEdgeTag(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun VerticalDirectionTag(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun LocalViewportGrid(
    uiState: GameUiState,
    onTileClick: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (dy in -1..1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (dx in -1..1) {
                    val tx = uiState.playerX + dx
                    val ty = uiState.playerY + dy
                    val isInside = tx in 0 until WorldMapData.GRID_SIZE &&
                        ty in 0 until WorldMapData.GRID_SIZE
                    val tile = if (isInside) uiState.worldGrid[ty][tx] else null
                    val isCenter = dx == 0 && dy == 0
                    val isAdjacentCardinal = abs(dx) + abs(dy) == 1

                    LocalSceneTile(
                        tile = tile,
                        isPlayerHere = isCenter,
                        isQuestCompleted = tile?.questId in uiState.completedQuestIds,
                        isClickable = isAdjacentCardinal && tile != null,
                        onClick = {
                            if (tile != null && isAdjacentCardinal) {
                                onTileClick(tile.x, tile.y)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LocalSceneTile(
    tile: MapTile?,
    isPlayerHere: Boolean,
    isQuestCompleted: Boolean,
    isClickable: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when (tile?.biome) {
        BiomeType.KUMSAL -> BiomeSand
        BiomeType.CAYIR -> BiomeMeadow
        BiomeType.ORMAN -> BiomeForest
        BiomeType.TEPE -> BiomePeak
        BiomeType.SU -> BiomeWater
        null -> Color(0xFF457B9D)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(
                width = if (isPlayerHere) 3.dp else 1.5.dp,
                color = if (isPlayerHere) TreasureGold else Color.White.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp)
            )
            .then(
                if (isClickable) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        if (tile == null || tile.biome == BiomeType.SU) {
            // Animated-feel wave decoration for sea border/pond
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val wavePath = Path().apply {
                    moveTo(w * 0.15f, h * 0.4f)
                    quadraticTo(w * 0.35f, h * 0.25f, w * 0.5f, h * 0.4f)
                    quadraticTo(w * 0.65f, h * 0.55f, w * 0.85f, h * 0.4f)
                }
                drawPath(
                    path = wavePath,
                    color = Color.White.copy(alpha = 0.55f),
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
            }
            Text(
                text = if (tile == null) "Deniz" else "Su",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        } else {
            // Subtle biome art in tile background
            Canvas(modifier = Modifier.fillMaxSize()) {
                when (tile.biome) {
                    BiomeType.ORMAN -> {
                        drawCircle(
                            color = Color(0xFF2D6A4F).copy(alpha = 0.25f),
                            radius = size.minDimension * 0.22f,
                            center = Offset(size.width * 0.25f, size.height * 0.28f)
                        )
                        drawCircle(
                            color = Color(0xFF2D6A4F).copy(alpha = 0.25f),
                            radius = size.minDimension * 0.18f,
                            center = Offset(size.width * 0.78f, size.height * 0.72f)
                        )
                    }
                    BiomeType.TEPE -> {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.22f),
                            radius = 5f,
                            center = Offset(size.width * 0.22f, size.height * 0.22f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.28f),
                            radius = 4f,
                            center = Offset(size.width * 0.78f, size.height * 0.25f)
                        )
                    }
                    else -> Unit
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (isPlayerHere) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AdventureGreen)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Efe",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tile.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF1F1A14),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                } else if (tile.landmark != LandmarkType.NONE) {
                    val icon = landmarkIcon(tile.landmark)
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (isQuestCompleted) {
                                    AdventureGreen.copy(alpha = 0.9f)
                                } else {
                                    TreasureAmber
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isQuestCompleted) Icons.Rounded.CheckCircle else icon,
                            contentDescription = tile.title,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tile.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (tile.biome == BiomeType.TEPE) Color.White else Color(0xFF1F1A14),
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = tile.biome.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (tile.biome == BiomeType.TEPE) {
                            Color.White.copy(alpha = 0.9f)
                        } else {
                            Color(0xFF2B2118).copy(alpha = 0.78f)
                        },
                        maxLines = 2,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private fun landmarkIcon(landmark: LandmarkType): ImageVector = when (landmark) {
    LandmarkType.ANTHILL_MAIN, LandmarkType.ANTHILL_FREE -> Icons.Rounded.BugReport
    LandmarkType.SUN_MEADOW_MAIN, LandmarkType.MORNING_SUN_FREE, LandmarkType.EVENING_COVE_FREE -> Icons.Rounded.WbSunny
    LandmarkType.POLARIS_PEAK_MAIN, LandmarkType.STAR_STONE_FREE -> Icons.Rounded.NightlightRound
    LandmarkType.MOSS_TREE_FREE -> Icons.Rounded.Park
    LandmarkType.TREASURE_CHEST -> Icons.Rounded.Star
    LandmarkType.START_CAMP, LandmarkType.NONE -> Icons.Rounded.Explore
}

@Composable
private fun CompassWalkPad(
    onMove: (Direction) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DirectionMoveButton(
                label = "Kuzey",
                icon = Icons.Rounded.KeyboardArrowUp,
                onClick = { onMove(Direction.KUZEY) },
                testTag = "move_north_button"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DirectionMoveButton(
                    label = "Batı",
                    icon = Icons.Rounded.KeyboardArrowLeft,
                    onClick = { onMove(Direction.BATI) },
                    testTag = "move_west_button",
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(NightSkyNavy),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = "Pusula",
                        tint = TreasureGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
                DirectionMoveButton(
                    label = "Doğu",
                    icon = Icons.Rounded.KeyboardArrowRight,
                    onClick = { onMove(Direction.DOGU) },
                    testTag = "move_east_button",
                    modifier = Modifier.weight(1f)
                )
            }

            DirectionMoveButton(
                label = "Güney",
                icon = Icons.Rounded.KeyboardArrowDown,
                onClick = { onMove(Direction.GUNEY) },
                testTag = "move_south_button"
            )
        }
    }
}

@Composable
private fun DirectionMoveButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier
            .height(50.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1
        )
    }
}

@Composable
private fun PulsingMapButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "map_pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "map_scale"
    )

    Button(
        onClick = onClick,
        modifier = modifier
            .height(66.dp)
            .scale(scale)
            .testTag("open_map_button"),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary
        )
    ) {
        Icon(
            imageVector = Icons.Rounded.Map,
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.open_map),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
    }
}
