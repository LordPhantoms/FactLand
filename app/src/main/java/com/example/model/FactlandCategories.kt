package com.example.model

import com.example.R

object FactlandCategories {
    const val ANCIENT_IRAN = "ancient_iran"
    const val SPACE_ASTRONOMY = "space_astronomy"
    const val HUMAN_BODY = "human_body"
    const val STRANGE_CREATURES = "strange_creatures"
    const val IRANIAN_ENGINEERING = "iranian_engineering"
    const val ARCHAEOLOGY_MYSTERIES = "archaeology_mysteries"
    const val NATURE_WONDERS = "nature_wonders"
    const val WORLD_HISTORY = "world_history"
    const val WEIRD_PHYSICS = "weird_physics"
    const val MYSTERIOUS_PLACES = "mysterious_places"
    const val INVENTIONS_DISCOVERIES = "inventions_discoveries"
    const val IRANIAN_CULTURE = "iranian_culture"

    val all: List<CategoryInfo> = listOf(
        CategoryInfo(
            id = ANCIENT_IRAN,
            titleFa = "اسرار ایران باستان",
            subtitleFa = "هخامنشیان، تخت جمشید، اشکانیان و ساسانیان",
            bannerKey = ANCIENT_IRAN,
            isIranFocused = true,
        ),
        CategoryInfo(
            id = SPACE_ASTRONOMY,
            titleFa = "فضا و نجوم",
            subtitleFa = "سیارات، ستاره‌ها، سیاه‌چاله‌ها و کیهان",
            bannerKey = SPACE_ASTRONOMY,
            isIranFocused = false,
        ),
        CategoryInfo(
            id = HUMAN_BODY,
            titleFa = "بدن انسان",
            subtitleFa = "مغز، قلب، حافظه، خواب و حواس",
            bannerKey = HUMAN_BODY,
            isIranFocused = false,
        ),
        CategoryInfo(
            id = STRANGE_CREATURES,
            titleFa = "موجودات عجیب",
            subtitleFa = "جانوران نادر، اعماق دریا و رفتارهای شگفت‌انگیز",
            bannerKey = STRANGE_CREATURES,
            isIranFocused = false,
        ),
        CategoryInfo(
            id = IRANIAN_ENGINEERING,
            titleFa = "مهندسی و اختراعات ایرانی",
            subtitleFa = "قنات، بادگیر، سازه‌های آبی و دانشمندان ایرانی",
            bannerKey = IRANIAN_ENGINEERING,
            isIranFocused = true,
        ),
        CategoryInfo(
            id = ARCHAEOLOGY_MYSTERIES,
            titleFa = "رازهای باستان‌شناسی",
            subtitleFa = "شهرهای باستانی، کتیبه‌ها و کاوش‌های تاریخی",
            bannerKey = ARCHAEOLOGY_MYSTERIES,
            isIranFocused = false,
        ),
        CategoryInfo(
            id = NATURE_WONDERS,
            titleFa = "شگفتی‌های طبیعت",
            subtitleFa = "غارها، آبشارها، کویرها و پدیده‌های زمین",
            bannerKey = NATURE_WONDERS,
            isIranFocused = false,
        ),
        CategoryInfo(
            id = WORLD_HISTORY,
            titleFa = "تاریخ جهان",
            subtitleFa = "تمدن‌ها، امپراتوری‌ها و رویدادهای سرنوشت‌ساز",
            bannerKey = WORLD_HISTORY,
            isIranFocused = false,
        ),
        CategoryInfo(
            id = WEIRD_PHYSICS,
            titleFa = "علم و فیزیک عجیب",
            subtitleFa = "نور، زمان، کوانتوم و آزمایش‌های علمی",
            bannerKey = WEIRD_PHYSICS,
            isIranFocused = false,
        ),
        CategoryInfo(
            id = MYSTERIOUS_PLACES,
            titleFa = "مکان‌های مرموز جهان",
            subtitleFa = "شهرهای متروکه، سازه‌های خاص و پدیده‌های جغرافیایی",
            bannerKey = MYSTERIOUS_PLACES,
            isIranFocused = false,
        ),
        CategoryInfo(
            id = INVENTIONS_DISCOVERIES,
            titleFa = "اختراعات و اکتشافات",
            subtitleFa = "مخترعان، فناوری‌های تاریخی و کشفیات بزرگ",
            bannerKey = INVENTIONS_DISCOVERIES,
            isIranFocused = false,
        ),
        CategoryInfo(
            id = IRANIAN_CULTURE,
            titleFa = "فرهنگ و شگفتی‌های ایرانی",
            subtitleFa = "نوروز، زبان فارسی، معماری، موسیقی و میراث",
            bannerKey = IRANIAN_CULTURE,
            isIranFocused = true,
        ),
    )

    fun findById(id: String): CategoryInfo? = all.firstOrNull { it.id == id }

    fun bannerDrawableForKey(key: String): Int = when (key) {
        ANCIENT_IRAN, "persia" -> R.drawable.img_persia_heritage
        SPACE_ASTRONOMY, "cosmos" -> R.drawable.img_cosmos_banner
        HUMAN_BODY, "science" -> R.drawable.img_science_mind
        STRANGE_CREATURES -> R.drawable.img_strange_creatures
        IRANIAN_ENGINEERING -> R.drawable.img_iranian_engineering
        ARCHAEOLOGY_MYSTERIES -> R.drawable.img_archaeology_mysteries
        NATURE_WONDERS, "nature" -> R.drawable.img_nature_earth
        WORLD_HISTORY -> R.drawable.img_world_history
        WEIRD_PHYSICS -> R.drawable.img_weird_physics
        MYSTERIOUS_PLACES -> R.drawable.img_mysterious_places
        INVENTIONS_DISCOVERIES -> R.drawable.img_inventions_discoveries
        IRANIAN_CULTURE -> R.drawable.img_iranian_culture
        "atlas" -> R.drawable.img_atlas_world
        "visual_facts" -> R.drawable.img_visual_facts
        "truth_myth" -> R.drawable.img_truth_myth
        "timeline" -> R.drawable.img_timeline_era
        "quiz" -> R.drawable.img_quiz_knowledge
        "notes" -> R.drawable.img_notes_journal
        "packs" -> R.drawable.img_content_packs
        "history" -> R.drawable.img_reading_history
        "fact_persepolis_tablets" -> R.drawable.img_fact_persepolis_tablets
        "fact_cyrus_cylinder" -> R.drawable.img_fact_cyrus_cylinder
        "fact_parthian_mail" -> R.drawable.img_fact_parthian_mail
        "fact_qanat" -> R.drawable.img_fact_qanat
        "fact_yazd_yakhchal" -> R.drawable.img_fact_yazd_yakhchal
        "fact_shushtar_water" -> R.drawable.img_fact_shushtar_water
        "fact_chogha_zanbil" -> R.drawable.img_fact_chogha_zanbil
        "fact_shahr_sukhteh" -> R.drawable.img_fact_shahr_sukhteh
        "fact_lut_desert" -> R.drawable.img_fact_lut_desert
        "fact_qeshm_salt_cave" -> R.drawable.img_fact_qeshm_salt_cave
        "fact_biruni_astrolabe" -> R.drawable.img_fact_biruni_astrolabe
        "fact_nowruz_equinox" -> R.drawable.img_fact_nowruz_equinox
        "fact_persian_poetry" -> R.drawable.img_fact_persian_poetry
        "fact_persian_garden" -> R.drawable.img_fact_persian_garden
        "fact_ibn_sina_canon" -> R.drawable.img_fact_ibn_sina_canon
        else -> R.drawable.img_persia_heritage
    }

    private val legacyKeys = setOf("persia", "cosmos", "nature", "science", "")

    fun bannerDrawableForFact(imageKey: String, categoryId: String): Int {
        val resolvedKey = if (imageKey.isBlank() || imageKey in legacyKeys) {
            findById(categoryId)?.bannerKey ?: imageKey
        } else {
            imageKey
        }
        return bannerDrawableForKey(resolvedKey)
    }
}
