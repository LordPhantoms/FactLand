package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.QuizEntity
import com.example.data.db.TimelineEntity
import com.example.data.db.TruthMythEntity
import com.example.model.FactlandCategories
import com.example.model.TruthClaimStatus
import com.example.ui.theme.CrimsonSoftGlow
import com.example.ui.theme.DisputedOrange
import com.example.ui.theme.DividerDark
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VerifiedEmerald
import com.example.util.PersianTextNormalizer

@Composable
fun TruthOrMythScreen(
    items: List<TruthMythEntity>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var userSelection by remember { mutableStateOf<TruthClaimStatus?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        SubScreenTopBar(
            title = "حقیقت یا شایعه",
            subtitle = "یادگیری علمی درباره باورهای درست و نادرست",
            onBack = onBack,
        )

        if (items.isEmpty()) return@Column

        val safeIndex = currentIndex.coerceIn(0, items.lastIndex)
        val current = items[safeIndex]
        val actualStatus = TruthClaimStatus.fromNameOrDefault(current.status)
        val categoryTitle = FactlandCategories.findById(current.categoryId)?.titleFa ?: "عمومی"

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CrimsonSoftGlow,
                    border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.45f)),
                ) {
                    Text(
                        text = categoryTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonCrimson,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                Text(
                    text = "مورد ${PersianTextNormalizer.toPersianDigits(safeIndex + 1)} از ${
                        PersianTextNormalizer.toPersianDigits(items.size)
                    }",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedGray,
                )
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, DividerDark),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FactCheck,
                            contentDescription = null,
                            tint = NeonCrimson,
                        )
                        Text(
                            text = "این ادعا را بررسی کنید:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MutedGray,
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = current.claim,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                    )
                }
            }

            // Choice buttons (purely educational — no scores, no XP)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = { userSelection = TruthClaimStatus.TRUTH },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("tm_choose_truth"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (userSelection == TruthClaimStatus.TRUTH) {
                            VerifiedEmerald.copy(alpha = 0.25f)
                        } else {
                            ObsidianElevated
                        },
                        contentColor = PureWhite,
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (userSelection == TruthClaimStatus.TRUTH) VerifiedEmerald else DividerDark,
                    ),
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = VerifiedEmerald)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حقیقت دارد")
                }

                Button(
                    onClick = { userSelection = TruthClaimStatus.MYTH },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("tm_choose_myth"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (userSelection == TruthClaimStatus.MYTH) {
                            NeonCrimson.copy(alpha = 0.25f)
                        } else {
                            ObsidianElevated
                        },
                        contentColor = PureWhite,
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (userSelection == TruthClaimStatus.MYTH) NeonCrimson else DividerDark,
                    ),
                ) {
                    Icon(Icons.Rounded.Cancel, contentDescription = null, tint = NeonCrimson)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("شایعه است")
                }
            }

            AnimatedVisibility(visible = userSelection != null) {
                val statusColor = when (actualStatus) {
                    TruthClaimStatus.TRUTH -> VerifiedEmerald
                    TruthClaimStatus.MYTH -> NeonCrimson
                    TruthClaimStatus.UNCERTAIN -> DisputedOrange
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tm_verdict_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = when (actualStatus) {
                                    TruthClaimStatus.TRUTH -> Icons.Rounded.CheckCircle
                                    TruthClaimStatus.MYTH -> Icons.Rounded.Cancel
                                    TruthClaimStatus.UNCERTAIN -> Icons.Rounded.HelpOutline
                                },
                                contentDescription = null,
                                tint = statusColor,
                            )
                            Text(
                                text = "نتیجه بررسی: ${actualStatus.labelFa}",
                                style = MaterialTheme.typography.titleMedium,
                                color = statusColor,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Text(
                            text = current.explanation,
                            style = MaterialTheme.typography.bodyLarge,
                            color = PureWhite,
                        )

                        HorizontalDivider(color = DividerDark)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = MutedGray,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "وضعیت اعتبار: ${current.verificationNote}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedGray,
                            )
                        }
                        Text(
                            text = "منبع: ${current.sourceName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedGray,
                        )
                    }
                }
            }
        }

        // Navigation footer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = {
                    currentIndex = if (safeIndex == 0) items.lastIndex else safeIndex - 1
                    userSelection = null
                },
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DividerDark),
            ) {
                Text("مورد قبلی", color = PureWhite)
            }
            Button(
                onClick = {
                    currentIndex = (safeIndex + 1) % items.size
                    userSelection = null
                },
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("tm_next_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCrimson,
                    contentColor = PureWhite,
                ),
            ) {
                Text("مورد بعدی")
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
            }
        }
    }
}

@Composable
fun QuizScreen(
    questions: List<QuizEntity>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    val filteredQuestions = remember(questions, selectedCategoryId) {
        if (selectedCategoryId == null) questions
        else questions.filter { it.categoryId == selectedCategoryId }
    }
    var currentIndex by remember(selectedCategoryId) { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        SubScreenTopBar(
            title = "پرسش‌های دانستنی",
            subtitle = "تمرین و یادگیری بدون امتیاز و رقابت",
            onBack = onBack,
        )

        // Category selector strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip(
                    selected = selectedCategoryId == null,
                    onClick = {
                        selectedCategoryId = null
                        selectedOptionIndex = null
                    },
                    label = { Text("همه ۱۲ دسته") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCrimson,
                        selectedLabelColor = PureWhite,
                        containerColor = ObsidianElevated,
                        labelColor = MutedGray,
                    ),
                )
            }
            items(FactlandCategories.all, key = { it.id }) { cat ->
                val isSelected = selectedCategoryId == cat.id
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        selectedCategoryId = cat.id
                        selectedOptionIndex = null
                    },
                    label = { Text(cat.titleFa) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCrimson,
                        selectedLabelColor = PureWhite,
                        containerColor = ObsidianElevated,
                        labelColor = MutedGray,
                    ),
                )
            }
        }

        if (filteredQuestions.isEmpty()) return@Column

        val safeIndex = currentIndex.coerceIn(0, filteredQuestions.lastIndex)
        val current = filteredQuestions[safeIndex]
        val options = listOf(current.option0, current.option1, current.option2, current.option3)
        val catTitle = FactlandCategories.findById(current.categoryId)?.titleFa ?: "دانستنی"

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = catTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCrimson,
                )
                Text(
                    text = "پرسش ${PersianTextNormalizer.toPersianDigits(safeIndex + 1)} از ${
                        PersianTextNormalizer.toPersianDigits(filteredQuestions.size)
                    }",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedGray,
                )
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, DividerDark),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Quiz,
                            contentDescription = null,
                            tint = NeonCrimson,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "پرسش آموزشی",
                            style = MaterialTheme.typography.labelLarge,
                            color = MutedGray,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = current.question,
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                    )
                }
            }

            options.forEachIndexed { idx, optionText ->
                val isAnswered = selectedOptionIndex != null
                val isCorrect = idx == current.correctIndex
                val isUserChoice = idx == selectedOptionIndex

                val borderColor = when {
                    !isAnswered -> DividerDark
                    isCorrect -> VerifiedEmerald
                    isUserChoice -> NeonCrimson
                    else -> DividerDark
                }
                val bgColor = when {
                    !isAnswered -> ObsidianCard
                    isCorrect -> VerifiedEmerald.copy(alpha = 0.16f)
                    isUserChoice -> NeonCrimson.copy(alpha = 0.16f)
                    else -> ObsidianCard
                }

                Surface(
                    onClick = { if (!isAnswered) selectedOptionIndex = idx },
                    shape = RoundedCornerShape(14.dp),
                    color = bgColor,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("quiz_option_$idx"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${PersianTextNormalizer.toPersianDigits(idx + 1)}. $optionText",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite,
                            modifier = Modifier.weight(1f),
                        )
                        if (isAnswered && isCorrect) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "پاسخ درست",
                                tint = VerifiedEmerald,
                                modifier = Modifier.size(20.dp),
                            )
                        } else if (isAnswered && isUserChoice) {
                            Icon(
                                imageVector = Icons.Rounded.Cancel,
                                contentDescription = "انتخاب شما",
                                tint = NeonCrimson,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = selectedOptionIndex != null) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianElevated),
                    border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_explanation_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "توضیح علمی و تاریخی",
                            style = MaterialTheme.typography.titleSmall,
                            color = VerifiedEmerald,
                        )
                        Text(
                            text = current.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite,
                        )
                        Text(
                            text = "منبع: ${current.sourceName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedGray,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = {
                    currentIndex = (safeIndex + 1) % filteredQuestions.size
                    selectedOptionIndex = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("quiz_next_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCrimson,
                    contentColor = PureWhite,
                ),
            ) {
                Text("سؤال بعدی")
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
            }
        }
    }
}

@Composable
fun TimelineScreen(
    events: List<TimelineEntity>,
    onBack: () -> Unit,
    onOpenFact: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedEra by remember { mutableStateOf("IRAN") }
    val eraEvents = remember(events, selectedEra) {
        events.filter { it.eraGroup == selectedEra }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        SubScreenTopBar(
            title = "خط زمانی تاریخ",
            subtitle = "سیر تحول تمدن‌ها در ایران و جهان",
            onBack = onBack,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TimelineEraTab(
                label = "خط زمانی ایران",
                selected = selectedEra == "IRAN",
                onClick = { selectedEra = "IRAN" },
                modifier = Modifier
                    .weight(1f)
                    .testTag("timeline_tab_iran"),
            )
            TimelineEraTab(
                label = "خط زمانی جهان",
                selected = selectedEra == "WORLD",
                onClick = { selectedEra = "WORLD" },
                modifier = Modifier
                    .weight(1f)
                    .testTag("timeline_tab_world"),
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(eraEvents, key = { it.id }) { event ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Vertical timeline indicator column
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(NeonCrimson)
                                .border(2.dp, ObsidianBlack, CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(130.dp)
                                .background(DividerDark)
                        )
                    }

                    Card(
                        onClick = { onOpenFact(event.linkedFactId) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                        border = BorderStroke(1.dp, DividerDark),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("timeline_card_${event.id}"),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CrimsonSoftGlow,
                            ) {
                                Text(
                                    text = event.dateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCrimson,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = event.periodTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = event.civilization,
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedGray,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = event.shortDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.85f),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = NeonCrimson,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "مطالعه جزئیات کامل",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonCrimson,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineEraTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) NeonCrimson else ObsidianCard,
        border = BorderStroke(1.dp, if (selected) NeonCrimson else DividerDark),
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Timeline,
                contentDescription = null,
                tint = if (selected) PureWhite else MutedGray,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) PureWhite else MutedGray,
            )
        }
    }
}

@Composable
internal fun SubScreenTopBar(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    backTestTag: String = "subscreen_back_button",
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onBack,
            shape = RoundedCornerShape(12.dp),
            color = ObsidianCard,
            border = BorderStroke(1.dp, DividerDark),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(backTestTag),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "بازگشت",
                tint = PureWhite,
                modifier = Modifier.padding(10.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MutedGray,
            )
        }
    }
}
