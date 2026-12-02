package com.rollsempire.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rollsempire.app.ui.theme.StatusCompleted
import com.rollsempire.app.ui.theme.StatusPending
import com.rollsempire.app.ui.theme.StatusPlaced
import com.rollsempire.app.ui.theme.StatusPreparing
import com.rollsempire.app.ui.theme.StatusReady

@Composable
fun StatusChip(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (status) {
        "Pending Confirmation" -> Pair(StatusPending.copy(alpha = 0.15f), StatusPending)
        "Order Placed" -> Pair(StatusPlaced.copy(alpha = 0.15f), StatusPlaced)
        "Preparing" -> Pair(StatusPreparing.copy(alpha = 0.15f), StatusPreparing)
        "Ready for Pickup" -> Pair(StatusReady.copy(alpha = 0.15f), StatusReady)
        "Completed" -> Pair(StatusCompleted.copy(alpha = 0.15f), StatusCompleted)
        else -> Pair(Color.Gray.copy(alpha = 0.15f), Color.DarkGray)
    }

    Text(
        text = status,
        color = textColor,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}
