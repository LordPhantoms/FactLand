package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.FactWithBookmark
import com.example.data.seed.AtlasSeedData
import com.example.model.AtlasCountry
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FactArticleCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CrimsonSoftGlow
import com.example.ui.theme.DeepCrimson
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
import kotlin.math.hypot

@Composable
fun AtlasScreen(
    onBackClick: () -> Unit,
    onOpenCountry: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCountryId by remember { mutableStateOf("iran") }
    var zoom by remember { mutableFloatStateOf(1.15f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val filteredCountries = remember(searchQuery) {
        AtlasSeedData.search(searchQuery)
    }
    val selectedCountry = remember(selectedCountryId) {
        AtlasSeedData.findById(selectedCountryId) ?: AtlasSeedData.countries.first()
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("atlas_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "بازگشت",
                            tint = PureWhite,
                        )
                    }
                    Column {
                        Text(
                            text = "اطلس تعاملی ایران و جهان",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "نقشه آفلاین تمدن‌ها، جغرافیا و آثار تاریخی",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray,
                        )
                    }
                }
                Surface(
                    onClick = { onOpenCountry("iran") },
                    shape = RoundedCornerShape(12.dp),
                    color = DeepCrimson.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, NeonCrimson),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("atlas_iran_shortcut"),
                ) {
                    Text(
                        text = "ویژه ایران",
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }

        // Interactive Offline Vector Map
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                InteractiveOfflineWorldMap(
                    countries = AtlasSeedData.countries,
                    selectedCountryId = selectedCountry.id,
                    zoom = zoom,
                    panOffset = panOffset,
                    onZoomChange = { zoom = it.coerceIn(1f, 3.2f) },
                    onPanChange = { panOffset = it },
                    onSelectCountry = { country ->
                        selectedCountryId = country.id
                    },
                    onResetView = {
                        zoom = 1.15f
                        panOffset = Offset.Zero
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                )
            }
        }

        // Selected Country Quick Preview Card
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .testTag("atlas_selected_preview_${selectedCountry.id}"),
                    onClick = { onOpenCountry(selectedCountry.id) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedCountry.isIranHighlight) {
                            DeepCrimson.copy(alpha = 0.24f)
                        } else {
                            ObsidianCard
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (selectedCountry.isIranHighlight) NeonCrimson else DividerDark
                    ),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = selectedCountry.nameFa,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = selectedCountry.nameEn,
                                        fontFamily = OutfitFontFamily,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NeonCrimson,
                                    )
                                }
                                Text(
                                    text = "${selectedCountry.continentFa} • پایتخت: ${selectedCountry.capitalFa}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedGray,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = NeonCrimson,
                            ) {
                                Text(
                                    text = "پرونده کامل",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = selectedCountry.historicalSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.9f),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "تمدن‌های شاخص: ${selectedCountry.civilizations.take(2).joinToString(" • ")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Country Search Bar
        item {
            Spacer(modifier = Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "جست‌وجوی نام کشور، تمدن، اثر تاریخی یا شخصیت...",
                            color = MutedGray,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "جست‌وجو",
                            tint = NeonCrimson,
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "پاک کردن جست‌وجو",
                                    tint = MutedGray,
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCrimson,
                        unfocusedBorderColor = DividerDark,
                        focusedContainerColor = ObsidianCard,
                        unfocusedContainerColor = ObsidianCard,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .testTag("atlas_search_input"),
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                SectionHeader(
                    title = "فهرست کشورها و تمدن‌ها",
                    subtitle = "${PersianTextNormalizer.toPersianDigits(filteredCountries.size)} منطقه تاریخی و جغرافیایی",
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (filteredCountries.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.Public,
                    title = "کشور یا منطقه‌ای یافت نشد",
                    subtitle = "عبارت دیگری مانند «ایران»، «مصر»، «جاده ابریشم» یا «تخت جمشید» را جست‌وجو کنید.",
                    actionLabel = "نمایش همه کشورها",
                    onActionClick = { searchQuery = "" },
                )
            }
        } else {
            items(filteredCountries, key = { it.id }) { country ->
                CountryListCard(
                    country = country,
                    isSelected = country.id == selectedCountry.id,
                    onClick = {
                        selectedCountryId = country.id
                        onOpenCountry(country.id)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun InteractiveOfflineWorldMap(
    countries: List<AtlasCountry>,
    selectedCountryId: String,
    zoom: Float,
    panOffset: Offset,
    onZoomChange: (Float) -> Unit,
    onPanChange: (Offset) -> Unit,
    onSelectCountry: (AtlasCountry) -> Unit,
    onResetView: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val pulseTransition = rememberInfiniteTransition(label = "iran_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, DividerDark),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(255.dp)
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF0A0D12), Color(0xFF101319), ObsidianBlack)
                        )
                    )
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            val newZoom = (zoom * gestureZoom).coerceIn(1f, 3.2f)
                            onZoomChange(newZoom)
                            val maxPanX = (canvasSize.width * (newZoom - 1f)) * 0.5f + 60f
                            val maxPanY = (canvasSize.height * (newZoom - 1f)) * 0.5f + 40f
                            val nextPan = Offset(
                                x = (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                                y = (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY),
                            )
                            onPanChange(nextPan)
                        }
                    }
                    .pointerInput(countries, zoom, panOffset, canvasSize) {
                        detectTapGestures { tap ->
                            val w = canvasSize.width.toFloat().coerceAtLeast(1f)
                            val h = canvasSize.height.toFloat().coerceAtLeast(1f)
                            val center = Offset(w / 2f, h / 2f)
                            var closest: AtlasCountry? = null
                            var bestDist = Float.MAX_VALUE
                            for (country in countries) {
                                val base = Offset(country.mapX * w, country.mapY * h)
                                val screenPos = (base - center) * zoom + center + panOffset
                                val dist = hypot(tap.x - screenPos.x, tap.y - screenPos.y)
                                if (dist < 44.dp.toPx() && dist < bestDist) {
                                    bestDist = dist
                                    closest = country
                                }
                            }
                            if (closest != null) {
                                onSelectCountry(closest)
                            }
                        }
                    }
                    .testTag("atlas_world_map_canvas"),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val center = Offset(w / 2f, h / 2f)

                    fun toScreen(nx: Float, ny: Float): Offset {
                        val base = Offset(nx * w, ny * h)
                        return (base - center) * zoom + center + panOffset
                    }

                    // Coordinate grid lines
                    val gridColor = Color(0xFF1F242E)
                    for (i in 1..7) {
                        val x = toScreen(i / 8f, 0f).x
                        drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                    }
                    for (j in 1..4) {
                        val y = toScreen(0f, j / 5f).y
                        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                    }

                    // Offline lightweight continent polygons using projectX / projectY
                    val continentPaths = buildContinentPolygons()
                    continentPaths.forEach { poly ->
                        val path = Path()
                        poly.forEachIndexed { idx, (lon, lat) ->
                            val pt = toScreen(
                                AtlasSeedData.projectX(lon),
                                AtlasSeedData.projectY(lat),
                            )
                            if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                        }
                        path.close()
                        drawPath(path, color = Color(0xFF1A1E26), style = Fill)
                        drawPath(path, color = Color(0xFF2D3340), style = Stroke(width = 1.6f))
                    }

                    // Highlight Iran plateau polygon
                    val iranCoords = listOf(
                        44f to 39.5f, 48.5f to 38.5f, 54f to 37.5f, 61f to 36f,
                        63f to 25.5f, 56f to 26.8f, 50f to 30f, 46f to 33.5f,
                    )
                    val iranPath = Path()
                    iranCoords.forEachIndexed { idx, (lon, lat) ->
                        val pt = toScreen(AtlasSeedData.projectX(lon), AtlasSeedData.projectY(lat))
                        if (idx == 0) iranPath.moveTo(pt.x, pt.y) else iranPath.lineTo(pt.x, pt.y)
                    }
                    iranPath.close()
                    drawPath(iranPath, color = DeepCrimson.copy(alpha = 0.55f), style = Fill)
                    drawPath(iranPath, color = NeonCrimson, style = Stroke(width = 2.2f))

                    // Silk road faint arc connecting China -> Central Asia -> Iran -> Anatolia -> Italy
                    val silkPoints = listOf(
                        104f to 35f, 60f to 39f, 53.7f to 32.4f, 35.2f to 39f, 12.6f to 42.8f
                    ).map { (lon, lat) ->
                        toScreen(AtlasSeedData.projectX(lon), AtlasSeedData.projectY(lat))
                    }
                    val silkPath = Path().apply {
                        silkPoints.forEachIndexed { idx, offset ->
                            if (idx == 0) moveTo(offset.x, offset.y) else lineTo(offset.x, offset.y)
                        }
                    }
                    drawPath(
                        path = silkPath,
                        color = NeonCrimson.copy(alpha = 0.25f),
                        style = Stroke(width = 1.5f),
                    )

                    // Country markers
                    countries.forEach { country ->
                        val pt = toScreen(country.mapX, country.mapY)
                        val isSelected = country.id == selectedCountryId
                        if (isSelected || country.isIranHighlight) {
                            val haloRadius = (if (animationsEnabled) 15f * pulseScale else 17f)
                            drawCircle(
                                color = NeonCrimson.copy(alpha = if (isSelected) 0.28f else 0.14f),
                                radius = haloRadius,
                                center = pt,
                            )
                        }
                        drawCircle(
                            color = when {
                                isSelected -> NeonCrimson
                                country.isIranHighlight -> Color(0xFFFF6B78)
                                else -> PureWhite.copy(alpha = 0.88f)
                            },
                            radius = if (isSelected) 7.5f else 5.2f,
                            center = pt,
                        )
                        drawCircle(
                            color = ObsidianBlack,
                            radius = if (isSelected) 3f else 2f,
                            center = pt,
                        )
                    }
                }

                // Map controls overlay
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MapZoomButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "بزرگنمایی نقشه",
                        onClick = { onZoomChange(zoom + 0.35f) },
                    )
                    MapZoomButton(
                        icon = Icons.Rounded.Remove,
                        contentDescription = "کوچک‌نمایی نقشه",
                        onClick = { onZoomChange(zoom - 0.35f) },
                    )
                    MapZoomButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = "بازنشانی نمای نقشه",
                        onClick = onResetView,
                    )
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianBlack.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, DividerDark),
                ) {
                    Text(
                        text = "برای انتخاب، روی نقاط نقشه لمس کنید",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGray,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MapZoomButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = ObsidianBlack.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, DividerDark),
        modifier = Modifier.size(40.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = PureWhite,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun CountryListCard(
    country: AtlasCountry,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("atlas_country_card_${country.id}"),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(
            1.dp,
            when {
                isSelected -> NeonCrimson
                country.isIranHighlight -> DeepCrimson
                else -> DividerDark
            }
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = country.nameFa,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = country.nameEn,
                        fontFamily = OutfitFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGray,
                    )
                    if (country.isIranHighlight) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DeepCrimson,
                        ) {
                            Text(
                                text = "ایران",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${country.continentFa} • ${country.landmarks.firstOrNull().orEmpty()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = "${PersianTextNormalizer.toPersianDigits(country.linkedFactIds.size)} فکت",
                style = MaterialTheme.typography.labelMedium,
                color = NeonCrimson,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CountryDetailScreen(
    country: AtlasCountry?,
    allFacts: List<FactWithBookmark>,
    onBackClick: () -> Unit,
    onOpenFact: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onShareCountry: (AtlasCountry) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (country == null) {
        EmptyStatePanel(
            icon = Icons.Rounded.Public,
            title = "کشور مورد نظر یافت نشد",
            subtitle = "به صفحه اطلس بازگردید و منطقه دیگری را انتخاب کنید.",
            actionLabel = "بازگشت به اطلس",
            onActionClick = onBackClick,
        )
        return
    }

    val linkedFacts = remember(country.id, allFacts) {
        val idSet = country.linkedFactIds.toSet()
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
                            text = country.nameFa,
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${country.nameEn} • ${country.continentFa}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray,
                        )
                    }
                }
                IconButton(
                    onClick = { onShareCountry(country) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("share_country_${country.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "اشتراک‌گذاری کارت کشور",
                        tint = NeonCrimson,
                    )
                }
            }
        }

        // Hero Banner Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (country.isIranHighlight) {
                        DeepCrimson.copy(alpha = 0.25f)
                    } else {
                        ObsidianCard
                    }
                ),
                border = BorderStroke(
                    1.dp,
                    if (country.isIranHighlight) NeonCrimson else DividerDark
                ),
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(136.dp),
                    ) {
                        Image(
                            painter = painterResource(
                                id = if (country.isIranHighlight) {
                                    R.drawable.img_persia_heritage
                                } else {
                                    R.drawable.img_atlas_world
                                }
                            ),
                            contentDescription = country.nameFa,
                            modifier = Modifier.matchParentSize(),
                            contentScale = ContentScale.Crop,
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            ObsidianBlack.copy(alpha = 0.18f),
                                            ObsidianCard,
                                        )
                                    )
                                )
                        )
                    }
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CrimsonSoftGlow,
                            border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.4f)),
                        ) {
                            Text(
                                text = "پایتخت: ${country.capitalFa}",
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        if (country.isIranHighlight) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = NeonCrimson,
                            ) {
                                Text(
                                    text = "پرونده جامع ایران",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "جغرافیا و جایگاه تاریخی",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = country.geographicSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.92f),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = country.historicalSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedGray,
                    )
                }
                }
            }
        }

        // Civilizations
        item {
            Spacer(modifier = Modifier.height(16.dp))
            AtlasBulletSection(
                title = "تمدن‌های مهم این منطقه",
                icon = Icons.Rounded.HistoryEdu,
                items = country.civilizations,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        // Landmarks
        item {
            Spacer(modifier = Modifier.height(12.dp))
            AtlasBulletSection(
                title = "آثار باستانی و مکان‌های شاخص",
                icon = Icons.Rounded.AccountBalance,
                items = country.landmarks,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        // Cities & Figures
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationCity,
                            contentDescription = null,
                            tint = NeonCrimson,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "شهرهای تاریخی و کلیدی",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        country.historicalCities.forEach { city ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianElevated,
                                border = BorderStroke(1.dp, DividerDark),
                            ) {
                                Text(
                                    text = city,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = NeonCrimson,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "شخصیت‌های برجسته تاریخی و علمی",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    country.historicalFigures.forEach { figure ->
                        Text(
                            text = "• $figure",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.9f),
                            modifier = Modifier.padding(vertical = 3.dp),
                        )
                    }
                }
            }
        }

        // Linked Facts
        if (linkedFacts.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(
                        title = "حقایق مرتبط در فکت‌لند",
                        subtitle = "${PersianTextNormalizer.toPersianDigits(linkedFacts.size)} مقاله ثبت‌شده",
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            items(linkedFacts, key = { it.fact.id }) { factItem ->
                FactArticleCard(
                    item = factItem,
                    onClick = { onOpenFact(factItem.fact.id) },
                    onToggleBookmark = { onToggleBookmark(factItem.fact.id) },
                    showImage = false,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = country.sourceNote,
                style = MaterialTheme.typography.bodySmall,
                color = MutedGray,
                modifier = Modifier.padding(horizontal = 18.dp),
            )
        }
    }
}

@Composable
private fun AtlasBulletSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    items: List<String>,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, DividerDark),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = NeonCrimson,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            items.forEach { entry ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = NeonCrimson,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = entry,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.92f),
                    )
                }
            }
        }
    }
}

private fun buildContinentPolygons(): List<List<Pair<Float, Float>>> = listOf(
    // North America
    listOf(
        -165f to 65f, -135f to 68f, -100f to 70f, -65f to 58f,
        -75f to 35f, -82f to 25f, -97f to 22f, -105f to 18f,
        -118f to 32f, -125f to 48f, -150f to 60f,
    ),
    // South America
    listOf(
        -80f to 10f, -62f to 10f, -36f to -6f, -44f to -23f,
        -58f to -38f, -68f to -54f, -75f to -45f, -72f to -18f, -81f to -4f,
    ),
    // Europe
    listOf(
        -10f to 36f, -9f to 44f, 0f to 49f, 5f to 54f, 12f to 64f,
        28f to 70f, 45f to 65f, 42f to 46f, 28f to 41f, 15f to 38f, 3f to 42f,
    ),
    // Africa
    listOf(
        -16f to 16f, -6f to 35f, 12f to 37f, 32f to 31f, 43f to 12f,
        51f to 11f, 40f to -12f, 32f to -30f, 19f to -35f, 12f to -16f,
        8f to 4f, -8f to 5f,
    ),
    // Asia
    listOf(
        28f to 41f, 44f to 42f, 54f to 48f, 75f to 68f, 125f to 72f,
        168f to 65f, 152f to 50f, 130f to 38f, 120f to 23f, 108f to 12f,
        96f to 16f, 80f to 8f, 68f to 23f, 56f to 25f, 44f to 14f, 35f to 31f,
    ),
    // Japan islands
    listOf(130f to 32f, 141f to 36f, 145f to 44f, 138f to 42f, 131f to 34f),
    // UK islands
    listOf(-6f to 50f, 1.5f to 51f, -2f to 58f, -6f to 56f),
    // Australia
    listOf(
        114f to -22f, 130f to -12f, 146f to -18f, 153f to -28f,
        146f to -38f, 132f to -33f, 116f to -34f,
    ),
)
