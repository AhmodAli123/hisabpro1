package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.ui.theme.OnSurfaceVariantLight

data class QuickActionItem(
    val title: String,
    val emoji: String,
    val bgColor: Color,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun QuickActionsRow(
    onAddExpense: () -> Unit,
    onAddIncome: () -> Unit,
    onViewReport: () -> Unit,
    onManageCategories: () -> Unit,
    modifier: Modifier = Modifier
) {
    val actions = listOf(
        QuickActionItem("Expense", "➕", Color(0xFFD0BCFF), "quick_add_expense", onAddExpense),
        QuickActionItem("Income", "💸", Color(0xFFE8DEF8), "quick_add_income", onAddIncome),
        QuickActionItem("Report", "📊", Color(0xFFE8DEF8), "quick_view_report", onViewReport),
        QuickActionItem("Category", "📁", Color(0xFFE8DEF8), "quick_categories", onManageCategories)
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        actions.forEach { action ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(action.bgColor)
                        .clickable { action.onClick() }
                        .testTag(action.testTag),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = action.emoji,
                        fontSize = 24.sp
                    )
                }
                Text(
                    text = action.title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = OnSurfaceVariantLight,
                        fontSize = 11.sp
                    )
                )
            }
        }
    }
}
