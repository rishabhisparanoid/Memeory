package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import com.example.data.model.QuizAttemptRecord
import com.example.data.model.QuizQuestion
import com.example.data.model.withShuffledOptions
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.RoseHighlight
import com.example.ui.theme.SaffronGold

@Composable
fun QuizScreen(
    questions: List<QuizQuestion>,
    pastAttempts: List<QuizAttemptRecord>,
    onQuizCompleted: (score: Int, totalQuestions: Int, xpEarned: Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    // 0 = Mixed (Daily + PYQs), 1 = Current Affairs, 2 = UPSC PYQs
    var quizMode by remember { mutableIntStateOf(0) }
    var difficultyFilter by remember { mutableStateOf("All") }
    var sessionNonce by remember { mutableIntStateOf(0) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var checkedAnswer by remember { mutableStateOf(false) }
    var correctCount by remember { mutableIntStateOf(0) }
    var comboCount by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(3) }
    var sessionXp by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    val activeQuestions = remember(questions, quizMode, difficultyFilter, sessionNonce) {
        val byMode = when (quizMode) {
            1 -> questions.filter { it.pyqYear == null }
            2 -> questions.filter { it.pyqYear != null }
            else -> questions
        }.ifEmpty { questions }
        val filtered = if (difficultyFilter == "All") {
            byMode
        } else {
            byMode.filter { it.paper.startsWith(difficultyFilter, ignoreCase = true) }.ifEmpty { byMode }
        }
        filtered.mapIndexed { idx, q ->
            q.withShuffledOptions(kotlin.random.Random(sessionNonce * 97 + idx + 13))
        }
    }
    val total = activeQuestions.size.coerceAtLeast(1)
    val safeIndex = currentIndex.coerceIn(0, total - 1)

    fun resetSession(newMode: Int = quizMode, newDifficulty: String = difficultyFilter) {
        quizMode = newMode
        difficultyFilter = newDifficulty
        sessionNonce++
        currentIndex = 0
        selectedOption = null
        checkedAnswer = false
        correctCount = 0
        comboCount = 0
        hearts = 3
        sessionXp = 0
        isFinished = false
    }

    AnimatedContent(
        targetState = isFinished,
        transitionSpec = {
            (fadeIn(tween(260)) + slideInVertically(tween(280, easing = FastOutSlowInEasing)) { it / 10 })
                .togetherWith(fadeOut(tween(180)))
        },
        label = "quizFinishTransition",
        modifier = modifier.fillMaxSize()
    ) { finished ->
        if (finished) {
            QuizSummaryView(
                score = correctCount,
                total = total,
                xpEarned = sessionXp,
                pastAttempts = pastAttempts,
                onPlayAgain = { resetSession() }
            )
            return@AnimatedContent
        }

        val question = activeQuestions[safeIndex]
        val progress by animateFloatAsState(
            targetValue = (safeIndex + if (checkedAnswer) 1 else 0).toFloat() / total.toFloat(),
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "quizProgress"
        )
        val isCorrect = selectedOption == question.correctIndex

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Quiz Mode Selector: Mixed / Current Affairs / PYQs
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    listOf("All Mix", "Current Affairs", "UPSC PYQs").forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = quizMode == idx,
                            onClick = { if (quizMode != idx) resetSession(newMode = idx) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                            modifier = Modifier.testTag("quiz_mode_$idx")
                        ) {
                            Text(label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                // GS Difficulty Filter: All / Easy / Intermediate / Hard
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    items(listOf("All", "Easy", "Intermediate", "Hard")) { tier ->
                        val chipColor = when (tier) {
                            "Easy" -> EmeraldAccent
                            "Intermediate" -> SaffronGold
                            "Hard" -> RoseHighlight
                            else -> Color.White
                        }
                        FilterChip(
                            selected = difficultyFilter == tier,
                            onClick = { if (difficultyFilter != tier) resetSession(newDifficulty = tier) },
                            label = { Text(if (tier == "All") "All Levels" else tier) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = chipColor,
                                selectedLabelColor = Color(0xFF101012)
                            ),
                            modifier = Modifier.testTag("quiz_diff_$tier")
                        )
                    }
                }

                // Duolingo-style Top Progress & Hearts Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val comboScale by animateFloatAsState(
                        targetValue = if (comboCount > 0) 1.06f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "comboScale"
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.graphicsLayer {
                            scaleX = comboScale
                            scaleY = comboScale
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Combo",
                                tint = SaffronGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${comboCount}x",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0.06f, 1f) },
                        color = EmeraldAccent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .height(12.dp)
                            .clip(CircleShape)
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = "Hearts remaining",
                            tint = CoralAlert,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "$hearts",
                            style = MaterialTheme.typography.labelLarge,
                            color = CoralAlert
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                AnimatedContent(
                    targetState = question,
                    transitionSpec = {
                        (fadeIn(tween(260)) + slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { it / 4 })
                            .togetherWith(
                                fadeOut(tween(180)) + slideOutHorizontally(tween(200)) { -it / 4 }
                            )
                    },
                    label = "questionTransition"
                ) { activeQuestion ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val pillColor = when {
                                    activeQuestion.paper.startsWith("Easy", ignoreCase = true) -> EmeraldAccent
                                    activeQuestion.paper.startsWith("Hard", ignoreCase = true) -> RoseHighlight
                                    else -> SaffronGold
                                }
                                Surface(
                                    color = pillColor.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, pillColor.copy(alpha = 0.55f))
                                ) {
                                    Text(
                                        text = activeQuestion.paper,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = pillColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                if (activeQuestion.pyqYear != null) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.tertiaryContainer,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.65f))
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.HistoryEdu,
                                                contentDescription = null,
                                                tint = SaffronGold,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "PYQ ${activeQuestion.pyqYear}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "Q${safeIndex + 1}/$total • +$sessionXp XP",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = activeQuestion.prompt,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (activeQuestion.statements.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            activeQuestion.statements.forEach { st ->
                                                Text(
                                                    text = st,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                // Source Attribution Pill
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoStories,
                                            contentDescription = "Question source",
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = activeQuestion.sourceLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        activeQuestion.options.forEachIndexed { idx, option ->
                            val isSelected = selectedOption == idx
                            val optionScale by animateFloatAsState(
                                targetValue = if (isSelected && !checkedAnswer) 1.015f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "optionScale_$idx"
                            )
                            val borderColor = when {
                                !checkedAnswer && isSelected -> MaterialTheme.colorScheme.primary
                                checkedAnswer && idx == activeQuestion.correctIndex -> EmeraldAccent
                                checkedAnswer && isSelected && idx != activeQuestion.correctIndex -> CoralAlert
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            }
                            val bgColor = when {
                                !checkedAnswer && isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                checkedAnswer && idx == activeQuestion.correctIndex -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                checkedAnswer && isSelected && idx != activeQuestion.correctIndex -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                                else -> MaterialTheme.colorScheme.surface
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = bgColor,
                                border = BorderStroke(
                                    if (isSelected || (checkedAnswer && idx == activeQuestion.correctIndex)) 2.dp else 1.dp,
                                    borderColor
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                                    .graphicsLayer {
                                        scaleX = optionScale
                                        scaleY = optionScale
                                    }
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(enabled = !checkedAnswer) { selectedOption = idx }
                                    .testTag("quiz_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) borderColor else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = ('A' + idx).toString(),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = checkedAnswer,
                    enter = fadeIn(tween(220)) + slideInVertically(
                        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
                    ) { it / 3 }
                ) {
                    Surface(
                        color = if (isCorrect) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = if (isCorrect) EmeraldAccent else CoralAlert
                                )
                                Text(
                                    text = if (isCorrect) "Sahi Jawab! +${question.xpReward} XP" else "Needs Revision",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCorrect) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isCorrect) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = question.sourceLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = (if (isCorrect) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer)
                                    .copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (!checkedAnswer) {
                        checkedAnswer = true
                        if (selectedOption == question.correctIndex) {
                            correctCount++
                            comboCount++
                            sessionXp += question.xpReward.toInt() + (if (comboCount >= 2) 5 else 0)
                        } else {
                            comboCount = 0
                            hearts = (hearts - 1).coerceAtLeast(0)
                        }
                    } else {
                        if (safeIndex + 1 < total) {
                            currentIndex = safeIndex + 1
                            selectedOption = null
                            checkedAnswer = false
                        } else {
                            val finalXp = sessionXp.toLong().coerceAtLeast(10L)
                            onQuizCompleted(correctCount, total, finalXp)
                            isFinished = true
                        }
                    }
                },
                enabled = selectedOption != null,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        !checkedAnswer -> MaterialTheme.colorScheme.primary
                        isCorrect -> EmeraldAccent
                        else -> CoralAlert
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("quiz_action_button")
            ) {
                Text(
                    text = when {
                        !checkedAnswer -> "Check Answer"
                        safeIndex + 1 < total -> "Continue"
                        else -> "Finish Quiz"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun QuizSummaryView(
    score: Int,
    total: Int,
    xpEarned: Int,
    pastAttempts: List<QuizAttemptRecord>,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accuracy = ((score.toFloat() / total.toFloat()) * 100).toInt()
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Quiz complete",
                            tint = SaffronGold,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Quiz Complete!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "You scored $score / $total ($accuracy% accuracy)",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = "+$xpEarned XP",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text("Earned", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldAccent)
                                Text(
                                    text = "$accuracy%",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text("Accuracy", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onPlayAgain,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Practice Again")
                    }
                }
            }
        }

        if (pastAttempts.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Recent Quiz History (${pastAttempts.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        pastAttempts.take(5).forEach { attempt ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${attempt.score}/${attempt.totalQuestions} Correct",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "+${attempt.xpEarned} XP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldAccent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
