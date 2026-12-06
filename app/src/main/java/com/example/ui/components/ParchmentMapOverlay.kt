package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WorldMapData
import com.example.model.BiomeType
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
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentDeep
import com.example.ui.theme.TreasureAmber
import com.example.ui.theme.TreasureGold

@Composable
fun ParchmentMapOverlay(
    uiState: GameUiState,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    var selectedTile by remember {
        mutableStateOf<MapTile?>(
            uiState.nextMainTargetCoord?.let { (tx, ty) -> uiState.worldGrid[ty][tx] }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = ParchmentCream),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(14.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.img_island_parchment_1796548507923),
                    contentDescription = null,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0.28f),
                    contentScale = ContentScale.Crop
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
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
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Büyük Ada Haritası",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color(0xFF2B2118)
                                )
                                Text(
                                    text = "Bir noktaya dokunup yönüne bak!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF5D4D3E)
                                )
                            }
                        }

                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_map_icon_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.close_label),
                                tint = Color(0xFF2B2118)
                            )
                        }
                    }

                    // Active Clue Strip
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = TreasureAmber.copy(alpha = 0.22f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, TreasureAmber, RoundedCornerShape(14.dp))
                    ) {
                        Text(
                            text = uiState.currentObjectiveText,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF3E2600),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }

                    // North indicator
                    Text(
                        text = "▲ KUZEY (Yukarı)",
                        style = MaterialTheme.typography.labelLarge,
                        color = NightSkyNavy
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "B\nA\nT\nI",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = NightSkyNavy,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(end = 6.dp)
                        )

                        // 8x8 World Map Grid
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ParchmentDeep.copy(alpha = 0.7f))
                                .border(2.dp, Color(0xFFB09362), RoundedCornerShape(14.dp))
                                .padding(4.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            for (y in 0 until WorldMapData.GRID_SIZE) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    for (x in 0 until WorldMapData.GRID_SIZE) {
                                        val tile = uiState.worldGrid[y][x]
                                        val isPlayer = x == uiState.playerX && y == uiState.playerY
                                        val isDiscovered = (x to y) in uiState.discoveredCoords
                                        val isMainTarget = uiState.nextMainTargetCoord == (x to y)
                                        val quest = tile.questId?.let { WorldMapData.questById[it] }
                                        val isCompleted = quest != null && quest.id in uiState.completedQuestIds
                                        val isLandmarkVisible = tile.landmark != LandmarkType.NONE

                                        ParchmentGridCell(
                                            tile = tile,
                                            isPlayer = isPlayer,
                                            isDiscovered = isDiscovered,
                                            isMainTarget = isMainTarget,
                                            isCompleted = isCompleted,
                                            isSelected = selectedTile?.x == x && selectedTile?.y == y,
                                            isLandmarkVisible = isLandmarkVisible,
                                            onClick = { selectedTile = tile },
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "D\nO\nĞ\nU",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = NightSkyNavy,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }

                    Text(
                        text = "▼ GÜNEY (Aşağı)",
                        style = MaterialTheme.typography.labelLarge,
                        color = NightSkyNavy
                    )

                    // Legend Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MapLegendDot(color = AdventureGreen, label = "Efe")
                        MapLegendDot(color = TreasureGold, label = "Ana Hedef")
                        MapLegendDot(color = TreasureAmber, label = "Serbest Görev")
                        MapLegendDot(color = Color(0xFF9C8E74), label = "Sisli Alan")
                    }

                    // Selected Tile Direction Tooltip
                    selectedTile?.let { tile ->
                        val dirHint = WorldMapData.getRelativeDirectionHint(
                            uiState.playerX,
                            uiState.playerY,
                            tile.x,
                            tile.y
                        )
                        val quest = tile.questId?.let { WorldMapData.questById[it] }
                        val tag = when {
                            tile.landmark == LandmarkType.TREASURE_CHEST -> "Büyük Hazine"
                            quest?.isMainStory == true -> "Ana Hikâye İpucu"
                            quest != null -> "Serbest Görev"
                            else -> tile.biome.displayName
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${tile.title} • $tag",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF2B2118)
                                )
                                Text(
                                    text = if (tile.x == uiState.playerX && tile.y == uiState.playerY) {
                                        "Şu an tam buradasın!"
                                    } else {
                                        "Kaşif Efe'ye göre: $dirHint"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AdventureGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onClose,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("close_map_button"),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = AdventureGreen)
                    ) {
                        Text(
                            text = "Haritayı Kapat ve İlerle",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ParchmentGridCell(
    tile: MapTile,
    isPlayer: Boolean,
    isDiscovered: Boolean,
    isMainTarget: Boolean,
    isCompleted: Boolean,
    isSelected: Boolean,
    isLandmarkVisible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val baseColor = when {
        !isDiscovered && !isLandmarkVisible -> Color(0xFFD6C7A9)
        tile.biome == BiomeType.KUMSAL -> BiomeSand
        tile.biome == BiomeType.CAYIR -> BiomeMeadow
        tile.biome == BiomeType.ORMAN -> BiomeForest
        tile.biome == BiomeType.TEPE -> BiomePeak
        else -> BiomeWater
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(baseColor)
            .border(
                width = when {
                    isPlayer -> 2.5.dp
                    isMainTarget -> 2.dp
                    isSelected -> 2.dp
                    else -> 0.5.dp
                },
                color = when {
                    isPlayer -> Color.White
                    isMainTarget -> TreasureGold
                    isSelected -> NightSkyNavy
                    else -> Color(0xFF8C734B).copy(alpha = 0.45f)
                },
                shape = RoundedCornerShape(6.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        when {
            isPlayer -> {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(AdventureGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "E",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            tile.landmark == LandmarkType.TREASURE_CHEST -> {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "Büyük Hazine",
                    tint = Color(0xFFB36800),
                    modifier = Modifier.size(18.dp)
                )
            }
            isCompleted -> {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Tamamlandı",
                    tint = AdventureGreen,
                    modifier = Modifier.size(16.dp)
                )
            }
            isMainTarget -> {
                Icon(
                    imageVector = Icons.Rounded.Flag,
                    contentDescription = tile.title,
                    tint = Color(0xFF9C4D00),
                    modifier = Modifier.size(17.dp)
                )
            }
            isLandmarkVisible -> {
                val icon = when (tile.landmark) {
                    LandmarkType.ANTHILL_MAIN, LandmarkType.ANTHILL_FREE -> Icons.Rounded.BugReport
                    LandmarkType.SUN_MEADOW_MAIN, LandmarkType.MORNING_SUN_FREE, LandmarkType.EVENING_COVE_FREE -> Icons.Rounded.WbSunny
                    LandmarkType.POLARIS_PEAK_MAIN, LandmarkType.STAR_STONE_FREE -> Icons.Rounded.NightlightRound
                    LandmarkType.MOSS_TREE_FREE -> Icons.Rounded.Park
                    else -> Icons.Rounded.Flag
                }
                Icon(
                    imageVector = icon,
                    contentDescription = tile.title,
                    tint = if (tile.biome == BiomeType.TEPE) Color.White else Color(0xFF3E2600),
                    modifier = Modifier.size(15.dp)
                )
            }
            !isDiscovered -> {
                Text(
                    text = "?",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF7B6B4F)
                )
            }
        }
    }
}

@Composable
private fun MapLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF2B2118)
        )
    }
}
