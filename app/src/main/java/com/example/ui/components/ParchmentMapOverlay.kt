package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WorldMapData
import com.example.model.LandmarkType
import com.example.model.WorldLandmark
import com.example.ui.GameUiState
import com.example.ui.theme.AdventureGreen
import com.example.ui.theme.NightSkyNavy
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.TreasureAmber
import com.example.ui.theme.TreasureGold
import kotlin.math.roundToInt

@Composable
fun ParchmentMapOverlay(
    uiState: GameUiState,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    var selectedLandmark by remember {
        val targetCoord = uiState.nextMainTargetCoord
        mutableStateOf<WorldLandmark?>(
            WorldMapData.landmarks.firstOrNull { (it.x to it.y) == targetCoord }
                ?: WorldMapData.landmarks.firstOrNull()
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
                        .alpha(0.30f),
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
                                    text = "Haritadaki noktalara dokunup yönüne bak!",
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

                        // Continuous Panoramic Island Map
                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .border(2.5.dp, Color(0xFF8C6D46), RoundedCornerShape(16.dp))
                        ) {
                            val density = LocalDensity.current
                            val mapWidthPx = with(density) { maxWidth.toPx() }
                            val mapHeightPx = with(density) { maxHeight.toPx() }

                            Image(
                                painter = painterResource(id = R.drawable.img_nature_world_1796551610275),
                                contentDescription = "Altın Pusula Adası tam haritası",
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Explorer breadcrumb trail & live location pin
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                if (uiState.trailPoints.size >= 2) {
                                    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                    for (i in 0 until uiState.trailPoints.lastIndex) {
                                        val p1 = uiState.trailPoints[i]
                                        val p2 = uiState.trailPoints[i + 1]
                                        drawLine(
                                            color = Color.White.copy(alpha = 0.85f),
                                            start = Offset(p1.first * size.width, p1.second * size.height),
                                            end = Offset(p2.first * size.width, p2.second * size.height),
                                            strokeWidth = 4f,
                                            cap = StrokeCap.Round,
                                            pathEffect = dash
                                        )
                                    }
                                }
                            }

                            // Landmarks on the panoramic map
                            WorldMapData.landmarks.forEach { landmark ->
                                val isCompleted = landmark.questId != null &&
                                    landmark.questId in uiState.completedQuestIds
                                val isMainTarget = uiState.nextMainTargetCoord == (landmark.x to landmark.y)
                                val isSelected = selectedLandmark?.id == landmark.id

                                val icon = when (landmark.landmarkType) {
                                    LandmarkType.ANTHILL_MAIN, LandmarkType.ANTHILL_FREE -> Icons.Rounded.BugReport
                                    LandmarkType.SUN_MEADOW_MAIN, LandmarkType.MORNING_SUN_FREE, LandmarkType.EVENING_COVE_FREE -> Icons.Rounded.WbSunny
                                    LandmarkType.POLARIS_PEAK_MAIN, LandmarkType.STAR_STONE_FREE -> Icons.Rounded.NightlightRound
                                    LandmarkType.MOSS_TREE_FREE -> Icons.Rounded.Park
                                    LandmarkType.TREASURE_CHEST -> Icons.Rounded.Star
                                    LandmarkType.START_CAMP -> Icons.Rounded.Flag
                                }

                                val pinColor = when {
                                    isCompleted -> AdventureGreen
                                    isMainTarget -> TreasureGold
                                    landmark.landmarkType == LandmarkType.START_CAMP -> NightSkyNavy
                                    else -> TreasureAmber
                                }

                                val pinSizePx = with(density) { 26.dp.toPx() }
                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                (landmark.x * mapWidthPx - pinSizePx / 2f).roundToInt(),
                                                (landmark.y * mapHeightPx - pinSizePx / 2f).roundToInt()
                                            )
                                        }
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(pinColor)
                                        .border(
                                            width = if (isSelected) 2.5.dp else 1.5.dp,
                                            color = if (isSelected) NightSkyNavy else Color.White,
                                            shape = CircleShape
                                        )
                                        .clickable { selectedLandmark = landmark },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isCompleted) Icons.Rounded.CheckCircle else icon,
                                        contentDescription = landmark.title,
                                        tint = if (isMainTarget && !isCompleted) Color(0xFF3E2600) else Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }

                            // Kaşif Efe current position badge
                            val efeSizePx = with(density) { 30.dp.toPx() }
                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            (uiState.posX * mapWidthPx - efeSizePx / 2f).roundToInt(),
                                            (uiState.posY * mapHeightPx - efeSizePx / 2f).roundToInt()
                                        )
                                    }
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(AdventureGreen)
                                    .border(2.5.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Efe",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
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
                        MapLegendDot(color = AdventureGreen, label = "Efe / Tamam")
                        MapLegendDot(color = TreasureGold, label = "Ana Hedef")
                        MapLegendDot(color = TreasureAmber, label = "Serbest Görev")
                    }

                    // Selected Landmark Direction Tooltip
                    selectedLandmark?.let { landmark ->
                        val dirHint = WorldMapData.getRelativeDirectionHint(
                            uiState.posX,
                            uiState.posY,
                            landmark.x,
                            landmark.y
                        )
                        val quest = landmark.questId?.let { WorldMapData.questById[it] }
                        val tag = when {
                            landmark.landmarkType == LandmarkType.TREASURE_CHEST -> "Büyük Hazine"
                            quest?.isMainStory == true -> "Ana Hikâye İpucu"
                            quest != null -> "Serbest Görev"
                            else -> "Başlangıç"
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.90f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${landmark.title} • $tag",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF2B2118)
                                )
                                Text(
                                    text = "Kaşif Efe'ye göre: $dirHint",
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
                            text = "Haritayı Kapat ve Doğada İlerle",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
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
