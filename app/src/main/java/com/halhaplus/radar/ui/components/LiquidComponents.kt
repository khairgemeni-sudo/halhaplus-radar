package com.halhaplus.radar.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.halhaplus.radar.ui.theme.LocalRadarColors

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    borderAccent: Color? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalRadarColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            colors.glassHighlight,
            borderAccent ?: colors.surfaceBorder
        )
    )

    Surface(
        modifier = modifier
            .shadow(
                elevation = if (colors.isDark) 10.dp else 12.dp,
                shape = shape,
                ambientColor = (borderAccent ?: colors.accent).copy(alpha = 0.25f),
                spotColor = (borderAccent ?: colors.accent).copy(alpha = 0.25f)
            ),
        shape = shape,
        color = colors.surface,
        border = BorderStroke(1.2.dp, borderBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun LiquidPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    startColor: Color? = null,
    endColor: Color? = null,
    textColor: Color? = null,
    outlined: Boolean = false
) {
    val colors = LocalRadarColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "pillBtnScale"
    )

    val c1 = startColor ?: colors.accent
    val c2 = endColor ?: colors.accent2
    val labelColor = textColor ?: if (outlined) c1 else colors.accentContrast
    val pillShape = RoundedCornerShape(999.dp)

    val backgroundBrush = if (outlined) {
        Brush.linearGradient(listOf(colors.surfaceElevated, colors.surface))
    } else {
        Brush.linearGradient(listOf(c1, c2))
    }

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (outlined) 0.8f else 0.55f),
            c1.copy(alpha = 0.65f)
        )
    )

    Box(
        modifier = modifier
            .scale(scale)
            .height(50.dp)
            .shadow(
                elevation = if (outlined) 4.dp else 12.dp,
                shape = pillShape,
                ambientColor = c1.copy(alpha = 0.45f),
                spotColor = c1.copy(alpha = 0.45f)
            )
            .clip(pillShape)
            .background(backgroundBrush)
            .border(1.5.dp, borderBrush, pillShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = labelColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = labelColor
            )
        }
    }
}

@Composable
fun LiquidLinearProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 14.dp
) {
    val colors = LocalRadarColors.current
    val clamped = progress.coerceIn(0f, 1f)
    val pillShape = RoundedCornerShape(999.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(pillShape)
            .background(colors.surfaceElevated)
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    listOf(colors.glassHighlight, colors.surfaceBorder)
                ),
                shape = pillShape
            )
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction = clamped.coerceAtLeast(0.06f))
                .fillMaxHeight()
                .shadow(
                    elevation = 8.dp,
                    shape = pillShape,
                    ambientColor = colors.accent,
                    spotColor = colors.accent
                )
                .clip(pillShape)
                .background(
                    Brush.horizontalGradient(listOf(colors.accent, colors.accent2))
                ),
            contentAlignment = Alignment.CenterEnd
        ) {
            Box(
                modifier = Modifier
                    .padding(end = 2.dp)
                    .size(height - 6.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.92f))
            )
        }
    }
}

@Composable
fun LiquidStepDots(
    totalSteps: Int,
    currentStep: Int,
    modifier: Modifier = Modifier
) {
    val colors = LocalRadarColors.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalSteps) { index ->
            val selected = index == currentStep
            val width by animateDpAsState(
                targetValue = if (selected) 28.dp else 9.dp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                label = "stepDotWidth"
            )
            Box(
                modifier = Modifier
                    .height(9.dp)
                    .width(width)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (selected) {
                            Brush.horizontalGradient(listOf(colors.accent, colors.accent2))
                        } else {
                            Brush.horizontalGradient(
                                listOf(colors.surfaceBorder, colors.surfaceBorder)
                            )
                        }
                    )
            )
        }
    }
}
