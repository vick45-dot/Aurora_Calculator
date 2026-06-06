package com.example.aurora.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aurora.ui.theme.*

enum class KeyStyle { Digit, Function, Operator, Equals, Danger }

@Composable
fun CalcKey(
    label: String,
    style: KeyStyle,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "press"
    )

    val bg: Brush = when (style) {
        KeyStyle.Digit -> Brush.verticalGradient(listOf(Glass, Glass))
        KeyStyle.Function -> Brush.verticalGradient(listOf(GlassLight, Glass))
        KeyStyle.Operator -> Brush.verticalGradient(listOf(AccentSoft, Glass))
        KeyStyle.Danger -> Brush.verticalGradient(listOf(Glass, Glass))
        KeyStyle.Equals -> Brush.linearGradient(listOf(Aurora1, Aurora2, Aurora3))
    }
    val textColor: Color = when (style) {
        KeyStyle.Operator -> Aurora2
        KeyStyle.Danger -> Danger
        KeyStyle.Equals -> Ink
        KeyStyle.Function -> Mist
        else -> Snow
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .scale(scale)
            .clip(RoundedCornerShape(28.dp))
            .background(bg)
            .clickable(interactionSource = interaction, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = if (style == KeyStyle.Equals) 30.sp else 26.sp,
            fontWeight = if (style == KeyStyle.Digit) FontWeight.Medium else FontWeight.SemiBold
        )
    }
}
