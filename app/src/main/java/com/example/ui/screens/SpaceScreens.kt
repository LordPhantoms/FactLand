package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.FactWithBookmark
import com.example.data.seed.SpaceSeedData
import com.example.model.SpaceBody
import com.example.model.SpaceBodyKind
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FactArticleCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CrimsonSoftGlow
import com.example.ui.theme.DividerDark
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PureWhite
import com.example.util.PersianTextNormalizer
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SpaceExplorerScreen(
    onBackClick: () -> Unit,
    onOpenSpaceBody: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedKind by remember { mutableStateOf<SpaceBodyKind?>(null) }
    var focusedBodyId by remember { mutableStateOf("saturn") }

    val filteredBodies = remember(selectedKind) {
        if (selectedKind == null) {
            SpaceSeedData.bodies
        } else {
            SpaceSeedData.bodies.filter { it.kind == selectedKind }
        }
    }
    val focusedBody = remember(focusedBodyId) {
        SpaceSeedData.findById(focusedBodyId) ?: SpaceSeedData.bodies.first()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 96.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("space_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "بازگشت",
                        tint = PureWhite,
                    )
                }
                Column {
                    Text(
                        text = "کاوش در فضا و کیهان سه‌بعدی",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "نمایش سه‌بعدی سبک از خورشید، سیاره‌ها، ماه، ستاره‌ها و کهکشان‌ها",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGray,
                    )
                }
            }
        }

        // Interactive 3D-style space stage preview
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("space_hero_stage"),
                onClick = { onOpenSpaceBody(focusedBody.id) },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, DividerDark),
            ) {
                Column {
                    InteractiveCelestialViewport(
                        body = focusedBody,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(235.dp),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = focusedBody.nameFa,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = focusedBody.nameEn,
                                    fontFamily = OutfitFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonCrimson,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = focusedBody.sizeAndSpecsFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NeonCrimson,
                        ) {
                            Text(
                                text = "کاوش دقیق",
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        }

        // Filter Chips
        item {
            Spacer(modifier = Modifier.height(14.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = selectedKind == null,
                        onClick = { selectedKind = null },
                        label = { Text("همه اجرام (${PersianTextNormalizer.toPersianDigits(SpaceSeedData.bodies.size)})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCrimson,
                            selectedLabelColor = PureWhite,
                            containerColor = ObsidianCard,
                            labelColor = MutedGray,
                        ),
                    )
                }
                items(SpaceBodyKind.entries) { kind ->
                    FilterChip(
                        selected = selectedKind == kind,
                        onClick = { selectedKind = if (selectedKind == kind) null else kind },
                        label = { Text(kind.labelFa) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCrimson,
                            selectedLabelColor = PureWhite,
                            containerColor = ObsidianCard,
                            labelColor = MutedGray,
                        ),
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(
                    title = "اجرام آسمانی",
                    subtitle = "برای چرخش مدل و مشاهده مشخصات علمی، هر جرم را انتخاب کنید",
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(filteredBodies, key = { it.id }) { body ->
            SpaceBodyRowCard(
                body = body,
                isFocused = body.id == focusedBody.id,
                onSelectPreview = { focusedBodyId = body.id },
                onOpenDetail = { onOpenSpaceBody(body.id) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun SpaceBodyRowCard(
    body: SpaceBody,
    isFocused: Boolean,
    onSelectPreview: () -> Unit,
    onOpenDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("space_card_${body.id}"),
        onClick = {
            onSelectPreview()
            onOpenDetail()
        },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, if (isFocused) NeonCrimson else DividerDark),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Mini 3D-shaded sphere icon
            Canvas(modifier = Modifier.size(54.dp)) {
                val r = (size.minDimension * 0.40f) * (0.65f + 0.35f * body.relativeSizeRatio)
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(body.accentColorHex),
                            Color(body.primaryColorHex),
                            Color(body.secondaryColorHex),
                        ),
                        center = Offset(center.x - r * 0.3f, center.y - r * 0.3f),
                        radius = r * 1.4f,
                    ),
                    radius = r,
                    center = center,
                )
                if (body.hasRings) {
                    rotate(-18f, pivot = center) {
                        drawOval(
                            color = Color(body.accentColorHex).copy(alpha = 0.65f),
                            topLeft = Offset(center.x - r * 1.45f, center.y - r * 0.34f),
                            size = Size(r * 2.9f, r * 0.68f),
                            style = Stroke(width = 2.4f),
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = body.nameFa,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = body.nameEn,
                        fontFamily = OutfitFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGray,
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = body.scientificDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ObsidianElevated,
                border = BorderStroke(1.dp, DividerDark),
            ) {
                Text(
                    text = body.kind.labelFa,
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCrimson,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
fun SpaceBodyDetailScreen(
    body: SpaceBody?,
    allFacts: List<FactWithBookmark>,
    onBackClick: () -> Unit,
    onOpenFact: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onShareSpaceBody: (SpaceBody) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (body == null) {
        EmptyStatePanel(
            icon = Icons.Rounded.RocketLaunch,
            title = "جرم آسمانی یافت نشد",
            subtitle = "به صفحه کاوش در فضا بازگردید و جرم دیگری را انتخاب کنید.",
            actionLabel = "بازگشت",
            onActionClick = onBackClick,
        )
        return
    }

    val linkedFacts = remember(body.id, allFacts) {
        val idSet = body.linkedFactIds.toSet()
        allFacts.filter { it.fact.id in idSet }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 96.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "بازگشت",
                            tint = PureWhite,
                        )
                    }
                    Column {
                        Text(
                            text = body.nameFa,
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${body.nameEn} • ${body.kind.labelFa}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray,
                        )
                    }
                }
                IconButton(
                    onClick = { onShareSpaceBody(body) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("share_space_${body.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "اشتراک‌گذاری کارت فضایی",
                        tint = NeonCrimson,
                    )
                }
            }
        }

        // Interactive 2.5D/3D-style Viewport
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, DividerDark),
            ) {
                Column {
                    InteractiveCelestialViewport(
                        body = body,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp),
                    )
                    Text(
                        text = "برای چرخاندن نور و زاویه نمای سه‌بعدی، روی تصویر بکشید",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGray,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }
        }

        // Specs Card
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, DividerDark),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Straighten,
                            contentDescription = null,
                            tint = NeonCrimson,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "مشخصات و ابعاد تقریبی",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = body.distanceApproxFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = body.sizeAndSpecsFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedGray,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = body.scientificDescription,
                        style = MaterialTheme.typography.bodyLarge,
                        color = PureWhite.copy(alpha = 0.94f),
                    )
                }
            }
        }

        // Key features
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, DividerDark),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ویژگی‌های مهم علمی",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    body.keyFeatures.forEach { feature ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = NeonCrimson,
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = feature,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite.copy(alpha = 0.92f),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CrimsonSoftGlow,
                        border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.35f)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = NeonCrimson,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "نکات جالب و شگفت‌انگیز",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            body.interestingFacts.forEach { fact ->
                                Text(
                                    text = "• $fact",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PureWhite.copy(alpha = 0.94f),
                                    modifier = Modifier.padding(vertical = 3.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (linkedFacts.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(18.dp))
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(
                        title = "مقالات مرتبط دانشنامه",
                        subtitle = "مطالعه عمیق‌تر در فکت‌لند",
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            items(linkedFacts, key = { it.fact.id }) { item ->
                FactArticleCard(
                    item = item,
                    onClick = { onOpenFact(item.fact.id) },
                    onToggleBookmark = { onToggleBookmark(item.fact.id) },
                    showImage = false,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "منبع علمی: ${body.sourceName}",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGray,
                modifier = Modifier.padding(horizontal = 18.dp),
            )
        }
    }
}

@Composable
fun InteractiveCelestialViewport(
    body: SpaceBody,
    modifier: Modifier = Modifier,
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val transition = rememberInfiniteTransition(label = "space_orbit")
    val autoPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "auto_phase",
    )

    var dragAngleX by remember(body.id) { mutableFloatStateOf(0f) }
    var dragAngleY by remember(body.id) { mutableFloatStateOf(0f) }

    val effectivePhase = if (animationsEnabled) autoPhase + dragAngleX else dragAngleX

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF141824), Color(0xFF0A0B10), ObsidianBlack)
                )
            )
            .pointerInput(body.id) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    dragAngleX = (dragAngleX + dragAmount.x * 0.45f) % 360f
                    dragAngleY = (dragAngleY + dragAmount.y * 0.25f).coerceIn(-28f, 28f)
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)

            // Deterministic lightweight starfield (zero heap allocations per frame)
            for (i in 0 until 44) {
                val sx = ((i * 73 + 19) % 100) / 100f * w
                val sy = ((i * 41 + 11) % 100) / 100f * h
                val alpha = if (i % 4 == 0) 0.72f else 0.30f
                val starRadius = if (i % 7 == 0) 2.2f else 1.2f
                drawCircle(
                    color = PureWhite.copy(alpha = alpha),
                    radius = starRadius,
                    center = Offset(sx, sy),
                )
            }

            // Orbit ellipses backdrop
            drawOval(
                color = DividerDark.copy(alpha = 0.6f),
                topLeft = Offset(center.x - w * 0.42f, center.y - h * 0.28f),
                size = Size(w * 0.84f, h * 0.56f),
                style = Stroke(width = 1.2f),
            )

            val rad = Math.toRadians(effectivePhase.toDouble())
            val primary = Color(body.primaryColorHex)
            val secondary = Color(body.secondaryColorHex)
            val accent = Color(body.accentColorHex)

            if (body.kind == SpaceBodyKind.GALAXY) {
                val baseRadius = size.minDimension * 0.34f
                // Spiral galaxy arms
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.65f), primary.copy(alpha = 0.32f), Color.Transparent),
                        center = center,
                        radius = baseRadius * 1.4f,
                    ),
                    radius = baseRadius * 1.4f,
                    center = center,
                )
                rotate(effectivePhase * 0.35f, pivot = center) {
                    for (arm in 0 until 3) {
                        val armBaseAngle = arm * 120.0
                        for (step in 1..26) {
                            val t = step / 26f
                            val theta = Math.toRadians(armBaseAngle + step * 11.0)
                            val dist = baseRadius * t * 1.15f
                            val px = center.x + (cos(theta) * dist).toFloat()
                            val py = center.y + (sin(theta) * dist * 0.62f).toFloat()
                            drawCircle(
                                color = if (step % 3 == 0) accent else primary.copy(alpha = 1f - t * 0.65f),
                                radius = (1f - t * 0.5f) * 5.5f + 1.5f,
                                center = Offset(px, py),
                            )
                        }
                    }
                }
                drawCircle(color = PureWhite, radius = 9f, center = center)
                return@Canvas
            }

            val radius = size.minDimension * (0.23f + 0.12f * body.relativeSizeRatio)

            // Outer atmospheric or solar corona glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primary.copy(alpha = if (body.kind == SpaceBodyKind.STAR) 0.45f else 0.22f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = radius * 1.75f,
                ),
                radius = radius * 1.75f,
                center = center,
            )

            // 3D-shaded sphere via offset specular highlight driven by drag/orbit angle
            val lightOffsetX = (cos(rad) * radius * 0.34).toFloat()
            val lightOffsetY = (dragAngleY * 0.8f - radius * 0.28f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent, primary, secondary),
                    center = Offset(center.x + lightOffsetX, center.y + lightOffsetY),
                    radius = radius * 1.55f,
                ),
                radius = radius,
                center = center,
            )

            // Subtle planetary latitude bands / craters for depth
            if (body.id == "jupiter" || body.id == "saturn") {
                for (band in -2..2) {
                    val by = center.y + band * (radius * 0.28f)
                    val halfChord = radius * kotlin.math.sqrt(
                        (1f - ((band * 0.28f) * (band * 0.28f))).coerceAtLeast(0.05f)
                    )
                    drawLine(
                        color = accent.copy(alpha = 0.28f),
                        start = Offset(center.x - halfChord * 0.9f, by),
                        end = Offset(center.x + halfChord * 0.9f, by),
                        strokeWidth = 5f,
                    )
                }
            } else if (body.id == "moon" || body.id == "mercury") {
                val shift = (sin(rad) * radius * 0.25).toFloat()
                drawCircle(
                    color = secondary.copy(alpha = 0.55f),
                    radius = radius * 0.18f,
                    center = Offset(center.x - radius * 0.25f + shift, center.y - radius * 0.12f),
                )
                drawCircle(
                    color = secondary.copy(alpha = 0.45f),
                    radius = radius * 0.12f,
                    center = Offset(center.x + radius * 0.22f + shift, center.y + radius * 0.26f),
                )
            } else if (body.id == "earth") {
                val shift = (sin(rad) * radius * 0.28).toFloat()
                drawCircle(
                    color = accent.copy(alpha = 0.48f),
                    radius = radius * 0.28f,
                    center = Offset(center.x + shift * 0.8f, center.y - radius * 0.15f),
                )
                drawCircle(
                    color = PureWhite.copy(alpha = 0.25f),
                    radius = radius * 0.22f,
                    center = Offset(center.x - radius * 0.2f + shift, center.y + radius * 0.25f),
                )
            }

            // Planetary rings (Saturn, Uranus)
            if (body.hasRings) {
                rotate(-16f + dragAngleY * 0.4f, pivot = center) {
                    drawOval(
                        color = accent.copy(alpha = 0.65f),
                        topLeft = Offset(center.x - radius * 1.65f, center.y - radius * 0.36f),
                        size = Size(radius * 3.3f, radius * 0.72f),
                        style = Stroke(width = 7f),
                    )
                    drawOval(
                        color = primary.copy(alpha = 0.40f),
                        topLeft = Offset(center.x - radius * 1.92f, center.y - radius * 0.44f),
                        size = Size(radius * 3.84f, radius * 0.88f),
                        style = Stroke(width = 3.5f),
                    )
                }
            }

            // Earth's orbiting mini moon indicator
            if (body.id == "earth") {
                val moonX = center.x + (cos(rad) * radius * 1.48).toFloat()
                val moonY = center.y + (sin(rad) * radius * 0.55).toFloat()
                drawCircle(color = PureWhite, radius = 6.5f, center = Offset(moonX, moonY))
            }
        }
    }
}
