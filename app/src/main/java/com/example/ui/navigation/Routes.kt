package com.example.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val SEARCH = "search"
    const val SAVED = "saved"
    const val SETTINGS = "settings"

    const val CATEGORY_DETAIL = "category_detail/{categoryId}"
    const val FACT_DETAIL = "fact_detail/{factId}"
    const val HISTORY = "history"
    const val TRUTH_OR_MYTH = "truth_or_myth"
    const val QUIZ = "quiz"
    const val TIMELINE = "timeline"
    const val ABOUT = "about"
    const val SOURCES_POLICY = "sources_policy"

    // v2.0 Routes
    const val ATLAS = "atlas"
    const val COUNTRY_DETAIL = "country_detail/{countryId}"
    const val SPACE = "space"
    const val SPACE_DETAIL = "space_detail/{bodyId}"
    const val VISUAL_FACTS = "visual_facts"
    const val INFOGRAPHIC_DETAIL = "infographic_detail/{infographicId}"
    const val NOTES = "notes"
    const val CONTENT_PACKS = "content_packs"
    const val IMPORT_PACK = "import_pack"
    const val READING_SETTINGS = "reading_settings"

    fun categoryDetail(categoryId: String) = "category_detail/$categoryId"
    fun factDetail(factId: String) = "fact_detail/$factId"
    fun countryDetail(countryId: String) = "country_detail/$countryId"
    fun spaceDetail(bodyId: String) = "space_detail/$bodyId"
    fun infographicDetail(infographicId: String) = "infographic_detail/$infographicId"
}
