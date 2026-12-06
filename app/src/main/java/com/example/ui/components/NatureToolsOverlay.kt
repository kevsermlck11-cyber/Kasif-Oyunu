package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Direction
import com.example.model.NatureToolType
import com.example.model.Quest
import com.example.model.SunTimeOfDay
import com.example.ui.theme.AdventureGreen
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.NightSkyNavy
import com.example.ui.theme.TreasureAmber
import com.example.ui.theme.TreasureGold
import kotlin.math.hypot

@Composable
fun NatureToolsOverlay(
    quest: Quest,
    alreadyCompleted: Boolean,
    onSubmitDirection: (Direction) -> Boolean,
    onSpeakText: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    var toolReady by remember(quest.id) { mutableStateOf(alreadyCompleted) }
    var solvedNow by remember(quest.id) { mutableStateOf(alreadyCompleted) }
    var wrongFeedback by remember(quest.id) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (quest.isMainStory) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            }
                        ) {
                            Text(
                                text = if (quest.isMainStory) "Ana Hazine İpucu" else "Serbest Doğa Görevi",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = quest.title,
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }

                    IconButton(
                        onClick = { onSpeakText("${quest.storyIntro} ${quest.natureLesson}") },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Sesli oku",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_inspector_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.close_label)
                        )
                    }
                }

                // Story Intro Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = quest.storyIntro,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                // Interactive Nature Tool Lab
                when (quest.toolType) {
                    NatureToolType.ANTHILL_MAGNIFIER -> AnthillMagnifierLab(
                        initiallyDone = alreadyCompleted,
                        onDiscovered = { toolReady = true }
                    )
                    NatureToolType.SUN_SHADOW_DIAL -> SunShadowDialLab(
                        initiallyDone = alreadyCompleted,
                        onObserved = { toolReady = true }
                    )
                    NatureToolType.POLARIS_TELESCOPE -> PolarisTelescopeLab(
                        initiallyDone = alreadyCompleted,
                        onPolarisFound = { toolReady = true }
                    )
                    NatureToolType.MOSS_CLEANER -> MossCleanerLab(
                        initiallyDone = alreadyCompleted,
                        onMossRevealed = { toolReady = true }
                    )
                }

                // Nature Lesson Box (Revealed once tool interaction completes)
                AnimatedVisibility(visible = toolReady) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Doğa Bilgisi:",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = quest.natureLesson,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }

                // Direction Question + 4 Direction Buttons
                if (!solvedNow) {
                    Text(
                        text = quest.questionPrompt,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    if (!toolReady) {
                        Text(
                            text = "Önce yukarıdaki doğa aracını kullanıp ipucunu incele!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    AnimatedVisibility(visible = wrongFeedback) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Hadi tekrar gözlemleyelim! İpucu: ${quest.natureLesson}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DirectionAnswerButton(
                            direction = Direction.KUZEY,
                            enabled = toolReady,
                            onClick = {
                                if (onSubmitDirection(Direction.KUZEY)) {
                                    solvedNow = true
                                    wrongFeedback = false
                                } else {
                                    wrongFeedback = true
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        DirectionAnswerButton(
                            direction = Direction.GUNEY,
                            enabled = toolReady,
                            onClick = {
                                if (onSubmitDirection(Direction.GUNEY)) {
                                    solvedNow = true
                                    wrongFeedback = false
                                } else {
                                    wrongFeedback = true
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DirectionAnswerButton(
                            direction = Direction.DOGU,
                            enabled = toolReady,
                            onClick = {
                                if (onSubmitDirection(Direction.DOGU)) {
                                    solvedNow = true
                                    wrongFeedback = false
                                } else {
                                    wrongFeedback = true
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        DirectionAnswerButton(
                            direction = Direction.BATI,
                            enabled = toolReady,
                            onClick = {
                                if (onSubmitDirection(Direction.BATI)) {
                                    solvedNow = true
                                    wrongFeedback = false
                                } else {
                                    wrongFeedback = true
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    // Success Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = AdventureGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${quest.badgeTitle} Rozeti Açıldı!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = TreasureAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "+${quest.rewardStars}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                text = quest.successMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = quest.nextMapClue,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = AdventureGreen
                            )
                        }
                    }

                    Button(
                        onClick = onClose,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("quest_continue_button"),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = AdventureGreen)
                    ) {
                        Text(
                            text = "Haritada İlerlemeye Devam Et",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DirectionAnswerButton(
    direction: Direction,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tag = when (direction) {
        Direction.KUZEY -> "answer_north"
        Direction.GUNEY -> "answer_south"
        Direction.DOGU -> "answer_east"
        Direction.BATI -> "answer_west"
    }

    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(52.dp)
            .testTag(tag),
        shape = MaterialTheme.shapes.medium
    ) {
        Text(
            text = direction.turkishName,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
private fun AnthillMagnifierLab(
    initiallyDone: Boolean,
    onDiscovered: () -> Unit
) {
    var lensNorm by remember { mutableStateOf(Offset(0.5f, 0.5f)) }
    var inspectedNorthMound by remember { mutableStateOf(initiallyDone) }
    var inspectedSouthDoor by remember { mutableStateOf(initiallyDone) }

    fun checkInspection(norm: Offset) {
        if (norm.y < 0.42f) {
            inspectedNorthMound = true
        }
        if (norm.y > 0.56f) {
            inspectedSouthDoor = true
        }
        if (inspectedNorthMound && inspectedSouthDoor) {
            onDiscovered()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Büyüteci yukarıdaki toprak yığınına ve aşağıdaki yuva kapısına sürükle veya dokun:",
            style = MaterialTheme.typography.labelLarge,
            color = AdventureGreen
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFA7D489))
                .border(2.dp, Color(0xFF5B9A68), RoundedCornerShape(18.dp))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val norm = Offset(
                            (offset.x / size.width).coerceIn(0.1f, 0.9f),
                            (offset.y / size.height).coerceIn(0.1f, 0.9f)
                        )
                        lensNorm = norm
                        checkInspection(norm)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val norm = Offset(
                            (change.position.x / size.width).coerceIn(0.1f, 0.9f),
                            (change.position.y / size.height).coerceIn(0.1f, 0.9f)
                        )
                        lensNorm = norm
                        checkInspection(norm)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Cold northern wind arrows (top)
                for (i in 0..2) {
                    val startX = w * (0.28f + i * 0.22f)
                    drawLine(
                        color = Color(0xFF64B5F6).copy(alpha = 0.7f),
                        start = Offset(startX, h * 0.08f),
                        end = Offset(startX, h * 0.22f),
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )
                }

                // North Soil Mound (top half of anthill)
                val moundPath = Path().apply {
                    moveTo(w * 0.24f, h * 0.56f)
                    quadraticTo(w * 0.5f, h * 0.16f, w * 0.76f, h * 0.56f)
                    close()
                }
                drawPath(path = moundPath, color = Color(0xFF8D5B32))

                // Granular soil texture dots on North mound
                val soilDots = listOf(
                    0.42f to 0.34f, 0.52f to 0.31f, 0.48f to 0.42f,
                    0.37f to 0.46f, 0.61f to 0.45f, 0.55f to 0.38f
                )
                soilDots.forEach { (dx, dy) ->
                    drawCircle(
                        color = Color(0xFF5D3A1A),
                        radius = 5f,
                        center = Offset(w * dx, h * dy)
                    )
                }

                // South Entrance Opening (bottom)
                drawOval(
                    color = Color(0xFF2B1B0E),
                    topLeft = Offset(w * 0.41f, h * 0.56f),
                    size = Size(w * 0.18f, h * 0.18f)
                )

                // Cute tiny ants marching out South entrance
                val antOffsets = listOf(0.47f to 0.78f, 0.54f to 0.84f, 0.44f to 0.88f)
                antOffsets.forEach { (ax, ay) ->
                    drawCircle(color = Color(0xFF1E130A), radius = 6f, center = Offset(w * ax, h * ay))
                    drawCircle(color = Color(0xFF1E130A), radius = 4f, center = Offset(w * ax + 8f, h * ay + 4f))
                }

                // Magnifying Glass Ring
                val lensCenter = Offset(w * lensNorm.x, h * lensNorm.y)
                drawCircle(
                    color = Color.White.copy(alpha = 0.28f),
                    radius = 52f,
                    center = lensCenter
                )
                drawCircle(
                    color = TreasureGold,
                    radius = 52f,
                    center = lensCenter,
                    style = Stroke(width = 8f)
                )
                drawLine(
                    color = Color(0xFF5D3A1A),
                    start = Offset(lensCenter.x + 36f, lensCenter.y + 36f),
                    end = Offset(lensCenter.x + 68f, lensCenter.y + 68f),
                    strokeWidth = 12f,
                    cap = StrokeCap.Round
                )
            }

            // Direction reference badges on North & South of the anthill view
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (inspectedNorthMound) AdventureGreen else Color.White.copy(alpha = 0.88f),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
            ) {
                Text(
                    text = if (inspectedNorthMound) "✓ Kuzey: Yığma Toprak" else "Yukarısı: Toprak Yığını",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (inspectedNorthMound) Color.White else Color(0xFF2B2118),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (inspectedSouthDoor) AdventureGreen else Color.White.copy(alpha = 0.88f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp)
            ) {
                Text(
                    text = if (inspectedSouthDoor) "✓ Güney: Yuva Kapısı" else "Aşağısı: Yuva Kapısı",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (inspectedSouthDoor) Color.White else Color(0xFF2B2118),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun SunShadowDialLab(
    initiallyDone: Boolean,
    onObserved: () -> Unit
) {
    var selectedTime by remember { mutableStateOf(SunTimeOfDay.SABAH) }
    var visitedTimes by remember {
        mutableStateOf(if (initiallyDone) SunTimeOfDay.entries.toSet() else setOf(SunTimeOfDay.SABAH))
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Günün saatlerine dokunup güneşin yerini ve çubuğun gölgesini izle:",
            style = MaterialTheme.typography.labelLarge,
            color = AdventureGreen
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SunTimeOfDay.entries.forEach { time ->
                FilterChip(
                    selected = selectedTime == time,
                    onClick = {
                        selectedTime = time
                        visitedTimes = visitedTimes + time
                        if (visitedTimes.size >= 2) {
                            onObserved()
                        }
                    },
                    label = {
                        Text(
                            text = time.label.substringBefore(" "),
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(2.dp, TreasureAmber, RoundedCornerShape(18.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                val skyBrush = when (selectedTime) {
                    SunTimeOfDay.SABAH -> Brush.verticalGradient(
                        listOf(Color(0xFF8ECAE6), Color(0xFFFFD166))
                    )
                    SunTimeOfDay.OGLE -> Brush.verticalGradient(
                        listOf(Color(0xFF4EA8DE), Color(0xFFBDE0FE))
                    )
                    SunTimeOfDay.AKSAM -> Brush.verticalGradient(
                        listOf(Color(0xFF3D348B), Color(0xFFF3722C))
                    )
                }
                drawRect(brush = skyBrush)

                // Green meadow ground
                drawRect(
                    color = Color(0xFF70B77E),
                    topLeft = Offset(0f, h * 0.58f),
                    size = Size(w, h * 0.42f)
                )

                // Sun position: Sabah=Right(Doğu), Öğle=Top-center, Akşam=Left(Batı)
                val sunPos = when (selectedTime) {
                    SunTimeOfDay.SABAH -> Offset(w * 0.84f, h * 0.28f)
                    SunTimeOfDay.OGLE -> Offset(w * 0.5f, h * 0.16f)
                    SunTimeOfDay.AKSAM -> Offset(w * 0.16f, h * 0.28f)
                }
                drawCircle(color = Color(0xFFFFE066).copy(alpha = 0.4f), radius = 48f, center = sunPos)
                drawCircle(color = TreasureGold, radius = 30f, center = sunPos)

                // Shadow stick base in center
                val stickBase = Offset(w * 0.5f, h * 0.74f)
                val shadowEnd = when (selectedTime) {
                    SunTimeOfDay.SABAH -> Offset(w * 0.22f, h * 0.77f) // Batı
                    SunTimeOfDay.OGLE -> Offset(w * 0.5f, h * 0.59f) // Kuzey
                    SunTimeOfDay.AKSAM -> Offset(w * 0.78f, h * 0.77f) // Doğu
                }
                drawLine(
                    color = Color.Black.copy(alpha = 0.35f),
                    start = stickBase,
                    end = shadowEnd,
                    strokeWidth = 14f,
                    cap = StrokeCap.Round
                )

                // Wooden Stick
                drawLine(
                    color = Color(0xFF5D3A1A),
                    start = stickBase,
                    end = Offset(stickBase.x, stickBase.y - 52f),
                    strokeWidth = 12f,
                    cap = StrokeCap.Round
                )
            }

            Text(
                text = "BATI ◀",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 8.dp)
            )
            Text(
                text = "▶ DOĞU",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.9f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
            ) {
                Text(
                    text = selectedTime.hint,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF2B2118),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun PolarisTelescopeLab(
    initiallyDone: Boolean,
    onPolarisFound: () -> Unit
) {
    var lensNorm by remember {
        mutableStateOf(if (initiallyDone) Offset(0.5f, 0.24f) else Offset(0.24f, 0.72f))
    }
    var foundPolaris by remember { mutableStateOf(initiallyDone) }

    val polarisNorm = Offset(0.5f, 0.24f)

    fun checkLock(norm: Offset) {
        val dist = hypot(norm.x - polarisNorm.x, norm.y - polarisNorm.y)
        if (dist <= 0.14f) {
            foundPolaris = true
            onPolarisFound()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Dürbünü gece gökyüzünde sürükle ve parlak Kutup Yıldızı'nı yakala:",
            style = MaterialTheme.typography.labelLarge,
            color = NightSkyNavy
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(NightSkyDeep)
                .border(2.dp, TreasureGold, RoundedCornerShape(18.dp))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val norm = Offset(
                            (offset.x / size.width).coerceIn(0.1f, 0.9f),
                            (offset.y / size.height).coerceIn(0.1f, 0.9f)
                        )
                        lensNorm = norm
                        checkLock(norm)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val norm = Offset(
                            (change.position.x / size.width).coerceIn(0.1f, 0.9f),
                            (change.position.y / size.height).coerceIn(0.1f, 0.9f)
                        )
                        lensNorm = norm
                        checkLock(norm)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Background decorative stars
                val bgStars = listOf(
                    0.12f to 0.18f, 0.85f to 0.22f, 0.18f to 0.55f,
                    0.78f to 0.68f, 0.65f to 0.82f, 0.3f to 0.84f,
                    0.88f to 0.45f, 0.14f to 0.38f
                )
                bgStars.forEach { (sx, sy) ->
                    drawCircle(
                        color = Color.White.copy(alpha = 0.55f),
                        radius = 3.5f,
                        center = Offset(w * sx, h * sy)
                    )
                }

                // Big Dipper (Büyük Ayı) 7 stars leading to Polaris
                val dipperPoints = listOf(
                    Offset(w * 0.25f, h * 0.66f),
                    Offset(w * 0.33f, h * 0.59f),
                    Offset(w * 0.40f, h * 0.60f),
                    Offset(w * 0.45f, h * 0.54f),
                    Offset(w * 0.56f, h * 0.52f),
                    Offset(w * 0.58f, h * 0.42f),
                    Offset(w * 0.47f, h * 0.44f)
                )
                for (i in 0 until dipperPoints.lastIndex) {
                    drawLine(
                        color = Color(0xFF90CAF9).copy(alpha = 0.45f),
                        start = dipperPoints[i],
                        end = dipperPoints[i + 1],
                        strokeWidth = 3f
                    )
                }
                dipperPoints.forEach { pt ->
                    drawCircle(color = Color(0xFFE3F2FD), radius = 6f, center = pt)
                }

                // Pointer dashed-feel guide from dipper rim to Polaris
                val polarisPos = Offset(w * polarisNorm.x, h * polarisNorm.y)
                drawLine(
                    color = TreasureGold.copy(alpha = if (foundPolaris) 0.75f else 0.35f),
                    start = dipperPoints[5],
                    end = polarisPos,
                    strokeWidth = 3f
                )

                // Polaris (Bright North Star)
                drawCircle(
                    color = TreasureGold.copy(alpha = 0.35f),
                    radius = if (foundPolaris) 30f else 18f,
                    center = polarisPos
                )
                drawCircle(
                    color = Color(0xFFFFF59D),
                    radius = if (foundPolaris) 13f else 9f,
                    center = polarisPos
                )

                // Telescope Circle Lens
                val lensCenter = Offset(w * lensNorm.x, h * lensNorm.y)
                drawCircle(
                    color = Color.White.copy(alpha = 0.12f),
                    radius = 64f,
                    center = lensCenter
                )
                drawCircle(
                    color = if (foundPolaris) AdventureGreen else TreasureGold,
                    radius = 64f,
                    center = lensCenter,
                    style = Stroke(width = 7f)
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (foundPolaris) AdventureGreen else Color.Black.copy(alpha = 0.55f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
            ) {
                Text(
                    text = if (foundPolaris) {
                        "★ Kutup Yıldızı Kilitlendi! (Kuzey)"
                    } else {
                        "Büyük Ayı'nın ucundaki en parlak yıldızı ara..."
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun MossCleanerLab(
    initiallyDone: Boolean,
    onMossRevealed: () -> Unit
) {
    var scrubCount by remember { mutableIntStateOf(if (initiallyDone) 4 else 0) }
    val revealed = scrubCount >= 3

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Ağaç gövdesinin üzerindeki yaprakları temizlemek için gövdeye dokun veya kaydır:",
            style = MaterialTheme.typography.labelLarge,
            color = AdventureGreen
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFD8F3DC))
                .border(2.dp, AdventureGreen, RoundedCornerShape(18.dp))
                .pointerInput(Unit) {
                    detectTapGestures {
                        scrubCount += 1
                        if (scrubCount >= 3) onMossRevealed()
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        scrubCount += 1
                        if (scrubCount >= 3) onMossRevealed()
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Tree Trunk cross-section / top-down view
                drawCircle(
                    color = Color(0xFF7F5539),
                    radius = h * 0.38f,
                    center = Offset(w * 0.5f, h * 0.5f)
                )
                drawCircle(
                    color = Color(0xFFB08968),
                    radius = h * 0.28f,
                    center = Offset(w * 0.5f, h * 0.5f)
                )

                // Green Moss on the North (top) rim of the trunk
                val mossAlpha = if (revealed) 1f else 0.35f + scrubCount * 0.2f
                drawArc(
                    color = Color(0xFF2D6A4F).copy(alpha = mossAlpha.coerceAtMost(1f)),
                    startAngle = 210f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(w * 0.5f - h * 0.38f, h * 0.12f),
                    size = Size(h * 0.76f, h * 0.76f),
                    style = Stroke(width = 24f, cap = StrokeCap.Round)
                )

                // Remaining autumn leaves hiding moss before scrubbed
                if (!revealed) {
                    val leaves = listOf(0.45f to 0.16f, 0.55f to 0.18f, 0.50f to 0.14f)
                    leaves.drop(scrubCount.coerceAtMost(3)).forEach { (lx, ly) ->
                        drawOval(
                            color = Color(0xFFE07A5F),
                            topLeft = Offset(w * lx - 18f, h * ly - 10f),
                            size = Size(36f, 20f)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (revealed) AdventureGreen else Color.White.copy(alpha = 0.9f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
            ) {
                Text(
                    text = if (revealed) {
                        "✓ Yeşil Yosunlar Kuzey Tarafında!"
                    } else {
                        "Yaprakları temizle (${scrubCount.coerceAtMost(3)}/3)"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (revealed) Color.White else Color(0xFF2B2118),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
