package com.example.data.seed

import com.example.data.db.FactEntity
import com.example.model.ContentType
import com.example.model.FactlandCategories
import com.example.model.VerificationStatus
import com.example.util.PersianTextNormalizer

internal fun buildFact(
    id: String,
    orderIndex: Int,
    categoryId: String,
    title: String,
    shortSummary: String,
    fullText: String,
    whyInteresting: String,
    additionalInfo: String,
    sourceName: String,
    sourceUrl: String,
    historicalPeriod: String,
    keywords: List<String>,
    relatedFactIds: List<String>,
    contentType: ContentType,
    verificationStatus: VerificationStatus,
    imageKey: String,
    isIranPick: Boolean = false,
    isFeaturedNew: Boolean = false,
): FactEntity {
    val categoryTitle = FactlandCategories.findById(categoryId)?.titleFa.orEmpty()
    val joinedKeywords = keywords.joinToString("، ")
    val searchBlob = PersianTextNormalizer.buildSearchBlob(
        title,
        shortSummary,
        fullText,
        categoryTitle,
        historicalPeriod,
        joinedKeywords,
        sourceName,
    )
    return FactEntity(
        id = id,
        title = title,
        shortSummary = shortSummary,
        fullText = fullText,
        whyInteresting = whyInteresting,
        additionalInfo = additionalInfo,
        categoryId = categoryId,
        imageKey = imageKey,
        sourceName = sourceName,
        sourceUrl = sourceUrl,
        historicalPeriod = historicalPeriod,
        keywords = joinedKeywords,
        relatedFactIds = relatedFactIds.joinToString(","),
        contentType = contentType.name,
        verificationStatus = verificationStatus.name,
        isIranPick = isIranPick,
        isFeaturedNew = isFeaturedNew,
        orderIndex = orderIndex,
        normalizedSearchBlob = searchBlob,
    )
}
