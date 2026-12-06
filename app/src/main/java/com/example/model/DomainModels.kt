package com.example.model

enum class ContentType(val labelFa: String) {
    SCIENTIFIC("علمی"),
    HISTORICAL("تاریخی"),
    CULTURAL("فرهنگی"),
    NATURAL("طبیعی"),
    OTHER("سایر");

    companion object {
        fun fromNameOrDefault(value: String): ContentType =
            entries.firstOrNull { it.name == value } ?: OTHER
    }
}

enum class VerificationStatus(val labelFa: String, val descriptionFa: String) {
    CONFIRMED_FACT(
        labelFa = "واقعیت تأییدشده",
        descriptionFa = "این موضوع دارای شواهد معتبر علمی، باستان‌شناختی یا تاریخی ثبت‌شده است."
    ),
    SCIENTIFIC_HYPOTHESIS(
        labelFa = "فرضیه علمی",
        descriptionFa = "این دیدگاه بر پایه پژوهش‌های علمی مطرح شده اما هنوز در حال بررسی است."
    ),
    HISTORICAL_VIEW(
        labelFa = "دیدگاه تاریخی",
        descriptionFa = "این روایت بر اساس منابع و تحلیل‌های مورخان معتبر مطرح شده است."
    ),
    LEGEND_OR_NARRATIVE(
        labelFa = "روایت یا افسانه",
        descriptionFa = "این بخش بازتاب‌دهنده باورهای فرهنگی یا افسانه‌های تاریخی است، نه سند قطعی."
    ),
    DISPUTED_TOPIC(
        labelFa = "موضوع مورد اختلاف",
        descriptionFa = "درباره این موضوع بیش از یک نظریه معتبر وجود دارد و اجماع قطعی نیست."
    );

    companion object {
        fun fromNameOrDefault(value: String): VerificationStatus =
            entries.firstOrNull { it.name == value } ?: CONFIRMED_FACT
    }
}

data class CategoryInfo(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val bannerKey: String,
    val isIranFocused: Boolean,
)

enum class TruthClaimStatus(val labelFa: String) {
    TRUTH("حقیقت دارد"),
    MYTH("شایعه یا نادرست"),
    UNCERTAIN("قطعی نیست / مورد اختلاف");

    companion object {
        fun fromNameOrDefault(value: String): TruthClaimStatus =
            entries.firstOrNull { it.name == value } ?: UNCERTAIN
    }
}

enum class FontScaleOption(val scale: Float, val labelFa: String) {
    SMALL(0.90f, "کوچک"),
    NORMAL(1.00f, "متوسط"),
    LARGE(1.14f, "بزرگ"),
    XLARGE(1.26f, "بسیار بزرگ");

    companion object {
        fun fromNameOrDefault(value: String): FontScaleOption =
            entries.firstOrNull { it.name == value } ?: NORMAL
    }
}

enum class LineSpacingOption(val multiplier: Float, val labelFa: String) {
    COMPACT(0.88f, "فشرده"),
    COMFORTABLE(1.00f, "استاندارد"),
    RELAXED(1.20f, "باز و راحت");

    companion object {
        fun fromNameOrDefault(value: String): LineSpacingOption =
            entries.firstOrNull { it.name == value } ?: COMFORTABLE
    }
}
