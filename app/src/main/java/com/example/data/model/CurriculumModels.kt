package com.example.data.model

import androidx.annotation.DrawableRes

sealed interface ChartSpec {
    val title: String
    val subtitle: String
    val unit: String

    data class BarSeries(
        override val title: String,
        override val subtitle: String,
        override val unit: String,
        val bars: List<BarPoint>,
    ) : ChartSpec

    data class TrendLine(
        override val title: String,
        override val subtitle: String,
        override val unit: String,
        val points: List<TrendPoint>,
        val targetValue: Float? = null,
        val targetLabel: String? = null,
    ) : ChartSpec

    data class DonutSplit(
        override val title: String,
        override val subtitle: String,
        override val unit: String,
        val slices: List<DonutSlice>,
    ) : ChartSpec
}

data class BarPoint(
    val label: String,
    val value: Float,
    val highlight: Boolean = false,
)

data class TrendPoint(
    val label: String,
    val value: Float,
)

data class DonutSlice(
    val label: String,
    val value: Float,
    val colorIndex: Int,
)

enum class MemeOverlayStyle {
    TOP_BOTTOM_CLASSIC,
    REELS_POV_HEADER,
    SPLIT_PANEL,
    WHISPER_REACTION,
}

enum class MemeCategory(val label: String) {
    ALL("All Memes"),
    ANIMATED_GIFS("Reaction GIFs"),
    DESI_NICHE("Desi Meme Pages"),
    RECENT_VIRAL("2025-26 Viral"),
    CLASSIC_IRONIC("Reddit Classics"),
}

data class MemeVaultEntry(
    val id: String,
    val templateName: String,
    val category: MemeCategory,
    val sourcePage: String,
    val mediaUrl: String,
    @DrawableRes val fallbackRes: Int,
    val isGif: Boolean,
    val overlayStyle: MemeOverlayStyle,
    val paper: String,
    val topicTag: String,
    val memeTopText: String,
    val memeBottomText: String,
    val explanationHeadline: String,
    val fullExplanation: String,
    val upscTakeaway: String,
)

data class CurrentAffair(
    val id: String,
    val title: String,
    val paper: String,
    val topicTag: String,
    val dateLabel: String,
    val readTimeMinutes: Int,
    val memeTopCaption: String,
    val memeBottomCaption: String,
    val memeTemplateName: String = "",
    @DrawableRes val memeImageRes: Int?,
    val memeMediaUrl: String? = null,
    val isAnimatedGif: Boolean = false,
    val memeSourcePage: String = "",
    val memeOverlayStyle: MemeOverlayStyle = MemeOverlayStyle.TOP_BOTTOM_CLASSIC,
    val memeEmojiScene: String,
    val summary: String,
    val upscRelevance: String,
    val keyPoints: List<String>,
    val chartSpec: ChartSpec,
    val xpReward: Long = 25L,
)

data class QuizQuestion(
    val id: String,
    val affairId: String,
    val paper: String,
    val sourceLabel: String,
    val pyqYear: Int? = null,
    val prompt: String,
    val statements: List<String>,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val xpReward: Long = 20L,
    val isFixedOptionOrder: Boolean = false,
)

fun QuizQuestion.withShuffledOptions(random: kotlin.random.Random = kotlin.random.Random.Default): QuizQuestion {
    if (isFixedOptionOrder || options.size < 2 || correctIndex !in options.indices) return this
    val indexed = options.mapIndexed { idx, text -> idx to text }.shuffled(random)
    val newCorrect = indexed.indexOfFirst { it.first == correctIndex }.coerceAtLeast(0)
    return copy(
        options = indexed.map { it.second },
        correctIndex = newCorrect
    )
}

data class CountryNewsItem(
    val id: String,
    val title: String,
    val summary: String,
    val paperTag: String,
    val statBadge: String,
)

data class GlobeCountry(
    val id: String,
    val name: String,
    val isoCode: String,
    val latDeg: Float,
    val lonDeg: Float,
    val region: String,
    val capital: String,
    val upscGroupings: List<String>,
    val indiaRelationSummary: String,
    val newsItems: List<CountryNewsItem>,
    val upscTopics: List<String>,
)
