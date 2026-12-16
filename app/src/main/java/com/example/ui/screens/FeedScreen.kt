package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrentAffair
import com.example.data.model.PublicProfile
import com.example.data.model.UpscRanks
import com.example.ui.components.ChartCard
import com.example.ui.components.GsPaperProgressChart
import com.example.ui.components.MemeExplainerCard
import com.example.ui.components.MemeMediaBox
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.IgStoryGradientColors
import com.example.ui.theme.RoseHighlight
import com.example.ui.theme.SaffronGold

private data class StoryHighlight(
    val id: String,
    val label: String,
    val badge: String,
    val paperKey: String?,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    affairs: List<CurrentAffair>,
    profile: PublicProfile?,
    readAffairIds: Set<String>,
    isRefreshingNews: Boolean,
    lastNewsSyncLabel: String,
    notificationsEnabled: Boolean,
    onRefreshNews: () -> Unit,
    onEnableNotifications: () -> Unit,
    onMarkCompleted: (CurrentAffair) -> Unit,
    onJumpToQuiz: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedPaper by remember { mutableStateOf("All") }
    var activeAffair by remember { mutableStateOf<CurrentAffair?>(null) }

    val stories = remember {
        listOf(
            StoryHighlight("All", "For You", "ALL", "All"),
            StoryHighlight("Easy", "Easy GS", "EASY", "Easy"),
            StoryHighlight("Intermediate", "Medium GS", "MID", "Intermediate"),
            StoryHighlight("Hard", "Hard GS", "HARD", "Hard"),
            StoryHighlight("QUIZ", "PYQ Quiz", "PYQ", null),
        )
    }

    val filteredAffairs = remember(affairs, selectedPaper) {
        if (selectedPaper == "All") affairs else affairs.filter { it.paper.equals(selectedPaper, ignoreCase = true) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Instagram Stories Highlight Tray
        item {
            IgStoriesRow(
                stories = stories,
                selectedPaper = selectedPaper,
                onStoryClick = { story ->
                    if (story.paperKey != null) {
                        selectedPaper = story.paperKey
                    } else {
                        onJumpToQuiz()
                    }
                }
            )
            HorizontalDivider(color = Color(0xFF18181F), thickness = 0.8.dp)
        }

        // Compact Rank + Paper Chart Highlight Card
        item {
            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)) {
                RankHeroProgressCard(
                    profile = profile,
                    readIds = readAffairIds,
                    affairs = affairs,
                    onJumpToQuiz = onJumpToQuiz
                )
            }
        }

        // Live Wire Sync Strip (Instagram status style)
        item {
            Surface(
                color = Color(0xFF0A0A0E),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0xFF22222B)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Live UPSC Wire",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = lastNewsSyncLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onRefreshNews,
                        enabled = !isRefreshingNews,
                        modifier = Modifier.testTag("refresh_daily_news_button")
                    ) {
                        if (isRefreshingNews) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = SaffronGold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh daily news",
                                tint = SaffronGold
                            )
                        }
                    }
                }
            }
        }

        if (!notificationsEnabled) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .testTag("enable_witty_notifications_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = SaffronGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Turn on witty daily pings",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "Daily headline memes & cheeky streak roasts.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = onEnableNotifications,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("enable_witty_notifications_button")
                        ) {
                            Text("Enable", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        items(filteredAffairs, key = { it.id }) { affair ->
            val isRead = affair.id in readAffairIds
            Box(modifier = Modifier.animateItem()) {
                InstagramAffairPost(
                    affair = affair,
                    isCompleted = isRead,
                    onOpenDetail = { activeAffair = affair },
                    onMarkCompleted = { onMarkCompleted(affair) }
                )
            }
        }
    }

    activeAffair?.let { affair ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val isCompleted = affair.id in readAffairIds
        ModalBottomSheet(
            onDismissRequest = { activeAffair = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            AffairDetailSheetContent(
                affair = affair,
                isCompleted = isCompleted,
                onMarkCompleted = { onMarkCompleted(affair) },
                onClose = { activeAffair = null }
            )
        }
    }
}

@Composable
private fun IgStoriesRow(
    stories: List<StoryHighlight>,
    selectedPaper: String,
    onStoryClick: (StoryHighlight) -> Unit,
) {
    val activeBrush = Brush.linearGradient(IgStoryGradientColors)
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(stories, key = { it.id }) { story ->
            val isSelected = story.paperKey == selectedPaper
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onStoryClick(story) }
                    .padding(2.dp)
                    .testTag("filter_chip_${story.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .border(
                            width = if (isSelected) 2.5.dp else 1.5.dp,
                            brush = if (isSelected || story.paperKey == null) {
                                activeBrush
                            } else {
                                Brush.linearGradient(listOf(Color(0xFF3A3A46), Color(0xFF525260)))
                            },
                            shape = CircleShape
                        )
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Color(0xFF1F1909) else Color(0xFF101014)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = story.badge,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSelected) SaffronGold else Color.White,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = story.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) SaffronGold else Color(0xFFD1D5DB),
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun RankHeroProgressCard(
    profile: PublicProfile?,
    readIds: Set<String>,
    affairs: List<CurrentAffair>,
    onJumpToQuiz: () -> Unit,
) {
    val points = profile?.points ?: 0L
    val rank = UpscRanks.forPoints(points)
    val progress = UpscRanks.progressFraction(points)
    val nextXpLabel = rank.nextRankXp?.let { "${it - points} XP to next rank" } ?: "Top UPSC Rank Achieved!"

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0A0E)),
        border = BorderStroke(1.dp, Color(0xFF22222B)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CURRENT RANK • ${rank.badgeTag}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SaffronGold
                    )
                    Text(
                        text = rank.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }
                Button(
                    onClick = onJumpToQuiz,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
                    modifier = Modifier.testTag("hero_daily_quiz_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Quiz,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Daily Quiz", style = MaterialTheme.typography.labelMedium)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progress },
                color = SaffronGold,
                trackColor = Color.White.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = nextXpLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${profile?.readCount ?: 0} read • ${profile?.quizzesAnswered ?: 0} Qs • $points XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            GsPaperProgressChart(readIds = readIds, affairs = affairs)
        }
    }
}

@Composable
private fun InstagramAffairPost(
    affair: CurrentAffair,
    isCompleted: Boolean,
    onOpenDetail: () -> Unit,
    onMarkCompleted: () -> Unit,
) {
    var isLiked by remember(affair.id) { mutableStateOf(isCompleted) }
    val ringBrush = Brush.linearGradient(IgStoryGradientColors)
    val handle = remember(affair.topicTag) {
        val tag = affair.topicTag.lowercase()
        when {
            "economy" in tag || "monetary" in tag || "rbi" in tag || "industry" in tag -> "@memeory.economy"
            "polity" in tag || "governance" in tag -> "@memeory.polity"
            "environment" in tag || "climate" in tag -> "@memeory.climate"
            "space" in tag || "sci-tech" in tag -> "@memeory.scitech"
            "international" in tag || "global" in tag || "ir" in tag -> "@memeory.global"
            "society" in tag -> "@memeory.society"
            else -> "@memeory.upsc"
        }
    }
    val (tierCode, tierColor) = remember(affair.paper) {
        when (affair.paper.lowercase()) {
            "easy" -> "EASY" to EmeraldAccent
            "hard" -> "HARD" to RoseHighlight
            else -> "MID" to SaffronGold
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .clickable(onClick = onOpenDetail)
            .testTag("affair_card_${affair.id}")
    ) {
        // 1. Clean Instagram Post Header (categorized by Easy / Intermediate / Hard GS)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .border(1.8.dp, ringBrush, CircleShape)
                        .padding(2.5.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF16161C)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tierCode,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = tierColor,
                        fontSize = 8.5.sp
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = handle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Verified UPSC topic",
                            tint = tierColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "${affair.paper} GS • ${affair.topicTag} • ${affair.dateLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = "${affair.readTimeMinutes}m read",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 2. Post Headline above media
        Text(
            text = affair.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
        )

        // 3. Edge-to-edge Instagram Meme / GIF with Text DIRECTLY ON the Picture
        MemeMediaBox(
            mediaUrl = affair.memeMediaUrl,
            fallbackRes = affair.memeImageRes,
            topOverlayText = affair.memeTopCaption,
            bottomOverlayText = affair.memeBottomCaption,
            overlayStyle = affair.memeOverlayStyle,
            isGif = affair.isAnimatedGif,
            contentDesc = "Meme (${affair.memeTemplateName}) for ${affair.title}",
            compact = true,
            cornerRadiusDp = 0.dp
        )

        // 4. Instagram Action Row (Like, Notes, Bookmark / Claim XP)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { isLiked = !isLiked }) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like meme",
                        tint = if (isLiked) RoseHighlight else Color.White
                    )
                }
                IconButton(onClick = onOpenDetail) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Full UPSC notes",
                        tint = Color.White
                    )
                }
                IconButton(onClick = onOpenDetail) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = "Open brief",
                        tint = Color.White
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Button(
                    onClick = onMarkCompleted,
                    enabled = !isCompleted,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCompleted) EmeraldAccent else SaffronGold,
                        contentColor = Color(0xFF101012),
                        disabledContainerColor = EmeraldAccent.copy(alpha = 0.22f),
                        disabledContentColor = EmeraldAccent
                    ),
                    modifier = Modifier.testTag("complete_affair_button_${affair.id}")
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isCompleted) "Saved • +${affair.xpReward} XP" else "Save +${affair.xpReward} XP",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 5. Compact Data Chart inside post
        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
            ChartCard(chartSpec = affair.chartSpec, compact = true)
        }

        // 6. Instagram Caption + Whole UPSC Explanation Right at the Bottom
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                        append("memeory.upsc ")
                    }
                    withStyle(SpanStyle(color = Color(0xFFE5E7EB))) {
                        append(affair.summary)
                    }
                },
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = Color(0xFF111116),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF23232D)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Why UPSC Cares • ${affair.paper}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SaffronGold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = affair.upscRelevance,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                    if (affair.keyPoints.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        affair.keyPoints.take(3).forEach { point ->
                            Row(
                                modifier = Modifier.padding(vertical = 1.5.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("•", color = EmeraldAccent, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = point,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(
            color = Color(0xFF1A1A22),
            thickness = 0.8.dp,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun AffairDetailSheetContent(
    affair: CurrentAffair,
    isCompleted: Boolean,
    onMarkCompleted: () -> Unit,
    onClose: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "${affair.paper} • ${affair.topicTag}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close detail"
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = affair.title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(12.dp))

        MemeExplainerCard(affair = affair, compact = false)

        Spacer(modifier = Modifier.height(14.dp))

        ChartCard(chartSpec = affair.chartSpec, compact = false)

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = affair.summary,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "Why UPSC Cares",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = affair.upscRelevance,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Key Prelims & Mains Notes",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        affair.keyPoints.forEach { point ->
            Row(
                modifier = Modifier.padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "•",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = point,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = onMarkCompleted,
            enabled = !isCompleted,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isCompleted) EmeraldAccent else SaffronGold,
                contentColor = Color(0xFF101012)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(
                imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.Bolt,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isCompleted) "Completed (+${affair.xpReward} XP Earned)" else "Mark as Read (+${affair.xpReward} XP)",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
