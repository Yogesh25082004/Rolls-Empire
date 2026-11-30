package com.rollsempire.app.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rollsempire.app.ui.theme.CardBorderCream
import com.rollsempire.app.ui.theme.DarkMaroon
import com.rollsempire.app.ui.theme.DeepBrown
import com.rollsempire.app.ui.theme.GoldAccent
import com.rollsempire.app.ui.theme.SoftCream

@Composable
fun CategoryChip(
    category: String,
    isSelected: Boolean,
    onCategoryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = isSelected,
        onClick = onCategoryClick,
        label = {
            Text(
                text = category,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            )
        },
        shape = RoundedCornerShape(20.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = SoftCream,
            labelColor = DeepBrown,
            selectedContainerColor = DarkMaroon,
            selectedLabelColor = GoldAccent
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = isSelected,
            borderColor = CardBorderCream,
            selectedBorderColor = DarkMaroon
        ),
        modifier = modifier.padding(end = 8.dp)
    )
}
