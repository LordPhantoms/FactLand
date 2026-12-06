package com.example.util

import com.example.data.db.ContentPackEntity
import com.example.data.db.FactEntity
import com.example.model.ContentPackPreview
import com.example.model.ContentType
import com.example.model.FactlandCategories
import com.example.model.VerificationStatus
import org.json.JSONArray
import org.json.JSONObject

object ContentPackImporter {

    fun parseAndValidate(
        rawJson: String,
        existingFactIds: Set<String>,
        startOrderIndex: Int,
    ): ContentPackPreview {
        val errors = mutableListOf<String>()
        if (rawJson.isBlank()) {
            return ContentPackPreview(
                packId = "",
                titleFa = "",
                descriptionFa = "",
                packVersion = 1,
                defaultCategoryId = FactlandCategories.WORLD_HISTORY,
                sourceSummary = "",
                totalFactsInFile = 0,
                newFactsToAdd = emptyList(),
                duplicateIds = emptyList(),
                errors = listOf("فایل انتخاب‌شده خالی است."),
            )
        }

        val root = try {
            JSONObject(rawJson)
        } catch (e: Exception) {
            return ContentPackPreview(
                packId = "",
                titleFa = "",
                descriptionFa = "",
                packVersion = 1,
                defaultCategoryId = FactlandCategories.WORLD_HISTORY,
                sourceSummary = "",
                totalFactsInFile = 0,
                newFactsToAdd = emptyList(),
                duplicateIds = emptyList(),
                errors = listOf("ساختار JSON معتبر نیست: ${e.localizedMessage ?: "خطای خواندن"}"),
            )
        }

        val packId = root.optString("packId", "").trim()
        val titleFa = root.optString("titleFa", "").trim()
        val descriptionFa = root.optString("descriptionFa", "").trim()
        val packVersion = root.optInt("packVersion", 1)
        val defaultCategoryId = root.optString("defaultCategoryId", FactlandCategories.WORLD_HISTORY).trim()
        val sourceSummary = root.optString("sourceSummary", "منبع محلی واردشده").trim()

        if (packId.isEmpty()) errors.add("فیلد packId در فایل بسته وجود ندارد.")
        if (titleFa.isEmpty()) errors.add("عنوان فارسی بسته (titleFa) خالی است.")
        if (packVersion < 1) errors.add("نسخه بسته (packVersion) معتبر نیست.")
        if (FactlandCategories.findById(defaultCategoryId) == null) {
            errors.add("دسته‌بندی پیش‌فرض ($defaultCategoryId) در فکت‌لند تعریف نشده است.")
        }

        val factsArray = root.optJSONArray("facts")
        if (factsArray == null || factsArray.length() == 0) {
            errors.add("آرایه facts وجود ندارد یا هیچ فکتی در فایل نیست.")
            return ContentPackPreview(
                packId = packId,
                titleFa = titleFa,
                descriptionFa = descriptionFa,
                packVersion = packVersion,
                defaultCategoryId = defaultCategoryId,
                sourceSummary = sourceSummary,
                totalFactsInFile = 0,
                newFactsToAdd = emptyList(),
                duplicateIds = emptyList(),
                errors = errors,
            )
        }

        val validNewFacts = mutableListOf<FactEntity>()
        val duplicateIds = mutableListOf<String>()
        val seenIdsInPack = mutableSetOf<String>()
        var nextOrder = startOrderIndex + 1

        for (i in 0 until factsArray.length()) {
            val item = factsArray.optJSONObject(i)
            if (item == null) {
                errors.add("ردیف ${i + 1}: ساختار JSON معتبر نیست.")
                continue
            }

            val id = item.optString("id", "").trim()
            val title = item.optString("title", "").trim()
            val shortSummary = item.optString("shortSummary", "").trim()
            val fullText = item.optString("fullText", "").trim()
            val whyInteresting = item.optString("whyInteresting", "").trim()
            val additionalInfo = item.optString("additionalInfo", "").trim()
            val categoryId = item.optString("categoryId", defaultCategoryId).trim()
                .ifEmpty { defaultCategoryId }
            val sourceName = item.optString("sourceName", sourceSummary).trim()
                .ifEmpty { sourceSummary }
            val sourceUrl = item.optString("sourceUrl", "").trim()
            val historicalPeriod = item.optString("historicalPeriod", "نامشخص").trim()
                .ifEmpty { "دوران تاریخی" }

            if (id.isEmpty() || title.isEmpty() || shortSummary.isEmpty() || fullText.isEmpty()) {
                errors.add("ردیف ${i + 1}: شناسه، عنوان، خلاصه یا متن کامل فکت ناقص است.")
                continue
            }
            if (FactlandCategories.findById(categoryId) == null) {
                errors.add("ردیف ${i + 1} ($id): دسته‌بندی '$categoryId' نامعتبر است.")
                continue
            }
            if (id in existingFactIds || !seenIdsInPack.add(id)) {
                duplicateIds.add(id)
                continue
            }

            val keywordsList = extractStringList(item.opt("keywords"))
            val relatedList = extractStringList(item.opt("relatedFactIds"))
            val categoryInfo = FactlandCategories.findById(categoryId)!!
            val imageKey = item.optString("imageKey", categoryInfo.bannerKey).trim()
                .ifEmpty { categoryInfo.bannerKey }
            val contentType = ContentType.fromNameOrDefault(
                item.optString("contentType", ContentType.SCIENTIFIC.name)
            )
            val verificationStatus = VerificationStatus.fromNameOrDefault(
                item.optString("verificationStatus", VerificationStatus.CONFIRMED_FACT.name)
            )
            val isIranPick = item.optBoolean("isIranPick", categoryInfo.isIranFocused)
            val isFeaturedNew = item.optBoolean("isFeaturedNew", true)

            val joinedKeywords = keywordsList.joinToString("، ")
            val searchBlob = PersianTextNormalizer.buildSearchBlob(
                title,
                shortSummary,
                fullText,
                categoryInfo.titleFa,
                historicalPeriod,
                joinedKeywords,
                sourceName,
            )

            validNewFacts.add(
                FactEntity(
                    id = id,
                    title = title,
                    shortSummary = shortSummary,
                    fullText = fullText,
                    whyInteresting = whyInteresting.ifEmpty { shortSummary },
                    additionalInfo = additionalInfo,
                    categoryId = categoryId,
                    imageKey = imageKey,
                    sourceName = sourceName,
                    sourceUrl = sourceUrl,
                    historicalPeriod = historicalPeriod,
                    keywords = joinedKeywords,
                    relatedFactIds = relatedList.joinToString(","),
                    contentType = contentType.name,
                    verificationStatus = verificationStatus.name,
                    isIranPick = isIranPick,
                    isFeaturedNew = isFeaturedNew,
                    orderIndex = nextOrder++,
                    normalizedSearchBlob = searchBlob,
                    packId = packId.ifEmpty { "custom_pack" },
                )
            )
        }

        return ContentPackPreview(
            packId = packId,
            titleFa = titleFa,
            descriptionFa = descriptionFa.ifEmpty { "بسته محتوای آفلاین واردشده توسط کاربر" },
            packVersion = packVersion,
            defaultCategoryId = defaultCategoryId,
            sourceSummary = sourceSummary,
            totalFactsInFile = factsArray.length(),
            newFactsToAdd = validNewFacts,
            duplicateIds = duplicateIds,
            errors = errors,
        )
    }

    fun buildPackEntity(preview: ContentPackPreview): ContentPackEntity = ContentPackEntity(
        id = preview.packId,
        titleFa = preview.titleFa,
        descriptionFa = preview.descriptionFa,
        packVersion = preview.packVersion,
        categoryId = preview.defaultCategoryId,
        factCount = preview.newFactsToAdd.size,
        sourceSummary = preview.sourceSummary,
        isBuiltIn = false,
        installedAt = System.currentTimeMillis(),
    )

    private fun extractStringList(raw: Any?): List<String> {
        return when (raw) {
            is JSONArray -> (0 until raw.length())
                .mapNotNull { idx -> raw.optString(idx, "").trim().takeIf { it.isNotEmpty() } }
            is String -> raw.split("،", ",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            else -> emptyList()
        }
    }
}
