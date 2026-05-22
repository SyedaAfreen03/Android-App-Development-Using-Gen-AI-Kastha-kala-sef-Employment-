package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun FurnitureBlueprint(
    category: String,
    modifier: Modifier = Modifier,
    sketchColor: Color = MaterialTheme.colorScheme.primary,
    accentColor: Color = MaterialTheme.colorScheme.secondary,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(1.5.dp, sketchColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
    ) {
        // Draw wood grid watermark background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            
            // Draw grid lines (carpenter's blueprint paper)
            val gridSpacing = 24.dp.toPx()
            val gridPaint = Paint().asFrameworkPaint().apply {
                color = sketchColor.copy(alpha = 0.05f).toArgb()
                strokeWidth = 1f
            }
            
            var x = 0f
            while (x < width) {
                drawLine(
                    color = sketchColor.copy(alpha = 0.05f),
                    start = Offset(x, 0f),
                    end = Offset(x, height),
                    strokeWidth = 1f
                )
                x += gridSpacing
            }
            
            var y = 0f
            while (y < height) {
                drawLine(
                    color = sketchColor.copy(alpha = 0.05f),
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )
                y += gridSpacing
            }

            // Draw content based on category
            when (category.lowercase()) {
                "bed" -> drawBedDraft(sketchColor, accentColor)
                "sofa" -> drawSofaDraft(sketchColor, accentColor)
                "cabinet" -> drawCabinetDraft(sketchColor, accentColor)
                "dining table", "table" -> drawTableDraft(sketchColor, accentColor)
                else -> drawGeneralDraft(sketchColor, accentColor)
            }
        }
    }
}

private fun DrawScope.drawBedDraft(primary: Color, accent: Color) {
    val w = size.width
    val h = size.height
    
    // Wood color gradients
    val woodGrad = Brush.verticalGradient(listOf(primary, accent))
    
    // Draw wood grain details (Background Headboard)
    drawRoundRect(
        brush = woodGrad,
        topLeft = Offset(w * 0.1f, h * 0.15f),
        size = Size(w * 0.8f, h * 0.4f),
        cornerRadius = CornerRadius(16f, 16f),
        alpha = 0.85f
    )
    
    // Headboard patterns / carvings
    drawRect(
        color = Color.White.copy(alpha = 0.15f),
        topLeft = Offset(w * 0.15f, h * 0.2f),
        size = Size(w * 0.7f, h * 0.12f),
        style = Stroke(width = 2.dp.toPx())
    )
    
    for (i in 0..4) {
        val lineX = w * (0.23f + i * 0.12f)
        drawLine(
            color = Color.White.copy(alpha = 0.2f),
            start = Offset(lineX, h * 0.2f),
            end = Offset(lineX, h * 0.32f),
            strokeWidth = 2.dp.toPx()
        )
    }

    // Outer framing pillars (Headboard posts)
    drawRoundRect(
        color = primary,
        topLeft = Offset(w * 0.06f, h * 0.1f),
        size = Size(w * 0.07f, h * 0.5f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = primary,
        topLeft = Offset(w * 0.87f, h * 0.1f),
        size = Size(w * 0.07f, h * 0.5f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Bed Mattress (Cream contrast)
    drawRoundRect(
        color = Color(0xFFF1EAE0),
        topLeft = Offset(w * 0.12f, h * 0.45f),
        size = Size(w * 0.76f, h * 0.3f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    
    // Pillars (Footboard)
    drawRoundRect(
        color = primary,
        topLeft = Offset(w * 0.09f, h * 0.6f),
        size = Size(w * 0.06f, h * 0.28f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = primary,
        topLeft = Offset(w * 0.85f, h * 0.6f),
        size = Size(w * 0.06f, h * 0.28f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    
    // Footboard cross rail
    drawRoundRect(
        brush = woodGrad,
        topLeft = Offset(w * 0.12f, h * 0.68f),
        size = Size(w * 0.76f, h * 0.12f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Pillows
    drawRoundRect(
        color = Color.White.copy(alpha = 0.8f),
        topLeft = Offset(w * 0.2f, h * 0.48f),
        size = Size(w * 0.26f, h * 0.1f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.8f),
        topLeft = Offset(w * 0.54f, h * 0.48f),
        size = Size(w * 0.26f, h * 0.1f),
        cornerRadius = CornerRadius(8f, 8f)
    )
}

private fun DrawScope.drawSofaDraft(primary: Color, accent: Color) {
    val w = size.width
    val h = size.height
    val woodGrad = Brush.horizontalGradient(listOf(primary, accent))

    // Main backrest cushion
    drawRoundRect(
        color = Color(0xFFEFE8DE),
        topLeft = Offset(w * 0.15f, h * 0.22f),
        size = Size(w * 0.7f, h * 0.35f),
        cornerRadius = CornerRadius(24f, 24f)
    )
    
    // Backrest vertical seams
    drawLine(
        color = primary.copy(alpha = 0.3f),
        start = Offset(w * 0.38f, h * 0.24f),
        end = Offset(w * 0.38f, h * 0.55f),
        strokeWidth = 3f
    )
    drawLine(
        color = primary.copy(alpha = 0.3f),
        start = Offset(w * 0.62f, h * 0.24f),
        end = Offset(w * 0.62f, h * 0.55f),
        strokeWidth = 3f
    )

    // Solid Wood Side Arms (Artisanal joints)
    drawRoundRect(
        brush = woodGrad,
        topLeft = Offset(w * 0.08f, h * 0.4f),
        size = Size(w * 0.1f, h * 0.45f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        brush = woodGrad,
        topLeft = Offset(w * 0.82f, h * 0.4f),
        size = Size(w * 0.1f, h * 0.45f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    
    // Flat armrest cap
    drawRoundRect(
        color = primary,
        topLeft = Offset(w * 0.06f, h * 0.38f),
        size = Size(w * 0.14f, h * 0.05f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = primary,
        topLeft = Offset(w * 0.8f, h * 0.38f),
        size = Size(w * 0.14f, h * 0.05f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Main bottom seating cushion
    drawRoundRect(
        color = Color(0xFFEAE2D5),
        topLeft = Offset(w * 0.14f, h * 0.52f),
        size = Size(w * 0.72f, h * 0.22f),
        cornerRadius = CornerRadius(16f, 16f)
    )

    // Bottom solid timber apron (Base frame)
    drawRect(
        brush = woodGrad,
        topLeft = Offset(w * 0.1f, h * 0.72f),
        size = Size(w * 0.8f, h * 0.06f)
    )

    // Wood Legs with beautiful tapered styling
    val legPath1 = Path().apply {
        moveTo(w * 0.15f, h * 0.78f)
        lineTo(w * 0.12f, h * 0.9f)
        lineTo(w * 0.18f, h * 0.9f)
        lineTo(w * 0.19f, h * 0.78f)
        close()
    }
    drawPath(path = legPath1, color = primary)

    val legPath2 = Path().apply {
        moveTo(w * 0.81f, h * 0.78f)
        lineTo(w * 0.82f, h * 0.9f)
        lineTo(w * 0.88f, h * 0.9f)
        lineTo(w * 0.85f, h * 0.78f)
        close()
    }
    drawPath(path = legPath2, color = primary)
    
    // Mid support leg
    drawRect(
        color = primary.copy(alpha = 0.8f),
        topLeft = Offset(w * 0.48f, h * 0.78f),
        size = Size(w * 0.04f, h * 0.1f)
    )
}

private fun DrawScope.drawCabinetDraft(primary: Color, accent: Color) {
    val w = size.width
    val h = size.height
    val woodGrad = Brush.verticalGradient(listOf(primary, accent))

    // Main cabinet body box
    drawRoundRect(
        brush = woodGrad,
        topLeft = Offset(w * 0.18f, h * 0.12f),
        size = Size(w * 0.64f, h * 0.7f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    
    // Top crown plating
    drawRect(
        color = primary,
        topLeft = Offset(w * 0.15f, h * 0.08f),
        size = Size(w * 0.7f, h * 0.05f)
    )

    // Left door bounding panel
    drawRect(
        color = Color.White.copy(alpha = 0.1f),
        topLeft = Offset(w * 0.22f, h * 0.16f),
        size = Size(w * 0.26f, h * 0.44f),
        style = Stroke(width = 2.dp.toPx())
    )
    
    // Right door bounding panel
    drawRect(
        color = Color.White.copy(alpha = 0.1f),
        topLeft = Offset(w * 0.52f, h * 0.16f),
        size = Size(w * 0.26f, h * 0.44f),
        style = Stroke(width = 2.dp.toPx())
    )

    // Center divider gap line
    drawLine(
        color = primary.copy(alpha = 0.4f),
        start = Offset(w * 0.5f, h * 0.14f),
        end = Offset(w * 0.5f, h * 0.8f),
        strokeWidth = 2.dp.toPx()
    )

    // Two Drawers at the bottom
    drawRect(
        color = Color.White.copy(alpha = 0.12f),
        topLeft = Offset(w * 0.22f, h * 0.64f),
        size = Size(w * 0.56f, h * 0.08f),
        style = Stroke(width = 1.5.dp.toPx())
    )
    drawRect(
        color = Color.White.copy(alpha = 0.12f),
        topLeft = Offset(w * 0.22f, h * 0.74f),
        size = Size(w * 0.56f, h * 0.08f),
        style = Stroke(width = 1.5.dp.toPx())
    )

    // Brass Knobs (Circles)
    drawCircle(color = Color(0xFFE5C158), radius = 6f, center = Offset(w * 0.44f, h * 0.38f))
    drawCircle(color = Color(0xFFE5C158), radius = 6f, center = Offset(w * 0.56f, h * 0.38f))
    
    // Drawer pull handles
    drawRoundRect(
        color = Color(0xFFE5C158),
        topLeft = Offset(w * 0.45f, h * 0.67f),
        size = Size(w * 0.1f, h * 0.02f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFFE5C158),
        topLeft = Offset(w * 0.45f, h * 0.77f),
        size = Size(w * 0.1f, h * 0.02f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Solid wood feet base
    drawRect(color = primary, topLeft = Offset(w * 0.22f, h * 0.82f), size = Size(w * 0.06f, h * 0.08f))
    drawRect(color = primary, topLeft = Offset(w * 0.72f, h * 0.82f), size = Size(w * 0.06f, h * 0.08f))
}

private fun DrawScope.drawTableDraft(primary: Color, accent: Color) {
    val w = size.width
    val h = size.height
    val woodGrad = Brush.verticalGradient(listOf(primary, accent))

    // Thick slab tabletop (Drawn with organic grains)
    drawRoundRect(
        brush = woodGrad,
        topLeft = Offset(w * 0.1f, h * 0.3f),
        size = Size(w * 0.8f, h * 0.12f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    
    // End grains carvings on table side
    drawLine(
        color = Color.White.copy(alpha = 0.2f),
        start = Offset(w * 0.12f, h * 0.3f),
        end = Offset(w * 0.12f, h * 0.42f),
        strokeWidth = 3f
    )
    drawLine(
        color = Color.White.copy(alpha = 0.2f),
        start = Offset(w * 0.88f, h * 0.3f),
        end = Offset(w * 0.88f, h * 0.42f),
        strokeWidth = 3f
    )

    // Wood grains swirling on table top face
    for (i in 0..2) {
        val yOffset = h * (0.33f + i * 0.03f)
        drawLine(
            color = Color.White.copy(alpha = 0.15f),
            start = Offset(w * 0.18f, yOffset),
            end = Offset(w * 0.82f, yOffset),
            strokeWidth = 1.5.dp.toPx()
        )
    }

    // Heavy trestle carpentry legs (Interlocking joints)
    // Left leg
    val leftLeg = Path().apply {
        moveTo(w * 0.2f, h * 0.42f)
        lineTo(w * 0.15f, h * 0.85f)
        lineTo(w * 0.25f, h * 0.85f)
        lineTo(w * 0.26f, h * 0.42f)
        close()
    }
    drawPath(path = leftLeg, color = primary)

    // Right leg
    val rightLeg = Path().apply {
        moveTo(w * 0.74f, h * 0.42f)
        lineTo(w * 0.75f, h * 0.85f)
        lineTo(w * 0.85f, h * 0.85f)
        lineTo(w * 0.8f, h * 0.42f)
        close()
    }
    drawPath(path = rightLeg, color = primary)
    
    // Horizontal cross-timber stretcher support (Mortised through legs)
    drawRoundRect(
        brush = woodGrad,
        topLeft = Offset(w * 0.22f, h * 0.62f),
        size = Size(w * 0.56f, h * 0.06f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    
    // Key/wedges locking the slot
    drawRect(color = accent, topLeft = Offset(w * 0.21f, h * 0.6f), size = Size(10f, 30f))
    drawRect(color = accent, topLeft = Offset(w * 0.78f, h * 0.6f), size = Size(10f, 30f))
}

private fun DrawScope.drawGeneralDraft(primary: Color, accent: Color) {
    val w = size.width
    val h = size.height
    
    // Draw wood chisel, saw, or artistic compass geometry
    drawCircle(
        color = primary,
        radius = w * 0.2f,
        center = Offset(w * 0.5f, h * 0.5f),
        style = Stroke(width = 3.dp.toPx())
    )
    
    drawLine(
        color = accent,
        start = Offset(w * 0.3f, h * 0.3f),
        end = Offset(w * 0.7f, h * 0.7f),
        strokeWidth = 4.dp.toPx()
    )
    
    drawLine(
        color = primary,
        start = Offset(w * 0.7f, h * 0.3f),
        end = Offset(w * 0.3f, h * 0.7f),
        strokeWidth = 2.dp.toPx()
    )
}
