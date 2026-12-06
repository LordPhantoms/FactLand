package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.annotation.DrawableRes
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.FactWithBookmark
import com.example.model.CategoryInfo
import com.example.model.FactlandCategories
import com.example.model.VerificationStatus
import com.example.ui.HomeFeedState
import com.example.ui.components.FactArticleCard
import com.example.ui.components.FactlandLogoMark
import com.example.ui.components.SectionHeader
import com.example.ui.components.VerificationBadge
import com.example.ui.components.categoryIcon
import com.example.ui.theme.CrimsonSoftGlow
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.DividerDark
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PureWhite
import com.example.util.PersianTextNormalizer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    feedState: HomeFeedState,
    onFactClick: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onSurpriseMe: () -> Unit,
    onDismissSurprise: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onViewAllCategories: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenTruthOrMyth: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenTimeline: () -> Unit,
    onOpenAtlas: () -> Unit,
    onOpenSpace: () -> Unit,
    onOpenVisualFacts: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenContentPacks: () -> Unit,
    onShareFact: (FactWithBookmark) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                FactlandLogoMark()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_search_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "جست‌وجو",
                            tint = PureWhite,
                        )
                    }
                    IconButton(
                        onClick = onOpenSaved,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_saved_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkBorder,
                            contentDescription = "ذخیره‌شده‌ها",
                            tint = PureWhite,
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "تنظیمات",
                            tint = PureWhite,
                        )
                    }
                }
            }
        }

        // Fact of the Day Hero Card
        feedState.dailyFact?.let { daily ->
            item {
                DailyFactHeroCard(
                    item = daily,
                    onReadFull = { onFactClick(daily.fact.id) },
                    onToggleBookmark = { onToggleBookmark(daily.fact.id) },
                    modifier = Modifier.padding(horizontal = 18.dp),
                )
            }
        }

        // Big Surprise Me CTA
        item {
            SurpriseMeBannerButton(
                totalFacts = feedState.totalFactCount,
                onClick = onSurpriseMe,
                modifier = Modifier.padding(horizontal = 18.dp),
            )
        }

        // Continue Reading Section (v2.0)
        if (feedState.continueReading.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "ادامه مطالعه",
                        subtitle = "بازگشت به دقیقاً همان جایی که مطالعه را رها کردید",
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(feedState.continueReading, key = { "cont_${it.fact.id}" }) { entry ->
                            Card(
                                onClick = { onFactClick(entry.fact.id) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                                border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .width(248.dp)
                                    .testTag("continue_reading_${entry.fact.id}"),
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.MenuBook,
                                            contentDescription = null,
                                            tint = NeonCrimson,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = FactlandCategories.findById(entry.fact.categoryId)?.titleFa ?: "فکت‌لند",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonCrimson,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = entry.fact.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // v2.0 Interactive Encyclopedia Worlds (Atlas, Space, Infographics, Notes, Packs)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "جهان‌های کاوش فکت‌لند",
                    subtitle = "اطلس تعاملی، فضای سه‌بعدی، فکت تصویری و یادداشت‌ها",
                    modifier = Modifier.padding(horizontal = 18.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        QuickModuleTile(
                            title = "اطلس جهان",
                            subtitle = "نقشه ایران و تمدن‌ها",
                            icon = Icons.Rounded.Public,
                            imageRes = R.drawable.img_atlas_world,
                            onClick = onOpenAtlas,
                            testTag = "module_atlas",
                        )
                    }
                    item {
                        QuickModuleTile(
                            title = "کاوش در فضا",
                            subtitle = "سیاره‌ها و کیهان سه‌بعدی",
                            icon = Icons.Rounded.RocketLaunch,
                            imageRes = R.drawable.img_cosmos_banner,
                            onClick = onOpenSpace,
                            testTag = "module_space",
                        )
                    }
                    item {
                        QuickModuleTile(
                            title = "فکت تصویری",
                            subtitle = "۱۰ اینفوگرافیک علمی",
                            icon = Icons.Rounded.BarChart,
                            imageRes = R.drawable.img_visual_facts,
                            onClick = onOpenVisualFacts,
                            testTag = "module_visual_facts",
                        )
                    }
                    item {
                        QuickModuleTile(
                            title = "یادداشت‌های من",
                            subtitle = "خلاصه‌ها و نکته‌ها",
                            icon = Icons.AutoMirrored.Rounded.NoteAdd,
                            imageRes = R.drawable.img_notes_journal,
                            onClick = onOpenNotes,
                            testTag = "module_notes",
                        )
                    }
                    item {
                        QuickModuleTile(
                            title = "بسته‌های محتوا",
                            subtitle = "کتابخانه و افزودن بسته",
                            icon = Icons.Rounded.Inventory2,
                            imageRes = R.drawable.img_content_packs,
                            onClick = onOpenContentPacks,
                            testTag = "module_packs",
                        )
                    }
                }
            }
        }

        // Educational & Interactive Modules Quick Access (v1.0 preserved)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "بخش‌های ویژه دانشنامه",
                    subtitle = "آزمایش دانش، خط زمانی و تاریخچه مطالعه",
                    modifier = Modifier.padding(horizontal = 18.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        QuickModuleTile(
                            title = "حقیقت یا شایعه",
                            subtitle = "بررسی علمی ادعاها",
                            icon = Icons.Rounded.FactCheck,
                            imageRes = R.drawable.img_truth_myth,
                            onClick = onOpenTruthOrMyth,
                            testTag = "module_truth_myth",
                        )
                    }
                    item {
                        QuickModuleTile(
                            title = "پرسش‌های دانستنی",
                            subtitle = "سؤال و پاسخ آموزشی",
                            icon = Icons.Rounded.Quiz,
                            imageRes = R.drawable.img_quiz_knowledge,
                            onClick = onOpenQuiz,
                            testTag = "module_quiz",
                        )
                    }
                    item {
                        QuickModuleTile(
                            title = "خط زمانی تاریخ",
                            subtitle = "ایران باستان و جهان",
                            icon = Icons.Rounded.Timeline,
                            imageRes = R.drawable.img_timeline_era,
                            onClick = onOpenTimeline,
                            testTag = "module_timeline",
                        )
                    }
                    item {
                        QuickModuleTile(
                            title = "تاریخچه مطالعه",
                            subtitle = "ادامه مطالب قبلی",
                            icon = Icons.Rounded.History,
                            imageRes = R.drawable.img_reading_history,
                            onClick = onOpenHistory,
                            testTag = "module_history",
                        )
                    }
                }
            }
        }

        // Latest Personal Notes preview on Home (v2.0)
        if (feedState.latestNotes.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "آخرین یادداشت‌های من",
                        subtitle = "نکته‌هایی که هنگام مطالعه نوشته‌اید",
                        actionLabel = "همه یادداشت‌ها",
                        onActionClick = onOpenNotes,
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                    feedState.latestNotes.forEach { noteItem ->
                        Card(
                            onClick = { onFactClick(noteItem.note.factId) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                            border = BorderStroke(1.dp, DividerDark),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = noteItem.factTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NeonCrimson,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = noteItem.note.noteText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite.copy(alpha = 0.88f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Categories Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "دسته‌بندی‌ها",
                    subtitle = "۱۲ موضوع تخصصی کاملاً آفلاین",
                    actionLabel = "همه دسته‌ها",
                    onActionClick = onViewAllCategories,
                    modifier = Modifier.padding(horizontal = 18.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(FactlandCategories.all, key = { it.id }) { category ->
                        HomeCategoryCard(
                            category = category,
                            onClick = { onCategoryClick(category.id) },
                        )
                    }
                }
            }
        }

        // Iran Picks Section
        if (feedState.iranPicks.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "منتخب ایران",
                        subtitle = "تمدن، دانشمندان، معماری و اختراعات ایرانی",
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(feedState.iranPicks, key = { "iran_${it.fact.id}" }) { item ->
                            FactArticleCard(
                                item = item,
                                onClick = { onFactClick(item.fact.id) },
                                onToggleBookmark = { onToggleBookmark(item.fact.id) },
                                onShareClick = { onShareFact(item) },
                                modifier = Modifier.width(296.dp),
                            )
                        }
                    }
                }
            }
        }

        // Local Personalized Recommendations
        if (feedState.recommendedFacts.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "پیشنهاد مطالعه برای شما",
                        subtitle = "انتخاب‌شده به‌صورت محلی بر اساس موضوعات مورد علاقه",
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(feedState.recommendedFacts, key = { "rec_${it.fact.id}" }) { item ->
                            FactArticleCard(
                                item = item,
                                onClick = { onFactClick(item.fact.id) },
                                onToggleBookmark = { onToggleBookmark(item.fact.id) },
                                showImage = false,
                                modifier = Modifier.width(280.dp),
                            )
                        }
                    }
                }
            }
        }

        // Newest Facts Section
        item {
            SectionHeader(
                title = "جدیدترین حقایق",
                subtitle = "تازه‌ترین دانستنی‌های افزوده‌شده به دانشنامه",
                modifier = Modifier.padding(horizontal = 18.dp),
            )
        }

        items(feedState.newestFacts, key = { "new_${it.fact.id}" }) { item ->
            FactArticleCard(
                item = item,
                onClick = { onFactClick(item.fact.id) },
                onToggleBookmark = { onToggleBookmark(item.fact.id) },
                onShareClick = { onShareFact(item) },
                modifier = Modifier.padding(horizontal = 18.dp),
            )
        }
    }

    // Surprise Me Preview Bottom Sheet
    feedState.surpriseFact?.let { surprised ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissSurprise,
            sheetState = sheetState,
            containerColor = ObsidianCard,
            contentColor = PureWhite,
        ) {
            SurpriseFactSheetContent(
                item = surprised,
                onReadFull = {
                    onDismissSurprise()
                    onFactClick(surprised.fact.id)
                },
                onAnother = onSurpriseMe,
                onToggleBookmark = { onToggleBookmark(surprised.fact.id) },
                onClose = onDismissSurprise,
            )
        }
    }
}

@Composable
private fun DailyFactHeroCard(
    item: FactWithBookmark,
    onReadFull: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fact = item.fact
    val categoryTitle = FactlandCategories.findById(fact.categoryId)?.titleFa ?: "دانستنی"
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_fact_card"),
        onClick = onReadFull,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.45f)),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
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
                                    ObsidianBlack.copy(alpha = 0.35f),
                                    ObsidianBlack.copy(alpha = 0.25f),
                                    ObsidianCard,
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NeonCrimson,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "حقیقت امروز",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianBlack.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, DividerDark),
                    ) {
                        Text(
                            text = categoryTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                Text(
                    text = fact.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = fact.shortSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedGray,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = onReadFull,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCrimson,
                            contentColor = PureWhite,
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("daily_fact_read_button"),
                    ) {
                        Text(
                            text = "مطالعه کامل",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Icon(
                            imageVector = if (item.isBookmarked) {
                                Icons.Rounded.Bookmark
                            } else {
                                Icons.Rounded.BookmarkBorder
                            },
                            contentDescription = "نشان‌کردن حقیقت امروز",
                            tint = if (item.isBookmarked) NeonCrimson else PureWhite,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurpriseMeBannerButton(
    totalFacts: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("surprise_me_button"),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianElevated,
        border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.65f)),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            DeepCrimson.copy(alpha = 0.42f),
                            ObsidianElevated,
                            ObsidianCard,
                        )
                    )
                )
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(NeonCrimson),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "شگفت‌زده‌ام کن!",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "انتخاب تصادفی بدون تکرار از میان ${
                                PersianTextNormalizer.toPersianDigits(totalFacts)
                            } حقیقت معتبر",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "کشف حقیقت تصادفی",
                    tint = NeonCrimson,
                )
            }
        }
    }
}

@Composable
private fun QuickModuleTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    @DrawableRes imageRes: Int,
    onClick: () -> Unit,
    testTag: String,
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(172.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, DividerDark),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp),
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = title,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBlack.copy(alpha = 0.22f),
                                    ObsidianCard,
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .padding(10.dp)
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianBlack.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = NeonCrimson,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun HomeCategoryCard(
    category: CategoryInfo,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(172.dp)
            .testTag("home_category_${category.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, DividerDark),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
            ) {
                Image(
                    painter = painterResource(
                        id = FactlandCategories.bannerDrawableForKey(category.bannerKey)
                    ),
                    contentDescription = category.titleFa,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBlack.copy(alpha = 0.2f),
                                    ObsidianCard,
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .padding(10.dp)
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianBlack.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = categoryIcon(category.id),
                        contentDescription = null,
                        tint = NeonCrimson,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    text = category.titleFa,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = category.subtitleFa,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedGray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SurpriseFactSheetContent(
    item: FactWithBookmark,
    onReadFull: () -> Unit,
    onAnother: () -> Unit,
    onToggleBookmark: () -> Unit,
    onClose: () -> Unit,
) {
    val fact = item.fact
    val categoryTitle = FactlandCategories.findById(fact.categoryId)?.titleFa ?: "دانستنی"
    val verification = VerificationStatus.fromNameOrDefault(fact.verificationStatus)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = null,
                    tint = NeonCrimson,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "پیشنهاد تصادفی فکت‌لند",
                    style = MaterialTheme.typography.titleSmall,
                    color = NeonCrimson,
                )
            }
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "بستن",
                    tint = MutedGray,
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ObsidianElevated,
                border = BorderStroke(1.dp, DividerDark),
            ) {
                Text(
                    text = categoryTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = PureWhite,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            VerificationBadge(status = verification)
        }

        Text(
            text = fact.title,
            style = MaterialTheme.typography.headlineMedium,
            color = PureWhite,
        )

        Text(
            text = fact.shortSummary,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedGray,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onReadFull,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("surprise_read_full_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCrimson,
                    contentColor = PureWhite,
                ),
            ) {
                Text("مطالعه کامل", style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = onAnother,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("surprise_another_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DividerDark),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("یکی دیگر", color = PureWhite, style = MaterialTheme.typography.labelLarge)
            }

            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Icon(
                    imageVector = if (item.isBookmarked) {
                        Icons.Rounded.Bookmark
                    } else {
                        Icons.Rounded.BookmarkBorder
                    },
                    contentDescription = "نشان کردن",
                    tint = if (item.isBookmarked) NeonCrimson else PureWhite,
                )
            }
        }
    }
}
