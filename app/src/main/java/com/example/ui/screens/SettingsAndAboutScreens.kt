package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.preferences.UserSettings
import com.example.model.FontScaleOption
import com.example.model.VerificationStatus
import com.example.ui.theme.DividerDark
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleGray
import com.example.util.PersianTextNormalizer

@Composable
fun SettingsScreen(
    settings: UserSettings,
    savedCount: Int,
    historyCount: Int,
    notesCount: Int,
    packsCount: Int,
    onFontScaleChange: (FontScaleOption) -> Unit,
    onAnimationsToggle: (Boolean) -> Unit,
    onCompactCardsToggle: (Boolean) -> Unit,
    onOpenReadingSettings: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenContentPacks: () -> Unit,
    onOpenHistory: () -> Unit,
    onClearHistory: () -> Unit,
    onClearBookmarks: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenSourcesPolicy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var confirmClearBookmarks by remember { mutableStateOf(false) }
    var confirmClearHistory by remember { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column {
                Text(
                    text = "تنظیمات و شخصی‌سازی",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "تنظیم خوانایی متن، بسته‌های محتوا، یادداشت‌ها و آشنایی با فکت‌لند",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray,
                )
            }
        }

        // Appearance & Reading Customization
        item {
            SettingsGroupCard(title = "ظاهر و خوانایی") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FormatSize,
                            contentDescription = null,
                            tint = NeonCrimson,
                        )
                        Text(
                            text = "اندازه نوشته‌ها",
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FontScaleOption.entries.forEach { option ->
                            val selected = settings.fontScaleOption == option
                            FilterChip(
                                selected = selected,
                                onClick = { onFontScaleChange(option) },
                                label = { Text(option.labelFa) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("font_scale_${option.name}"),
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
                }

                HorizontalDivider(color = DividerDark, modifier = Modifier.padding(vertical = 12.dp))

                SettingsActionRow(
                    icon = Icons.Rounded.MenuBook,
                    title = "تنظیمات مطالعه پیشرفته و راوی صوتی",
                    subtitle = "فاصله خطوط (${settings.lineSpacingOption.labelFa})، حالت تمرکز و سرعت صدا",
                    onClick = onOpenReadingSettings,
                    testTag = "settings_reading_advanced",
                )

                HorizontalDivider(color = DividerDark, modifier = Modifier.padding(vertical = 12.dp))

                SettingsSwitchRow(
                    icon = Icons.Rounded.Animation,
                    title = "انیمیشن‌های رابط کاربری",
                    subtitle = "فعال‌سازی حرکت‌های نرم هنگام باز کردن صفحات",
                    checked = settings.animationsEnabled,
                    onCheckedChange = onAnimationsToggle,
                    testTag = "settings_animations_switch",
                )

                HorizontalDivider(color = DividerDark, modifier = Modifier.padding(vertical = 12.dp))

                SettingsSwitchRow(
                    icon = Icons.Rounded.ViewAgenda,
                    title = "نمای فشرده کارت‌ها",
                    subtitle = "نمایش بیشتر فکت‌ها در صفحه با پنهان کردن تصویر کارت‌های فهرست",
                    checked = settings.compactCards,
                    onCheckedChange = onCompactCardsToggle,
                    testTag = "settings_compact_switch",
                )
            }
        }

        // Data & Content Library Management
        item {
            SettingsGroupCard(title = "کتابخانه آفلاین و داده‌های شخصی") {
                SettingsActionRow(
                    icon = Icons.Rounded.Inventory2,
                    title = "بسته‌های محتوا و افزودن بسته جدید",
                    subtitle = "${PersianTextNormalizer.toPersianDigits(packsCount)} بسته موضوعی نصب‌شده",
                    onClick = onOpenContentPacks,
                    testTag = "settings_open_packs",
                )
                HorizontalDivider(color = DividerDark, modifier = Modifier.padding(vertical = 10.dp))
                SettingsActionRow(
                    icon = Icons.AutoMirrored.Rounded.NoteAdd,
                    title = "یادداشت‌های شخصی من",
                    subtitle = "${PersianTextNormalizer.toPersianDigits(notesCount)} یادداشت ذخیره‌شده",
                    onClick = onOpenNotes,
                    testTag = "settings_open_notes",
                )
                HorizontalDivider(color = DividerDark, modifier = Modifier.padding(vertical = 10.dp))
                SettingsActionRow(
                    icon = Icons.Rounded.History,
                    title = "مشاهده تاریخچه مطالعه",
                    subtitle = "${PersianTextNormalizer.toPersianDigits(historyCount)} مورد ثبت‌شده",
                    onClick = onOpenHistory,
                    testTag = "settings_open_history",
                )
                HorizontalDivider(color = DividerDark, modifier = Modifier.padding(vertical = 10.dp))
                SettingsActionRow(
                    icon = Icons.Rounded.DeleteSweep,
                    title = "پاک کردن تاریخچه مطالعه",
                    subtitle = "حذف کامل سابقه مطالب مطالعه‌شده",
                    onClick = { confirmClearHistory = true },
                    isDestructive = true,
                    testTag = "settings_clear_history",
                )
                HorizontalDivider(color = DividerDark, modifier = Modifier.padding(vertical = 10.dp))
                SettingsActionRow(
                    icon = Icons.Rounded.BookmarkRemove,
                    title = "پاک کردن علاقه‌مندی‌ها",
                    subtitle = "${PersianTextNormalizer.toPersianDigits(savedCount)} مطلب ذخیره‌شده",
                    onClick = { confirmClearBookmarks = true },
                    isDestructive = true,
                    testTag = "settings_clear_bookmarks",
                )
            }
        }

        // Information & Guidelines
        item {
            SettingsGroupCard(title = "دانشنامه و اعتبارسنجی") {
                SettingsActionRow(
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    title = "راهنمای استفاده از فکت‌لند",
                    subtitle = "آشنایی با جست‌وجوی فارسی، کارت اشتراک و بخش‌های آموزشی",
                    onClick = { showGuideDialog = true },
                    testTag = "settings_guide",
                )
                HorizontalDivider(color = DividerDark, modifier = Modifier.padding(vertical = 10.dp))
                SettingsActionRow(
                    icon = Icons.Rounded.VerifiedUser,
                    title = "منابع و روش اعتبارسنجی اطلاعات",
                    subtitle = "تفاوت واقعیت تأییدشده، فرضیه علمی و روایت تاریخی",
                    onClick = onOpenSourcesPolicy,
                    testTag = "settings_sources_policy",
                )
                HorizontalDivider(color = DividerDark, modifier = Modifier.padding(vertical = 10.dp))
                SettingsActionRow(
                    icon = Icons.Rounded.Gavel,
                    title = "قوانین و توضیحات محتوا",
                    subtitle = "استانداردهای علمی، تاریخی و حریم خصوصی کاملاً آفلاین",
                    onClick = { showRulesDialog = true },
                    testTag = "settings_content_rules",
                )
                HorizontalDivider(color = DividerDark, modifier = Modifier.padding(vertical = 10.dp))
                SettingsActionRow(
                    icon = Icons.Rounded.Info,
                    title = "درباره FACTLAND (فکت‌لند)",
                    subtitle = "معرفی دانشنامه و نسخه برنامه (${BuildConfig.VERSION_NAME})",
                    onClick = onOpenAbout,
                    testTag = "settings_about",
                )
            }
        }
    }

    if (confirmClearBookmarks) {
        AlertDialog(
            onDismissRequest = { confirmClearBookmarks = false },
            containerColor = ObsidianCard,
            titleContentColor = PureWhite,
            textContentColor = MutedGray,
            title = { Text("پاک کردن همه علاقه‌مندی‌ها") },
            text = { Text("تمام مطالب ذخیره‌شده از فهرست علاقه‌مندی‌ها حذف خواهند شد. ادامه می‌دهید؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClearBookmarks = false
                        onClearBookmarks()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = NeonCrimson),
                ) { Text("بله، پاک شود") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearBookmarks = false }) {
                    Text("انصراف", color = PureWhite)
                }
            },
        )
    }

    if (confirmClearHistory) {
        AlertDialog(
            onDismissRequest = { confirmClearHistory = false },
            containerColor = ObsidianCard,
            titleContentColor = PureWhite,
            textContentColor = MutedGray,
            title = { Text("پاک کردن تاریخچه مطالعه") },
            text = { Text("سابقه آخرین مطالب مطالعه‌شده پاک شود؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClearHistory = false
                        onClearHistory()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = NeonCrimson),
                ) { Text("پاک شود") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearHistory = false }) {
                    Text("انصراف", color = PureWhite)
                }
            },
        )
    }

    if (showGuideDialog) {
        AlertDialog(
            onDismissRequest = { showGuideDialog = false },
            containerColor = ObsidianCard,
            titleContentColor = PureWhite,
            textContentColor = PureWhite.copy(alpha = 0.88f),
            title = { Text("راهنمای استفاده") },
            text = {
                Text(
                    "• تمام محتوای فکت‌لند به‌صورت کاملاً آفلاین روی گوشی شما قرار دارد.\n" +
                        "• با دکمه «شگفت‌زده‌ام کن!» در صفحه خانه می‌توانید هر بار حقیقتی تازه و غیرتکراری کشف کنید.\n" +
                        "• جست‌وجوی هوشمند برنامه تفاوت حروف فارسی و عربی (ی/ي، ک/ك) و نیم‌فاصله را به‌صورت خودکار مدیریت می‌کند.\n" +
                        "• در صفحه هر حقیقت می‌توانید کارت گرافیکی آماده برای اشتراک‌گذاری در شبکه‌های اجتماعی بسازید."
                )
            },
            confirmButton = {
                TextButton(onClick = { showGuideDialog = false }) {
                    Text("متوجه شدم", color = NeonCrimson)
                }
            },
        )
    }

    if (showRulesDialog) {
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            containerColor = ObsidianCard,
            titleContentColor = PureWhite,
            textContentColor = PureWhite.copy(alpha = 0.88f),
            title = { Text("قوانین و توضیحات محتوا") },
            text = {
                Text(
                    "• فکت‌لند یک دانشنامه آموزشی است و هیچ گونه سیستم امتیاز، سطح‌بندی یا تبلیغات مزاحم ندارد.\n" +
                        "• تمام علاقه‌مندی‌ها، تاریخچه مطالعه و تنظیمات تنها روی دستگاه شما ذخیره می‌شوند و هیچ داده‌ای به سرور ارسال نمی‌شود.\n" +
                        "• پیوند منابع آنلاین صرفاً برای پژوهش اختیاری در زمان اتصال به اینترنت ارائه شده‌اند."
                )
            },
            confirmButton = {
                TextButton(onClick = { showRulesDialog = false }) {
                    Text("بستن", color = NeonCrimson)
                }
            },
        )
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, DividerDark),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = NeonCrimson,
            )
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(icon, contentDescription = null, tint = MutedGray)
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedGray)
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = NeonCrimson,
                uncheckedThumbColor = MutedGray,
                uncheckedTrackColor = ObsidianElevated,
                uncheckedBorderColor = DividerDark,
            ),
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .minimumInteractiveComponentSize()
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDestructive) NeonCrimson else MutedGray,
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isDestructive) NeonCrimson else PureWhite,
                )
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedGray)
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = SubtleGray,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        SubScreenTopBar(
            title = "درباره FACTLAND",
            subtitle = "نسخه ${BuildConfig.VERSION_NAME}",
            onBack = onBack,
            backTestTag = "about_back_button",
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(12.dp))
                Image(
                    painter = painterResource(id = R.drawable.ic_factland_emblem),
                    contentDescription = "نشان فکت‌لند",
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, DividerDark, RoundedCornerShape(22.dp)),
                    contentScale = ContentScale.Crop,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "FACTLAND",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    letterSpacing = 3.sp,
                    color = PureWhite,
                )
                Text(
                    text = "فکت‌لند",
                    style = MaterialTheme.typography.titleLarge,
                    color = NeonCrimson,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "چیزهایی که نمی‌دونی، قراره شگفت‌زده‌ات کنن!",
                    style = MaterialTheme.typography.labelLarge,
                    color = MutedGray,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, DividerDark),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = "فکت‌لند یک دانشنامه برای کشف حقایق شگفت‌انگیز درباره ایران، جهان، تاریخ، علم و طبیعت است.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = PureWhite,
                        )
                        Text(
                            text = "هدف ما این است که اطلاعات جذاب و معتبر را در قالبی ساده، زیبا و قابل دسترس در اختیار شما قرار دهیم.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = PureWhite.copy(alpha = 0.9f),
                        )
                        Text(
                            text = "هر روز می‌توان چیز تازه‌ای یاد گرفت؛ کافی است کنجکاو باشی.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = NeonCrimson,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 28.dp, bottom = 12.dp),
            ) {
                Text(
                    text = "نسخه ${BuildConfig.VERSION_NAME} • کاملاً آفلاین",
                    style = MaterialTheme.typography.labelSmall,
                    color = SubtleGray,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Made with 💚 by ItzCyrus",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedGray,
                )
            }
        }
    }
}

@Composable
fun SourcesPolicyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        SubScreenTopBar(
            title = "منابع و اعتبارسنجی",
            subtitle = "شفافیت علمی و تاریخی در فکت‌لند",
            onBack = onBack,
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, DividerDark),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "استاندارد راستی‌آزمایی محتوا",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                        )
                        Text(
                            text = "در فکت‌لند میان واقعیت‌های علمی و تاریخی ثبت‌شده، فرضیه‌های در حال پژوهش، و افسانه‌های عامیانه تفاوت روشن گذاشته می‌شود تا خواننده با قطعیت کاذب گمراه نشود.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedGray,
                        )
                    }
                }
            }

            items(VerificationStatus.entries.size) { index ->
                val status = VerificationStatus.entries[index]
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, DividerDark),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = status.labelFa,
                            style = MaterialTheme.typography.titleSmall,
                            color = NeonCrimson,
                        )
                        Text(
                            text = status.descriptionFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.88f),
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, DividerDark),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "مراجع اصلی مورد استفاده",
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite,
                        )
                        Text(
                            text = "• فهرست میراث جهانی و ناملموس یونسکو (UNESCO)\n" +
                                "• دانشنامه ایرانیکا (Encyclopædia Iranica)\n" +
                                "• مؤسسه شرقی دانشگاه شیکاگو و موزه بریتانیا\n" +
                                "• سازمان فضایی ناسا (NASA) و آژانس فضایی اروپا (ESA)\n" +
                                "• اداره ملی اقیانوسی و جوی آمریکا (NOAA) و مؤسسه استاندارد NIST\n" +
                                "• دانشنامه بریتانیکا و نشریات معتبر علمی (Science, Nature, PNAS)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray,
                        )
                    }
                }
            }
        }
    }
}
