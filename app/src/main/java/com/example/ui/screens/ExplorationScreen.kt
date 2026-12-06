package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.requiredSize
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WorldMapData
import com.example.model.Direction
import com.example.model.LandmarkType
import com.example.model.WorldLandmark
import com.example.ui.GameOverlay
import com.example.ui.GameUiState
import com.example.ui.theme.AdventureGreen
import com.example.ui.theme.NightSkyNavy
import com.example.ui.theme.TreasureAmber
import com.example.ui.theme.TreasureGold
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ExplorationScreen(
    uiState: GameUiState,
    onStepDirection: (Direction) -> Unit,
    onTapWorld: (Float, Float) -> Unit,
    onTickWalkTarget: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenBag: () -> Unit,
    onOpenInspector: () -> Unit,
    onToggleTts: () -> Unit,
    onSpeakText: (String) -> Unit,
    onDismissFeedback: () -> Unit,
    onBackHome: () -> Unit
) {
    val scrollState = rememberScrollState()
    val nearbyLandmark = uiState.nearbyLandmark
    val nearbyQuest = nearbyLandmark?.questId?.let { WorldMapData.questById[it] }
    val canInspectNearby = nearbyQuest != null ||
        (nearbyLandmark?.landmarkType == LandmarkType.TREASURE_CHEST &&
            uiState.completedMainCount >= uiState.mainQuests.size)

    // Smooth walk-to-tap loop
    LaunchedEffect(uiState.walkTarget, uiState.activeOverlay) {
        if (uiState.walkTarget != null && uiState.activeOverlay == GameOverlay.None) {
            while (true) {
                onTickWalkTarget()
                delay(32L)
            }
        }
    }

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

            // Current Objective Banner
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
                            text = "Bölge: ${uiState.currentLocationLabel} • Patikaya dokun veya yön tuşlarını basılı tut!",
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

            // Continuous Real Nature Scenery Viewport (Zero Blocks!)
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ContinuousNatureViewport(
                    uiState = uiState,
                    onTapWorld = onTapWorld,
                    onTapLandmark = { landmark ->
                        if (nearbyLandmark?.id == landmark.id && canInspectNearby) {
                            onOpenInspector()
                        } else {
                            onTapWorld(landmark.x, landmark.y)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.08f)
                )
            }

            // Context-Sensitive Inspect Landmark Button
            AnimatedVisibility(visible = canInspectNearby) {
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
                        text = if (nearbyQuest != null) {
                            "${nearbyQuest.title}: Doğayı İncele"
                        } else {
                            "Büyük Hazine Sandığını Aç!"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            // Bottom Controls: Hold/Tap Compass Walk Pad + Map & Bag Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompassWalkPad(
                    onStepDirection = onStepDirection,
                    modifier = Modifier.weight(1.15f)
                )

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
private fun ContinuousNatureViewport(
    uiState: GameUiState,
    onTapWorld: (Float, Float) -> Unit,
    onTapLandmark: (WorldLandmark) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val infiniteTransition = rememberInfiniteTransition(label = "nature_ambience")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambience_phase"
    )

    BoxWithConstraints(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .border(2.5.dp, Color(0xFF7F5539).copy(alpha = 0.5f), MaterialTheme.shapes.large)
    ) {
        val vwPx = with(density) { maxWidth.toPx() }
        val vhPx = with(density) { maxHeight.toPx() }
        val worldPx = max(vwPx, vhPx) * 2.45f
        val worldDp = with(density) { worldPx.toDp() }

        val targetCamX = (vwPx / 2f - uiState.posX * worldPx).coerceIn(vwPx - worldPx, 0f)
        val targetCamY = (vhPx / 2f - uiState.posY * worldPx).coerceIn(vhPx - worldPx, 0f)

        val camX by animateFloatAsState(
            targetValue = targetCamX,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "cam_x"
        )
        val camY by animateFloatAsState(
            targetValue = targetCamY,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "cam_y"
        )

        val animPlayerX by animateFloatAsState(
            targetValue = uiState.posX,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "player_x"
        )
        val animPlayerY by animateFloatAsState(
            targetValue = uiState.posY,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "player_y"
        )

        // Tap-to-walk layer + panoramic real nature illustration
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(worldPx, camX, camY) {
                    detectTapGestures { tap ->
                        val worldX = ((tap.x - camX) / worldPx).coerceIn(0.08f, 0.92f)
                        val worldY = ((tap.y - camY) / worldPx).coerceIn(0.08f, 0.92f)
                        onTapWorld(worldX, worldY)
                    }
                }
        ) {
            // Zoomed continuous painterly nature world
            Image(
                painter = painterResource(id = R.drawable.img_nature_world_1796551610275),
                contentDescription = "Doğa keşif manzarası",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .requiredSize(worldDp)
                    .offset { IntOffset(camX.roundToInt(), camY.roundToInt()) }
            )

            // Trail, ambient clouds, walk target ring, and Kaşif Efe + Pıtır character on Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Explorer trail path in soft warm cream
                if (uiState.trailPoints.size >= 2) {
                    val pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
                    for (i in 0 until uiState.trailPoints.lastIndex) {
                        val p1 = uiState.trailPoints[i]
                        val p2 = uiState.trailPoints[i + 1]
                        drawLine(
                            color = Color(0xFFFFF8E7).copy(alpha = 0.72f),
                            start = Offset(camX + p1.first * worldPx, camY + p1.second * worldPx),
                            end = Offset(camX + p2.first * worldPx, camY + p2.second * worldPx),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round,
                            pathEffect = pathEffect
                        )
                    }
                }

                // Walk target ring when tapping a spot in nature
                uiState.walkTarget?.let { (tx, ty) ->
                    val targetScreen = Offset(camX + tx * worldPx, camY + ty * worldPx)
                    val ringRadius = 18f + 5f * sin(pulse * 2f)
                    drawCircle(
                        color = TreasureGold.copy(alpha = 0.35f),
                        radius = ringRadius + 6f,
                        center = targetScreen
                    )
                    drawCircle(
                        color = Color.White,
                        radius = ringRadius,
                        center = targetScreen,
                        style = Stroke(width = 4f)
                    )
                }

                // Kaşif Efe character in world coordinates
                val bob = if (uiState.walkTarget != null) sin(pulse * 4f) * 4f else sin(pulse) * 1.5f
                val efePos = Offset(
                    x = camX + animPlayerX * worldPx,
                    y = camY + animPlayerY * worldPx + bob
                )

                // Soft shadow under Efe
                drawOval(
                    color = Color.Black.copy(alpha = 0.28f),
                    topLeft = Offset(efePos.x - 18f, efePos.y + 14f),
                    size = androidx.compose.ui.geometry.Size(36f, 12f)
                )

                // Backpack
                drawCircle(
                    color = Color(0xFF8D5B32),
                    radius = 16f,
                    center = Offset(efePos.x - uiState.facingDirection.dx * 7f, efePos.y + 2f)
                )

                // Jacket / body
                drawCircle(
                    color = AdventureGreen,
                    radius = 17f,
                    center = efePos
                )

                // Explorer hat brim & crown
                drawOval(
                    color = Color(0xFFDDA15E),
                    topLeft = Offset(efePos.x - 18f, efePos.y - 24f),
                    size = androidx.compose.ui.geometry.Size(36f, 14f)
                )
                drawCircle(
                    color = Color(0xFFBC6C25),
                    radius = 11f,
                    center = Offset(efePos.x, efePos.y - 20f)
                )

                // Brass compass gleam held by Efe
                drawCircle(
                    color = TreasureGold,
                    radius = 7f,
                    center = Offset(efePos.x + 15f, efePos.y + 2f)
                )

                // Pıtır the colorful parrot fluttering beside Efe
                val pitirOffset = Offset(
                    x = efePos.x - 24f,
                    y = efePos.y - 22f + sin(pulse * 2f) * 4f
                )
                drawCircle(color = Color(0xFFE63946), radius = 8f, center = pitirOffset)
                drawCircle(color = Color(0xFF52B788), radius = 5f, center = Offset(pitirOffset.x - 5f, pitirOffset.y + 2f))
                drawCircle(color = TreasureGold, radius = 3f, center = Offset(pitirOffset.x + 6f, pitirOffset.y - 1f))
            }

            // Organic Nature Landmarks overlaid directly at their terrain coordinates
            WorldMapData.landmarks.forEach { landmark ->
                val screenX = camX + landmark.x * worldPx
                val screenY = camY + landmark.y * worldPx
                if (screenX in -120f..(vwPx + 120f) && screenY in -120f..(vhPx + 120f)) {
                    val isCompleted = landmark.questId != null && landmark.questId in uiState.completedQuestIds
                    val isNearby = uiState.nearbyLandmark?.id == landmark.id
                    val isMainTarget = uiState.nextMainTargetCoord == (landmark.x to landmark.y)

                    NatureLandmarkPin(
                        landmark = landmark,
                        isCompleted = isCompleted,
                        isNearby = isNearby,
                        isMainTarget = isMainTarget,
                        onClick = { onTapLandmark(landmark) },
                        modifier = Modifier.offset {
                            IntOffset(
                                (screenX - with(density) { 46.dp.toPx() }).roundToInt(),
                                (screenY - with(density) { 30.dp.toPx() }).roundToInt()
                            )
                        }
                    )
                }
            }

            // Floating Cardinal Direction Indicators around the real nature scene
            CardinalOverlayPill(
                text = "▲ KUZEY",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
            )
            CardinalOverlayPill(
                text = "▼ GÜNEY",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
            )
            CardinalOverlayPill(
                text = "◀ BATI",
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 8.dp)
            )
            CardinalOverlayPill(
                text = "DOĞU ▶",
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
            )
        }
    }
}

@Composable
private fun NatureLandmarkPin(
    landmark: WorldLandmark,
    isCompleted: Boolean,
    isNearby: Boolean,
    isMainTarget: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (landmark.landmarkType) {
        LandmarkType.ANTHILL_MAIN, LandmarkType.ANTHILL_FREE -> Icons.Rounded.BugReport
        LandmarkType.SUN_MEADOW_MAIN, LandmarkType.MORNING_SUN_FREE, LandmarkType.EVENING_COVE_FREE -> Icons.Rounded.WbSunny
        LandmarkType.POLARIS_PEAK_MAIN, LandmarkType.STAR_STONE_FREE -> Icons.Rounded.NightlightRound
        LandmarkType.MOSS_TREE_FREE -> Icons.Rounded.Park
        LandmarkType.TREASURE_CHEST -> Icons.Rounded.Star
        LandmarkType.START_CAMP -> Icons.Rounded.Explore
    }

    val badgeColor = when {
        isCompleted -> AdventureGreen
        isMainTarget -> TreasureGold
        landmark.landmarkType == LandmarkType.START_CAMP -> NightSkyNavy
        else -> TreasureAmber
    }

    Column(
        modifier = modifier
            .width(92.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(if (isNearby) 44.dp else 38.dp)
                .clip(CircleShape)
                .background(badgeColor)
                .border(
                    width = if (isNearby) 3.dp else 2.dp,
                    color = Color.White,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isCompleted) Icons.Rounded.CheckCircle else icon,
                contentDescription = landmark.title,
                tint = if (isMainTarget && !isCompleted) Color(0xFF3E2600) else Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color.White.copy(alpha = 0.88f),
            shadowElevation = 2.dp
        ) {
            Text(
                text = landmark.title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2B2118),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun CardinalOverlayPill(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = NightSkyNavy.copy(alpha = 0.80f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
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
private fun CompassWalkPad(
    onStepDirection: (Direction) -> Unit,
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
                onStep = { onStepDirection(Direction.KUZEY) },
                testTag = "move_north_button"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DirectionMoveButton(
                    label = "Batı",
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    onStep = { onStepDirection(Direction.BATI) },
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
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    onStep = { onStepDirection(Direction.DOGU) },
                    testTag = "move_east_button",
                    modifier = Modifier.weight(1f)
                )
            }

            DirectionMoveButton(
                label = "Güney",
                icon = Icons.Rounded.KeyboardArrowDown,
                onStep = { onStepDirection(Direction.GUNEY) },
                testTag = "move_south_button"
            )
        }
    }
}

@Composable
private fun DirectionMoveButton(
    label: String,
    icon: ImageVector,
    onStep: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    LaunchedEffect(isPressed) {
        if (isPressed) {
            delay(140L)
            while (true) {
                onStep()
                delay(55L)
            }
        }
    }

    FilledTonalButton(
        onClick = onStep,
        interactionSource = interactionSource,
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
