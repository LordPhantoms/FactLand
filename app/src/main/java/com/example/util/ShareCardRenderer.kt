package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.db.FactEntity
import com.example.model.AtlasCountry
import com.example.model.FactlandCategories
import com.example.model.InfographicItem
import com.example.model.SpaceBody
import com.example.model.VerificationStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object ShareCardRenderer {

    private const val ATTRIBUTION_FOOTER = "FACTLAND | Made with 💚 by ItzCyrus"

    suspend fun shareFactAsCard(context: Context, fact: FactEntity): Boolean {
        val shareUri = renderPngAndGetUri(context, "factland_${fact.id}.png") {
            renderFactBitmap(context, fact)
        }
        return if (shareUri != null) {
            val categoryTitle = FactlandCategories.findById(fact.categoryId)?.titleFa ?: "فکت‌لند"
            val caption = "${fact.title}\n\n${fact.shortSummary}\n\nدسته‌بندی: $categoryTitle\n$ATTRIBUTION_FOOTER"
            launchImageShareIntent(context, shareUri, caption)
            true
        } else {
            shareFactAsText(context, fact)
            false
        }
    }

    fun shareFactAsText(context: Context, fact: FactEntity) {
        val categoryTitle = FactlandCategories.findById(fact.categoryId)?.titleFa ?: "فکت‌لند"
        val statusLabel = VerificationStatus.fromNameOrDefault(fact.verificationStatus).labelFa
        val text = buildString {
            appendLine("◆ FACTLAND | فکت‌لند")
            appendLine("دسته‌بندی: $categoryTitle ($statusLabel)")
            appendLine()
            appendLine(fact.title)
            appendLine()
            appendLine(fact.shortSummary)
            appendLine()
            appendLine("چرا این موضوع جالب است؟")
            appendLine(fact.whyInteresting)
            appendLine()
            appendLine("منبع: ${fact.sourceName}")
            append(ATTRIBUTION_FOOTER)
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(
            Intent.createChooser(intent, context.getString(R.string.share_chooser_title))
        )
    }

    suspend fun shareCountryAsCard(context: Context, country: AtlasCountry): Boolean {
        val shareUri = renderPngAndGetUri(context, "factland_atlas_${country.id}.png") {
            renderGenericCardBitmap(
                context = context,
                badge = "اطلس جهان • ${country.continentFa}",
                title = "${country.nameFa} (${country.nameEn})",
                body = "${country.historicalSummary}\n\nتمدن‌ها: ${country.civilizations.take(2).joinToString(" • ")}\nآثار شاخص: ${country.landmarks.take(2).joinToString(" • ")}",
                sourceText = country.sourceNote,
                bannerDrawableId = if (country.isIranHighlight) {
                    R.drawable.img_persia_heritage
                } else {
                    R.drawable.img_atlas_world
                },
            )
        }
        return if (shareUri != null) {
            val caption = "${country.nameFa} در اطلس فکت‌لند\nپایتخت: ${country.capitalFa}\n$ATTRIBUTION_FOOTER"
            launchImageShareIntent(context, shareUri, caption)
            true
        } else {
            false
        }
    }

    suspend fun shareSpaceBodyAsCard(context: Context, body: SpaceBody): Boolean {
        val shareUri = renderPngAndGetUri(context, "factland_space_${body.id}.png") {
            renderGenericCardBitmap(
                context = context,
                badge = "کاوش در فضا • ${body.kind.labelFa}",
                title = "${body.nameFa} (${body.nameEn})",
                body = "${body.scientificDescription}\n\n${body.distanceApproxFa}\n${body.sizeAndSpecsFa}",
                sourceText = "منبع: ${body.sourceName}",
                bannerDrawableId = R.drawable.img_cosmos_banner,
            )
        }
        return if (shareUri != null) {
            val caption = "${body.nameFa} | کاوش در فضا\n${body.sizeAndSpecsFa}\n$ATTRIBUTION_FOOTER"
            launchImageShareIntent(context, shareUri, caption)
            true
        } else {
            false
        }
    }

    suspend fun shareInfographicAsCard(context: Context, item: InfographicItem): Boolean {
        val categoryTitle = FactlandCategories.findById(item.categoryId)?.titleFa ?: "فکت تصویری"
        val bannerKey = FactlandCategories.findById(item.categoryId)?.bannerKey ?: "science"
        val shareUri = renderPngAndGetUri(context, "factland_info_${item.id}.png") {
            renderGenericCardBitmap(
                context = context,
                badge = "فکت تصویری • $categoryTitle",
                title = item.titleFa,
                body = "${item.subtitleFa}\n\n${item.keyTakeaways.joinToString("\n• ", prefix = "• ")}",
                sourceText = "منبع: ${item.sourceName}",
                bannerDrawableId = FactlandCategories.bannerDrawableForKey(bannerKey),
            )
        }
        return if (shareUri != null) {
            val caption = "${item.titleFa}\n${item.subtitleFa}\n$ATTRIBUTION_FOOTER"
            launchImageShareIntent(context, shareUri, caption)
            true
        } else {
            false
        }
    }

    private suspend fun renderPngAndGetUri(
        context: Context,
        fileName: String,
        bitmapBuilder: () -> Bitmap,
    ) = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = bitmapBuilder()
            val cacheFolder = File(context.cacheDir, "shared_cards").apply { mkdirs() }
            val outFile = File(cacheFolder, fileName)
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
            }
            bitmap.recycle()
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile,
            )
        }.getOrNull()
    }

    private fun launchImageShareIntent(
        context: Context,
        shareUri: android.net.Uri,
        caption: String,
    ) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, shareUri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(intent, context.getString(R.string.share_chooser_title))
        )
    }

    private fun renderFactBitmap(context: Context, fact: FactEntity): Bitmap {
        val categoryTitle = FactlandCategories.findById(fact.categoryId)?.titleFa ?: "دانستنی"
        val bannerDrawableId = FactlandCategories.bannerDrawableForFact(fact.imageKey, fact.categoryId)
        return renderGenericCardBitmap(
            context = context,
            badge = categoryTitle,
            title = fact.title,
            body = fact.shortSummary,
            sourceText = "منبع: ${fact.sourceName}",
            bannerDrawableId = bannerDrawableId,
        )
    }

    private fun renderGenericCardBitmap(
        context: Context,
        badge: String,
        title: String,
        body: String,
        sourceText: String,
        bannerDrawableId: Int,
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val vazirTypeface = ResourcesCompat.getFont(context, R.font.vazirmatn) ?: Typeface.DEFAULT
        val outfitTypeface = ResourcesCompat.getFont(context, R.font.outfit) ?: Typeface.DEFAULT_BOLD

        canvas.drawColor(0xFF090909.toInt())

        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), 520f,
                intArrayOf(0x33FF2638, 0x108B101B, 0x00090909),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), 600f, glowPaint)

        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = 0xFF292929.toInt()
        }
        canvas.drawRoundRect(RectF(36f, 36f, width - 36f, height - 36f), 40f, 40f, framePaint)

        val emblemRes = BitmapFactory.decodeResource(context.resources, R.drawable.ic_factland_emblem)
        if (emblemRes != null) {
            val emblemRect = RectF(width - 148f, 76f, width - 76f, 148f)
            canvas.save()
            val clipPath = android.graphics.Path().apply {
                addRoundRect(emblemRect, 18f, 18f, android.graphics.Path.Direction.CW)
            }
            canvas.clipPath(clipPath)
            canvas.drawBitmap(emblemRes, null, emblemRect, Paint(Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
            emblemRes.recycle()
        }

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = outfitTypeface
            textSize = 38f
            color = 0xFFF5F5F5.toInt()
            letterSpacing = 0.14f
        }
        canvas.drawText("FACTLAND", 84f, 122f, brandPaint)

        val faBrandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = vazirTypeface
            textSize = 26f
            color = 0xFFFF2638.toInt()
        }
        canvas.drawText("فکت‌لند • دانشنامه شگفتی‌ها", 84f, 160f, faBrandPaint)

        val bannerBitmap = BitmapFactory.decodeResource(context.resources, bannerDrawableId)
        val bannerTop = 200f
        val bannerBottom = 540f
        val bannerRect = RectF(76f, bannerTop, width - 76f, bannerBottom)
        if (bannerBitmap != null) {
            canvas.save()
            val path = android.graphics.Path().apply {
                addRoundRect(bannerRect, 28f, 28f, android.graphics.Path.Direction.CW)
            }
            canvas.clipPath(path)
            val srcRect = Rect(0, 0, bannerBitmap.width, bannerBitmap.height)
            canvas.drawBitmap(bannerBitmap, srcRect, bannerRect, Paint(Paint.FILTER_BITMAP_FLAG))
            val scrimPaint = Paint().apply {
                shader = LinearGradient(
                    0f, bannerTop, 0f, bannerBottom,
                    0x10090909, 0xCC151515.toInt(), Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(bannerRect, scrimPaint)
            canvas.restore()
            bannerBitmap.recycle()
        }
        canvas.drawRoundRect(bannerRect, 28f, 28f, framePaint)

        val badgeTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = vazirTypeface
            textSize = 27f
            color = 0xFFFFFFFF.toInt()
        }
        val badgeWidth = (badgeTextPaint.measureText(badge) + 56f).coerceAtMost(width - 152f)
        val badgeRect = RectF(width - 76f - badgeWidth, 574f, width - 76f, 634f)
        val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF8B101B.toInt() }
        canvas.drawRoundRect(badgeRect, 30f, 30f, badgeBgPaint)
        val badgeStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = 0xFFFF2638.toInt()
        }
        canvas.drawRoundRect(badgeRect, 30f, 30f, badgeStroke)
        canvas.drawText(badge, badgeRect.left + 28f, badgeRect.top + 40f, badgeTextPaint)

        val textWidth = width - 160
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(vazirTypeface, Typeface.BOLD)
            textSize = 44f
            color = 0xFFF5F5F5.toInt()
        }
        val titleLayout = StaticLayout.Builder
            .obtain(title, 0, title.length, titlePaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(10f, 1.0f)
            .setMaxLines(3)
            .build()

        canvas.save()
        canvas.translate(80f, 668f)
        titleLayout.draw(canvas)
        canvas.restore()

        val summaryTop = 668f + titleLayout.height + 32f
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFF2638.toInt()
            strokeWidth = 5f
        }
        canvas.drawLine(width - 180f, summaryTop - 16f, width - 80f, summaryTop - 16f, accentPaint)

        val summaryPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = vazirTypeface
            textSize = 31f
            color = 0xFFD0D0D0.toInt()
        }
        val summaryLayout = StaticLayout.Builder
            .obtain(body, 0, body.length, summaryPaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(12f, 1.0f)
            .setMaxLines(8)
            .build()

        canvas.save()
        canvas.translate(80f, summaryTop + 8f)
        summaryLayout.draw(canvas)
        canvas.restore()

        val dividerPaint = Paint().apply {
            color = 0xFF292929.toInt()
            strokeWidth = 2f
        }
        canvas.drawLine(76f, height - 150f, width - 76f, height - 150f, dividerPaint)

        val sourcePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = vazirTypeface
            textSize = 22f
            color = 0xFF999999.toInt()
        }
        canvas.drawText(sourceText.take(62), 80f, height - 108f, sourcePaint)

        val footerBrandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = outfitTypeface
            textSize = 25f
            color = 0xFFFF2638.toInt()
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(ATTRIBUTION_FOOTER, width - 80f, height - 68f, footerBrandPaint)

        return bitmap
    }
}
