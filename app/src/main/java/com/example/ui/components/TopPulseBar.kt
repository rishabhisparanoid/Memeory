package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PublicProfile
import com.example.data.model.UpscRanks
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GrandHotelBrandFontFamily
import com.example.ui.theme.IgStoryGradientColors
import com.example.ui.theme.RoseHighlight
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.TealChart

val AvatarPalette = listOf(
    Color(0xFFD97706),
    EmeraldAccent,
    RoseHighlight,
    TealChart,
    AmberWarm,
    Color(0xFF52525B),
)

@Composable
fun TopPulseBar(
    profile: PublicProfile?,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val points = profile?.points ?: 0L
    val streak = profile?.streakDays ?: 1L
    val rank = UpscRanks.forPoints(points)
    val displayName = profile?.displayName ?: "Aspirant"
    val storyRingBrush = Brush.linearGradient(IgStoryGradientColors)

    Surface(
        color = Color.Black,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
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
                            .size(40.dp)
                            .border(2.dp, storyRingBrush, CircleShape)
                            .padding(3.dp)
                            .clip(CircleShape)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_upsc_logo),
                            contentDescription = "Official UPSC Emblem",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .clip(CircleShape)
                        )
                    }
                    Column {
                        Text(
                            text = "Memeory",
                            fontFamily = GrandHotelBrandFontFamily,
                            fontSize = 29.sp,
                            lineHeight = 31.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${rank.badgeTag} • ${rank.title}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SaffronGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = Color(0xFF141418),
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF26262F))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Study streak",
                                tint = SaffronGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${streak}d",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        color = Color(0xFF141418),
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF26262F))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = "XP points",
                                tint = SaffronGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "$points",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onProfileClick)
                            .testTag("profile_icon_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .border(2.dp, storyRingBrush, CircleShape)
                                .padding(2.5.dp)
                                .clip(CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            UserAvatar(
                                displayName = displayName,
                                avatarBase64 = profile?.avatarBase64.orEmpty(),
                                avatarIndex = profile?.avatarIndex ?: 0L,
                                borderColor = Color.Transparent,
                                modifier = Modifier.size(33.dp)
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = Color(0xFF1F1F26), thickness = 0.8.dp)
        }
    }
}
