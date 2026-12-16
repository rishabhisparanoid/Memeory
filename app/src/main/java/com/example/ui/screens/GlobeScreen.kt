package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.UpscCurriculumData
import com.example.data.model.CountryNewsItem
import com.example.data.model.GlobeCountry
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.SaffronGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

private data class ProjectedMarker(
    val country: GlobeCountry,
    val screenX: Float,
    val screenY: Float,
    val zDepth: Float,
)

private enum class LandBiome {
    FOREST,
    DESERT,
    BOREAL,
    ICE,
    HIGHLAND,
}

private data class TerrainPatch(
    val biome: LandBiome,
    val vertices: List<Pair<Float, Float>>,
)

private data class MountainRange(
    val baseVertices: List<Pair<Float, Float>>,
    val ridgeCrest: List<Pair<Float, Float>>,
)

private fun subdividePolygon(raw: List<Pair<Float, Float>>, maxStepDeg: Float = 5f): List<Pair<Float, Float>> {
    if (raw.size < 3) return raw
    val out = ArrayList<Pair<Float, Float>>(raw.size * 3)
    for (i in raw.indices) {
        val a = raw[i]
        val b = raw[(i + 1) % raw.size]
        val dLat = b.first - a.first
        val dLon = b.second - a.second
        val steps = max(1, ceil((max(abs(dLat), abs(dLon)) / maxStepDeg).toDouble()).toInt())
        for (s in 0 until steps) {
            val t = s.toFloat() / steps.toFloat()
            out.add((a.first + dLat * t) to (a.second + dLon * t))
        }
    }
    return out
}

private fun subdivideLine(raw: List<Pair<Float, Float>>, maxStepDeg: Float = 4f): List<Pair<Float, Float>> {
    if (raw.size < 2) return raw
    val out = ArrayList<Pair<Float, Float>>(raw.size * 3)
    for (i in 0 until raw.size - 1) {
        val a = raw[i]
        val b = raw[i + 1]
        val dLat = b.first - a.first
        val dLon = b.second - a.second
        val steps = max(1, ceil((max(abs(dLat), abs(dLon)) / maxStepDeg).toDouble()).toInt())
        for (s in 0 until steps) {
            val t = s.toFloat() / steps.toFloat()
            out.add((a.first + dLat * t) to (a.second + dLon * t))
        }
    }
    out.add(raw.last())
    return out
}

// Detailed multi-vertex continental landmasses & biomes for realistic textured Earth
private val landmassPatches: List<TerrainPatch> = listOf(
    // North America (temperate & plains)
    TerrainPatch(
        LandBiome.FOREST,
        subdividePolygon(
            listOf(
                64f to -164f, 68f to -140f, 62f to -125f, 58f to -95f, 52f to -78f,
                47f to -54f, 41f to -70f, 32f to -81f, 25f to -80f, 29f to -85f,
                28f to -96f, 20f to -96f, 21f to -87f, 15f to -84f, 9f to -78f,
                14f to -92f, 22f to -106f, 32f to -117f, 42f to -124f, 50f to -128f,
                58f to -138f, 60f to -152f
            )
        )
    ),
    // Northern Canada / Alaska Boreal Tundra
    TerrainPatch(
        LandBiome.BOREAL,
        subdividePolygon(
            listOf(
                70f to -160f, 71f to -130f, 70f to -95f, 64f to -76f,
                58f to -95f, 62f to -125f, 68f to -142f
            )
        )
    ),
    // Greenland Ice Sheet
    TerrainPatch(
        LandBiome.ICE,
        subdividePolygon(
            listOf(
                82f to -32f, 76f to -20f, 66f to -35f, 60f to -44f,
                68f to -53f, 77f to -68f, 82f to -50f
            )
        )
    ),
    // South America
    TerrainPatch(
        LandBiome.FOREST,
        subdividePolygon(
            listOf(
                11f to -75f, 10f to -62f, 4f to -52f, -2f to -44f, -6f to -35f,
                -15f to -39f, -23f to -42f, -34f to -53f, -42f to -64f, -53f to -69f,
                -54f to -72f, -43f to -74f, -30f to -71f, -18f to -70f, -6f to -81f, 2f to -79f
            )
        )
    ),
    // Europe
    TerrainPatch(
        LandBiome.FOREST,
        subdividePolygon(
            listOf(
                36f to -9f, 43f to -9f, 48f to -4f, 54f to 8f, 58f to 6f,
                69f to 18f, 70f to 30f, 62f to 42f, 48f to 44f, 44f to 34f,
                40f to 26f, 38f to 22f, 42f to 16f, 40f to 14f, 43f to 4f, 37f to -2f
            )
        )
    ),
    // Great Britain & Ireland
    TerrainPatch(
        LandBiome.FOREST,
        subdividePolygon(listOf(58f to -5f, 57f to -2f, 51f to 1f, 50f to -5f, 54f to -6f))
    ),
    // Africa (Green Equatorial & Southern Savanna base)
    TerrainPatch(
        LandBiome.FOREST,
        subdividePolygon(
            listOf(
                36f to -6f, 33f to 11f, 31f to 32f, 20f to 37f, 12f to 44f,
                11f to 51f, 2f to 45f, -10f to 40f, -25f to 33f, -34f to 20f,
                -24f to 14f, -12f to 13f, 4f to 9f, 5f to -4f, 12f to -16f, 24f to -16f
            )
        )
    ),
    // Sahara & Sahel Arid Belt
    TerrainPatch(
        LandBiome.DESERT,
        subdividePolygon(
            listOf(
                34f to -5f, 32f to 12f, 30f to 32f, 16f to 36f,
                13f to 22f, 14f to 0f, 16f to -16f, 25f to -15f
            )
        )
    ),
    // Madagascar
    TerrainPatch(
        LandBiome.FOREST,
        subdividePolygon(listOf(-12f to 49f, -18f to 50f, -25f to 47f, -24f to 44f, -16f to 45f))
    ),
    // Arabian Peninsula (Desert)
    TerrainPatch(
        LandBiome.DESERT,
        subdividePolygon(
            listOf(
                31f to 35f, 30f to 48f, 24f to 56f, 21f to 59f,
                13f to 45f, 16f to 42f, 28f to 34f
            )
        )
    ),
    // Eurasia & Main Asia
    TerrainPatch(
        LandBiome.FOREST,
        subdividePolygon(
            listOf(
                62f to 42f, 70f to 70f, 73f to 110f, 68f to 145f, 62f to 170f,
                55f to 158f, 52f to 140f, 42f to 132f, 35f to 126f, 38f to 120f,
                31f to 122f, 22f to 114f, 18f to 108f, 10f to 105f, 12f to 100f,
                2f to 103f, 8f to 98f, 16f to 96f, 22f to 91f, 20f to 86f,
                13f to 80f, 8f to 77f, 16f to 73f, 22f to 69f, 25f to 62f,
                27f to 56f, 32f to 48f, 40f to 45f, 45f to 38f
            )
        )
    ),
    // Siberia & Northern Eurasia Boreal Belt
    TerrainPatch(
        LandBiome.BOREAL,
        subdividePolygon(
            listOf(
                66f to 58f, 72f to 100f, 69f to 145f, 62f to 172f,
                57f to 138f, 58f to 95f, 58f to 60f
            )
        )
    ),
    // Central Asia & Gobi / Thar Arid Belt
    TerrainPatch(
        LandBiome.DESERT,
        subdividePolygon(
            listOf(
                46f to 56f, 45f to 82f, 42f to 106f, 37f to 96f,
                36f to 76f, 27f to 70f, 28f to 58f, 36f to 54f
            )
        )
    ),
    // Sri Lanka
    TerrainPatch(
        LandBiome.FOREST,
        subdividePolygon(listOf(9.5f to 80.2f, 7.8f to 81.8f, 6.0f to 80.5f, 7.6f to 79.8f))
    ),
    // Japan
    TerrainPatch(
        LandBiome.FOREST,
        subdividePolygon(listOf(44f to 144f, 38f to 141f, 34f to 136f, 32f to 130f, 36f to 136f, 41f to 140f))
    ),
    // Sumatra & Java / Borneo
    TerrainPatch(
        LandBiome.FOREST,
        subdividePolygon(listOf(5f to 95f, 0f to 103f, -7f to 108f, -8f to 114f, -5f to 104f))
    ),
    TerrainPatch(
        LandBiome.FOREST,
        subdividePolygon(listOf(6f to 116f, 1f to 118f, -3f to 115f, -2f to 110f, 3f to 112f))
    ),
    // Australia
    TerrainPatch(
        LandBiome.FOREST,
        subdividePolygon(
            listOf(
                -12f to 131f, -12f to 136f, -15f to 141f, -11f to 142f,
                -20f to 149f, -28f to 153f, -37f to 150f, -38f to 142f,
                -33f to 134f, -35f to 116f, -24f to 113f, -18f to 122f
            )
        )
    ),
    // Australian Outback Desert
    TerrainPatch(
        LandBiome.DESERT,
        subdividePolygon(
            listOf(
                -20f to 120f, -20f to 138f, -29f to 140f, -30f to 123f
            )
        )
    ),
    // New Zealand
    TerrainPatch(
        LandBiome.FOREST,
        subdividePolygon(listOf(-35f to 174f, -41f to 175f, -46f to 168f, -42f to 171f))
    ),
    // Antarctica Ice Cap
    TerrainPatch(
        LandBiome.ICE,
        subdividePolygon(
            listOf(
                -68f to -60f, -72f to 0f, -68f to 60f, -66f to 120f, -72f to 170f,
                -78f to -140f, -73f to -90f
            )
        )
    )
)

// Mountain ranges with rocky highland bases + snow-capped alpine crest strokes
private val mountainRanges: List<MountainRange> = listOf(
    // Himalayas, Karakoram & Tibetan Plateau
    MountainRange(
        baseVertices = subdividePolygon(
            listOf(37f to 73f, 36f to 86f, 33f to 101f, 27f to 96f, 28f to 85f, 31f to 77f)
        ),
        ridgeCrest = subdivideLine(
            listOf(36f to 74f, 33f to 78f, 30f to 82f, 28f to 87f, 28f to 94f)
        )
    ),
    // Rockies (North America)
    MountainRange(
        baseVertices = subdividePolygon(
            listOf(60f to -135f, 52f to -118f, 40f to -107f, 32f to -108f, 38f to -114f, 54f to -126f)
        ),
        ridgeCrest = subdivideLine(
            listOf(59f to -132f, 51f to -117f, 43f to -110f, 36f to -106f)
        )
    ),
    // Andes (South America)
    MountainRange(
        baseVertices = subdividePolygon(
            listOf(8f to -75f, -5f to -77f, -18f to -67f, -35f to -69f, -50f to -72f, -48f to -74f, -20f to -70f, 2f to -78f)
        ),
        ridgeCrest = subdivideLine(
            listOf(6f to -75f, -8f to -76f, -19f to -68f, -33f to -70f, -48f to -73f)
        )
    ),
    // Alps & Caucasus
    MountainRange(
        baseVertices = subdividePolygon(
            listOf(47f to 7f, 47f to 14f, 45f to 13f, 45f to 6f)
        ),
        ridgeCrest = subdivideLine(
            listOf(46f to 7f, 46.5f to 10f, 46.5f to 14f)
        )
    ),
    // Ethiopian Highlands
    MountainRange(
        baseVertices = subdividePolygon(
            listOf(14f to 37f, 11f to 42f, 6f to 39f, 8f to 35f)
        ),
        ridgeCrest = subdivideLine(
            listOf(13f to 38f, 9f to 39f, 6.5f to 38f)
        )
    )
)

// Subtle oceanic mid-ocean ridges / texture lines for sea depth realism
private val oceanCurrentArcs: List<List<Pair<Float, Float>>> = listOf(
    subdivideLine(listOf(45f to -30f, 20f to -40f, 0f to -28f, -30f to -16f)),
    subdivideLine(listOf(25f to 155f, 10f to 175f, -15f to -165f)),
    subdivideLine(listOf(-5f to 65f, -22f to 72f, -38f to 82f)),
    subdivideLine(listOf(10f to 62f, 12f to 70f, 5f to 76f)),
    subdivideLine(listOf(-32f to -105f, -15f to -110f, 5f to -102f))
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlobeScreen(
    countries: List<GlobeCountry>,
    readAffairIds: Set<String>,
    liveCountryNews: Map<String, List<CountryNewsItem>>,
    onCountrySelected: (GlobeCountry) -> Unit,
    onClaimTopicXp: (countryId: String, title: String, paperTag: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedRegion by remember { mutableStateOf("All") }
    var selectedCountry by remember { mutableStateOf(countries.first()) }
    var targetLonDeg by remember { mutableFloatStateOf(countries.first().lonDeg) }
    var targetLatDeg by remember { mutableFloatStateOf(countries.first().latDeg) }
    var zoomScale by remember { mutableFloatStateOf(1f) }

    androidx.compose.runtime.LaunchedEffect(selectedCountry.id) {
        onCountrySelected(selectedCountry)
    }

    val animLon by animateFloatAsState(
        targetValue = targetLonDeg,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "globeLon"
    )
    val animLat by animateFloatAsState(
        targetValue = targetLatDeg,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "globeLat"
    )
    val animZoom by animateFloatAsState(
        targetValue = zoomScale,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "globeZoom"
    )
    val pulseTransition = rememberInfiniteTransition(label = "beaconPulse")
    val beaconPulse by pulseTransition.animateFloat(
        initialValue = 11f,
        targetValue = 22f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beaconRadius"
    )

    val filteredCountries = remember(countries, selectedRegion) {
        if (selectedRegion == "All") countries else countries.filter { it.region == selectedRegion }
    }

    val textMeasurer = rememberTextMeasurer()
    var lastMarkers by remember { mutableStateOf<List<ProjectedMarker>>(emptyList()) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Interactive UPSC Globe",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Drag to spin Earth • Tap any country pin for IR news & topics",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(UpscCurriculumData.globeRegions) { region ->
                    FilterChip(
                        selected = selectedRegion == region,
                        onClick = {
                            selectedRegion = region
                            val firstInRegion = if (region == "All") countries.first() else countries.firstOrNull { it.region == region }
                            firstInRegion?.let {
                                selectedCountry = it
                                targetLonDeg = it.lonDeg
                                targetLatDeg = it.latDeg
                            }
                        },
                        label = { Text(region) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronGold,
                            selectedLabelColor = Color(0xFF1A1200)
                        )
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF040406)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(332.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    targetLonDeg = (targetLonDeg - dragAmount.x * 0.35f / zoomScale)
                                    targetLatDeg = (targetLatDeg + dragAmount.y * 0.3f / zoomScale).coerceIn(-65f, 65f)
                                }
                            }
                            .pointerInput(filteredCountries) {
                                detectTapGestures { tapOffset ->
                                    val hit = lastMarkers
                                        .filter { it.zDepth > 0f }
                                        .minByOrNull { hypot(it.screenX - tapOffset.x, it.screenY - tapOffset.y) }
                                    if (hit != null && hypot(hit.screenX - tapOffset.x, hit.screenY - tapOffset.y) <= 44.dp.toPx()) {
                                        selectedCountry = hit.country
                                        targetLonDeg = hit.country.lonDeg
                                        targetLatDeg = hit.country.latDeg
                                    }
                                }
                            }
                            .testTag("interactive_globe_canvas")
                    ) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val radius = (minOf(size.width, size.height) * 0.43f) * animZoom

                        // Subtle starfield in pure black space
                        val starOffsets = listOf(
                            0.08f to 0.14f, 0.16f to 0.28f, 0.88f to 0.18f, 0.92f to 0.42f,
                            0.12f to 0.78f, 0.24f to 0.88f, 0.84f to 0.82f, 0.72f to 0.12f
                        )
                        starOffsets.forEach { (sx, sy) ->
                            drawCircle(
                                color = Color.White.copy(alpha = 0.32f),
                                radius = 1.2.dp.toPx(),
                                center = Offset(size.width * sx, size.height * sy)
                            )
                        }

                        // Atmospheric Earth halo
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF4BA3C7).copy(alpha = 0.20f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = radius * 1.13f
                            ),
                            radius = radius * 1.13f,
                            center = Offset(cx, cy)
                        )

                        // Deep Realistic Oceanic Bathymetry Sphere
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF1A6C8F),
                                    Color(0xFF0E4566),
                                    Color(0xFF072840),
                                    Color(0xFF031422)
                                ),
                                center = Offset(cx - radius * 0.32f, cy - radius * 0.32f),
                                radius = radius * 1.35f
                            ),
                            radius = radius,
                            center = Offset(cx, cy)
                        )

                        val latRad0 = animLat.toRad()
                        val lonRad0 = animLon.toRad()

                        val sphereClip = Path().apply {
                            addOval(
                                androidx.compose.ui.geometry.Rect(
                                    left = cx - radius,
                                    top = cy - radius,
                                    right = cx + radius,
                                    bottom = cy + radius
                                )
                            )
                        }

                        clipPath(sphereClip) {
                            // Subtle ocean depth ridges & currents
                            val ridgeColor = Color(0xFF338EA8).copy(alpha = 0.24f)
                            oceanCurrentArcs.forEach { arc ->
                                drawProjectedLine(
                                    coords = arc,
                                    latRad0 = latRad0,
                                    lonRad0 = lonRad0,
                                    cx = cx,
                                    cy = cy,
                                    radius = radius,
                                    color = ridgeColor,
                                    strokeWidth = 2.6.dp.toPx()
                                )
                            }

                            // Subtle geographic graticule
                            val gridColor = Color(0xFF88D4E8).copy(alpha = 0.11f)
                            for (lonDeg in -150..180 step 30) {
                                val path = Path()
                                var started = false
                                for (latDeg in -80..80 step 8) {
                                    val p = projectPoint(latDeg.toFloat(), lonDeg.toFloat(), latRad0, lonRad0, cx, cy, radius)
                                    if (p.z > 0f) {
                                        if (!started) {
                                            path.moveTo(p.x, p.y)
                                            started = true
                                        } else {
                                            path.lineTo(p.x, p.y)
                                        }
                                    } else {
                                        started = false
                                    }
                                }
                                drawPath(path, gridColor, style = Stroke(width = 0.8.dp.toPx()))
                            }
                            for (latDeg in -60..60 step 30) {
                                val path = Path()
                                var started = false
                                for (lonDeg in -180..180 step 8) {
                                    val p = projectPoint(latDeg.toFloat(), lonDeg.toFloat(), latRad0, lonRad0, cx, cy, radius)
                                    if (p.z > 0f) {
                                        if (!started) {
                                            path.moveTo(p.x, p.y)
                                            started = true
                                        } else {
                                            path.lineTo(p.x, p.y)
                                        }
                                    } else {
                                        started = false
                                    }
                                }
                                drawPath(path, gridColor, style = Stroke(width = 0.8.dp.toPx()))
                            }

                            // Continental shelf turquoise shallow sea halo under landmasses
                            val shelfStrokeColor = Color(0xFF289CB8).copy(alpha = 0.36f)
                            landmassPatches.filter { it.biome == LandBiome.FOREST || it.biome == LandBiome.ICE }.forEach { patch ->
                                buildSphereWrappedPath(patch.vertices, latRad0, lonRad0, cx, cy, radius)?.let { path ->
                                    drawPath(
                                        path = path,
                                        color = shelfStrokeColor,
                                        style = Stroke(width = 6.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
                                    )
                                }
                            }

                            // Landmass Biome Fills (Forests, Deserts, Boreal, Ice)
                            landmassPatches.forEach { patch ->
                                buildSphereWrappedPath(patch.vertices, latRad0, lonRad0, cx, cy, radius)?.let { path ->
                                    val (fillColor, edgeColor) = when (patch.biome) {
                                        LandBiome.FOREST -> Color(0xFF2E6B3E) to Color(0xFF4A935A).copy(alpha = 0.72f)
                                        LandBiome.DESERT -> Color(0xFFB59258) to Color(0xFFD4B47B).copy(alpha = 0.45f)
                                        LandBiome.BOREAL -> Color(0xFF456649) to Color(0xFF608264).copy(alpha = 0.45f)
                                        LandBiome.ICE -> Color(0xFFDCE6F0) to Color(0xFFFFFFFF).copy(alpha = 0.6f)
                                        LandBiome.HIGHLAND -> Color(0xFF70604E) to Color(0xFF968470).copy(alpha = 0.55f)
                                    }
                                    drawPath(path = path, color = fillColor)
                                    if (patch.biome == LandBiome.FOREST || patch.biome == LandBiome.ICE) {
                                        drawPath(
                                            path = path,
                                            color = edgeColor,
                                            style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round)
                                        )
                                    }
                                }
                            }

                            // Mountain Ranges (Rocky Highlands + Snow-Capped Alpine Ridges)
                            mountainRanges.forEach { range ->
                                buildSphereWrappedPath(range.baseVertices, latRad0, lonRad0, cx, cy, radius)?.let { path ->
                                    drawPath(path = path, color = Color(0xFF6D5D4C).copy(alpha = 0.85f))
                                    drawPath(
                                        path = path,
                                        color = Color(0xFF8F7D6A).copy(alpha = 0.75f),
                                        style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round)
                                    )
                                }
                                drawProjectedLine(
                                    coords = range.ridgeCrest,
                                    latRad0 = latRad0,
                                    lonRad0 = lonRad0,
                                    cx = cx,
                                    cy = cy,
                                    radius = radius,
                                    color = Color(0xFFF1F5F9).copy(alpha = 0.85f),
                                    strokeWidth = 1.9.dp.toPx()
                                )
                            }

                            // 3D Spherical Terminator & Limb Shading for Earth curvature
                            drawCircle(
                                brush = Brush.radialGradient(
                                    0.0f to Color.White.copy(alpha = 0.08f),
                                    0.65f to Color.Transparent,
                                    0.92f to Color.Black.copy(alpha = 0.32f),
                                    1.0f to Color.Black.copy(alpha = 0.62f),
                                    center = Offset(cx - radius * 0.25f, cy - radius * 0.25f),
                                    radius = radius * 1.32f
                                ),
                                radius = radius,
                                center = Offset(cx, cy)
                            )
                        }

                        // Thin atmospheric Earth rim
                        drawCircle(
                            color = Color(0xFF7DD3FC).copy(alpha = 0.35f),
                            radius = radius,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.3.dp.toPx())
                        )

                        // Country Markers
                        val markers = mutableListOf<ProjectedMarker>()
                        filteredCountries.forEach { country ->
                            val p = projectPoint(country.latDeg, country.lonDeg, latRad0, lonRad0, cx, cy, radius)
                            markers.add(ProjectedMarker(country, p.x, p.y, p.z))
                            if (p.z > 0.05f) {
                                val isSel = country.id == selectedCountry.id
                                val pinColor = if (isSel) SaffronGold else EmeraldAccent
                                if (isSel) {
                                    drawCircle(
                                        color = SaffronGold.copy(alpha = 0.34f),
                                        radius = beaconPulse.dp.toPx(),
                                        center = Offset(p.x, p.y)
                                    )
                                }
                                drawCircle(
                                    color = Color.White,
                                    radius = if (isSel) 7.5.dp.toPx() else 5.2.dp.toPx(),
                                    center = Offset(p.x, p.y)
                                )
                                drawCircle(
                                    color = pinColor,
                                    radius = if (isSel) 5.5.dp.toPx() else 3.7.dp.toPx(),
                                    center = Offset(p.x, p.y)
                                )
                                drawCountryLabel(
                                    textMeasurer = textMeasurer,
                                    label = country.isoCode,
                                    x = p.x,
                                    y = p.y - 18.dp.toPx(),
                                    isSelected = isSel
                                )
                            }
                        }
                        lastMarkers = markers
                    }

                    // Zoom Controls (Clean dark obsidian)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Color(0xFF141418).copy(alpha = 0.92f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color(0xFF2B2B34))
                        ) {
                            IconButton(
                                onClick = { zoomScale = (zoomScale + 0.15f).coerceAtMost(1.45f) }
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Zoom in", tint = Color.White)
                            }
                        }
                        Surface(
                            color = Color(0xFF141418).copy(alpha = 0.92f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color(0xFF2B2B34))
                        ) {
                            IconButton(
                                onClick = { zoomScale = (zoomScale - 0.15f).coerceAtLeast(0.8f) }
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Zoom out", tint = Color.White)
                            }
                        }
                    }

                    Surface(
                        color = Color(0xFF141418).copy(alpha = 0.9f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF2B2B34)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Explore,
                                contentDescription = null,
                                tint = SaffronGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${selectedCountry.name} (${selectedCountry.isoCode})",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Quick-select Country Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filteredCountries, key = { it.id }) { country ->
                    val isSel = country.id == selectedCountry.id
                    FilterChip(
                        selected = isSel,
                        onClick = {
                            selectedCountry = country
                            targetLonDeg = country.lonDeg
                            targetLatDeg = country.latDeg
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("${country.isoCode} • ${country.name}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronGold,
                            selectedLabelColor = Color(0xFF1F1300),
                            selectedLeadingIconColor = Color(0xFF1F1300)
                        ),
                        modifier = Modifier.testTag("globe_country_chip_${country.id}")
                    )
                }
            }
        }

        // Selected Country News & UPSC Topics Card
        item {
            AnimatedContent(
                targetState = selectedCountry,
                transitionSpec = {
                    (fadeIn(tween(240)) + slideInVertically(tween(260, easing = FastOutSlowInEasing)) { it / 12 })
                        .togetherWith(fadeOut(tween(150)))
                },
                label = "countryDetailTransition"
            ) { country ->
                val isExplored = "globe_${country.id}" in readAffairIds
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${country.name} • ${country.capital}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Region: ${country.region}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = country.isoCode,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SaffronGold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            country.upscGroupings.forEach { group ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = group,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            color = Color(0xFF141418),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = country.indiaRelationSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Latest News & Developments",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val combinedNews = remember(country.id, liveCountryNews) {
                            liveCountryNews[country.id].orEmpty() + country.newsItems
                        }
                        combinedNews.forEach { item ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = item.paperTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SaffronGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = item.statBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = item.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "High-Yield UPSC Topics",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        country.upscTopics.forEach { topic ->
                            Row(
                                modifier = Modifier.padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("•", color = SaffronGold, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = topic,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                onClaimTopicXp(
                                    country.id,
                                    "${country.name}: ${country.newsItems.firstOrNull()?.title ?: "IR Brief"}",
                                    "IR"
                                )
                            },
                            enabled = !isExplored,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isExplored) EmeraldAccent else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("claim_globe_xp_button")
                        ) {
                            Icon(
                                imageVector = if (isExplored) Icons.Rounded.CheckCircle else Icons.Rounded.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isExplored) "Country Brief Completed" else "Complete Country Brief (+15 XP)")
                        }
                    }
                }
            }
        }
    }
}

private data class Vec3(val x: Float, val y: Float, val z: Float, val xNorm: Float, val yNorm: Float)

private fun Float.toRad(): Float = (this * (PI / 180.0)).toFloat()

private fun projectPoint(
    latDeg: Float,
    lonDeg: Float,
    lat0Rad: Float,
    lon0Rad: Float,
    cx: Float,
    cy: Float,
    radius: Float,
): Vec3 {
    val lat = latDeg.toRad()
    val lon = lonDeg.toRad()
    val dLon = lon - lon0Rad

    val cosLat = cos(lat)
    val sinLat = sin(lat)
    val cosLat0 = cos(lat0Rad)
    val sinLat0 = sin(lat0Rad)

    val xNorm = cosLat * sin(dLon)
    val yNorm = cosLat0 * sinLat - sinLat0 * cosLat * cos(dLon)
    val zNorm = sinLat0 * sinLat + cosLat0 * cosLat * cos(dLon)

    return Vec3(
        x = cx + radius * xNorm,
        y = cy - radius * yNorm,
        z = zNorm,
        xNorm = xNorm,
        yNorm = yNorm
    )
}

private fun buildSphereWrappedPath(
    vertices: List<Pair<Float, Float>>,
    latRad0: Float,
    lonRad0: Float,
    cx: Float,
    cy: Float,
    radius: Float,
): Path? {
    val projected = vertices.map { (lat, lon) ->
        projectPoint(lat, lon, latRad0, lonRad0, cx, cy, radius)
    }
    if (projected.count { it.z > 0.02f } < 2) return null

    val path = Path()
    projected.forEachIndexed { idx, p ->
        val (px, py) = if (p.z >= 0f) {
            p.x to p.y
        } else {
            val normLen = hypot(p.xNorm, p.yNorm).coerceAtLeast(1e-4f)
            val rimX = cx + radius * (p.xNorm / normLen)
            val rimY = cy - radius * (p.yNorm / normLen)
            rimX to rimY
        }
        if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    return path
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawProjectedLine(
    coords: List<Pair<Float, Float>>,
    latRad0: Float,
    lonRad0: Float,
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    strokeWidth: Float,
) {
    val path = Path()
    var started = false
    coords.forEach { (lat, lon) ->
        val p = projectPoint(lat, lon, latRad0, lonRad0, cx, cy, radius)
        if (p.z > 0.02f) {
            if (!started) {
                path.moveTo(p.x, p.y)
                started = true
            } else {
                path.lineTo(p.x, p.y)
            }
        } else {
            started = false
        }
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCountryLabel(
    textMeasurer: TextMeasurer,
    label: String,
    x: Float,
    y: Float,
    isSelected: Boolean,
) {
    val measured = textMeasurer.measure(
        text = label,
        style = TextStyle(
            color = if (isSelected) Color(0xFF1A1200) else Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    )
    val padX = 5.dp.toPx()
    val padY = 2.dp.toPx()
    val w = measured.size.width + padX * 2
    val h = measured.size.height + padY * 2
    val topLeft = Offset(x - w / 2f, y - h / 2f)

    if (topLeft.x >= 0f && topLeft.y >= 0f && topLeft.x + w <= size.width && topLeft.y + h <= size.height) {
        drawRoundRect(
            color = if (isSelected) SaffronGold else Color(0xFF141418).copy(alpha = 0.88f),
            topLeft = topLeft,
            size = androidx.compose.ui.geometry.Size(w, h),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )
        drawText(
            textLayoutResult = measured,
            topLeft = Offset(topLeft.x + padX, topLeft.y + padY)
        )
    }
}
