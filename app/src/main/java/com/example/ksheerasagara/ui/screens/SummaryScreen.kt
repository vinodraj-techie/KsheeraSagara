package com.example.ksheerasagara.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ksheerasagara.ui.components.PieChart
import com.example.ksheerasagara.ui.components.PieSlice
import com.example.ksheerasagara.ui.theme.*
import com.example.ksheerasagara.ui.viewmodel.DashboardViewModel
import com.example.ksheerasagara.util.CurrencyUtils.toRupees
import com.example.ksheerasagara.util.CurrencyUtils.toRupeesInt
import java.util.*

@Composable
fun SummaryScreen(dashboardViewModel: DashboardViewModel) {
    val state  by dashboardViewModel.uiState.collectAsState()
    val months = listOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")

    val isProfit    = state.netProfit >= 0
    val healthColor = if (isProfit) ProfitGreen else LossRed
    val totalExpenses = state.totalExpenses.takeIf { it > 0 } ?: 1.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF1B5E20), Color(0xFF0D1B0F))))
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Summarize, null, tint = TealLight, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Monthly Summary", style = MaterialTheme.typography.headlineMedium, color = OnDark, fontWeight = FontWeight.Bold)
                }
                Text(
                    "${months[state.selectedMonth]} ${state.selectedYear}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TealLight
                )
            }
        }

        // ── Financial Health Badge ──────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape  = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isProfit) Color(0xFF0A2E0A) else Color(0xFF2E0A0A)
            ),
            border = BorderStroke(1.dp, healthColor.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    if (isProfit) "✅ PROFITABLE MONTH" else "⚠️ LOSS MONTH",
                    style = MaterialTheme.typography.labelLarge,
                    color = healthColor,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    state.netProfit.toRupeesInt(),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = healthColor
                )
                Text("Net Profit / Loss", style = MaterialTheme.typography.bodySmall, color = OnDarkSecondary)
            }
        }

        // ── Income vs Expense ───────────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            shape  = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Financial Overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = OnDark)
                Spacer(Modifier.height(16.dp))

                SummaryRow("Total Milk Income",  state.totalIncome.toRupeesInt(),    ProfitGreen,   Icons.Filled.ArrowUpward)
                HorizontalDivider(color = Divider, modifier = Modifier.padding(vertical = 8.dp))
                SummaryRow("Total Expenses",     state.totalExpenses.toRupeesInt(),   LossRed,       Icons.Filled.ArrowDownward)
                HorizontalDivider(color = Divider, modifier = Modifier.padding(vertical = 8.dp))
                SummaryRow("Milk Produced",      "%.2f L".format(state.totalLiters), IncomeBlue,    Icons.Filled.WaterDrop)
                HorizontalDivider(color = Divider, modifier = Modifier.padding(vertical = 8.dp))
                SummaryRow("Profit per Liter",   state.profitPerLiter.toRupees(),     healthColor,   Icons.Filled.ShowChart)
            }
        }

        // ── Expense Breakdown Table ─────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape  = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Expense Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = OnDark)
                Spacer(Modifier.height(12.dp))

                ExpenseBreakdownRow("🌿 Fodder",      state.fodderTotal,      FodderColor,   totalExpenses)
                ExpenseBreakdownRow("💊 Medical",     state.medicalTotal,     MedicalColor,  totalExpenses)
                ExpenseBreakdownRow("👷 Labor",       state.laborTotal,       LaborColor,    totalExpenses)
                ExpenseBreakdownRow("⚡ Electricity", state.electricityTotal, TealLight,     totalExpenses)
                ExpenseBreakdownRow("📦 Other",       state.otherTotal,       OtherColor,    totalExpenses)
            }
        }

        // ── Pie Chart ───────────────────────────────────────────────────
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
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Where is the money going?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = OnDark)
                    Spacer(Modifier.height(16.dp))
                    PieChart(slices = pieSlices, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        // ── Actionable Insights ─────────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape  = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1E0A))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lightbulb, null, tint = ExpenseOrange, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Actionable Insights", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = ExpenseOrange)
                }
                Spacer(Modifier.height(12.dp))

                val insights = buildInsights(state.netProfit, state.profitPerLiter,
                    state.fodderTotal, state.medicalTotal, state.totalExpenses, state.totalIncome)

                if (insights.isEmpty()) {
                    Text("Keep recording data to receive personalized insights.", color = OnDarkSecondary, style = MaterialTheme.typography.bodyMedium)
                } else {
                    insights.forEachIndexed { i, insight ->
                        if (i > 0) Spacer(Modifier.height(8.dp))
                        Row {
                            Text("• ", color = TealLight)
                            Text(insight, color = OnDarkSecondary, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        // ── Share Button ────────────────────────────────────────────────
        Button(
            onClick = { /* Share intent can be added here */ },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .height(52.dp),
            shape  = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenMid)
        ) {
            Icon(Icons.Filled.Share, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Share Monthly Report", fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(80.dp))
    }
}

@Composable
private fun SummaryRow(label: String, value: String, color: Color, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = OnDarkSecondary)
        }
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun ExpenseBreakdownRow(label: String, amount: Double, color: Color, total: Double) {
    if (amount <= 0.0) return
    val pct = (amount / total * 100).toInt()
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = OnDarkSecondary)
            Row {
                Text("$pct%", style = MaterialTheme.typography.bodySmall, color = color)
                Spacer(Modifier.width(8.dp))
                Text(amount.toRupeesInt(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = OnDark)
            }
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (pct / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color    = color,
            trackColor = Divider
        )
    }
}

private fun buildInsights(
    netProfit: Double,
    profitPerLiter: Double,
    fodder: Double,
    medical: Double,
    totalExpenses: Double,
    totalIncome: Double
): List<String> {
    val list = mutableListOf<String>()
    if (totalIncome <= 0) return list
    if (netProfit < 0) list.add("You are currently in a loss. Focus on reducing the highest expense category first.")
    if (fodder / totalExpenses > 0.5) list.add("Fodder is >50% of expenses. Growing home fodder like Napier grass can reduce costs by 30–40%.")
    if (medical / totalExpenses > 0.2) list.add("Medical costs are high. Schedule routine vaccinations to prevent expensive treatments.")
    if (profitPerLiter in -5.0..5.0) list.add("Profit per liter is very thin. Evaluate if milk rate negotiations or breed improvement can help.")
    if (profitPerLiter > 15.0) list.add("Excellent profit per liter! Consider expanding the herd to scale income.")
    if (netProfit > 0) list.add("You are profitable this month! Reinvest 20% into better fodder quality for higher fat content.")
    return list
}
