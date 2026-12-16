package com.example.data.news

import android.util.Log
import android.util.Xml
import com.example.data.curriculum.MemeLibrary
import com.example.data.curriculum.UpscCurriculumData
import com.example.data.model.BarPoint
import com.example.data.model.ChartSpec
import com.example.data.model.CountryNewsItem
import com.example.data.model.CurrentAffair
import com.example.data.model.DonutSlice
import com.example.data.model.MemeVaultEntry
import com.example.data.model.TrendPoint
import com.example.data.model.currentUtcDateString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs

private data class RssItem(
    val title: String,
    val source: String,
    val pubDate: String,
)

private data class FeedSpec(
    val paper: String,
    val topicTag: String,
    val url: String,
    val upscRelevance: String,
    val keyPoints: List<String>,
)

data class DailyNewsResult(
    val utcDate: String,
    val items: List<CurrentAffair>,
    val fromLiveNetwork: Boolean,
)

class DailyNewsRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var cachedDate: String? = null

    @Volatile
    private var cachedItems: List<CurrentAffair> = emptyList()

    private val dailyFeedSpecs = listOf(
        FeedSpec(
            paper = "Intermediate",
            topicTag = "Economy • Markets & Fiscal",
            url = "https://news.google.com/rss/search?q=(RBI+OR+GDP+OR+GST+OR+SEBI+OR+UPI+OR+economy)+India+when:2d&hl=en-IN&gl=IN&ceid=IN:en",
            upscRelevance = "Intermediate GS Economy: Track fiscal deficit, SEBI market rules, GST buoyancy, and digital payment impact.",
            keyPoints = listOf(
                "Connect headline policy shift to RBI Monetary Policy, Fiscal Policy, or SEBI regulation.",
                "Note statutory bodies involved and whether impact is short-term liquidity or structural growth.",
                "Link to Union Budget / Economic Survey indicators for Mains value addition."
            )
        ),
        FeedSpec(
            paper = "Hard",
            topicTag = "Polity • SC & Governance",
            url = "https://news.google.com/rss/search?q=(Supreme+Court+OR+Parliament+OR+Cabinet+OR+Election+Commission)+India+when:2d&hl=en-IN&gl=IN&ceid=IN:en",
            upscRelevance = "Hard GS Polity: Constitutional articles, statutory tribunals, federal balance, and landmark Supreme Court benches.",
            keyPoints = listOf(
                "Map the news item to relevant Fundamental Rights, DPSPs, or Constitutional Articles.",
                "Identify whether parliamentary oversight, judicial review, or Cooperative Federalism applies.",
                "Use recent judgments or committee recommendations directly in Mains answers."
            )
        ),
        FeedSpec(
            paper = "Intermediate",
            topicTag = "Sci-Tech • Space & DeepTech",
            url = "https://news.google.com/rss/search?q=(ISRO+OR+semiconductor+OR+quantum+OR+nuclear+OR+AI)+India+when:3d&hl=en-IN&gl=IN&ceid=IN:en",
            upscRelevance = "Intermediate GS Sci-Tech: Indigenous space missions, quantum computing, AI governance, and semiconductor supply chains.",
            keyPoints = listOf(
                "Note nodal ministry/agency (ISRO, MeitY, DAE, DST) and mission target timelines.",
                "Differentiate domestic R&D breakthroughs from bilateral tech transfers for Prelims.",
                "Connect strategic tech news to India's self-reliance & security priorities."
            )
        ),
        FeedSpec(
            paper = "Easy",
            topicTag = "Global IR • Diplomacy & Trade",
            url = "https://news.google.com/rss/search?q=(India+summit+OR+bilateral+OR+trade+agreement+OR+ASEAN+OR+QUAD+OR+UN)+when:2d&hl=en-IN&gl=IN&ceid=IN:en",
            upscRelevance = "Easy GS International Relations: Strategic autonomy, Indo-Pacific security, trade corridors (IMEC/INSTC), and Global South diplomacy.",
            keyPoints = listOf(
                "Identify groupings involved (QUAD, BRICS, G20, EU, ASEAN) and India's strategic interest.",
                "Watch for FTA chapters, supply-chain resilience, critical minerals, and diaspora ties.",
                "Pair bilateral outcomes with geographic chokepoints on the Interactive Globe."
            )
        ),
        FeedSpec(
            paper = "Easy",
            topicTag = "Ecology • Wildlife & Climate",
            url = "https://news.google.com/rss/search?q=(wetland+OR+tiger+OR+monsoon+OR+solar+OR+wildlife+OR+forest)+India+when:3d&hl=en-IN&gl=IN&ceid=IN:en",
            upscRelevance = "Easy GS Environment: Protected areas, Ramsar wetlands, climate adaptation, monsoon patterns, and clean energy transitions.",
            keyPoints = listOf(
                "Check protected species status under WPA 1972 schedules, IUCN Red List, and CITES.",
                "Map National Parks, Tiger Reserves, and Ramsar sites mentioned in news.",
                "Link climate events to Panchamrit 2030, NDMA guidelines, and Net-Zero 2070."
            )
        ),
        FeedSpec(
            paper = "Intermediate",
            topicTag = "Society • Welfare & Infra",
            url = "https://news.google.com/rss/search?q=(health+OR+education+OR+railway+OR+logistics+OR+women+OR+agriculture)+India+when:2d&hl=en-IN&gl=IN&ceid=IN:en",
            upscRelevance = "Intermediate GS Society & Infra: Human capital indicators, rural health, multimodal logistics, and inclusive growth schemes.",
            keyPoints = listOf(
                "Track nodal ministry schemes, outcome metrics, and Centre-State funding ratios.",
                "Note measurable indicators from NFHS, PLFS, NITI Aayog, and ASER reports.",
                "Pair infra announcements with PM Gati Shakti and National Logistics Policy goals."
            )
        )
    )

    suspend fun fetchDailyAffairs(forceRefresh: Boolean = false): DailyNewsResult = withContext(Dispatchers.IO) {
        val todayUtc = currentUtcDateString()
        if (!forceRefresh && cachedDate == todayUtc && cachedItems.isNotEmpty()) {
            return@withContext DailyNewsResult(
                utcDate = todayUtc,
                items = cachedItems,
                fromLiveNetwork = true
            )
        }

        val fetchedByFeed = coroutineScope {
            dailyFeedSpecs.map { spec ->
                async {
                    spec to fetchRssItems(spec.url, maxItems = 3)
                }
            }.awaitAll()
        }

        val seenTitles = UpscCurriculumData.currentAffairs
            .map { it.title.trim().lowercase(Locale.US) }
            .toMutableSet()
        val usedMediaUrls = UpscCurriculumData.currentAffairs
            .mapNotNull { it.memeMediaUrl }
            .toMutableSet()
        val usedTopics = UpscCurriculumData.currentAffairs
            .map { it.topicTag.trim().lowercase(Locale.US) }
            .toMutableSet()

        val combined = mutableListOf<CurrentAffair>()
        var memeSlot = abs(todayUtc.hashCode()) % MemeLibrary.allEntries.size

        // Pick at most 1 distinct topic & 1 distinct meme per GS feed category so nothing repeats
        for ((spec, items) in fetchedByFeed) {
            if (usedTopics.contains(spec.topicTag.lowercase(Locale.US))) continue
            val rss = items.firstOrNull { candidate ->
                val normalized = candidate.title.trim().lowercase(Locale.US)
                seenTitles.add(normalized)
            } ?: continue

            val memeSpec = MemeLibrary.liveTemplateForSlot(
                slot = memeSlot,
                excludedUrls = usedMediaUrls,
                excludedTopics = usedTopics
            )
            usedMediaUrls.add(memeSpec.mediaUrl)
            usedTopics.add(spec.topicTag.lowercase(Locale.US))
            usedTopics.add(memeSpec.topicTag.lowercase(Locale.US))

            combined.add(
                buildCurrentAffair(
                    rss = rss,
                    spec = spec,
                    utcDate = todayUtc,
                    slotIndex = memeSlot,
                    memeSpec = memeSpec
                )
            )
            memeSlot += 3
        }

        if (combined.isNotEmpty()) {
            cachedDate = todayUtc
            cachedItems = combined
            DailyNewsResult(utcDate = todayUtc, items = combined, fromLiveNetwork = true)
        } else {
            DailyNewsResult(
                utcDate = todayUtc,
                items = cachedItems,
                fromLiveNetwork = false
            )
        }
    }

    suspend fun fetchLiveCountryNews(countryName: String, countryId: String): List<CountryNewsItem> =
        withContext(Dispatchers.IO) {
            val encodedQuery = URLEncoder.encode("India $countryName when:7d", "UTF-8")
            val url = "https://news.google.com/rss/search?q=$encodedQuery&hl=en-IN&gl=IN&ceid=IN:en"
            val rssItems = fetchRssItems(url, maxItems = 2)
            rssItems.mapIndexed { idx, item ->
                val shortSource = item.source.ifBlank { "Global Wire" }.take(24)
                val safeTitle = item.title.take(120)
                val dateNote = formatShortDate(item.pubDate)
                CountryNewsItem(
                    id = "live_${countryId}_${abs(safeTitle.hashCode())}_$idx",
                    title = safeTitle,
                    summary = "Live update ($dateNote via $shortSource) tracking India-$countryName diplomacy, trade, and UPSC IR significance.",
                    paperTag = "Intermediate • IR",
                    statBadge = "LIVE • $shortSource"
                )
            }
        }

    fun latestHeadlineOrNull(): String? = cachedItems.firstOrNull()?.title

    private fun fetchRssItems(url: String, maxItems: Int): List<RssItem> {
        return try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Memeory-UPSC-Android/1.0")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) return emptyList()
                parseRssXml(body, maxItems)
            }
        } catch (e: Exception) {
            Log.w(TAG, "RSS fetch failed for $url: ${e.message}")
            emptyList()
        }
    }

    private fun parseRssXml(xmlContent: String, maxItems: Int): List<RssItem> {
        val items = mutableListOf<RssItem>()
        try {
            val parser = Xml.newPullParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            parser.setInput(StringReader(xmlContent))

            var eventType = parser.eventType
            var insideItem = false
            var currentTag = ""
            var rawTitle = ""
            var source = ""
            var pubDate = ""

            while (eventType != XmlPullParser.END_DOCUMENT && items.size < maxItems) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        currentTag = parser.name.orEmpty()
                        if (currentTag.equals("item", ignoreCase = true)) {
                            insideItem = true
                            rawTitle = ""
                            source = ""
                            pubDate = ""
                        }
                    }
                    XmlPullParser.TEXT -> {
                        if (insideItem) {
                            val text = parser.text.orEmpty()
                            when {
                                currentTag.equals("title", ignoreCase = true) -> rawTitle += text
                                currentTag.equals("source", ignoreCase = true) -> source += text
                                currentTag.equals("pubDate", ignoreCase = true) -> pubDate += text
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (parser.name.equals("item", ignoreCase = true) && insideItem) {
                            insideItem = false
                            val (cleanTitle, extractedSource) = splitHeadlineAndSource(rawTitle, source)
                            if (cleanTitle.length >= 12) {
                                items.add(
                                    RssItem(
                                        title = cleanTitle,
                                        source = extractedSource,
                                        pubDate = pubDate.trim()
                                    )
                                )
                            }
                        }
                        currentTag = ""
                    }
                }
                eventType = parser.next()
            }
        } catch (e: Exception) {
            Log.w(TAG, "XML parse error: ${e.message}")
        }
        return items
    }

    private fun splitHeadlineAndSource(rawTitle: String, explicitSource: String): Pair<String, String> {
        val trimmed = rawTitle.trim().replace(Regex("\\s+"), " ")
        val idx = trimmed.lastIndexOf(" - ")
        return if (idx > 15) {
            val clean = trimmed.substring(0, idx).trim()
            val tail = trimmed.substring(idx + 3).trim()
            clean to explicitSource.trim().ifBlank { tail }
        } else {
            trimmed to explicitSource.trim().ifBlank { "Daily Wire" }
        }
    }

    private fun buildCurrentAffair(
        rss: RssItem,
        spec: FeedSpec,
        utcDate: String,
        slotIndex: Int,
        memeSpec: MemeVaultEntry,
    ): CurrentAffair {
        val cleanTitle = rss.title.take(135)
        val safeDateSlug = utcDate.replace("-", "")
        val id = "live_${safeDateSlug}_${abs(cleanTitle.hashCode())}"
        val sourceShort = rss.source.ifBlank { "Daily Wire" }.take(22)
        val prettyDate = formatShortDate(rss.pubDate)

        val (topCaption, bottomCaption) = buildWittyMemeCaptions(
            paper = spec.paper,
            topicTag = spec.topicTag,
            headline = cleanTitle,
            source = sourceShort,
            slot = slotIndex
        )

        val chartSpec = buildContextualChart(spec.paper, sourceShort, slotIndex)

        return CurrentAffair(
            id = id,
            title = cleanTitle,
            paper = spec.paper,
            topicTag = "${spec.topicTag} • Live",
            dateLabel = "$prettyDate • $sourceShort",
            readTimeMinutes = 2 + (slotIndex % 3),
            memeTopCaption = topCaption,
            memeBottomCaption = bottomCaption,
            memeTemplateName = memeSpec.templateName,
            memeImageRes = memeSpec.fallbackRes,
            memeMediaUrl = memeSpec.mediaUrl,
            isAnimatedGif = memeSpec.isGif,
            memeSourcePage = memeSpec.sourcePage,
            memeOverlayStyle = memeSpec.overlayStyle,
            memeEmojiScene = when (spec.paper) {
                "Hard" -> "⚖️📜🇮🇳"
                "Easy" -> "🌐🤝✈️"
                else -> "📈⚡🇮🇳"
            },
            summary = "Daily UPSC Wire ($prettyDate via $sourceShort): $cleanTitle. Revise the constitutional, economic, and Prelims-mains takeaways below.",
            upscRelevance = spec.upscRelevance,
            keyPoints = listOf("Source Wire: $sourceShort ($prettyDate).") + spec.keyPoints,
            chartSpec = chartSpec,
            xpReward = 25L
        )
    }

    private fun buildWittyMemeCaptions(
        paper: String,
        topicTag: String,
        headline: String,
        source: String,
        slot: Int,
    ): Pair<String, String> {
        val shortTopic = headline.split(" ").take(7).joinToString(" ").lowercase(Locale.US)
        val paperLower = paper.lowercase(Locale.US)
        val tagLower = topicTag.lowercase(Locale.US)
        return when (slot % 7) {
            0 -> "me swearing nothing important drops in $tagLower today" to
                "when i read '$shortTopic' and lock in for $paperLower:"
            1 -> "me scrolling reels until $source drops $tagLower lore" to
                "my midnight study notes locking in for $paperLower:"
            2 -> "when i ignore $tagLower all week then open my feed" to
                "'$shortTopic' — absolute cinema."
            3 -> "me pretending $shortTopic isn't on my prelims paper" to
                "my mock 3-statement mcq quietly reading my mind:"
            4 -> "when you skim '$shortTopic' vs actually reading the constitutional link" to
                "me claiming +25 xp on my $paperLower revision: we're so back"
            5 -> "me opening $source at 7am for fresh $tagLower updates" to
                "locking in another +25 xp before my morning coffee cools:"
            else -> "when i open today's $tagLower headline half asleep" to
                "me turning '$shortTopic' into pure $paperLower recall"
        }
    }

    private fun buildContextualChart(paper: String, source: String, slot: Int): ChartSpec {
        return when (paper) {
            "Hard" -> ChartSpec.BarSeries(
                title = "Hard GS Prelims Weightage Signal",
                subtitle = "Annual multi-concept recurrence tracked via $source",
                unit = "Qs",
                bars = listOf(
                    BarPoint("2022", 16f),
                    BarPoint("2023", 18f),
                    BarPoint("2024", 19f, highlight = true),
                    BarPoint("2025", 20f),
                    BarPoint("2026*", 21f + (slot % 3), highlight = true)
                )
            )
            "Easy" -> ChartSpec.DonutSplit(
                title = "Easy GS High-ROI Topic Mix",
                subtitle = "Foundational static vs bilateral recall share",
                unit = "%",
                slices = listOf(
                    DonutSlice("Foundations", 38f, 0),
                    DonutSlice("Groupings", 34f, 1),
                    DonutSlice("Schemes/Tech", 28f, 2)
                )
            )
            else -> ChartSpec.TrendLine(
                title = "Intermediate GS Momentum",
                subtitle = "Applied Economy & Sci-Tech Prelims linkage (%)",
                unit = "%",
                points = listOf(
                    TrendPoint("2022", 22f),
                    TrendPoint("2023", 25f),
                    TrendPoint("2024", 27f),
                    TrendPoint("2025", 29f),
                    TrendPoint("Now", 31f + (slot % 4))
                ),
                targetValue = 28f,
                targetLabel = "High-Yield Threshold"
            )
        }
    }

    private fun formatShortDate(pubDate: String): String {
        if (pubDate.isBlank()) return "Today"
        return try {
            val parser = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.ENGLISH)
            val parsed: Date = parser.parse(pubDate) ?: return "Today"
            val utcFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            if (utcFmt.format(parsed) == currentUtcDateString()) {
                "Today"
            } else {
                SimpleDateFormat("MMM dd", Locale.ENGLISH).format(parsed)
            }
        } catch (_: Exception) {
            "Today"
        }
    }

    private companion object {
        const val TAG = "DailyNewsRepo"
    }
}
