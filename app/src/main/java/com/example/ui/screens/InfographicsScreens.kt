package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.FactWithBookmark
import com.example.data.seed.InfographicSeedData
import com.example.model.FactlandCategories
import com.example.model.InfographicItem
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FactArticleCard
import com.example.ui.components.InfographicVectorBoard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CrimsonSoftGlow
import com.example.ui.theme.DividerDark
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PureWhite
import com.example.util.PersianTextNormalizer

@Composable
fun VisualFactsScreen(
    onBackClick: () -> Unit,
    onOpenInfographic: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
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
                        .testTag("visual_facts_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "بازگشت",
                        tint = PureWhite,
                    )
                }
                Column {
                    Text(
                        text = "فکت‌های تصویری و اینفوگرافیک",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${PersianTextNormalizer.toPersianDigits(InfographicSeedData.items.size)} نمودار و مقایسه علمی و تاریخی آفلاین",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGray,
                    )
                }
            }
        }

        items(InfographicSeedData.items, key = { it.id }) { info ->
            val catTitle = FactlandCategories.findById(info.categoryId)?.titleFa ?: "فکت‌لند"
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("infographic_card_${info.id}"),
                onClick = { onOpenInfographic(info.id) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, DividerDark),
            ) {
                Column {
                    InfographicVectorBoard(
                        type = info.type,
                        compactMode = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(185.dp)
                            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CrimsonSoftGlow,
                            border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.4f)),
                        ) {
                            Text(
                                text = catTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCrimson,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = info.titleFa,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = info.subtitleFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InfographicDetailScreen(
    item: InfographicItem?,
    allFacts: List<FactWithBookmark>,
    onBackClick: () -> Unit,
    onOpenFact: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onShareInfographic: (InfographicItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (item == null) {
        EmptyStatePanel(
            icon = Icons.Rounded.BarChart,
            title = "اینفوگرافیک مورد نظر یافت نشد",
            subtitle = "به فهرست فکت‌های تصویری بازگردید.",
            actionLabel = "بازگشت",
            onActionClick = onBackClick,
        )
        return
    }

    var scale by remember(item.id) { mutableFloatStateOf(1f) }
    var offset by remember(item.id) { mutableStateOf(Offset.Zero) }
    val linkedFacts = remember(item.id, allFacts) {
        val ids = item.linkedFactIds.toSet()
        allFacts.filter { it.fact.id in ids }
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
                            text = item.titleFa,
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = item.subtitleFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(
                    onClick = { onShareInfographic(item) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("share_infographic_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "اشتراک‌گذاری اینفوگرافیک",
                        tint = NeonCrimson,
                    )
                }
            }
        }

        // Pinch-to-zoom & pan interactive board
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, DividerDark),
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(290.dp)
                            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                            .pointerInput(item.id) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val newScale = (scale * zoom).coerceIn(1f, 3f)
                                    scale = newScale
                                    offset = if (newScale > 1.02f) {
                                        Offset(
                                            x = (offset.x + pan.x).coerceIn(-350f, 350f),
                                            y = (offset.y + pan.y).coerceIn(-250f, 250f),
                                        )
                                    } else {
                                        Offset.Zero
                                    }
                                }
                            },
                    ) {
                        InfographicVectorBoard(
                            type = item.type,
                            compactMode = false,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = offset.x
                                    translationY = offset.y
                                },
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ZoomIconBtn(Icons.Rounded.Add, "بزرگنمایی") {
                                scale = (scale + 0.35f).coerceAtMost(3f)
                            }
                            ZoomIconBtn(Icons.Rounded.Remove, "کوچک‌نمایی") {
                                val next = (scale - 0.35f).coerceAtLeast(1f)
                                scale = next
                                if (next <= 1.02f) offset = Offset.Zero
                            }
                            ZoomIconBtn(Icons.Rounded.Refresh, "بازنشانی بزرگنمایی") {
                                scale = 1f
                                offset = Offset.Zero
                            }
                        }
                    }
                    Text(
                        text = "برای بزرگنمایی اینفوگرافیک از دو انگشت یا دکمه‌های بالا استفاده کنید",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGray,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }
        }

        // Key Takeaways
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
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = NeonCrimson,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "نکات کلیدی تصویر",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    item.keyTakeaways.forEach { point ->
                        Text(
                            text = "• $point",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.92f),
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "منبع: ${item.sourceName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGray,
                    )
                }
            }
        }

        if (linkedFacts.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(18.dp))
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(
                        title = "مقالات مرتبط",
                        subtitle = "جزئیات کامل‌تر در دانشنامه فکت‌لند",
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
    }
}

@Composable
private fun ZoomIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = ObsidianElevated.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, DividerDark),
        modifier = Modifier.size(38.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = PureWhite,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
