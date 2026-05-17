package com.example.ksheerasagara.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ksheerasagara.ui.components.PieChart
import com.example.ksheerasagara.ui.components.PieSlice
import com.example.ksheerasagara.ui.components.StatCard
import com.example.ksheerasagara.ui.theme.*
import com.example.ksheerasagara.ui.viewmodel.DashboardViewModel
import com.example.ksheerasagara.util.CurrencyUtils.toRupeesInt
import com.example.ksheerasagara.util.CurrencyUtils.toRupees
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: DashboardViewModel) {
    val state by viewModel.uiState.collectAsState()
    val months = listOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
    val years  = (2023..2027).toList()

    var showMonthPicker by remember { mutableStateOf(false) }

    val isProfit = state.netProfit >= 0
    val healthColor = if (isProfit) ProfitGreen else LossRed
    val healthGradient = if (isProfit)
        Brush.verticalGradient(listOf(Color(0xFF00C853).copy(alpha = 0.12f), Color.Transparent))
    else
        Brush.verticalGradient(listOf(Color(0xFFFF1744).copy(alpha = 0.12f), Color.Transparent))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // ── Header ──────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1B5E20), Color(0xFF0D1B0F))
                    )
                )
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.WaterDrop,
                        contentDescription = null,
                        tint = TealLight,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text  = "ಕ್ಷೀರ ಸಾಗರ",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OnDark,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text  = "Dairy Profit Dashboard",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnDarkSecondary
                )
                Spacer(Modifier.height(16.dp))

                // Month selector
                OutlinedButton(
                    onClick = { showMonthPicker = true },
                    colors  = ButtonDefaults.outlinedButtonColors(contentColor = TealLight),
                    border  = BorderStroke(1.dp, TealAccent)
                ) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${months[state.selectedMonth]} ${state.selectedYear}")
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }

        // ── Financial Health Banner ─────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(healthGradient)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text  = if (isProfit) "● PROFITABLE" else "● IN LOSS",
                        style = MaterialTheme.typography.labelLarge,
                        color = healthColor,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text  = "Net Profit / Loss",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text  = state.netProfit.toRupeesInt(),
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = healthColor
                    )
                }
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(healthColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isProfit) Icons.Filled.TrendingUp else Icons.Filled.TrendingDown,
                        contentDescription = null,
                        tint = healthColor,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        HorizontalDivider(color = Divider, thickness = 1.dp)

        // ── Stat Cards ──────────────────────────────────────────────────
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label    = "Total Income",
                    value    = state.totalIncome.toRupeesInt(),
                    icon     = Icons.Filled.ArrowUpward,
                    tint     = ProfitGreen,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label    = "Total Expenses",
                    value    = state.totalExpenses.toRupeesInt(),
                    icon     = Icons.Filled.ArrowDownward,
                    tint     = LossRed,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label    = "Milk Produced",
                    value    = "%.1f L".format(state.totalLiters),
                    icon     = Icons.Filled.WaterDrop,
                    tint     = IncomeBlue,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label    = "Profit / Liter",
                    value    = state.profitPerLiter.toRupees(),
                    icon     = Icons.Filled.ShowChart,
                    tint     = TealLight,
                    modifier = Modifier.weight(1f),
                    subtitle = if (state.profitPerLiter < 0) "⚠ Loss per liter" else ""
                )
            }
        }

        // ── Expense Pie Chart ───────────────────────────────────────────
        val pieSlices = buildList {
            if (state.fodderTotal      > 0) add(PieSlice("Fodder",      state.fodderTotal,      FodderColor))
            if (state.medicalTotal     > 0) add(PieSlice("Medical",     state.medicalTotal,     MedicalColor))
            if (state.laborTotal       > 0) add(PieSlice("Labor",       state.laborTotal,       LaborColor))
            if (state.electricityTotal > 0) add(PieSlice("Electricity", state.electricityTotal, TealLight))
            if (state.otherTotal       > 0) add(PieSlice("Other",       state.otherTotal,       OtherColor))
        }

        if (pieSlices.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape  = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text  = "Expense Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = OnDark
                    )
                    Spacer(Modifier.height(16.dp))
                    PieChart(
                        slices   = pieSlices,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape  = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text  = "No expenses recorded this month",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ── Tips ────────────────────────────────────────────────────────
        if (state.fodderTotal > state.totalIncome * 0.5 && state.totalIncome > 0) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape  = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A2E1A))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = ExpenseOrange, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("💡 Cost-Saving Tip", style = MaterialTheme.typography.labelLarge, color = ExpenseOrange, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Fodder costs exceed 50% of income. Consider growing home fodder (Napier grass / Maize) to reduce feed costs significantly.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnDarkSecondary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(80.dp))
    }

    // Month picker dialog
    if (showMonthPicker) {
        MonthPickerDialog(
            currentYear  = state.selectedYear,
            currentMonth = state.selectedMonth,
            years        = years,
            months       = months,
            onDismiss    = { showMonthPicker = false },
            onConfirm    = { y, m ->
                viewModel.setMonth(y, m)
                showMonthPicker = false
            }
        )
    }
}

@Composable
private fun MonthPickerDialog(
    currentYear: Int,
    currentMonth: Int,
    years: List<Int>,
    months: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var selYear  by remember { mutableStateOf(currentYear) }
    var selMonth by remember { mutableStateOf(currentMonth) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = CardDark,
        title = { Text("Select Month", color = OnDark) },
        text = {
            Column {
                Text("Year", style = MaterialTheme.typography.labelMedium, color = OnDarkSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    years.forEach { y ->
                        FilterChip(
                            selected = y == selYear,
                            onClick  = { selYear = y },
                            label    = { Text("$y") }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Month", style = MaterialTheme.typography.labelMedium, color = OnDarkSecondary)
                months.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEachIndexed { i, m ->
                            val idx = months.indexOf(m)
                            FilterChip(
                                selected = idx == selMonth,
                                onClick  = { selMonth = idx },
                                label    = { Text(m) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selYear, selMonth) }) {
                Text("Apply", color = GreenLight)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
