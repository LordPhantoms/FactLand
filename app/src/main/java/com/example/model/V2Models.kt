package com.example.model

data class AtlasCountry(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val continentFa: String,
    val capitalFa: String,
    val mapX: Float, // Normalized 0..1 on custom offline world vector map
    val mapY: Float, // Normalized 0..1 on custom offline world vector map
    val isIranHighlight: Boolean = false,
    val geographicSummary: String,
    val historicalSummary: String,
    val civilizations: List<String>,
    val landmarks: List<String>,
    val historicalCities: List<String>,
    val historicalFigures: List<String>,
    val linkedFactIds: List<String>,
    val sourceNote: String,
)

enum class SpaceBodyKind(val labelFa: String) {
    STAR("ستاره / خورشید"),
    PLANET("سیاره"),
    MOON("قمر"),
    GALAXY("کهکشان"),
}

data class SpaceBody(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val kind: SpaceBodyKind,
    val orbitOrder: Int,
    val scientificDescription: String,
    val keyFeatures: List<String>,
    val distanceApproxFa: String,
    val sizeAndSpecsFa: String,
    val interestingFacts: List<String>,
    val linkedFactIds: List<String>,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val accentColorHex: Long,
    val hasRings: Boolean = false,
    val relativeSizeRatio: Float = 0.5f,
    val sourceName: String,
)

enum class InfographicType {
    PLANET_SCALE,
    ANIMAL_SCALE,
    HUMAN_BODY_ENERGY,
    QANAT_CYCLE,
    IRAN_DYNASTIES,
    PERSEPOLIS_GARDEN,
    STAR_LIFECYCLE,
    ANCIENT_CIVILIZATIONS,
    KNOWLEDGE_INVENTIONS,
    IRAN_NATURE_WONDERS,
}

data class InfographicItem(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val categoryId: String,
    val type: InfographicType,
    val keyTakeaways: List<String>,
    val sourceName: String,
    val linkedFactIds: List<String>,
)

data class ContentPackPreview(
    val packId: String,
    val titleFa: String,
    val descriptionFa: String,
    val packVersion: Int,
    val defaultCategoryId: String,
    val sourceSummary: String,
    val totalFactsInFile: Int,
    val newFactsToAdd: List<com.example.data.db.FactEntity>,
    val duplicateIds: List<String>,
    val errors: List<String>,
)
