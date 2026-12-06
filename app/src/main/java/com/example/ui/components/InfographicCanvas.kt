package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.model.InfographicType
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.DividerDark
import com.example.ui.theme.HistoricalSky
import com.example.ui.theme.HypothesisAmber
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VazirmatnFontFamily
import com.example.ui.theme.VerifiedEmerald

@Composable
fun InfographicVectorBoard(
    type: InfographicType,
    modifier: Modifier = Modifier,
    compactMode: Boolean = false,
) {
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontSize = if (compactMode) 9.sp else 11.sp,
        fontWeight = FontWeight.Medium,
        color = PureWhite,
    )
    val subStyle = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontSize = if (compactMode) 8.sp else 9.5.sp,
        color = MutedGray,
    )

    Canvas(
        modifier = modifier.background(ObsidianCard)
    ) {
        // Subtle background grid
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF141013), ObsidianBlack, Color(0xFF121216))
            )
        )
        for (i in 1..4) {
            drawLine(
                color = DividerDark.copy(alpha = 0.45f),
                start = Offset(0f, h * (i / 5f)),
                end = Offset(w, h * (i / 5f)),
                strokeWidth = 1f,
            )
        }

        when (type) {
            InfographicType.PLANET_SCALE -> drawPlanetScale(textMeasurer, labelStyle, subStyle)
            InfographicType.ANIMAL_SCALE -> drawHorizontalComparisonBars(
                textMeasurer = textMeasurer,
                labelStyle = labelStyle,
                subStyle = subStyle,
                rows = listOf(
                    Triple("نهنگ آبی", "۳۰ متر", 0.94f),
                    Triple("کوسه‌نهنگ", "۱۲ متر", 0.56f),
                    Triple("هشت‌پای اقیانوسی", "۴ متر", 0.34f),
                    Triple("عروس دریایی نامیرا", "۴٫۵ میلی‌متر", 0.14f),
                    Triple("خرس آبی (تاردیگراد)", "۰٫۵ میلی‌متر", 0.08f),
                ),
                barColor = NeonCrimson,
            )
            InfographicType.HUMAN_BODY_ENERGY -> drawHumanBodyEnergy(textMeasurer, labelStyle, subStyle)
            InfographicType.QANAT_CYCLE -> drawQanatDiagram(textMeasurer, labelStyle, subStyle)
            InfographicType.IRAN_DYNASTIES -> drawTimelineCards(
                textMeasurer = textMeasurer,
                labelStyle = labelStyle,
                subStyle = subStyle,
                nodes = listOf(
                    "۳۲۰۰ ق.م" to "شهر سوخته و عیلام",
                    "۵۵۰ ق.م" to "هخامنشیان (تخت جمشید)",
                    "۲۴۷ ق.م" to "اشکانیان (نسا و جاده ابریشم)",
                    "۲۲۴ م" to "ساسانیان (جندی‌شاپور)",
                    "سده ۴ ق" to "عصر زرین علم ایرانی",
                ),
            )
            InfographicType.PERSEPOLIS_GARDEN -> drawPersianGardenDiagram(textMeasurer, labelStyle, subStyle)
            InfographicType.STAR_LIFECYCLE -> drawStarLifecycle(textMeasurer, labelStyle, subStyle)
            InfographicType.ANCIENT_CIVILIZATIONS -> drawHorizontalComparisonBars(
                textMeasurer = textMeasurer,
                labelStyle = labelStyle,
                subStyle = subStyle,
                rows = listOf(
                    Triple("ایران (عیلام تا هخامنشی)", "شهرسازی، قنات، راه شاهی", 0.95f),
                    Triple("میان‌رودان (سومر و بابل)", "خط میخی و قوانین", 0.86f),
                    Triple("مصر باستان", "هیروگلیف و اهرام", 0.82f),
                    Triple("دره سند", "فاضلاب شهری هاراپا", 0.72f),
                    Triple("چین باستان", "کاغذ و ابریشم", 0.78f),
                ),
                barColor = HistoricalSky,
            )
            InfographicType.KNOWLEDGE_INVENTIONS -> drawTimelineCards(
                textMeasurer = textMeasurer,
                labelStyle = labelStyle,
                subStyle = subStyle,
                nodes = listOf(
                    "۱۰۰۰ م" to "ابوریحان بیرونی: محاسبه شعاع زمین",
                    "۱۰۲۱ م" to "ابن هیثم: کتاب المناظر و روش تجربی",
                    "۱۰۲۵ م" to "ابن‌سینا: قانون در طب",
                    "۱۴۵۰ م" to "چاپ متحرک و گسترش کتاب",
                    "۱۹۳۲ م" to "تولد ستاره‌شناسی رادیویی",
                ),
            )
            InfographicType.IRAN_NATURE_WONDERS -> drawHorizontalComparisonBars(
                textMeasurer = textMeasurer,
                labelStyle = labelStyle,
                subStyle = subStyle,
                rows = listOf(
                    Triple("گندم‌بریان لوت", "گرم‌ترین نقطه سطحی (+۷۰°C)", 0.96f),
                    Triple("قله دماوند", "بلندترین آتشفشان آسیا (۵۶۱۰m)", 0.82f),
                    Triple("جنگل هیرکانی", "بازمانده میلیون‌ساله زمین", 0.70f),
                    Triple("گنبدهای نمکی زاگرس", "معدن و ساختار یخچال نمکی", 0.58f),
                    Triple("کویر مرنجاب و کلوت‌ها", "فرسایش بادی کم‌نظیر", 0.50f),
                ),
                barColor = VerifiedEmerald,
            )
        }
    }
}

private fun DrawScope.drawPlanetScale(
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
    subStyle: TextStyle,
) {
    val w = size.width
    val h = size.height
    val planets = listOf(
        Triple("مشتری", 0.145f, Color(0xFFD8A878)),
        Triple("زحل", 0.120f, Color(0xFFE3C68F)),
        Triple("اورانوس", 0.072f, Color(0xFF6CD4E0)),
        Triple("نپتون", 0.068f, Color(0xFF3366FF)),
        Triple("زمین", 0.040f, Color(0xFF2B7DE9)),
        Triple("زهره", 0.038f, Color(0xFFE6A15C)),
        Triple("مریخ", 0.028f, Color(0xFFD94A38)),
        Triple("عطارد", 0.020f, Color(0xFF9E9E9E)),
    )
    val startX = w * 0.12f
    val endX = w * 0.90f
    val step = (endX - startX) / (planets.size - 1)
    val cy = h * 0.45f

    planets.forEachIndexed { idx, (name, radiusFactor, color) ->
        val cx = startX + idx * step
        val r = h * radiusFactor
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.65f), color, Color.Black.copy(alpha = 0.55f)),
                center = Offset(cx - r * 0.3f, cy - r * 0.3f),
                radius = r * 1.5f,
            ),
            radius = r,
            center = Offset(cx, cy),
        )
        if (name == "زحل") {
            drawOval(
                color = Color(0xFFFFE5B4).copy(alpha = 0.7f),
                topLeft = Offset(cx - r * 1.5f, cy - r * 0.32f),
                size = Size(r * 3.0f, r * 0.64f),
                style = Stroke(width = 2.5f),
            )
        }
        val measured = textMeasurer.measure(name, if (idx % 2 == 0) labelStyle else subStyle)
        val labelY = if (idx % 2 == 0) cy + r + 10f else cy - r - measured.size.height - 10f
        drawText(
            textLayoutResult = measured,
            topLeft = Offset((cx - measured.size.width / 2f).coerceIn(6f, w - measured.size.width - 6f), labelY.coerceIn(6f, h - measured.size.height - 6f)),
        )
    }
}

private fun DrawScope.drawHorizontalComparisonBars(
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
    subStyle: TextStyle,
    rows: List<Triple<String, String, Float>>,
    barColor: Color,
) {
    val w = size.width
    val h = size.height
    val rowHeight = (h - 24f) / rows.size
    val padX = w * 0.06f
    val maxBarWidth = w - padX * 2f

    rows.forEachIndexed { idx, (title, valueText, ratio) ->
        val top = 12f + idx * rowHeight
        val titleResult = textMeasurer.measure(title, labelStyle)
        val valResult = textMeasurer.measure(valueText, subStyle)

        drawText(
            textLayoutResult = titleResult,
            topLeft = Offset((w - padX - titleResult.size.width).coerceAtLeast(padX), top),
        )
        drawText(
            textLayoutResult = valResult,
            topLeft = Offset(padX, top + 2f),
        )

        val barTop = top + titleResult.size.height + 6f
        val barH = (rowHeight * 0.28f).coerceIn(8f, 16f)
        drawRoundRect(
            color = DividerDark,
            topLeft = Offset(padX, barTop),
            size = Size(maxBarWidth, barH),
            cornerRadius = CornerRadius(8f, 8f),
        )
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(DeepCrimson, barColor)),
            topLeft = Offset(w - padX - maxBarWidth * ratio, barTop),
            size = Size(maxBarWidth * ratio, barH),
            cornerRadius = CornerRadius(8f, 8f),
        )
    }
}

private fun DrawScope.drawHumanBodyEnergy(
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
    subStyle: TextStyle,
) {
    val w = size.width
    val h = size.height
    val cards = listOf(
        Triple("مغز انسان", "۲۰٪ انرژی کل با ۲٪ وزن بدن", NeonCrimson),
        Triple("قلب", "۱۰۰٬۰۰۰ تپش در هر شبانه‌روز", HypothesisAmber),
        Triple("قرنیه چشم", "بدون رگ خونی؛ اکسیژن مستقیم از هوا", VerifiedEmerald),
        Triple("پاک‌سازی در خواب", "شست‌وشوی پسماند عصبی در خواب عمیق", HistoricalSky),
    )
    val cols = 2
    val cellW = (w - 36f) / cols
    val cellH = (h - 36f) / 2
    cards.forEachIndexed { idx, (title, desc, accent) ->
        val col = idx % cols
        val row = idx / cols
        val left = 12f + col * (cellW + 12f)
        val top = 12f + row * (cellH + 12f)
        drawRoundRect(
            color = Color(0xFF18181D),
            topLeft = Offset(left, top),
            size = Size(cellW, cellH),
            cornerRadius = CornerRadius(14f, 14f),
        )
        drawRoundRect(
            color = accent.copy(alpha = 0.5f),
            topLeft = Offset(left, top),
            size = Size(cellW, cellH),
            cornerRadius = CornerRadius(14f, 14f),
            style = Stroke(width = 1.6f),
        )
        drawCircle(
            color = accent,
            radius = 6f,
            center = Offset(left + cellW - 18f, top + 20f),
        )
        val tRes = textMeasurer.measure(title, labelStyle)
        drawText(
            textLayoutResult = tRes,
            topLeft = Offset((left + cellW - 30f - tRes.size.width).coerceAtLeast(left + 8f), top + 11f),
        )
        val dRes = textMeasurer.measure(
            text = desc,
            style = subStyle,
            constraints = androidx.compose.ui.unit.Constraints(maxWidth = (cellW - 20f).toInt().coerceAtLeast(40)),
        )
        drawText(
            textLayoutResult = dRes,
            topLeft = Offset((left + cellW - 12f - dRes.size.width).coerceAtLeast(left + 8f), top + 38f),
        )
    }
}

private fun DrawScope.drawQanatDiagram(
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
    subStyle: TextStyle,
) {
    val w = size.width
    val h = size.height

    // Mountain & desert slope
    val mountain = Path().apply {
        moveTo(w * 0.96f, h * 0.85f)
        lineTo(w * 0.96f, h * 0.22f)
        lineTo(w * 0.72f, h * 0.25f)
        lineTo(w * 0.45f, h * 0.48f)
        lineTo(w * 0.05f, h * 0.62f)
        lineTo(w * 0.05f, h * 0.85f)
        close()
    }
    drawPath(mountain, color = Color(0xFF1D1917))
    drawPath(mountain, color = Color(0xFF44362E), style = Stroke(width = 2f))

    // Aquifer pocket in mountain
    drawCircle(
        color = HistoricalSky.copy(alpha = 0.28f),
        radius = h * 0.14f,
        center = Offset(w * 0.82f, h * 0.66f),
    )

    // Mother well + vertical maintenance shafts
    val shaftsX = listOf(0.82f, 0.66f, 0.50f, 0.34f)
    val surfaceY = listOf(0.24f, 0.31f, 0.44f, 0.52f)
    val tunnelStart = Offset(w * 0.82f, h * 0.68f)
    val tunnelEnd = Offset(w * 0.16f, h * 0.63f)

    shaftsX.forEachIndexed { idx, xRatio ->
        val sx = w * xRatio
        val syTop = h * surfaceY[idx]
        val t = (0.82f - xRatio) / (0.82f - 0.16f)
        val syBot = tunnelStart.y + (tunnelEnd.y - tunnelStart.y) * t
        drawLine(
            color = if (idx == 0) NeonCrimson else MutedGray,
            start = Offset(sx, syTop),
            end = Offset(sx, syBot),
            strokeWidth = if (idx == 0) 4f else 2.2f,
        )
    }

    // Underground water tunnel (Qanat gallery)
    drawLine(
        color = HistoricalSky,
        start = tunnelStart,
        end = tunnelEnd,
        strokeWidth = 6f,
    )
    drawCircle(color = HistoricalSky, radius = 9f, center = tunnelEnd)

    val labels = listOf(
        Triple("مادرچاه (آب زیرزمینی)", Offset(w * 0.62f, h * 0.10f), labelStyle),
        Triple("میله‌های تهویه", Offset(w * 0.38f, h * 0.26f), subStyle),
        Triple("مظهر قنات و آبیاری کویر", Offset(w * 0.04f, h * 0.46f), labelStyle),
        Triple("شیب طبیعی ۱ تا ۲ در هزار (بدون پمپ)", Offset(w * 0.28f, h * 0.76f), subStyle),
    )
    labels.forEach { (txt, pos, style) ->
        val res = textMeasurer.measure(txt, style)
        drawText(
            res,
            topLeft = Offset(pos.x.coerceIn(6f, w - res.size.width - 6f), pos.y.coerceIn(4f, h - res.size.height - 4f)),
        )
    }
}

private fun DrawScope.drawTimelineCards(
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
    subStyle: TextStyle,
    nodes: List<Pair<String, String>>,
) {
    val w = size.width
    val h = size.height
    val lineX = w * 0.84f
    val stepY = (h - 24f) / nodes.size

    drawLine(
        color = NeonCrimson.copy(alpha = 0.65f),
        start = Offset(lineX, 18f),
        end = Offset(lineX, h - 18f),
        strokeWidth = 3f,
    )

    nodes.forEachIndexed { idx, (era, title) ->
        val cy = 22f + idx * stepY + stepY * 0.3f
        drawCircle(color = NeonCrimson, radius = 6.5f, center = Offset(lineX, cy))
        drawCircle(color = ObsidianBlack, radius = 2.5f, center = Offset(lineX, cy))

        val eraRes = textMeasurer.measure(era, labelStyle.copy(color = NeonCrimson))
        val titleRes = textMeasurer.measure(
            text = title,
            style = subStyle.copy(color = PureWhite),
            constraints = androidx.compose.ui.unit.Constraints(maxWidth = (lineX - 28f).toInt().coerceAtLeast(60)),
        )
        drawText(
            eraRes,
            topLeft = Offset((lineX + 10f).coerceAtMost(w - eraRes.size.width - 4f), cy - eraRes.size.height / 2f),
        )
        drawText(
            titleRes,
            topLeft = Offset((lineX - 16f - titleRes.size.width).coerceAtLeast(8f), cy - titleRes.size.height / 2f),
        )
    }
}

private fun DrawScope.drawPersianGardenDiagram(
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
    subStyle: TextStyle,
) {
    val w = size.width
    val h = size.height
    val boxSize = minOf(w * 0.62f, h * 0.78f)
    val left = (w - boxSize) / 2f
    val top = (h - boxSize) / 2f

    // 4 quadrants of Chaharbagh
    val quadSize = (boxSize - 18f) / 2f
    val quadColors = Color(0xFF14281D)
    listOf(
        Offset(left, top),
        Offset(left + quadSize + 18f, top),
        Offset(left, top + quadSize + 18f),
        Offset(left + quadSize + 18f, top + quadSize + 18f),
    ).forEach { pos ->
        drawRoundRect(
            color = quadColors,
            topLeft = pos,
            size = Size(quadSize, quadSize),
            cornerRadius = CornerRadius(10f, 10f),
        )
        drawRoundRect(
            color = VerifiedEmerald.copy(alpha = 0.4f),
            topLeft = pos,
            size = Size(quadSize, quadSize),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(width = 1.5f),
        )
    }

    // Water channels (axes)
    drawLine(
        color = HistoricalSky,
        start = Offset(w / 2f, top),
        end = Offset(w / 2f, top + boxSize),
        strokeWidth = 7f,
    )
    drawLine(
        color = HistoricalSky,
        start = Offset(left, h / 2f),
        end = Offset(left + boxSize, h / 2f),
        strokeWidth = 7f,
    )

    // Central pavilion (Kushk)
    drawCircle(color = DeepCrimson, radius = 20f, center = Offset(w / 2f, h / 2f))
    drawCircle(color = NeonCrimson, radius = 20f, center = Offset(w / 2f, h / 2f), style = Stroke(width = 2.5f))

    val centerLabel = textMeasurer.measure("کوشک و آب‌نما", labelStyle)
    drawText(centerLabel, topLeft = Offset(w / 2f - centerLabel.size.width / 2f, 6f))
    val sideLabel = textMeasurer.measure("تقارن چهارباغ ایرانی", subStyle)
    drawText(sideLabel, topLeft = Offset(w / 2f - sideLabel.size.width / 2f, h - sideLabel.size.height - 6f))
}

private fun DrawScope.drawStarLifecycle(
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
    subStyle: TextStyle,
) {
    val w = size.width
    val h = size.height
    val nebula = Offset(w * 0.86f, h * 0.50f)
    val midTop = Offset(w * 0.54f, h * 0.28f)
    val midBot = Offset(w * 0.54f, h * 0.72f)
    val endTop = Offset(w * 0.18f, h * 0.28f)
    val endBot = Offset(w * 0.18f, h * 0.72f)

    drawLine(DividerDark, nebula, midTop, strokeWidth = 3f)
    drawLine(DividerDark, nebula, midBot, strokeWidth = 3f)
    drawLine(NeonCrimson.copy(alpha = 0.7f), midTop, endTop, strokeWidth = 3f)
    drawLine(HistoricalSky.copy(alpha = 0.7f), midBot, endBot, strokeWidth = 3f)

    val stages = listOf(
        Triple(nebula, "سحابی زاینده", Color(0xFFA78BFA)),
        Triple(midTop, "ابرغول سرخ", NeonCrimson),
        Triple(endTop, "ستاره نوترونی / سیاه‌چاله", PureWhite),
        Triple(midBot, "ستاره هم‌اندازه خورشید", HypothesisAmber),
        Triple(endBot, "کوتوله سفید", HistoricalSky),
    )
    stages.forEach { (pt, title, col) ->
        drawCircle(color = col.copy(alpha = 0.25f), radius = 22f, center = pt)
        drawCircle(color = col, radius = 11f, center = pt)
        val res = textMeasurer.measure(title, if (pt == nebula) labelStyle else subStyle.copy(color = PureWhite))
        drawText(
            res,
            topLeft = Offset(
                (pt.x - res.size.width / 2f).coerceIn(6f, w - res.size.width - 6f),
                (pt.y + 24f).coerceAtMost(h - res.size.height - 4f),
            ),
        )
    }
}
