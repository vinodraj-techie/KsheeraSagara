package com.example.ksheerasagara.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ksheerasagara.data.entity.MilkEntry
import com.example.ksheerasagara.ui.theme.*
import com.example.ksheerasagara.ui.viewmodel.IncomeViewModel
import com.example.ksheerasagara.util.CurrencyUtils.toRupees
import com.example.ksheerasagara.util.DateUtils.toDisplayDate
import com.example.ksheerasagara.util.DateUtils.todayStart

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomeLogScreen(viewModel: IncomeViewModel) {
    val state   by viewModel.uiState.collectAsState()
    var showForm by remember { mutableStateOf(false) }

    LaunchedEffect(state.successMessage) {
        if (state.successMessage != null) {
            kotlinx.coroutines.delay(2000)
            viewModel.clearMessages()
            showForm = false
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.WaterDrop, null, tint = IncomeBlue, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Income Log", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = OnDark)
                        Text("Daily milk slip entries", style = MaterialTheme.typography.bodySmall, color = OnDarkSecondary)
                    }
                }
            }

            // Snackbar
            state.successMessage?.let {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    colors   = CardDefaults.cardColors(containerColor = ProfitGreen.copy(alpha = 0.15f)),
                    shape    = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, null, tint = ProfitGreen, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(it, color = ProfitGreen, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (showForm) {
                MilkEntryForm(
                    cows = state.cows.map { it.id to it.name },
                    onSave = { entry ->
                        viewModel.addMilkEntry(entry)
                    },
                    onCancel = { showForm = false }
                )
            }

            if (state.entries.isEmpty() && !showForm) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.WaterDrop, null, tint = OnDarkSecondary, modifier = Modifier.size(64.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("No milk entries yet", color = OnDarkSecondary, style = MaterialTheme.typography.bodyLarge)
                        Text("Tap + to add today's milk slip", color = OnDarkSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.entries, key = { it.id }) { entry ->
                        MilkEntryCard(entry = entry, cowName = state.cows.find { it.id == entry.cowId }?.name) {
                            viewModel.deleteMilkEntry(entry)
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }

        // FAB
        if (!showForm) {
            FloatingActionButton(
                onClick = { showForm = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
                containerColor = GreenLight,
                contentColor   = Color.White
            ) {
                Icon(Icons.Filled.Add, "Add milk entry")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MilkEntryForm(
    cows: List<Pair<Long, String>>,
    onSave: (MilkEntry) -> Unit,
    onCancel: () -> Unit
) {
    var liters     by remember { mutableStateOf("") }
    var fatPct     by remember { mutableStateOf("") }
    var snfPct     by remember { mutableStateOf("") }
    var rate       by remember { mutableStateOf("") }
    var notes      by remember { mutableStateOf("") }
    var session    by remember { mutableStateOf("Morning") }
    var selectedCow by remember { mutableStateOf<Long?>(null) }
    var cowExpanded by remember { mutableStateOf(false) }

    val sessions = listOf("Morning", "Evening")

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        shape    = RoundedCornerShape(20.dp),
        colors   = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Add Milk Entry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OnDark)

            // Session toggle
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sessions.forEach { s ->
                    FilterChip(
                        selected = session == s,
                        onClick  = { session = s },
                        label    = { Text(s) },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GreenMid,
                            selectedLabelColor     = OnDark
                        )
                    )
                }
            }

            // Cow picker
            if (cows.isNotEmpty()) {
                ExposedDropdownMenuBox(
                    expanded = cowExpanded,
                    onExpandedChange = { cowExpanded = it }
                ) {
                    OutlinedTextField(
                        value = cows.find { it.first == selectedCow }?.second ?: "Select Cow (Optional)",
                        onValueChange = {},
                        readOnly   = true,
                        label      = { Text("Cow") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(cowExpanded) },
                        modifier   = Modifier.menuAnchor().fillMaxWidth(),
                        colors     = fieldColors()
                    )
                    ExposedDropdownMenu(expanded = cowExpanded, onDismissRequest = { cowExpanded = false }) {
                        DropdownMenuItem(text = { Text("None") }, onClick = { selectedCow = null; cowExpanded = false })
                        cows.forEach { (id, name) ->
                            DropdownMenuItem(text = { Text(name) }, onClick = { selectedCow = id; cowExpanded = false })
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = liters, onValueChange = { liters = it },
                    label = { Text("Liters") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f), singleLine = true,
                    colors = fieldColors()
                )
                OutlinedTextField(
                    value = fatPct, onValueChange = { fatPct = it },
                    label = { Text("Fat %") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f), singleLine = true,
                    colors = fieldColors()
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = snfPct, onValueChange = { snfPct = it },
                    label = { Text("SNF %") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f), singleLine = true,
                    colors = fieldColors()
                )
                OutlinedTextField(
                    value = rate, onValueChange = { rate = it },
                    label = { Text("Rate/L (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f), singleLine = true,
                    colors = fieldColors()
                )
            }
            OutlinedTextField(
                value = notes, onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                colors = fieldColors()
            )

            val l = liters.toDoubleOrNull() ?: 0.0
            val r = rate.toDoubleOrNull() ?: 0.0
            if (l > 0 && r > 0) {
                Text(
                    "Estimated Income: ${(l * r).toRupees()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ProfitGreen, fontWeight = FontWeight.SemiBold
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text("Cancel") }
                Button(
                    onClick = {
                        val lVal = liters.toDoubleOrNull() ?: return@Button
                        val rVal = rate.toDoubleOrNull() ?: return@Button
                        onSave(MilkEntry(
                            cowId       = selectedCow,
                            date        = todayStart(),
                            session     = session,
                            liters      = lVal,
                            fatPercent  = fatPct.toDoubleOrNull() ?: 0.0,
                            snfPercent  = snfPct.toDoubleOrNull() ?: 0.0,
                            ratePerLiter = rVal,
                            totalIncome = lVal * rVal,
                            notes       = notes
                        ))
                    },
                    modifier = Modifier.weight(1f),
                    colors   = ButtonDefaults.buttonColors(containerColor = GreenLight)
                ) { Text("Save Entry") }
            }
        }
    }
}

@Composable
private fun MilkEntryCard(entry: MilkEntry, cowName: String?, onDelete: () -> Unit) {
    Card(
        shape  = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(IncomeBlue.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.WaterDrop, null, tint = IncomeBlue, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(entry.date.toDisplayDate(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = OnDark)
                    Text(entry.totalIncome.toRupees(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = ProfitGreen)
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ChipText("${entry.liters}L", IncomeBlue)
                    ChipText("Fat ${entry.fatPercent}%", TealLight)
                    if (entry.snfPercent > 0) ChipText("SNF ${entry.snfPercent}%", OnDarkSecondary)
                    ChipText(entry.session, OnDarkSecondary)
                }
                if (cowName != null) {
                    Text("🐄 $cowName", style = MaterialTheme.typography.bodySmall, color = OnDarkSecondary)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, null, tint = LossRed.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun ChipText(text: String, color: Color) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = color)
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor   = GreenLight,
    unfocusedBorderColor = Divider,
    focusedLabelColor    = GreenLight,
    cursorColor          = GreenLight,
    focusedTextColor     = OnDark,
    unfocusedTextColor   = OnDark,
    unfocusedLabelColor  = OnDarkSecondary
)
