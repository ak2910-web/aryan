package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ml.RiskLevel
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberLight
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.TealDark
import com.example.ui.theme.TealGreen
import com.example.ui.theme.TealLight

@Composable
fun RiskBadge(
    riskLevel: RiskLevel,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val (bgColor, textColor, icon) = when (riskLevel) {
        RiskLevel.EXCELLENT -> Triple(EmeraldLight, EmeraldDark, Icons.Default.CheckCircle)
        RiskLevel.GOOD -> Triple(TealLight, TealDark, Icons.Default.Info)
        RiskLevel.AVERAGE -> Triple(AmberLight, AmberDark, Icons.Default.Warning)
        RiskLevel.AT_RISK -> Triple(CrimsonLight, CrimsonDark, Icons.Default.Error)
    }

    Row(
        modifier = modifier
            .testTag("risk_badge_${riskLevel.name.lowercase()}")
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(horizontal = if (compact) 8.dp else 10.dp, vertical = if (compact) 3.dp else 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = riskLevel.label,
            tint = textColor,
            modifier = Modifier.size(if (compact) 12.dp else 14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = if (compact) {
                when (riskLevel) {
                    RiskLevel.EXCELLENT -> "Excellent"
                    RiskLevel.GOOD -> "Good"
                    RiskLevel.AVERAGE -> "Average"
                    RiskLevel.AT_RISK -> "At-Risk"
                }
            } else riskLevel.label,
            color = textColor,
            fontSize = if (compact) 11.sp else 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun GradePill(
    grade: String,
    score: Double,
    modifier: Modifier = Modifier
) {
    val pillColor = when {
        score >= 88.0 -> EmeraldGreen
        score >= 75.0 -> TealGreen
        score >= 60.0 -> AmberWarning
        else -> CrimsonDanger
    }

    Box(
        modifier = modifier
            .testTag("grade_pill_$grade")
            .clip(RoundedCornerShape(8.dp))
            .background(pillColor.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(pillColor)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "$grade (${score.toInt()}%)",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = pillColor
            )
        }
    }
}
