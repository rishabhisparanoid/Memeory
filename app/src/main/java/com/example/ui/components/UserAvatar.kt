package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.min

@Composable
fun UserAvatar(
    displayName: String,
    avatarBase64: String,
    avatarIndex: Long,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MaterialTheme.typography.titleSmall,
    borderColor: Color? = null,
    borderWidth: Dp = 1.5.dp,
) {
    val decodedBitmap = remember(avatarBase64) {
        if (avatarBase64.isBlank()) {
            null
        } else {
            runCatching {
                val bytes = Base64.decode(avatarBase64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
        }
    }

    val avatarColor = AvatarPalette[((avatarIndex.toInt()).coerceAtLeast(0)) % AvatarPalette.size]
    val initials = displayName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "MM" }

    val baseModifier = modifier
        .clip(CircleShape)
        .then(
            if (borderColor != null) Modifier.border(borderWidth, borderColor, CircleShape)
            else Modifier
        )

    if (decodedBitmap != null) {
        Box(modifier = baseModifier) {
            Image(
                bitmap = decodedBitmap,
                contentDescription = "$displayName profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        Box(
            modifier = baseModifier.background(avatarColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                style = textStyle,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

suspend fun encodeAvatarUriToBase64(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    runCatching {
        val resolver = context.applicationContext.contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val origW = boundsOpts.outWidth
        val origH = boundsOpts.outHeight
        if (origW <= 0 || origH <= 0) return@runCatching null

        var sampleSize = 1
        val minDim = min(origW, origH)
        while (minDim / sampleSize > 320) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val raw = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return@runCatching null

        val cropSize = min(raw.width, raw.height)
        val xOffset = max(0, (raw.width - cropSize) / 2)
        val yOffset = max(0, (raw.height - cropSize) / 2)
        val square = Bitmap.createBitmap(raw, xOffset, yOffset, cropSize, cropSize)
        if (square !== raw) raw.recycle()

        val scaled = Bitmap.createScaledBitmap(square, 160, 160, true)
        if (scaled !== square) square.recycle()

        var quality = 78
        var encoded = ""
        while (quality >= 40) {
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            if (b64.length <= 75_000) {
                encoded = b64
                break
            }
            quality -= 12
        }
        scaled.recycle()
        encoded.ifBlank { null }
    }.getOrNull()
}
