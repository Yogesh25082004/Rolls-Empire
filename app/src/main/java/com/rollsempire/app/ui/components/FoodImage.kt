package com.rollsempire.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rollsempire.app.ui.theme.DarkMaroon
import com.rollsempire.app.ui.theme.DeepBrown
import com.rollsempire.app.ui.theme.GoldAccent
import com.rollsempire.app.ui.theme.MediumBrown
import com.rollsempire.app.ui.theme.SoftCream

@Composable
fun FoodImage(
    category: String,
    imageResName: String,
    modifier: Modifier = Modifier,
    size: Dp = 100.dp
) {
    val (bgGradient, icon, iconTint) = when {
        category.contains("Paneer", ignoreCase = true) -> Triple(
            Brush.linearGradient(listOf(Color(0xFFFFF3E0), Color(0xFFFFE0B2))),
            Icons.Default.Restaurant,
            Color(0xFFE65100)
        )
        category.contains("Chaap", ignoreCase = true) -> Triple(
            Brush.linearGradient(listOf(Color(0xFFFBE9E7), Color(0xFFFFCCBC))),
            Icons.Default.DinnerDining,
            Color(0xFFD84315)
        )
        category.contains("Mushroom", ignoreCase = true) -> Triple(
            Brush.linearGradient(listOf(Color(0xFFEFEBE9), Color(0xD7D7D7))),
            Icons.Default.SoupKitchen,
            Color(0xFF4E342E)
        )
        category.contains("Customised", ignoreCase = true) -> Triple(
            Brush.linearGradient(listOf(Color(0xFFFFF8E1), Color(0xFFFFECB3))),
            Icons.Default.LocalPizza,
            Color(0xFFF57F17)
        )
        else -> Triple(
            Brush.linearGradient(listOf(SoftCream, Color(0xFFE8DCCB))),
            Icons.Default.Fastfood,
            DarkMaroon
        )
    }

    Surface(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp)),
        color = Color.Transparent,
        tonalElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgGradient),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(size * 0.65f)
                    .background(Color.White.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(size * 0.4f)
                )
            }
        }
    }
}
