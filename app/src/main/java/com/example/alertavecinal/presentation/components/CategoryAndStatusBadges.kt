package com.example.alertavecinal.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.IncidentStatus

@Composable
fun CategoryBadge(category: IncidentCategory, modifier: Modifier = Modifier) {
    val icon = when (category) {
        IncidentCategory.POTHOLE -> Icons.Filled.Warning
        IncidentCategory.LIGHTING -> Icons.Filled.Lightbulb
        IncidentCategory.GARBAGE -> Icons.Filled.Delete
        IncidentCategory.WATER_LEAK -> Icons.Filled.WaterDrop
        IncidentCategory.SECURITY -> Icons.Filled.Security
        IncidentCategory.OTHER -> Icons.Filled.Info
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
            Text(text = category.displayName, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun StatusBadge(status: IncidentStatus, modifier: Modifier = Modifier) {
    val (color, text) = when (status) {
        IncidentStatus.PENDING -> Color(0xFFFFA000) to status.displayName
        IncidentStatus.IN_REVIEW -> Color(0xFF1976D2) to status.displayName
        IncidentStatus.RESOLVED -> Color(0xFF388E3C) to status.displayName
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.2f),
        contentColor = color
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall
        )
    }
}
