package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FormatLineSpacing
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.ContentPackEntity
import com.example.data.db.NoteWithFact
import com.example.data.preferences.UserSettings
import com.example.data.seed.ContentPackCatalog
import com.example.model.ContentPackPreview
import com.example.model.FactlandCategories
import com.example.model.FontScaleOption
import com.example.model.LineSpacingOption
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.SectionHeader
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
import com.example.ui.theme.VerifiedEmerald
import com.example.util.PersianTextNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PersonalNotesScreen(
    notes: List<NoteWithFact>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onOpenFact: (String) -> Unit,
    onSaveNote: (String, String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var editingNote by remember { mutableStateOf<NoteWithFact?>(null) }
    var editBuffer by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        SubScreenTopBar(
            title = "یادداشت‌های من",
            subtitle = "${PersianTextNormalizer.toPersianDigits(notes.size)} یادداشت شخصی ذخیره‌شده",
            onBack = onBackClick,
            backTestTag = "notes_back_button",
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("جست‌وجو در متن یادداشت‌ها و عنوان فکت‌ها...", color = MutedGray) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonCrimson) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "پاک کردن", tint = MutedGray)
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
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("notes_search_input"),
        )

        if (notes.isEmpty()) {
            EmptyStatePanel(
                icon = Icons.AutoMirrored.Rounded.NoteAdd,
                title = "هنوز یادداشتی ثبت نکرده‌اید",
                subtitle = "در صفحه مطالعه هر حقیقت می‌توانید در بخش «یادداشت من» نکات و برداشت‌های خود را یادداشت کنید.",
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(notes, key = { it.note.factId }) { entry ->
                    val catTitle = FactlandCategories.findById(entry.categoryId)?.titleFa ?: "فکت‌لند"
                    Card(
                        onClick = { onOpenFact(entry.note.factId) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                        border = BorderStroke(1.dp, DividerDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("note_item_${entry.note.factId}"),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = CrimsonSoftGlow,
                                ) {
                                    Text(
                                        text = catTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCrimson,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingNote = entry
                                            editBuffer = entry.note.noteText
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize(),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "ویرایش یادداشت",
                                            tint = PureWhite,
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteNote(entry.note.factId) },
                                        modifier = Modifier.minimumInteractiveComponentSize(),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "حذف یادداشت",
                                            tint = NeonCrimson,
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = entry.factTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = entry.note.noteText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite.copy(alpha = 0.88f),
                            )
                        }
                    }
                }
            }
        }
    }

    editingNote?.let { target ->
        AlertDialog(
            onDismissRequest = { editingNote = null },
            containerColor = ObsidianCard,
            titleContentColor = PureWhite,
            title = { Text("ویرایش یادداشت", style = MaterialTheme.typography.titleMedium) },
            text = {
                OutlinedTextField(
                    value = editBuffer,
                    onValueChange = { editBuffer = it },
                    minLines = 3,
                    maxLines = 7,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCrimson,
                        unfocusedBorderColor = DividerDark,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveNote(target.note.factId, editBuffer)
                        editingNote = null
                    }
                ) { Text("ذخیره", color = NeonCrimson) }
            },
            dismissButton = {
                TextButton(onClick = { editingNote = null }) {
                    Text("انصراف", color = PureWhite)
                }
            },
        )
    }
}

@Composable
fun ContentPacksScreen(
    packs: List<ContentPackEntity>,
    totalFactsCount: Int,
    onBackClick: () -> Unit,
    onOpenImportScreen: () -> Unit,
    onOpenCategory: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showTemplateDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 96.dp),
    ) {
        item {
            SubScreenTopBar(
                title = "کتابخانه بسته‌های محتوا",
                subtitle = "${PersianTextNormalizer.toPersianDigits(totalFactsCount)} حقیقت فعال و کاملاً آفلاین",
                onBack = onBackClick,
                backTestTag = "packs_back_button",
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DeepCrimson.copy(alpha = 0.22f)),
                border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.65f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "افزودن بسته محتوای جدید (JSON آفلاین)",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "فایل‌های بسته دانستنی را بدون نیاز به اینترنت و بدون آسیب به داده‌های قبلی وارد دانشنامه کنید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.85f),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenImportScreen,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("open_import_pack_button"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("وارد کردن بسته جدید")
                        }
                        OutlinedButton(
                            onClick = { showTemplateDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, DividerDark),
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Text("الگوی JSON", color = PureWhite)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(
                    title = "بسته‌های موضوعی نصب‌شده",
                    subtitle = "${PersianTextNormalizer.toPersianDigits(packs.size)} بسته آماده مطالعه",
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(packs, key = { it.id }) { pack ->
            Card(
                onClick = { onOpenCategory(pack.categoryId) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, DividerDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("pack_card_${pack.id}"),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Rounded.Inventory2,
                                contentDescription = null,
                                tint = NeonCrimson,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = pack.titleFa,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (pack.isBuiltIn) ObsidianElevated else CrimsonSoftGlow,
                            border = BorderStroke(1.dp, DividerDark),
                        ) {
                            Text(
                                text = if (pack.isBuiltIn) "پیش‌فرض" else "واردشده",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (pack.isBuiltIn) MutedGray else NeonCrimson,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = pack.descriptionFa,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGray,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${PersianTextNormalizer.toPersianDigits(pack.factCount)} فکت • نسخه ${PersianTextNormalizer.toPersianDigits(pack.packVersion)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.8f),
                        )
                        Text(
                            text = pack.sourceSummary,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }

    if (showTemplateDialog) {
        AlertDialog(
            onDismissRequest = { showTemplateDialog = false },
            containerColor = ObsidianCard,
            titleContentColor = PureWhite,
            title = { Text("ساختار استاندارد فایل JSON بسته") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = ContentPackCatalog.sampleJsonTemplate,
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.85f),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("FACTLAND Pack Template", ContentPackCatalog.sampleJsonTemplate))
                        Toast.makeText(context, "الگوی JSON در حافظه کپی شد", Toast.LENGTH_SHORT).show()
                        showTemplateDialog = false
                    }
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = NeonCrimson, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("کپی الگو", color = NeonCrimson)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTemplateDialog = false }) {
                    Text("بستن", color = PureWhite)
                }
            },
        )
    }
}

@Composable
fun ImportPackScreen(
    preview: ContentPackPreview?,
    importStatusMessage: String?,
    onPreviewRawJson: (String) -> Unit,
    onConfirmImport: () -> Unit,
    onClearPreview: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var rawJsonInput by remember { mutableStateOf("") }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                            it.readText()
                        }
                    }.getOrNull()
                }
                if (text != null) {
                    rawJsonInput = text
                    onPreviewRawJson(text)
                } else {
                    Toast.makeText(context, "خطا در خواندن فایل انتخاب‌شده", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 96.dp),
    ) {
        item {
            SubScreenTopBar(
                title = "وارد کردن بسته آفلاین",
                subtitle = "اعتبارسنجی ساختار JSON و پیش‌نمایش پیش از ثبت",
                onBack = {
                    onClearPreview()
                    onBackClick()
                },
                backTestTag = "import_pack_back",
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, DividerDark),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { filePicker.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("pick_json_file_button"),
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("انتخاب فایل JSON از حافظه گوشی")
                    }

                    HorizontalDivider(color = DividerDark)

                    Text(
                        text = "یا متن JSON بسته را مستقیماً وارد کنید:",
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite,
                    )
                    OutlinedTextField(
                        value = rawJsonInput,
                        onValueChange = { rawJsonInput = it },
                        minLines = 4,
                        maxLines = 8,
                        placeholder = { Text("{\n  \"packId\": \"...\",\n  \"facts\": [...]\n}", color = MutedGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCrimson,
                            unfocusedBorderColor = DividerDark,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("paste_json_input"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                rawJsonInput = ContentPackCatalog.sampleJsonTemplate
                                onPreviewRawJson(rawJsonInput)
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DividerDark),
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, tint = NeonCrimson, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("بارگذاری نمونه معتبر", color = PureWhite)
                        }
                        Button(
                            onClick = { onPreviewRawJson(rawJsonInput) },
                            enabled = rawJsonInput.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianElevated),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("validate_json_button"),
                        ) {
                            Text("بررسی و پیش‌نمایش", color = PureWhite)
                        }
                    }
                }
            }
        }

        if (importStatusMessage != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = VerifiedEmerald.copy(alpha = 0.14f)),
                    border = BorderStroke(1.dp, VerifiedEmerald),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = VerifiedEmerald)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(importStatusMessage, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                    }
                }
            }
        }

        preview?.let { p ->
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("pack_preview_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, if (p.errors.isEmpty()) NeonCrimson else HypothesisAmber),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = p.titleFa.ifBlank { "پیش‌نمایش بسته" },
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                        )
                        if (p.packId.isNotBlank()) {
                            Text(
                                text = "شناسه بسته: ${p.packId} • نسخه ${PersianTextNormalizer.toPersianDigits(p.packVersion)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedGray,
                            )
                        }
                        Text(
                            text = "تعداد فکت جدید آماده افزودن: ${PersianTextNormalizer.toPersianDigits(p.newFactsToAdd.size)} از ${PersianTextNormalizer.toPersianDigits(p.totalFactsInFile)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VerifiedEmerald,
                        )
                        if (p.duplicateIds.isNotEmpty()) {
                            Text(
                                text = "موارد تکراری نادیده‌گرفته‌شده (حذف نمی‌شوند): ${PersianTextNormalizer.toPersianDigits(p.duplicateIds.size)} مورد",
                                style = MaterialTheme.typography.bodySmall,
                                color = HypothesisAmber,
                            )
                        }
                        if (p.errors.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DeepCrimson.copy(alpha = 0.25f),
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = NeonCrimson, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("موارد نیازمند بررسی:", style = MaterialTheme.typography.labelLarge, color = NeonCrimson)
                                    }
                                    p.errors.forEach { err ->
                                        Text("• $err", style = MaterialTheme.typography.bodySmall, color = PureWhite)
                                    }
                                }
                            }
                        }
                        if (p.newFactsToAdd.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = onConfirmImport,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("confirm_import_pack_button"),
                            ) {
                                Text("تأیید و افزودن به دانشنامه", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReadingSettingsScreen(
    settings: UserSettings,
    onFontScaleChange: (FontScaleOption) -> Unit,
    onLineSpacingChange: (LineSpacingOption) -> Unit,
    onDistractionFreeToggle: (Boolean) -> Unit,
    onTtsRateChange: (Float) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 96.dp),
    ) {
        item {
            SubScreenTopBar(
                title = "تنظیمات مطالعه پیشرفته",
                subtitle = "فاصله خطوط، حالت مطالعه بدون مزاحمت و سرعت راوی صوتی",
                onBack = onBackClick,
                backTestTag = "reading_settings_back",
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, DividerDark),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.FormatSize, contentDescription = null, tint = NeonCrimson)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("اندازه متن مقالات", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FontScaleOption.entries.forEach { opt ->
                            val selected = settings.fontScaleOption == opt
                            FilterChip(
                                selected = selected,
                                onClick = { onFontScaleChange(opt) },
                                label = { Text(opt.labelFa) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCrimson,
                                    selectedLabelColor = PureWhite,
                                    containerColor = ObsidianElevated,
                                    labelColor = MutedGray,
                                ),
                            )
                        }
                    }

                    HorizontalDivider(color = DividerDark)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.FormatLineSpacing, contentDescription = null, tint = NeonCrimson)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("فاصله بین خطوط", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LineSpacingOption.entries.forEach { opt ->
                            val selected = settings.lineSpacingOption == opt
                            FilterChip(
                                selected = selected,
                                onClick = { onLineSpacingChange(opt) },
                                label = { Text(opt.labelFa) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("line_spacing_${opt.name}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCrimson,
                                    selectedLabelColor = PureWhite,
                                    containerColor = ObsidianElevated,
                                    labelColor = MutedGray,
                                ),
                            )
                        }
                    }

                    HorizontalDivider(color = DividerDark)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.VisibilityOff, contentDescription = null, tint = MutedGray)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("حالت مطالعه بدون مزاحمت", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                Text("تمرکز کامل روی متن با پنهان کردن عناصر جانبی", style = MaterialTheme.typography.bodySmall, color = MutedGray)
                            }
                        }
                        Switch(
                            checked = settings.distractionFreeReading,
                            onCheckedChange = onDistractionFreeToggle,
                            modifier = Modifier.testTag("distraction_free_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PureWhite,
                                checkedTrackColor = NeonCrimson,
                            ),
                        )
                    }

                    HorizontalDivider(color = DividerDark)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = NeonCrimson)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("سرعت پخش صوتی متن", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val rates = listOf(0.8f to "آرام", 1.0f to "عادی", 1.25f to "تند", 1.5f to "سریع")
                        rates.forEach { (rate, label) ->
                            val selected = kotlin.math.abs(settings.ttsSpeechRate - rate) < 0.08f
                            FilterChip(
                                selected = selected,
                                onClick = { onTtsRateChange(rate) },
                                label = { Text(label) },
                                modifier = Modifier.weight(1f),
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
    }
}
