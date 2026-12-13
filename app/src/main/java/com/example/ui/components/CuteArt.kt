package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.CustomerSpecies
import com.example.model.DecorItemDef
import com.example.model.DecorSlot
import com.example.model.ItemChain

@Composable
fun CraftItemIcon(
    chain: ItemChain,
    tier: Int,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val outline = Color(0xFF4A2E35)
        val strokeW = w * 0.055f

        when (chain) {
            ItemChain.PATISSERIE -> when (tier) {
                1 -> {
                    // Sugar Brioche bun
                    drawOval(
                        color = Color(0xFFF6C28B),
                        topLeft = Offset(w * 0.14f, h * 0.28f),
                        size = Size(w * 0.72f, h * 0.50f)
                    )
                    drawOval(
                        color = Color(0xFFFFE4B5),
                        topLeft = Offset(w * 0.24f, h * 0.34f),
                        size = Size(w * 0.48f, h * 0.22f)
                    )
                    drawOval(
                        color = outline,
                        topLeft = Offset(w * 0.14f, h * 0.28f),
                        size = Size(w * 0.72f, h * 0.50f),
                        style = Stroke(width = strokeW)
                    )
                }
                2 -> {
                    // Berry Cupcake
                    val cup = Path().apply {
                        moveTo(w * 0.24f, h * 0.54f)
                        lineTo(w * 0.76f, h * 0.54f)
                        lineTo(w * 0.68f, h * 0.86f)
                        lineTo(w * 0.32f, h * 0.86f)
                        close()
                    }
                    drawPath(cup, Color(0xFFFFD1DF))
                    drawPath(cup, outline, style = Stroke(width = strokeW))
                    drawOval(
                        color = Color(0xFFFF7AA8),
                        topLeft = Offset(w * 0.18f, h * 0.28f),
                        size = Size(w * 0.64f, h * 0.34f)
                    )
                    drawOval(
                        color = outline,
                        topLeft = Offset(w * 0.18f, h * 0.28f),
                        size = Size(w * 0.64f, h * 0.34f),
                        style = Stroke(width = strokeW)
                    )
                    drawCircle(Color(0xFFE04868), radius = w * 0.10f, center = Offset(w * 0.50f, h * 0.22f))
                    drawCircle(outline, radius = w * 0.10f, center = Offset(w * 0.50f, h * 0.22f), style = Stroke(width = strokeW * 0.8f))
                }
                3 -> {
                    // Strawberry Tart
                    drawRoundRect(
                        color = Color(0xFFF3BA7A),
                        topLeft = Offset(w * 0.16f, h * 0.52f),
                        size = Size(w * 0.68f, h * 0.32f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                    )
                    drawRoundRect(
                        color = Color(0xFFFFF3E0),
                        topLeft = Offset(w * 0.20f, h * 0.42f),
                        size = Size(w * 0.60f, h * 0.16f),
                        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                    )
                    drawCircle(Color(0xFFE84A6F), radius = w * 0.11f, center = Offset(w * 0.38f, h * 0.34f))
                    drawCircle(Color(0xFFE84A6F), radius = w * 0.11f, center = Offset(w * 0.62f, h * 0.34f))
                    drawCircle(Color(0xFF52B788), radius = w * 0.05f, center = Offset(w * 0.50f, h * 0.26f))
                    drawRoundRect(
                        color = outline,
                        topLeft = Offset(w * 0.16f, h * 0.52f),
                        size = Size(w * 0.68f, h * 0.32f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                        style = Stroke(width = strokeW)
                    )
                }
                4 -> {
                    // Macaron Tower
                    val colors = listOf(Color(0xFFA8E6CF), Color(0xFFFFD3B6), Color(0xFFFF8BB2))
                    colors.forEachIndexed { idx, col ->
                        val topY = h * (0.62f - idx * 0.20f)
                        drawRoundRect(
                            color = col,
                            topLeft = Offset(w * (0.20f + idx * 0.04f), topY),
                            size = Size(w * (0.60f - idx * 0.08f), h * 0.18f),
                            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
                        )
                        drawRoundRect(
                            color = outline,
                            topLeft = Offset(w * (0.20f + idx * 0.04f), topY),
                            size = Size(w * (0.60f - idx * 0.08f), h * 0.18f),
                            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
                            style = Stroke(width = strokeW * 0.85f)
                        )
                    }
                }
                else -> {
                    // Tier 5: Royal Mochi Cake
                    drawRoundRect(
                        color = Color(0xFFFFDCE8),
                        topLeft = Offset(w * 0.14f, h * 0.52f),
                        size = Size(w * 0.72f, h * 0.34f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                    )
                    drawRoundRect(
                        color = Color(0xFFFF88B2),
                        topLeft = Offset(w * 0.24f, h * 0.30f),
                        size = Size(w * 0.52f, h * 0.24f),
                        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                    )
                    drawCircle(Color(0xFFFFD166), radius = w * 0.09f, center = Offset(w * 0.50f, h * 0.19f))
                    drawRoundRect(
                        color = outline,
                        topLeft = Offset(w * 0.14f, h * 0.52f),
                        size = Size(w * 0.72f, h * 0.34f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                        style = Stroke(width = strokeW)
                    )
                }
            }

            ItemChain.TEA -> when (tier) {
                1 -> {
                    // Matcha Sprout Leaf
                    drawOval(Color(0xFF6CD4A0), topLeft = Offset(w * 0.22f, h * 0.28f), size = Size(w * 0.42f, h * 0.48f))
                    drawOval(Color(0xFF9BE7C0), topLeft = Offset(w * 0.42f, h * 0.36f), size = Size(w * 0.36f, h * 0.38f))
                    drawOval(outline, topLeft = Offset(w * 0.22f, h * 0.28f), size = Size(w * 0.42f, h * 0.48f), style = Stroke(width = strokeW))
                    drawOval(outline, topLeft = Offset(w * 0.42f, h * 0.36f), size = Size(w * 0.36f, h * 0.38f), style = Stroke(width = strokeW))
                }
                2 -> {
                    // Honey Boba Cup
                    drawRoundRect(
                        color = Color(0xFFF6DFB8),
                        topLeft = Offset(w * 0.26f, h * 0.32f),
                        size = Size(w * 0.48f, h * 0.54f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                    )
                    drawLine(Color(0xFFFF7AA8), Offset(w * 0.56f, h * 0.12f), Offset(w * 0.48f, h * 0.36f), strokeWidth = strokeW * 1.4f, cap = StrokeCap.Round)
                    listOf(0.38f, 0.50f, 0.62f).forEach { px ->
                        drawCircle(outline, radius = w * 0.045f, center = Offset(w * px, h * 0.76f))
                    }
                    drawRoundRect(
                        color = outline,
                        topLeft = Offset(w * 0.26f, h * 0.32f),
                        size = Size(w * 0.48f, h * 0.54f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                        style = Stroke(width = strokeW)
                    )
                }
                3 -> {
                    // Matcha Parfait
                    val glass = Path().apply {
                        moveTo(w * 0.24f, h * 0.38f)
                        lineTo(w * 0.76f, h * 0.38f)
                        lineTo(w * 0.62f, h * 0.84f)
                        lineTo(w * 0.38f, h * 0.84f)
                        close()
                    }
                    drawPath(glass, Color(0xFF8BE0B5))
                    drawPath(glass, outline, style = Stroke(width = strokeW))
                    drawCircle(Color(0xFFFFF8EC), radius = w * 0.16f, center = Offset(w * 0.50f, h * 0.32f))
                    drawCircle(Color(0xFFE04868), radius = w * 0.06f, center = Offset(w * 0.56f, h * 0.22f))
                }
                4 -> {
                    // Rose Teapot Set
                    drawCircle(Color(0xFFFFCFE0), radius = w * 0.28f, center = Offset(w * 0.50f, h * 0.56f))
                    drawCircle(outline, radius = w * 0.28f, center = Offset(w * 0.50f, h * 0.56f), style = Stroke(width = strokeW))
                    drawCircle(Color(0xFFFF88B2), radius = w * 0.09f, center = Offset(w * 0.50f, h * 0.26f))
                    drawLine(outline, Offset(w * 0.22f, h * 0.52f), Offset(w * 0.12f, h * 0.42f), strokeWidth = strokeW, cap = StrokeCap.Round)
                }
                else -> {
                    // Cloud Float
                    drawRoundRect(
                        color = Color(0xFF9CD8FF),
                        topLeft = Offset(w * 0.24f, h * 0.40f),
                        size = Size(w * 0.52f, h * 0.46f),
                        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                    )
                    drawCircle(Color.White, radius = w * 0.16f, center = Offset(w * 0.40f, h * 0.34f))
                    drawCircle(Color.White, radius = w * 0.17f, center = Offset(w * 0.58f, h * 0.32f))
                    drawCircle(Color(0xFFFFD166), radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.20f))
                    drawRoundRect(
                        color = outline,
                        topLeft = Offset(w * 0.24f, h * 0.40f),
                        size = Size(w * 0.52f, h * 0.46f),
                        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                        style = Stroke(width = strokeW)
                    )
                }
            }

            ItemChain.GIFT -> when (tier) {
                1 -> {
                    // Satin Ribbon Bow
                    drawOval(Color(0xFFB8A2FF), topLeft = Offset(w * 0.14f, h * 0.32f), size = Size(w * 0.34f, h * 0.32f))
                    drawOval(Color(0xFFB8A2FF), topLeft = Offset(w * 0.52f, h * 0.32f), size = Size(w * 0.34f, h * 0.32f))
                    drawOval(outline, topLeft = Offset(w * 0.14f, h * 0.32f), size = Size(w * 0.34f, h * 0.32f), style = Stroke(width = strokeW))
                    drawOval(outline, topLeft = Offset(w * 0.52f, h * 0.32f), size = Size(w * 0.34f, h * 0.32f), style = Stroke(width = strokeW))
                    drawCircle(Color(0xFF7D5FD3), radius = w * 0.10f, center = Offset(w * 0.50f, h * 0.48f))
                }
                2 -> {
                    // Bow Hairpin
                    drawRoundRect(Color(0xFFFF88B2), topLeft = Offset(w * 0.18f, h * 0.54f), size = Size(w * 0.64f, h * 0.16f), cornerRadius = CornerRadius(w * 0.08f, w * 0.08f))
                    drawCircle(Color(0xFFFFE599), radius = w * 0.11f, center = Offset(w * 0.50f, h * 0.42f))
                    drawCircle(outline, radius = w * 0.11f, center = Offset(w * 0.50f, h * 0.42f), style = Stroke(width = strokeW))
                }
                3 -> {
                    // Velvet Gift Box
                    drawRoundRect(Color(0xFFD6C5FF), topLeft = Offset(w * 0.20f, h * 0.34f), size = Size(w * 0.60f, h * 0.50f), cornerRadius = CornerRadius(w * 0.08f, w * 0.08f))
                    drawRect(Color(0xFFFF7AA8), topLeft = Offset(w * 0.44f, h * 0.34f), size = Size(w * 0.12f, h * 0.50f))
                    drawRect(Color(0xFFFF7AA8), topLeft = Offset(w * 0.20f, h * 0.52f), size = Size(w * 0.60f, h * 0.12f))
                    drawRoundRect(outline, topLeft = Offset(w * 0.20f, h * 0.34f), size = Size(w * 0.60f, h * 0.50f), cornerRadius = CornerRadius(w * 0.08f, w * 0.08f), style = Stroke(width = strokeW))
                }
                4 -> {
                    // Bunny Plushie
                    drawOval(Color.White, topLeft = Offset(w * 0.30f, h * 0.14f), size = Size(w * 0.16f, h * 0.32f))
                    drawOval(Color.White, topLeft = Offset(w * 0.54f, h * 0.14f), size = Size(w * 0.16f, h * 0.32f))
                    drawCircle(Color.White, radius = w * 0.26f, center = Offset(w * 0.50f, h * 0.58f))
                    drawCircle(outline, radius = w * 0.26f, center = Offset(w * 0.50f, h * 0.58f), style = Stroke(width = strokeW))
                    drawCircle(outline, radius = w * 0.04f, center = Offset(w * 0.42f, h * 0.56f))
                    drawCircle(outline, radius = w * 0.04f, center = Offset(w * 0.58f, h * 0.56f))
                    drawCircle(Color(0xFFFF8CB3), radius = w * 0.055f, center = Offset(w * 0.35f, h * 0.63f))
                    drawCircle(Color(0xFFFF8CB3), radius = w * 0.055f, center = Offset(w * 0.65f, h * 0.63f))
                }
                else -> {
                    // Starlight Tiara
                    val crown = Path().apply {
                        moveTo(w * 0.18f, h * 0.72f)
                        lineTo(w * 0.22f, h * 0.34f)
                        lineTo(w * 0.38f, h * 0.54f)
                        lineTo(w * 0.50f, h * 0.24f)
                        lineTo(w * 0.62f, h * 0.54f)
                        lineTo(w * 0.78f, h * 0.34f)
                        lineTo(w * 0.82f, h * 0.72f)
                        close()
                    }
                    drawPath(crown, Color(0xFFFFD86B))
                    drawPath(crown, outline, style = Stroke(width = strokeW))
                    drawCircle(Color(0xFFFF6B9D), radius = w * 0.07f, center = Offset(w * 0.50f, h * 0.58f))
                }
            }
        }
    }
}

@Composable
fun CustomerAvatar(
    species: CustomerSpecies,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val outline = Color(0xFF4A2E35)
        val strokeW = w * 0.05f

        when (species) {
            CustomerSpecies.BUNNY -> {
                drawOval(species.furColor, topLeft = Offset(w * 0.26f, h * 0.06f), size = Size(w * 0.18f, h * 0.36f))
                drawOval(species.furColor, topLeft = Offset(w * 0.56f, h * 0.06f), size = Size(w * 0.18f, h * 0.36f))
                drawOval(outline, topLeft = Offset(w * 0.26f, h * 0.06f), size = Size(w * 0.18f, h * 0.36f), style = Stroke(width = strokeW))
                drawOval(outline, topLeft = Offset(w * 0.56f, h * 0.06f), size = Size(w * 0.18f, h * 0.36f), style = Stroke(width = strokeW))
            }
            CustomerSpecies.BEAR, CustomerSpecies.PUPPY -> {
                drawCircle(species.furColor, radius = w * 0.14f, center = Offset(w * 0.24f, h * 0.26f))
                drawCircle(species.furColor, radius = w * 0.14f, center = Offset(w * 0.76f, h * 0.26f))
                drawCircle(species.earAccent, radius = w * 0.08f, center = Offset(w * 0.24f, h * 0.26f))
                drawCircle(species.earAccent, radius = w * 0.08f, center = Offset(w * 0.76f, h * 0.26f))
            }
            else -> {
                // Kitty / Fox / Duckling
                val leftEar = Path().apply {
                    moveTo(w * 0.22f, h * 0.38f)
                    lineTo(w * 0.26f, h * 0.12f)
                    lineTo(w * 0.44f, h * 0.30f)
                    close()
                }
                val rightEar = Path().apply {
                    moveTo(w * 0.78f, h * 0.38f)
                    lineTo(w * 0.74f, h * 0.12f)
                    lineTo(w * 0.56f, h * 0.30f)
                    close()
                }
                drawPath(leftEar, species.earAccent)
                drawPath(rightEar, species.earAccent)
                drawPath(leftEar, outline, style = Stroke(width = strokeW))
                drawPath(rightEar, outline, style = Stroke(width = strokeW))
            }
        }

        // Face
        drawOval(
            color = species.furColor,
            topLeft = Offset(w * 0.14f, h * 0.26f),
            size = Size(w * 0.72f, h * 0.64f)
        )
        drawOval(
            color = outline,
            topLeft = Offset(w * 0.14f, h * 0.26f),
            size = Size(w * 0.72f, h * 0.64f),
            style = Stroke(width = strokeW)
        )
        // Eyes
        drawCircle(outline, radius = w * 0.045f, center = Offset(w * 0.37f, h * 0.54f))
        drawCircle(outline, radius = w * 0.045f, center = Offset(w * 0.63f, h * 0.54f))
        // Blush cheeks
        drawCircle(Color(0xFFFF96B9), radius = w * 0.06f, center = Offset(w * 0.27f, h * 0.64f))
        drawCircle(Color(0xFFFF96B9), radius = w * 0.06f, center = Offset(w * 0.73f, h * 0.64f))
        // Nose
        drawCircle(Color(0xFFE05784), radius = w * 0.04f, center = Offset(w * 0.50f, h * 0.60f))
    }
}

@Composable
fun DecorFurnitureIcon(
    decor: DecorItemDef,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val outline = Color(0xFF4A2E35)
        val strokeW = w * 0.05f

        when (decor.slot) {
            DecorSlot.COUNTER -> {
                drawRoundRect(decor.primaryColor, Offset(w * 0.12f, h * 0.40f), Size(w * 0.76f, h * 0.44f), CornerRadius(w * 0.10f, w * 0.10f))
                drawRoundRect(decor.accentColor, Offset(w * 0.10f, h * 0.32f), Size(w * 0.80f, h * 0.14f), CornerRadius(w * 0.07f, w * 0.07f))
                drawRoundRect(Color.White, Offset(w * 0.32f, h * 0.16f), Size(w * 0.28f, h * 0.18f), CornerRadius(w * 0.05f, w * 0.05f))
                drawRoundRect(outline, Offset(w * 0.12f, h * 0.40f), Size(w * 0.76f, h * 0.44f), CornerRadius(w * 0.10f, w * 0.10f), style = Stroke(width = strokeW))
            }
            DecorSlot.SHELF -> {
                drawRoundRect(decor.primaryColor, Offset(w * 0.18f, h * 0.14f), Size(w * 0.64f, h * 0.72f), CornerRadius(w * 0.10f, w * 0.10f))
                drawLine(outline, Offset(w * 0.22f, h * 0.40f), Offset(w * 0.78f, h * 0.40f), strokeWidth = strokeW)
                drawLine(outline, Offset(w * 0.22f, h * 0.64f), Offset(w * 0.78f, h * 0.64f), strokeWidth = strokeW)
                drawCircle(decor.accentColor, radius = w * 0.07f, center = Offset(w * 0.38f, h * 0.30f))
                drawCircle(Color(0xFFFFE599), radius = w * 0.07f, center = Offset(w * 0.60f, h * 0.30f))
                drawRoundRect(outline, Offset(w * 0.18f, h * 0.14f), Size(w * 0.64f, h * 0.72f), CornerRadius(w * 0.10f, w * 0.10f), style = Stroke(width = strokeW))
            }
            DecorSlot.SEATING -> {
                drawOval(decor.primaryColor, Offset(w * 0.20f, h * 0.44f), Size(w * 0.60f, h * 0.20f))
                drawRect(decor.accentColor, Offset(w * 0.46f, h * 0.62f), Size(w * 0.08f, h * 0.22f))
                drawCircle(decor.accentColor, radius = w * 0.10f, center = Offset(w * 0.20f, h * 0.70f))
                drawCircle(decor.accentColor, radius = w * 0.10f, center = Offset(w * 0.80f, h * 0.70f))
                drawOval(outline, Offset(w * 0.20f, h * 0.44f), Size(w * 0.60f, h * 0.20f), style = Stroke(width = strokeW))
            }
            DecorSlot.WINDOW -> {
                drawRoundRect(decor.primaryColor, Offset(w * 0.14f, h * 0.20f), Size(w * 0.72f, h * 0.60f), CornerRadius(w * 0.10f, w * 0.10f))
                drawRoundRect(Color(0xFFEAF7FF), Offset(w * 0.22f, h * 0.28f), Size(w * 0.56f, h * 0.44f), CornerRadius(w * 0.06f, w * 0.06f))
                drawCircle(decor.accentColor, radius = w * 0.07f, center = Offset(w * 0.36f, h * 0.76f))
                drawCircle(decor.accentColor, radius = w * 0.07f, center = Offset(w * 0.64f, h * 0.76f))
                drawRoundRect(outline, Offset(w * 0.14f, h * 0.20f), Size(w * 0.72f, h * 0.60f), CornerRadius(w * 0.10f, w * 0.10f), style = Stroke(width = strokeW))
            }
            DecorSlot.PLUSH -> {
                drawCircle(decor.primaryColor, radius = w * 0.20f, center = Offset(w * 0.36f, h * 0.60f))
                drawCircle(decor.accentColor, radius = w * 0.22f, center = Offset(w * 0.62f, h * 0.56f))
                drawCircle(Color.White, radius = w * 0.14f, center = Offset(w * 0.48f, h * 0.36f))
                drawCircle(outline, radius = w * 0.22f, center = Offset(w * 0.62f, h * 0.56f), style = Stroke(width = strokeW))
            }
            DecorSlot.LIGHTING -> {
                drawLine(outline, Offset(w * 0.50f, h * 0.08f), Offset(w * 0.50f, h * 0.34f), strokeWidth = strokeW)
                val lamp = Path().apply {
                    moveTo(w * 0.24f, h * 0.62f)
                    lineTo(w * 0.76f, h * 0.62f)
                    lineTo(w * 0.64f, h * 0.32f)
                    lineTo(w * 0.36f, h * 0.32f)
                    close()
                }
                drawPath(lamp, decor.primaryColor)
                drawPath(lamp, outline, style = Stroke(width = strokeW))
                drawCircle(decor.accentColor, radius = w * 0.10f, center = Offset(w * 0.50f, h * 0.70f))
            }
        }
    }
}
