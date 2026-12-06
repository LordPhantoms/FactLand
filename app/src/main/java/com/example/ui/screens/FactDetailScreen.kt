package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.BorderColor
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.FactHighlightEntity
import com.example.data.db.FactWithBookmark
import com.example.data.db.PersonalNoteEntity
import com.example.data.db.ReadingProgressEntity
import com.example.model.ContentType
import com.example.model.FactlandCategories
import com.example.model.VerificationStatus
import com.example.ui.components.FactArticleCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.VerificationBadge
import com.example.ui.theme.CrimsonSoftGlow
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.DividerDark
import com.example.ui.theme.HypothesisAmber
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PureWhite
import com.example.util.PersianTextNormalizer
import com.example.util.TtsPlaybackStatus
import com.example.util.TtsUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FactDetailScreen(
    factItem: FactWithBookmark?,
    allFacts: List<FactWithBookmark>,
    personalNote: PersonalNoteEntity?,
    highlights: List<FactHighlightEntity>,
    ttsState: TtsUiState,
    distractionFree: Boolean,
    loadInitialProgress: suspend (String) -> ReadingProgressEntity?,
    onSaveReadingProgress: (String, Int, Int) -> Unit,
    onToggleDistractionFree: (Boolean) -> Unit,
    onToggleParagraphHighlight: (String, Int, String) -> Unit,
    onSavePersonalNote: (String, String) -> Unit,
    onDeletePersonalNote: (String) -> Unit,
    onStartTts: (String, List<String>) -> Unit,
    onPauseTts: () -> Unit,
    onResumeTts: () -> Unit,
    onStopTts: () -> Unit,
    onTtsRateChange: (Float) -> Unit,
    onBack: () -> Unit,
    onRecordRead: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onShareCard: (FactWithBookmark) -> Unit,
    onShareText: (FactWithBookmark) -> Unit,
    onOpenRelatedFact: (String) -> Unit,
    onOpenCategory: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    if (factItem == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(ObsidianBlack),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "در حال بارگذاری حقیقت...",
                style = MaterialTheme.typography.bodyLarge,
                color = MutedGray,
            )
        }
        return
    }

    val fact = factItem.fact
    val listState = rememberLazyListState()

    LaunchedEffect(fact.id) {
        onRecordRead(fact.id)
        val saved = loadInitialProgress(fact.id)
        if (saved != null && (saved.scrollIndex > 0 || saved.scrollOffset > 40)) {
            listState.scrollToItem(saved.scrollIndex, saved.scrollOffset)
        }
    }

    DisposableEffect(fact.id) {
        onDispose {
            onSaveReadingProgress(
                fact.id,
                listState.firstVisibleItemIndex,
                listState.firstVisibleItemScrollOffset,
            )
        }
    }

    val category = FactlandCategories.findById(fact.categoryId)
    val verification = VerificationStatus.fromNameOrDefault(fact.verificationStatus)
    val contentType = ContentType.fromNameOrDefault(fact.contentType)
    val paragraphs = remember(fact.fullText) {
        fact.fullText.split("\n\n").filter { it.isNotBlank() }
    }
    val keywords = remember(fact.keywords) {
        fact.keywords.split("،", ",").map { it.trim() }.filter { it.isNotEmpty() }
    }
    val relatedFacts = remember(fact.relatedFactIds, allFacts) {
        val ids = fact.relatedFactIds.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        allFacts.filter { it.fact.id in ids }
    }
    val highlightedIndices = remember(highlights) {
        highlights.map { it.paragraphIndex }.toSet()
    }

    val currentIndex = remember(fact.id, allFacts) {
        allFacts.indexOfFirst { it.fact.id == fact.id }
    }
    val prevFact = if (currentIndex > 0) allFacts[currentIndex - 1] else null
    val nextFact = if (currentIndex >= 0 && currentIndex + 1 < allFacts.size) allFacts[currentIndex + 1] else null

    val wordCount = remember(fact.fullText, fact.shortSummary, fact.whyInteresting) {
        "${fact.shortSummary} ${fact.fullText} ${fact.whyInteresting}"
            .split(Regex("\\s+"))
            .count { it.isNotBlank() }
    }
    val readMinutes = ((wordCount + 139) / 140).coerceAtLeast(1)

    var noteDraft by remember(fact.id, personalNote?.noteText) {
        mutableStateOf(personalNote?.noteText.orEmpty())
    }
    var noteSavedFeedback by remember(fact.id) { mutableStateOf(false) }

    val narrationChunks = remember(fact.id) {
        buildList {
            add(fact.title)
            add(fact.shortSummary)
            addAll(paragraphs)
            if (fact.whyInteresting.isNotBlank()) {
                add("چرا این موضوع جالب است؟ ${fact.whyInteresting}")
            }
        }
    }
    val isThisFactActiveInTts = ttsState.activeFactId == fact.id

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("fact_detail_scroll"),
        contentPadding = PaddingValues(bottom = 42.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Hero Artwork & Top Bar (simplified when distractionFree is active)
        item {
            if (distractionFree) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = onBack,
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, DividerDark),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("detail_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "بازگشت",
                            tint = PureWhite,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                    Surface(
                        onClick = { onToggleDistractionFree(false) },
                        shape = RoundedCornerShape(12.dp),
                        color = DeepCrimson.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, NeonCrimson),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_distraction_free"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("خروج از حالت تمرکز", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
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
                                        ObsidianBlack.copy(alpha = 0.55f),
                                        ObsidianBlack.copy(alpha = 0.25f),
                                        ObsidianBlack,
                                    )
                                )
                            )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = onBack,
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianBlack.copy(alpha = 0.80f),
                            border = BorderStroke(1.dp, DividerDark),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("detail_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "بازگشت",
                                tint = PureWhite,
                                modifier = Modifier.padding(10.dp),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = { onToggleDistractionFree(true) },
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianBlack.copy(alpha = 0.80f),
                                border = BorderStroke(1.dp, DividerDark),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("toggle_distraction_free"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VisibilityOff,
                                    contentDescription = "حالت مطالعه بدون مزاحمت",
                                    tint = PureWhite,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                            Surface(
                                onClick = { onShareCard(factItem) },
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianBlack.copy(alpha = 0.80f),
                                border = BorderStroke(1.dp, DividerDark),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("detail_share_top_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "اشتراک‌گذاری",
                                    tint = PureWhite,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                            Surface(
                                onClick = { onToggleBookmark(fact.id) },
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianBlack.copy(alpha = 0.80f),
                                border = BorderStroke(
                                    1.dp,
                                    if (factItem.isBookmarked) NeonCrimson else DividerDark,
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("detail_bookmark_top_button"),
                            ) {
                                Icon(
                                    imageVector = if (factItem.isBookmarked) {
                                        Icons.Rounded.Bookmark
                                    } else {
                                        Icons.Rounded.BookmarkBorder
                                    },
                                    contentDescription = if (factItem.isBookmarked) {
                                        "حذف از علاقه‌مندی‌ها"
                                    } else {
                                        "ذخیره در علاقه‌مندی‌ها"
                                    },
                                    tint = if (factItem.isBookmarked) NeonCrimson else PureWhite,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Title + Metadata + Reading Time
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                if (!distractionFree) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        category?.let { cat ->
                            Surface(
                                onClick = { onOpenCategory(cat.id) },
                                shape = RoundedCornerShape(10.dp),
                                color = CrimsonSoftGlow,
                                border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.55f)),
                            ) {
                                Text(
                                    text = cat.titleFa,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonCrimson,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                        VerificationBadge(status = verification)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.dp, DividerDark),
                        ) {
                            Text(
                                text = contentType.labelFa,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedGray,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                Text(
                    text = fact.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite,
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = NeonCrimson,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "زمان مطالعه: حدود ${PersianTextNormalizer.toPersianDigits(readMinutes)} دقیقه",
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite.copy(alpha = 0.85f),
                        )
                    }
                    if (fact.historicalPeriod.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = MutedGray,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = fact.historicalPeriod,
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedGray,
                            )
                        }
                    }
                }
            }
        }

        // 3. Offline Persian Voice Narrator Bar
        if (!distractionFree) {
            item {
                VoiceNarratorBar(
                    ttsState = ttsState,
                    isActiveForCurrentFact = isThisFactActiveInTts,
                    onStart = { onStartTts(fact.id, narrationChunks) },
                    onPause = onPauseTts,
                    onResume = onResumeTts,
                    onStop = onStopTts,
                    onRateChange = onTtsRateChange,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }

            // Table of contents jump pills
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val sections = listOf(
                        3 to "خلاصه",
                        4 to "شرح کامل",
                        5 to "نکته جالب",
                        7 to "یادداشت من",
                        8 to "منبع و اعتبار",
                    )
                    items(sections) { (targetIdx, label) ->
                        Surface(
                            onClick = { scope.launch { listState.animateScrollToItem(targetIdx) } },
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianCard,
                            border = BorderStroke(1.dp, DividerDark),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedGray,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }

        // 4. Summary Callout
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, DividerDark),
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(52.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(NeonCrimson)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = fact.shortSummary,
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite,
                    )
                }
            }
        }

        // 5. Full Readable Paragraphs + Paragraph Highlighting
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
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
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = NeonCrimson,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "شرح کامل",
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = "برای علامت‌گذاری بند مهم، آیکون نشانک را لمس کنید",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGray,
                    )
                }

                paragraphs.forEachIndexed { pIdx, paragraph ->
                    val isHighlighted = pIdx in highlightedIndices
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isHighlighted) CrimsonSoftGlow else ObsidianBlack,
                        border = if (isHighlighted) BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.55f)) else null,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = if (isHighlighted) 12.dp else 0.dp,
                                vertical = if (isHighlighted) 10.dp else 4.dp,
                            ),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Text(
                                text = paragraph,
                                style = MaterialTheme.typography.bodyLarge,
                                color = PureWhite.copy(alpha = 0.94f),
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = {
                                    onToggleParagraphHighlight(fact.id, pIdx, paragraph)
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("highlight_paragraph_${fact.id}_$pIdx"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BorderColor,
                                    contentDescription = if (isHighlighted) "حذف علامت‌گذاری بند" else "علامت‌گذاری بند مهم",
                                    tint = if (isHighlighted) NeonCrimson else MutedGray.copy(alpha = 0.55f),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Why is this interesting?
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianElevated),
                border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.4f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = NeonCrimson,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "چرا این موضوع جالب است؟",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = fact.whyInteresting,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.9f),
                    )
                }
            }
        }

        // 7. Additional Info
        if (fact.additionalInfo.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, DividerDark),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = MutedGray,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "اطلاعات تکمیلی",
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = fact.additionalInfo,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedGray,
                        )
                    }
                }
            }
        } else {
            // Keep item count stable for TOC jump indices
            item { Spacer(modifier = Modifier.height(0.dp)) }
        }

        // 8. Personal Note Section ("یادداشت من")
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, DividerDark),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.NoteAdd,
                                contentDescription = null,
                                tint = NeonCrimson,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "یادداشت من برای این مطلب",
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        if (personalNote != null) {
                            IconButton(
                                onClick = {
                                    noteDraft = ""
                                    noteSavedFeedback = false
                                    onDeletePersonalNote(fact.id)
                                },
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "حذف یادداشت",
                                    tint = NeonCrimson,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = {
                            noteDraft = it
                            noteSavedFeedback = false
                        },
                        minLines = 2,
                        maxLines = 5,
                        placeholder = { Text("برداشت، خلاصه یا نکته شخصی خود را اینجا بنویسید...", color = MutedGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCrimson,
                            unfocusedBorderColor = DividerDark,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fact_note_input"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (noteSavedFeedback) "یادداشت در حافظه آفلاین ذخیره شد" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCrimson,
                        )
                        Button(
                            onClick = {
                                onSavePersonalNote(fact.id, noteDraft)
                                noteSavedFeedback = true
                            },
                            enabled = noteDraft.isNotBlank() || personalNote != null,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("save_fact_note_button"),
                        ) {
                            Text("ذخیره یادداشت")
                        }
                    }
                }
            }
        }

        // 9. Source & Verification + Keywords
        if (!distractionFree) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (keywords.isNotEmpty()) {
                        FlowRow(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            keywords.forEach { kw ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ObsidianCard,
                                    border = BorderStroke(1.dp, DividerDark),
                                ) {
                                    Text(
                                        text = "# $kw",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedGray,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                        border = BorderStroke(1.dp, DividerDark),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = NeonCrimson,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "منبع و اعتبار اطلاعات",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite,
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = verification.descriptionFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedGray,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = DividerDark)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "منبع: ${fact.sourceName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                            )
                            if (fact.sourceUrl.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = {
                                        try {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(fact.sourceUrl))
                                            context.startActivity(intent)
                                        } catch (_: ActivityNotFoundException) {
                                            Toast.makeText(
                                                context,
                                                "مرورگر برای باز کردن نشانی یافت نشد.",
                                                Toast.LENGTH_SHORT,
                                            ).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, DividerDark),
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = null,
                                        tint = NeonCrimson,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "بررسی منبع در اینترنت (در صورت اتصال)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PureWhite,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 10. Action Buttons & Next/Prev Fact Navigation
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = { onShareCard(factItem) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("detail_share_card_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCrimson,
                                contentColor = PureWhite,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("کارت اشتراک‌گذاری", style = MaterialTheme.typography.labelLarge)
                        }

                        OutlinedButton(
                            onClick = { onToggleBookmark(fact.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("detail_bookmark_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (factItem.isBookmarked) NeonCrimson else DividerDark,
                            ),
                        ) {
                            Icon(
                                imageVector = if (factItem.isBookmarked) {
                                    Icons.Rounded.Bookmark
                                } else {
                                    Icons.Rounded.BookmarkBorder
                                },
                                contentDescription = null,
                                tint = if (factItem.isBookmarked) NeonCrimson else PureWhite,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (factItem.isBookmarked) "ذخیره‌شده" else "ذخیره",
                                color = PureWhite,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { onShareText(factItem) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("detail_share_text_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DividerDark),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TextFields,
                            contentDescription = null,
                            tint = MutedGray,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "اشتراک‌گذاری به‌صورت متن مرتب",
                            color = MutedGray,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (prevFact != null) {
                            OutlinedButton(
                                onClick = { onOpenRelatedFact(prevFact.fact.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize(),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, DividerDark),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("حقیقت قبلی", color = PureWhite)
                            }
                        }
                        if (nextFact != null) {
                            OutlinedButton(
                                onClick = { onOpenRelatedFact(nextFact.fact.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize(),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.6f)),
                            ) {
                                Text("حقیقت بعدی", color = NeonCrimson)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = NeonCrimson, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            if (relatedFacts.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "حقایق مرتبط",
                        subtitle = "موضوعات هم‌پیوند در دانشنامه",
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                items(relatedFacts, key = { "rel_${it.fact.id}" }) { related ->
                    FactArticleCard(
                        item = related,
                        onClick = { onOpenRelatedFact(related.fact.id) },
                        onToggleBookmark = { onToggleBookmark(related.fact.id) },
                        showImage = false,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceNarratorBar(
    ttsState: TtsUiState,
    isActiveForCurrentFact: Boolean,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onRateChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeStatus = if (isActiveForCurrentFact) ttsState.status else TtsPlaybackStatus.IDLE
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(
            1.dp,
            if (activeStatus == TtsPlaybackStatus.PLAYING) NeonCrimson else DividerDark
        ),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = NeonCrimson,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "راوی صوتی آفلاین",
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (isActiveForCurrentFact && !ttsState.statusMessage.isNullOrBlank()) {
                                ttsState.statusMessage
                            } else {
                                "پخش متن فارسی با موتور گفتار دستگاه"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (activeStatus == TtsPlaybackStatus.UNSUPPORTED || activeStatus == TtsPlaybackStatus.ERROR) {
                                HypothesisAmber
                            } else {
                                MutedGray
                            },
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    when (activeStatus) {
                        TtsPlaybackStatus.PLAYING -> {
                            Surface(
                                onClick = onPause,
                                shape = RoundedCornerShape(12.dp),
                                color = NeonCrimson,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("tts_pause_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Pause,
                                    contentDescription = "توقف موقت",
                                    tint = PureWhite,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                            Surface(
                                onClick = onStop,
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianElevated,
                                border = BorderStroke(1.dp, DividerDark),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("tts_stop_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = "توقف کامل",
                                    tint = PureWhite,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }
                        TtsPlaybackStatus.PAUSED -> {
                            Surface(
                                onClick = onResume,
                                shape = RoundedCornerShape(12.dp),
                                color = NeonCrimson,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("tts_resume_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "ادامه پخش",
                                    tint = PureWhite,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                            Surface(
                                onClick = onStop,
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianElevated,
                                border = BorderStroke(1.dp, DividerDark),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("tts_stop_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = "توقف کامل",
                                    tint = PureWhite,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }
                        else -> {
                            Button(
                                onClick = onStart,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepCrimson),
                                border = BorderStroke(1.dp, NeonCrimson),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("tts_play_button"),
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("پخش صوتی", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Reading Speed Selector
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("سرعت:", style = MaterialTheme.typography.labelSmall, color = MutedGray)
                val rates = listOf(0.8f to "۰٫۸×", 1.0f to "۱×", 1.25f to "۱٫۲۵×", 1.5f to "۱٫۵×")
                rates.forEach { (rate, label) ->
                    val selected = kotlin.math.abs(ttsState.speechRate - rate) < 0.08f
                    FilterChip(
                        selected = selected,
                        onClick = { onRateChange(rate) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCrimson,
                            selectedLabelColor = PureWhite,
                            containerColor = ObsidianElevated,
                            labelColor = MutedGray,
                        ),
                    )
                }
            }
        }
    }
}
