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
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.FactWithBookmark
import com.example.model.ContentType
import com.example.model.FactlandCategories
import com.example.ui.MultiScopeSearchResults
import com.example.ui.SearchScope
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

@Composable
fun SearchScreen(
    query: String,
    selectedScope: SearchScope,
    selectedCategoryId: String?,
    selectedType: String?,
    iranOnly: Boolean,
    multiResults: MultiScopeSearchResults,
    onQueryChange: (String) -> Unit,
    onScopeChange: (SearchScope) -> Unit,
    onCategoryFilterChange: (String?) -> Unit,
    onTypeFilterChange: (String?) -> Unit,
    onToggleIranOnly: () -> Unit,
    onClearAll: () -> Unit,
    onFactClick: (String) -> Unit,
    onCategoryClick: (String) -> Unit,
    onCountryClick: (String) -> Unit,
    onSpaceBodyClick: (String) -> Unit,
    onInfographicClick: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onShareFact: (FactWithBookmark) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasActiveFilter = query.isNotBlank() ||
        selectedScope != SearchScope.ALL ||
        selectedCategoryId != null ||
        selectedType != null ||
        iranOnly

    val showFactFilters = selectedScope == SearchScope.ALL || selectedScope == SearchScope.FACTS

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "جست‌وجوی فراگیر",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite,
                )
                if (hasActiveFilter) {
                    TextButton(
                        onClick = onClearAll,
                        modifier = Modifier.testTag("search_clear_filters"),
                    ) {
                        Text("پاک کردن فیلترها", color = NeonCrimson)
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "جست‌وجو در حقایق، دسته‌بندی‌ها، اطلس جهان، فضا، فکت‌های تصویری و یادداشت‌ها",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGray,
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input"),
                placeholder = {
                    Text(
                        text = "مثلاً: تخت جمشید، ایران، زحل، قنات، یادداشت...",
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
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.testTag("search_clear_text"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "پاک کردن عبارت",
                                tint = MutedGray,
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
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

        // Scope Chips (v2.0)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(SearchScope.entries) { scope ->
                val selected = selectedScope == scope
                FilterChip(
                    selected = selected,
                    onClick = { onScopeChange(scope) },
                    label = { Text(scope.labelFa) },
                    modifier = Modifier.testTag("search_scope_${scope.name}"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCrimson,
                        selectedLabelColor = PureWhite,
                        containerColor = ObsidianCard,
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

        if (showFactFilters) {
            Spacer(modifier = Modifier.height(6.dp))
            // Quick filters: Iran Only + Content Type
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = iranOnly,
                        onClick = onToggleIranOnly,
                        label = { Text("منتخب ایران") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCrimson,
                            selectedLabelColor = PureWhite,
                            containerColor = ObsidianElevated,
                            labelColor = MutedGray,
                        ),
                    )
                }
                items(ContentType.entries) { type ->
                    val isSelected = selectedType == type.name
                    FilterChip(
                        selected = isSelected,
                        onClick = { onTypeFilterChange(if (isSelected) null else type.name) },
                        label = { Text(type.labelFa) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCrimson,
                            selectedLabelColor = PureWhite,
                            containerColor = ObsidianElevated,
                            labelColor = MutedGray,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Category Filter Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { onCategoryFilterChange(null) },
                        label = { Text("همه دسته‌ها") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ObsidianElevated,
                            selectedLabelColor = NeonCrimson,
                            containerColor = ObsidianCard,
                            labelColor = MutedGray,
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (selectedCategoryId == null) NeonCrimson else DividerDark,
                        ),
                    )
                }
                items(FactlandCategories.all, key = { it.id }) { cat ->
                    val selected = selectedCategoryId == cat.id
                    FilterChip(
                        selected = selected,
                        onClick = { onCategoryFilterChange(if (selected) null else cat.id) },
                        label = { Text(cat.titleFa) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ObsidianElevated,
                            selectedLabelColor = NeonCrimson,
                            containerColor = ObsidianCard,
                            labelColor = MutedGray,
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (selected) NeonCrimson else DividerDark,
                        ),
                    )
                }
            }
        }

        Text(
            text = "${PersianTextNormalizer.toPersianDigits(multiResults.totalCount)} نتیجه یافت شد",
            style = MaterialTheme.typography.labelMedium,
            color = MutedGray,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
        )

        if (multiResults.totalCount == 0) {
            EmptyStatePanel(
                icon = Icons.Rounded.SearchOff,
                title = "نتیجه‌ای برای جست‌وجو پیدا نشد",
                subtitle = "املای کلمه را بررسی کنید یا دامنه جست‌وجو را روی «همه بخش‌ها» بگذارید.",
                actionLabel = "نمایش همه نتایج",
                onActionClick = onClearAll,
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (multiResults.countries.isNotEmpty() && (query.isNotBlank() || selectedScope == SearchScope.ATLAS)) {
                    item { SearchSectionLabel("اطلس ایران و جهان") }
                    items(multiResults.countries, key = { "atlas_${it.id}" }) { c ->
                        CompactSearchEntityCard(
                            icon = Icons.Rounded.Public,
                            title = "${c.nameFa} (${c.nameEn})",
                            subtitle = "${c.continentFa} • ${c.civilizations.firstOrNull().orEmpty()}",
                            onClick = { onCountryClick(c.id) },
                        )
                    }
                }

                if (multiResults.spaceBodies.isNotEmpty() && (query.isNotBlank() || selectedScope == SearchScope.SPACE)) {
                    item { SearchSectionLabel("کاوش در فضا") }
                    items(multiResults.spaceBodies, key = { "space_${it.id}" }) { b ->
                        CompactSearchEntityCard(
                            icon = Icons.Rounded.RocketLaunch,
                            title = "${b.nameFa} (${b.nameEn})",
                            subtitle = b.sizeAndSpecsFa,
                            onClick = { onSpaceBodyClick(b.id) },
                        )
                    }
                }

                if (multiResults.infographics.isNotEmpty() && (query.isNotBlank() || selectedScope == SearchScope.INFOGRAPHICS)) {
                    item { SearchSectionLabel("فکت‌های تصویری") }
                    items(multiResults.infographics, key = { "info_${it.id}" }) { info ->
                        CompactSearchEntityCard(
                            icon = Icons.Rounded.BarChart,
                            title = info.titleFa,
                            subtitle = info.subtitleFa,
                            onClick = { onInfographicClick(info.id) },
                        )
                    }
                }

                if (multiResults.notes.isNotEmpty() && (query.isNotBlank() || selectedScope == SearchScope.NOTES)) {
                    item { SearchSectionLabel("یادداشت‌های من") }
                    items(multiResults.notes, key = { "note_${it.note.factId}" }) { noteEntry ->
                        CompactSearchEntityCard(
                            icon = Icons.AutoMirrored.Rounded.NoteAdd,
                            title = noteEntry.factTitle,
                            subtitle = noteEntry.note.noteText,
                            onClick = { onFactClick(noteEntry.note.factId) },
                        )
                    }
                }

                if (multiResults.categories.isNotEmpty() && (query.isNotBlank() || selectedScope == SearchScope.CATEGORIES)) {
                    item { SearchSectionLabel("دسته‌بندی‌ها") }
                    items(multiResults.categories, key = { "cat_${it.id}" }) { cat ->
                        CompactSearchEntityCard(
                            icon = Icons.Rounded.Category,
                            title = cat.titleFa,
                            subtitle = cat.subtitleFa,
                            onClick = { onCategoryClick(cat.id) },
                        )
                    }
                }

                if (multiResults.facts.isNotEmpty()) {
                    if (selectedScope == SearchScope.ALL && query.isNotBlank()) {
                        item { SearchSectionLabel("مقالات و حقایق") }
                    }
                    items(multiResults.facts, key = { it.fact.id }) { item ->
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
}

@Composable
private fun SearchSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = NeonCrimson,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
    )
}

@Composable
private fun CompactSearchEntityCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, DividerDark),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NeonCrimson,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
