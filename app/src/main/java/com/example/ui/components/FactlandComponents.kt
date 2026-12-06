package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocationSearching
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TempleBuddhist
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.FactWithBookmark
import com.example.model.ContentType
import com.example.model.FactlandCategories
import com.example.model.VerificationStatus
import com.example.ui.theme.CrimsonSoftGlow
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.DisputedOrange
import com.example.ui.theme.DividerDark
import com.example.ui.theme.HistoricalSky
import com.example.ui.theme.HypothesisAmber
import com.example.ui.theme.LegendViolet
import com.example.ui.theme.LocalCompactCards
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VerifiedEmerald

fun categoryIcon(categoryId: String): ImageVector = when (categoryId) {
    FactlandCategories.ANCIENT_IRAN -> Icons.Rounded.AccountBalance
    FactlandCategories.SPACE_ASTRONOMY -> Icons.Rounded.RocketLaunch
    FactlandCategories.HUMAN_BODY -> Icons.Rounded.Favorite
    FactlandCategories.STRANGE_CREATURES -> Icons.Rounded.Pets
    FactlandCategories.IRANIAN_ENGINEERING -> Icons.Rounded.Engineering
    FactlandCategories.ARCHAEOLOGY_MYSTERIES -> Icons.Rounded.HistoryEdu
    FactlandCategories.NATURE_WONDERS -> Icons.Rounded.Landscape
    FactlandCategories.WORLD_HISTORY -> Icons.Rounded.Public
    FactlandCategories.WEIRD_PHYSICS -> Icons.Rounded.Science
    FactlandCategories.MYSTERIOUS_PLACES -> Icons.Rounded.LocationSearching
    FactlandCategories.INVENTIONS_DISCOVERIES -> Icons.Rounded.Lightbulb
    FactlandCategories.IRANIAN_CULTURE -> Icons.Rounded.TempleBuddhist
    else -> Icons.Rounded.AutoAwesome
}

@Composable
fun FactlandLogoMark(
    modifier: Modifier = Modifier,
    showSubtitle: Boolean = true,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_factland_emblem),
            contentDescription = "نشان فکت‌لند",
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, DividerDark, RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop,
        )
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "فکت‌لند",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "FACTLAND",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp,
                    color = NeonCrimson,
                )
            }
            if (showSubtitle) {
                Text(
                    text = "دانشنامه شگفتی‌ها",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedGray,
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(NeonCrimson)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonCrimson,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = actionLabel,
                    tint = NeonCrimson,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun VerificationBadge(
    status: VerificationStatus,
    modifier: Modifier = Modifier,
) {
    val badgeColor = when (status) {
        VerificationStatus.CONFIRMED_FACT -> VerifiedEmerald
        VerificationStatus.SCIENTIFIC_HYPOTHESIS -> HypothesisAmber
        VerificationStatus.HISTORICAL_VIEW -> HistoricalSky
        VerificationStatus.LEGEND_OR_NARRATIVE -> LegendViolet
        VerificationStatus.DISPUTED_TOPIC -> DisputedOrange
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = badgeColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f)),
    ) {
        Text(
            text = status.labelFa,
            style = MaterialTheme.typography.labelSmall,
            color = badgeColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun FactArticleCard(
    item: FactWithBookmark,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
    onShareClick: (() -> Unit)? = null,
    showImage: Boolean = true,
) {
    val compact = LocalCompactCards.current
    val fact = item.fact
    val categoryTitle = FactlandCategories.findById(fact.categoryId)?.titleFa ?: "دانستنی"
    val verification = VerificationStatus.fromNameOrDefault(fact.verificationStatus)
    val contentType = ContentType.fromNameOrDefault(fact.contentType)
    val bookmarkTint by animateColorAsState(
        targetValue = if (item.isBookmarked) NeonCrimson else MutedGray,
        label = "bookmark_tint"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("fact_card_${fact.id}"),
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, DividerDark),
    ) {
        Column {
            if (showImage && !compact) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                ) {
                    Image(
                        painter = painterResource(
                            id = FactlandCategories.bannerDrawableForFact(fact.imageKey, fact.categoryId)
                        ),
                        contentDescription = fact.title,
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop,
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        ObsidianBlack.copy(alpha = 0.35f),
                                        ObsidianCard,
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianBlack.copy(alpha = 0.80f),
                            border = BorderStroke(1.dp, DividerDark),
                        ) {
                            Text(
                                text = categoryTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        if (fact.isIranPick) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = DeepCrimson.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.6f)),
                            ) {
                                Text(
                                    text = "منتخب ایران",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = if (compact) 12.dp else 14.dp,
                )
            ) {
                if (!showImage || compact) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = categoryTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCrimson,
                        )
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedGray,
                        )
                        Text(
                            text = contentType.labelFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedGray,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                Text(
                    text = fact.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = fact.shortSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray,
                    maxLines = if (compact) 2 else 3,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    VerificationBadge(status = verification)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onShareClick != null) {
                            IconButton(
                                onClick = onShareClick,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("share_fact_${fact.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "اشتراک‌گذاری حقیقت",
                                    tint = MutedGray,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("bookmark_fact_${fact.id}"),
                        ) {
                            Icon(
                                imageVector = if (item.isBookmarked) {
                                    Icons.Rounded.Bookmark
                                } else {
                                    Icons.Rounded.BookmarkBorder
                                },
                                contentDescription = if (item.isBookmarked) {
                                    "حذف از ذخیره‌شده‌ها"
                                } else {
                                    "ذخیره در علاقه‌مندی‌ها"
                                },
                                tint = bookmarkTint,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(CrimsonSoftGlow)
                .border(1.dp, NeonCrimson.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NeonCrimson,
                modifier = Modifier.size(32.dp),
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedGray,
        )
        if (actionLabel != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                onClick = onActionClick,
                shape = RoundedCornerShape(14.dp),
                color = ObsidianElevated,
                border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.6f)),
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = NeonCrimson,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite,
                    )
                }
            }
        }
    }
}
