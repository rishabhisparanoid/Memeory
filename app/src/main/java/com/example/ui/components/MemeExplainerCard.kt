package com.example.ui.components

import android.content.Context
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import com.example.data.model.CurrentAffair
import com.example.data.model.MemeOverlayStyle
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlin.math.abs

@Composable
fun rememberGifImageLoader(): ImageLoader {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        buildGifImageLoader(context)
    }
}

private fun buildGifImageLoader(context: Context): ImageLoader {
    return ImageLoader.Builder(context)
        .components {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                add(ImageDecoderDecoder.Factory())
            } else {
                add(GifDecoder.Factory())
            }
        }
        .crossfade(true)
        .build()
}

private enum class EditorialOverlayLook {
    IG_CREAM_STICKER_AND_FROST,   // Warm cream story sticker on top + obsidian frosted pill at bottom
    WHISPER_SERIF_CLEAN,          // Playfair Display editorial serif blended straight on visual
    CONDENSED_POSTER_AND_TAPE,    // Condensed Anton/Outfit headline + tilted warm highlight tape punchline
    NOTES_APP_BRAINROT,           // Frosted translucent dark card with SpaceGrotesk/Mono deadpan text
    DARK_GLASS_AND_SERIF,         // Translucent dark IG reel bar on top + italic serif punchline below
}

@Composable
fun MemeExplainerCard(
    affair: CurrentAffair,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    MemeMediaBox(
        mediaUrl = affair.memeMediaUrl,
        fallbackRes = affair.memeImageRes,
        topOverlayText = affair.memeTopCaption,
        bottomOverlayText = affair.memeBottomCaption,
        overlayStyle = affair.memeOverlayStyle,
        isGif = affair.isAnimatedGif,
        contentDesc = affair.title,
        compact = compact,
        cornerRadiusDp = 14.dp,
        modifier = modifier
    )
}

@Composable
fun MemeMediaBox(
    mediaUrl: String?,
    @DrawableRes fallbackRes: Int?,
    topOverlayText: String,
    bottomOverlayText: String,
    overlayStyle: MemeOverlayStyle,
    isGif: Boolean,
    contentDesc: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    cornerRadiusDp: Dp = 14.dp,
) {
    val context = LocalContext.current
    val gifImageLoader = rememberGifImageLoader()
    val fallbackPainter = fallbackRes?.let { painterResource(id = it) }

    val imageRequest = remember(mediaUrl, fallbackRes) {
        ImageRequest.Builder(context)
            .data(mediaUrl?.takeIf { it.isNotBlank() } ?: fallbackRes)
            .crossfade(true)
            .build()
    }

    val variantIndex = remember(topOverlayText, bottomOverlayText, overlayStyle) {
        val seed = abs((topOverlayText + bottomOverlayText).hashCode())
        when (overlayStyle) {
            MemeOverlayStyle.REELS_POV_HEADER -> if (seed % 2 == 0) 0 else 3
            MemeOverlayStyle.WHISPER_REACTION -> if (seed % 2 == 0) 1 else 4
            MemeOverlayStyle.SPLIT_PANEL -> 2
            MemeOverlayStyle.TOP_BOTTOM_CLASSIC -> seed % EditorialOverlayLook.entries.size
        }
    }
    val look = EditorialOverlayLook.entries[variantIndex]
    val topTilt = remember(topOverlayText) {
        when (abs(topOverlayText.hashCode()) % 5) {
            0 -> -1.1f
            1 -> 0.8f
            2 -> -0.5f
            3 -> 0.5f
            else -> 0f
        }
    }
    val bottomTilt = remember(bottomOverlayText) {
        when (abs(bottomOverlayText.hashCode()) % 5) {
            0 -> 0.9f
            1 -> -0.8f
            2 -> 0.4f
            3 -> -0.5f
            else -> 0f
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadiusDp))
            .background(Color(0xFF060608))
    ) {
        AsyncImage(
            model = imageRequest,
            imageLoader = gifImageLoader,
            placeholder = fallbackPainter,
            error = fallbackPainter,
            fallback = fallbackPainter,
            contentDescription = contentDesc,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 215.dp, max = if (compact) 305.dp else 370.dp)
        )

        // Soft feathered edge vignette so the photo/GIF breathes naturally while keeping text crisp
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.50f),
                        0.28f to Color.Transparent,
                        0.68f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.62f)
                    )
                )
        )

        if (topOverlayText.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                when (look) {
                    EditorialOverlayLook.IG_CREAM_STICKER_AND_FROST -> IgPaperSticker(
                        text = topOverlayText,
                        bgColor = Color(0xFFF6F3EC).copy(alpha = 0.94f),
                        textColor = Color(0xFF111114),
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        tiltDeg = topTilt
                    )
                    EditorialOverlayLook.WHISPER_SERIF_CLEAN -> FeatheredEditorialText(
                        text = topOverlayText,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Normal,
                        fontSizeSp = if (compact) 15 else 16,
                        textColor = Color(0xFFFCFBF7)
                    )
                    EditorialOverlayLook.CONDENSED_POSTER_AND_TAPE -> FeatheredEditorialText(
                        text = topOverlayText.uppercase(),
                        fontFamily = AntonFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontStyle = FontStyle.Normal,
                        fontSizeSp = if (compact) 17 else 19,
                        textColor = Color.White,
                        letterSpacingSp = 0.5f
                    )
                    EditorialOverlayLook.NOTES_APP_BRAINROT -> FrostedGlassCaption(
                        text = topOverlayText,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        textColor = Color(0xFFF8FAFC),
                        tiltDeg = topTilt * 0.6f
                    )
                    EditorialOverlayLook.DARK_GLASS_AND_SERIF -> FrostedGlassCaption(
                        text = topOverlayText,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        textColor = Color(0xFFFAF8F5),
                        tiltDeg = 0f
                    )
                }
            }
        }

        if (bottomOverlayText.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                when (look) {
                    EditorialOverlayLook.IG_CREAM_STICKER_AND_FROST -> FrostedGlassCaption(
                        text = bottomOverlayText,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        textColor = Color(0xFFFFFBEB),
                        tiltDeg = bottomTilt
                    )
                    EditorialOverlayLook.WHISPER_SERIF_CLEAN -> FeatheredEditorialText(
                        text = bottomOverlayText,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        fontSizeSp = if (compact) 16 else 18,
                        textColor = Color(0xFFFFF8E7)
                    )
                    EditorialOverlayLook.CONDENSED_POSTER_AND_TAPE -> IgPaperSticker(
                        text = bottomOverlayText,
                        bgColor = SaffronGold.copy(alpha = 0.94f),
                        textColor = Color(0xFF140F02),
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        tiltDeg = bottomTilt
                    )
                    EditorialOverlayLook.NOTES_APP_BRAINROT -> FrostedGlassCaption(
                        text = bottomOverlayText,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        textColor = Color(0xFFE5E7EB),
                        tiltDeg = bottomTilt * 0.5f
                    )
                    EditorialOverlayLook.DARK_GLASS_AND_SERIF -> FeatheredEditorialText(
                        text = bottomOverlayText,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        fontSizeSp = if (compact) 16 else 17,
                        textColor = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun IgPaperSticker(
    text: String,
    bgColor: Color,
    textColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    tiltDeg: Float,
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(9.dp),
        shadowElevation = 3.dp,
        modifier = Modifier
            .widthIn(max = 315.dp)
            .graphicsLayer { rotationZ = tiltDeg }
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                fontSize = 13.5.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            ),
            color = textColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun FrostedGlassCaption(
    text: String,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    textColor: Color,
    tiltDeg: Float,
) {
    Surface(
        color = Color(0xC209090D),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.18f)),
        modifier = Modifier
            .widthIn(max = 325.dp)
            .graphicsLayer { rotationZ = tiltDeg }
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                fontSize = 13.5.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            ),
            color = textColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun FeatheredEditorialText(
    text: String,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    fontStyle: FontStyle,
    fontSizeSp: Int,
    textColor: Color,
    letterSpacingSp: Float = 0.1f,
) {
    val style = TextStyle(
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontStyle = fontStyle,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp + 5).sp,
        textAlign = TextAlign.Center,
        letterSpacing = letterSpacingSp.sp,
        color = textColor,
        shadow = Shadow(
            color = Color.Black.copy(alpha = 0.92f),
            offset = Offset(0f, 2.2f),
            blurRadius = 11f
        )
    )
    Text(
        text = text,
        style = style,
        modifier = Modifier.widthIn(max = 325.dp)
    )
}
