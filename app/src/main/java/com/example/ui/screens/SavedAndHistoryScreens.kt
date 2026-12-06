package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.FactWithBookmark
import com.example.data.db.HistoryEntryWithFact
import com.example.model.FactlandCategories
import com.example.ui.SavedSortOrder
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FactArticleCard
import com.example.ui.theme.DividerDark
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PureWhite
import com.example.util.PersianTextNormalizer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SavedScreen(
    savedFacts: List<FactWithBookmark>,
    searchQuery: String,
    sortOrder: SavedSortOrder,
    onSearchQueryChange: (String) -> Unit,
    onSortOrderChange: (SavedSortOrder) -> Unit,
    onFactClick: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onShareFact: (FactWithBookmark) -> Unit,
    onOpenHistory: () -> Unit,
    onExploreCategories: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "علاقه‌مندی‌ها",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite,
                )
                Text(
                    text = "${PersianTextNormalizer.toPersianDigits(savedFacts.size)} مطلب ذخیره‌شده روی دستگاه",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray,
                )
            }

            OutlinedButton(
                onClick = onOpenHistory,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DividerDark),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("saved_to_history_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = NeonCrimson,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("تاریخچه", color = PureWhite, style = MaterialTheme.typography.labelMedium)
            }
        }

        if (savedFacts.isNotEmpty() || searchQuery.isNotBlank()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .testTag("saved_search_input"),
                placeholder = {
                    Text(
                        text = "جست‌وجو بین مطالب ذخیره‌شده...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedGray,
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonCrimson)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "پاک کردن", tint = MutedGray)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard,
                    focusedBorderColor = NeonCrimson,
                    unfocusedBorderColor = DividerDark,
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    cursorColor = NeonCrimson,
                ),
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(SavedSortOrder.entries) { order ->
                    val selected = sortOrder == order
                    FilterChip(
                        selected = selected,
                        onClick = { onSortOrderChange(order) },
                        label = { Text(order.labelFa) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCrimson,
                            selectedLabelColor = PureWhite,
                            containerColor = ObsidianElevated,
                            labelColor = MutedGray,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = DividerDark,
                            selectedBorderColor = NeonCrimson,
                        ),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (savedFacts.isEmpty()) {
            EmptyStatePanel(
                icon = Icons.Rounded.BookmarkBorder,
                title = if (searchQuery.isBlank()) {
                    "هنوز حقیقتی ذخیره نکرده‌اید"
                } else {
                    "موردی در علاقه‌مندی‌ها پیدا نشد"
                },
                subtitle = if (searchQuery.isBlank()) {
                    "هنگام مطالعه هر حقیقت، آیکون نشان را بزنید تا همیشه به‌صورت آفلاین در دسترس بماند."
                } else {
                    "عبارت جست‌وجو را تغییر دهید یا پاک کنید."
                },
                actionLabel = if (searchQuery.isBlank()) "کاوش در دسته‌بندی‌ها" else "پاک کردن جست‌وجو",
                onActionClick = {
                    if (searchQuery.isBlank()) onExploreCategories() else onSearchQueryChange("")
                },
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(savedFacts, key = { it.fact.id }) { item ->
                    FactArticleCard(
                        item = item,
                        onClick = { onFactClick(item.fact.id) },
                        onToggleBookmark = { onToggleBookmark(item.fact.id) },
                        onShareClick = { onShareFact(item) },
                        showImage = false,
                    )
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(
    historyItems: List<HistoryEntryWithFact>,
    onBack: () -> Unit,
    onFactClick: (String) -> Unit,
    onDeleteItem: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showClearDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onBack,
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, DividerDark),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("history_back_button"),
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
                        text = "تاریخچه مطالعه",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                    )
                    Text(
                        text = "آخرین مطالبی که در فکت‌لند خوانده‌اید",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGray,
                    )
                }
            }

            if (historyItems.isNotEmpty()) {
                TextButton(
                    onClick = { showClearDialog = true },
                    modifier = Modifier.testTag("history_clear_all_button"),
                ) {
                    Text("پاک کردن همه", color = NeonCrimson)
                }
            }
        }

        if (historyItems.isEmpty()) {
            EmptyStatePanel(
                icon = Icons.Rounded.History,
                title = "تاریخچه مطالعه خالی است",
                subtitle = "پس از مطالعه هر حقیقت، نام و زمان مطالعه آن در اینجا ثبت می‌شود تا به‌راحتی به آن برگردید.",
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(historyItems, key = { it.fact.id }) { entry ->
                    val categoryTitle = FactlandCategories.findById(entry.fact.categoryId)?.titleFa ?: ""
                    Card(
                        onClick = { onFactClick(entry.fact.id) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                        border = BorderStroke(1.dp, DividerDark),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = categoryTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCrimson,
                                    )
                                    Text("•", color = MutedGray)
                                    Text(
                                        text = formatRelativePersianTime(entry.readAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedGray,
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = entry.fact.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "ادامه مطالعه • ${PersianTextNormalizer.toPersianDigits(entry.readCount)} بار مطالعه",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedGray,
                                )
                            }

                            IconButton(
                                onClick = { onDeleteItem(entry.fact.id) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("history_delete_${entry.fact.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "حذف از تاریخچه",
                                    tint = MutedGray,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = ObsidianCard,
            titleContentColor = PureWhite,
            textContentColor = MutedGray,
            title = { Text("پاک کردن تاریخچه مطالعه") },
            text = { Text("آیا مطمئن هستید که می‌خواهید تمام سابقه مطالعه خود را پاک کنید؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAll()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = NeonCrimson),
                ) {
                    Text("پاک شود")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("انصراف", color = PureWhite)
                }
            },
        )
    }
}

private fun formatRelativePersianTime(timestampMs: Long): String {
    val diff = System.currentTimeMillis() - timestampMs
    val minutes = diff / 60_000L
    val hours = diff / 3_600_000L
    val days = diff / 86_400_000L
    return when {
        minutes < 2 -> "هم‌اکنون"
        minutes < 60 -> "${PersianTextNormalizer.toPersianDigits(minutes.toInt())} دقیقه پیش"
        hours < 24 -> "${PersianTextNormalizer.toPersianDigits(hours.toInt())} ساعت پیش"
        days < 7 -> "${PersianTextNormalizer.toPersianDigits(days.toInt())} روز پیش"
        else -> {
            val formatted = SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date(timestampMs))
            PersianTextNormalizer.toPersianDigits(formatted)
        }
    }
}
