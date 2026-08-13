package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.OnPrimaryContainerPurple
import com.example.ui.theme.OnSurfaceVariantLight

@Composable
fun SummaryCards(
    incomeAmount: String = "5,200.00",
    expenseAmount: String = "3,050.00",
    currency: String = "SAR",
    incomeDateRange: String = "Aug 01 - Aug 25",
    budgetText: String = "Budget: 4,000 SAR",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Income Summary Card
        Card(
            modifier = Modifier
                .weight(1f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFEADDFF)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "INCOME",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = OnPrimaryContainerPurple.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp
                    )
                )
                Text(
                    text = "$incomeAmount $currency",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = IncomeGreen,
                        fontSize = 18.sp
                    )
                )
                Text(
                    text = incomeDateRange,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 10.sp,
                        color = OnSurfaceVariantLight
                    )
                )
            }
        }

        // Expense Summary Card
        Card(
            modifier = Modifier
                .weight(1f)
                .border(
                    width = 1.dp,
                    color = Color(0xFFE7E0EB),
                    shape = RoundedCornerShape(24.dp)
                ),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF6EDFF)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "EXPENSES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = OnPrimaryContainerPurple.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp
                    )
                )
                Text(
                    text = "$expenseAmount $currency",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = ExpenseRed,
                        fontSize = 18.sp
                    )
                )
                Text(
                    text = budgetText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 10.sp,
                        color = OnSurfaceVariantLight
                    )
                )
            }
        }
    }
}
