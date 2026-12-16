package com.example.data.curriculum

import com.example.R
import com.example.data.model.MemeCategory
import com.example.data.model.MemeOverlayStyle
import com.example.data.model.MemeVaultEntry

object MemeLibrary {

    val staticViralEntries: List<MemeVaultEntry> = listOf(
        MemeVaultEntry(
            id = "img_aj_undertaker",
            templateName = "Undertaker",
            category = MemeCategory.RECENT_VIRAL,
            sourcePage = "memeory.polity",
            mediaUrl = "https://i.imgflip.com/3vfrmx.jpg",
            fallbackRes = R.drawable.meme_gus_not_same,
            isGif = false,
            overlayStyle = MemeOverlayStyle.TOP_BOTTOM_CLASSIC,
            paper = "Intermediate",
            topicTag = "CBI General Consent",
            memeTopText = "me thinking federal agencies can walk into any state probe freely",
            memeBottomText = "section 6 dspe act (general consent withdrawn) rising behind me:",
            explanationHeadline = "CBI General Consent (DSPE Act, 1946)",
            fullExplanation = "Under Section 6 of the Delhi Special Police Establishment Act 1946, CBI needs state consent to open new investigations inside a state unless directed by a High Court or the Supreme Court.",
            upscTakeaway = "CBI operates under DoPT, unlike NIA which sits under Ministry of Home Affairs."
        ),
        MemeVaultEntry(
            id = "img_grant_grave",
            templateName = "Grave Pose",
            category = MemeCategory.RECENT_VIRAL,
            sourcePage = "memeory.global",
            mediaUrl = "https://i.imgflip.com/3nx72a.png",
            fallbackRes = R.drawable.meme_bell_curve,
            isGif = false,
            overlayStyle = MemeOverlayStyle.TOP_BOTTOM_CLASSIC,
            paper = "Hard",
            topicTag = "Rupee Vostro Trade",
            memeTopText = "when you settle bilateral trade via special rupee vostro accounts",
            memeBottomText = "me saying goodbye to correspondent dollar conversion fees:",
            explanationHeadline = "Rupee Internationalization & SRVA",
            fullExplanation = "Special Rupee Vostro Accounts (SRVAs) let partner banks settle India bilateral trade directly in INR without routing via USD SWIFT clearing, trimming hedging costs and sanctions friction.",
            upscTakeaway = "Vostro = 'your account with us'; Nostro = 'our account with you'."
        ),
        MemeVaultEntry(
            id = "img_drowning_kid",
            templateName = "Pool Neglect",
            category = MemeCategory.RECENT_VIRAL,
            sourcePage = "memeory.daily",
            mediaUrl = "https://i.imgflip.com/46hhvr.jpg",
            fallbackRes = R.drawable.meme_two_guys_bus,
            isGif = false,
            overlayStyle = MemeOverlayStyle.TOP_BOTTOM_CLASSIC,
            paper = "Easy",
            topicTag = "Mains Weightage",
            memeTopText = "me over-revising polity & economy | my environment pyqs gasping",
            memeBottomText = "my world history folder sitting at the bottom of the ocean",
            explanationHeadline = "Smart Syllabus ROI Across Prelims & Mains",
            fullExplanation = "While World History and Post-Independence appear only as 1–2 questions in Society & History Mains, Polity, Economy, Environment, and Modern History drive over 65% of Prelims marks and core Mains.",
            upscTakeaway = "Layer Prelims PYQs with Atlas river/protected-area mapping in final revision."
        ),
        MemeVaultEntry(
            id = "img_all_homies_hate",
            templateName = "Homies Hate",
            category = MemeCategory.CLASSIC_IRONIC,
            sourcePage = "memeory.climate",
            mediaUrl = "https://i.imgflip.com/3kwur5.jpg",
            fallbackRes = R.drawable.meme_gus_not_same,
            isGif = false,
            overlayStyle = MemeOverlayStyle.TOP_BOTTOM_CLASSIC,
            paper = "Intermediate",
            topicTag = "Invasive Species",
            memeTopText = "lantana camara, prosopis juliflora & senna spectabilis",
            memeBottomText = "me and my ecology notes hating invasive alien weeds in shola forests",
            explanationHeadline = "Invasive Alien Species & Habitat Loss",
            fullExplanation = "Aggressive invasive weeds choke out native grasses in Nilgiri tiger landscapes and Kutch's Banni grasslands, forcing herbivores into crop raids and worsening human-wildlife conflict.",
            upscTakeaway = "Kunming-Montreal GBF Target 6 commits nations to cut invasive species introduction by 50% by 2030."
        ),
        MemeVaultEntry(
            id = "img_panik_kalm",
            templateName = "Panik Kalm",
            category = MemeCategory.CLASSIC_IRONIC,
            sourcePage = "memeory.economy",
            mediaUrl = "https://i.imgflip.com/3qqcim.png",
            fallbackRes = R.drawable.meme_anakin_padme,
            isGif = false,
            overlayStyle = MemeOverlayStyle.TOP_BOTTOM_CLASSIC,
            paper = "Intermediate",
            topicTag = "DICGC Deposit Cover",
            memeTopText = "my bank hits moratorium (panik) -> dicgc covers ₹5L (kalm)",
            memeBottomText = "my mock question asks about a ₹14L deposit above the cap (panik)",
            explanationHeadline = "DICGC ₹5 Lakh Deposit Insurance Rule",
            fullExplanation = "DICGC (wholly owned RBI subsidiary) insures principal + interest up to ₹5 lakh per depositor per bank across commercial, RRB, and cooperative banks within 90 days of moratorium.",
            upscTakeaway = "Banking Regulation (Amendment) Act 2020 tightened RBI control over urban & multi-state co-op banks."
        ),
        MemeVaultEntry(
            id = "img_always_has_been",
            templateName = "Always Has Been",
            category = MemeCategory.CLASSIC_IRONIC,
            sourcePage = "memeory.climate",
            mediaUrl = "https://i.imgflip.com/46e43q.png",
            fallbackRes = R.drawable.meme_iq_too_high,
            isGif = false,
            overlayStyle = MemeOverlayStyle.TOP_BOTTOM_CLASSIC,
            paper = "Easy",
            topicTag = "Umbrella Species",
            memeTopText = "wait... saving tigers saves the whole watershed in my ecology notes?",
            memeBottomText = "always has been.",
            explanationHeadline = "Keystone & Umbrella Species Conservation",
            fullExplanation = "Protecting apex umbrella species like Tigers or Snow Leopards under the Wildlife Protection Act 1972 preserves entire interconnected food webs, watersheds, and carbon sinks.",
            upscTakeaway = "WPA 2022 amendment streamlined schedules from 6 down to 4 to match CITES."
        ),
        MemeVaultEntry(
            id = "img_0_days_without",
            templateName = "Zero Days",
            category = MemeCategory.RECENT_VIRAL,
            sourcePage = "memeory.polity",
            mediaUrl = "https://i.imgflip.com/72epa9.png",
            fallbackRes = R.drawable.meme_anakin_padme,
            isGif = false,
            overlayStyle = MemeOverlayStyle.TOP_BOTTOM_CLASSIC,
            paper = "Intermediate",
            topicTag = "LS vs RS Powers",
            memeTopText = "0 days since i nearly mixed up",
            memeBottomText = "no-confidence motion (lok sabha only) with adjournment motion",
            explanationHeadline = "Exclusive Powers of Lok Sabha vs Rajya Sabha",
            fullExplanation = "Only Lok Sabha introduces Money Bills, moves No-Confidence Motions (Art. 75), and votes discontinuing National Emergency. Only Rajya Sabha authorizes Parliament to legislate on State List (Art. 249) or create All-India Services (Art. 312).",
            upscTakeaway = "Both Houses enjoy equal power on Constitutional Amendment Bills (Art. 368)."
        )
    )

    val allEntries: List<MemeVaultEntry> = buildList {
        val gifs = MemeGifCatalog.gifEntries
        val statics = staticViralEntries
        val maxLen = maxOf(gifs.size, statics.size)
        for (i in 0 until maxLen) {
            if (i < gifs.size) add(gifs[i])
            if (i < statics.size) add(statics[i])
        }
    }.distinctBy { it.mediaUrl }

    fun templateForSlot(slot: Int): MemeVaultEntry {
        val safeIdx = ((slot % allEntries.size) + allEntries.size) % allEntries.size
        return allEntries[safeIdx]
    }

    fun liveTemplateForSlot(
        slot: Int,
        excludedUrls: Set<String>,
        excludedTopics: Set<String> = emptySet(),
    ): MemeVaultEntry {
        val freshPool = allEntries.filter { entry ->
            entry.mediaUrl !in excludedUrls &&
                entry.topicTag.lowercase() !in excludedTopics
        }
        val pool = freshPool.ifEmpty {
            allEntries.filter { it.mediaUrl !in excludedUrls }.ifEmpty { allEntries }
        }
        val safeIdx = ((slot % pool.size) + pool.size) % pool.size
        return pool[safeIdx]
    }
}
