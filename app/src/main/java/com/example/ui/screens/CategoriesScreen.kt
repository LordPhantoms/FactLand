package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.FactWithBookmark
import com.example.model.CategoryInfo
import com.example.model.ContentType
import com.example.model.FactlandCategories
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FactArticleCard
import com.example.ui.components.categoryIcon
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.DividerDark
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PureWhite
import com.example.util.PersianTextNormalizer

@Composable
fun CategoriesScreen(
    allFacts: List<FactWithBookmark>,
    onCategoryClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val countsByCategory = remember(allFacts) {
        allFacts.groupingBy { it.fact.categoryId }.eachCount()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Text(
                text = "دسته‌بندی‌های دانشنامه",
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "۱۲ شاخه تخصصی درباره ایران، تاریخ، علم، طبیعت و جهان",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGray,
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val columns = when {
                maxWidth >= 840.dp -> 3
                maxWidth >= 540.dp -> 2
                else -> 2
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(FactlandCategories.all, key = { it.id }) { category ->
                    CategoryGridCard(
                        category = category,
                        factCount = countsByCategory[category.id] ?: 0,
                        onClick = { onCategoryClick(category.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryGridCard(
    category: CategoryInfo,
    factCount: Int,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("category_card_${category.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, DividerDark),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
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
                                    ObsidianBlack.copy(alpha = 0.22f),
                                    ObsidianCard,
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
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
                    if (category.isIranFocused) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DeepCrimson.copy(alpha = 0.9f),
                        ) {
                            Text(
                                text = "ایران",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = category.titleFa,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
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
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${PersianTextNormalizer.toPersianDigits(factCount)} حقیقت",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCrimson,
                )
            }
        }
    }
}

@Composable
fun CategoryDetailScreen(
    category: CategoryInfo,
    factsInCategory: List<FactWithBookmark>,
    onBack: () -> Unit,
    onFactClick: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onShareFact: (FactWithBookmark) -> Unit,
    modifier: Modifier = Modifier,
) {
    var localQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<String?>(null) }

    val filteredFacts = remember(factsInCategory, localQuery, selectedType) {
        factsInCategory.filter { item ->
            val typeOk = selectedType == null || item.fact.contentType == selectedType
            val queryOk = localQuery.isBlank() ||
                PersianTextNormalizer.matches(item.fact.normalizedSearchBlob, localQuery)
            typeOk && queryOk
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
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
                                    ObsidianBlack.copy(alpha = 0.50f),
                                    ObsidianBlack.copy(alpha = 0.65f),
                                    ObsidianBlack,
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Surface(
                            onClick = onBack,
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianBlack.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, DividerDark),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("category_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "بازگشت",
                                tint = PureWhite,
                                modifier = Modifier.padding(10.dp),
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianBlack.copy(alpha = 0.80f),
                            border = BorderStroke(1.dp, DividerDark),
                        ) {
                            Text(
                                text = "${PersianTextNormalizer.toPersianDigits(factsInCategory.size)} مطلب",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCrimson,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = categoryIcon(category.id),
                                contentDescription = null,
                                tint = NeonCrimson,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = category.titleFa,
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = category.subtitleFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray,
                        )
                    }
                }
            }
        }

        // In-category search bar
        item {
            OutlinedTextField(
                value = localQuery,
                onValueChange = { localQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .testTag("category_search_input"),
                placeholder = {
                    Text(
                        text = "جست‌وجو در ${category.titleFa}...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedGray,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = NeonCrimson,
                    )
                },
                trailingIcon = {
                    if (localQuery.isNotEmpty()) {
                        IconButton(onClick = { localQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "پاک کردن جست‌وجو",
                                tint = MutedGray,
                            )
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
        }

        // Content-type filter chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = selectedType == null,
                        onClick = { selectedType = null },
                        label = { Text("همه") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCrimson,
                            selectedLabelColor = PureWhite,
                            containerColor = ObsidianElevated,
                            labelColor = MutedGray,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedType == null,
                            borderColor = DividerDark,
                            selectedBorderColor = NeonCrimson,
                        ),
                    )
                }
                items(ContentType.entries) { type ->
                    val isSelected = selectedType == type.name
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedType = if (isSelected) null else type.name
                        },
                        label = { Text(type.labelFa) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCrimson,
                            selectedLabelColor = PureWhite,
                            containerColor = ObsidianElevated,
                            labelColor = MutedGray,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = DividerDark,
                            selectedBorderColor = NeonCrimson,
                        ),
                    )
                }
            }
        }

        if (filteredFacts.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.SearchOff,
                    title = "موردی یافت نشد",
                    subtitle = "عبارت جست‌وجو یا فیلتر نوع محتوا را تغییر دهید.",
                    actionLabel = "نمایش همه مطالب دسته",
                    onActionClick = {
                        localQuery = ""
                        selectedType = null
                    },
                )
            }
        } else {
            items(filteredFacts, key = { it.fact.id }) { item ->
                FactArticleCard(
                    item = item,
                    onClick = { onFactClick(item.fact.id) },
                    onToggleBookmark = { onToggleBookmark(item.fact.id) },
                    onShareClick = { onShareFact(item) },
                    modifier = Modifier.padding(horizontal = 18.dp),
                )
            }
        }
    }
}
