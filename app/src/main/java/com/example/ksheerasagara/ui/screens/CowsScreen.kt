package com.example.ksheerasagara.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.ksheerasagara.data.entity.Cow
import com.example.ksheerasagara.ui.theme.*
import com.example.ksheerasagara.ui.viewmodel.CowStat
import com.example.ksheerasagara.ui.viewmodel.CowsViewModel
import com.example.ksheerasagara.util.CurrencyUtils.toRupeesInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CowsScreen(viewModel: CowsViewModel) {
    val state    by viewModel.uiState.collectAsState()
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
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🐄", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("My Herd", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = OnDark)
                        Text("Per-cow profitability analysis", style = MaterialTheme.typography.bodySmall, color = OnDarkSecondary)
                    }
                }
            }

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
                AddCowForm(
                    onSave   = { viewModel.addCow(it) },
                    onCancel = { showForm = false }
                )
            }

            if (state.cows.isEmpty() && !showForm) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🐄", style = MaterialTheme.typography.displayLarge)
                        Spacer(Modifier.height(12.dp))
                        Text("No cows added yet", color = OnDarkSecondary, style = MaterialTheme.typography.bodyLarge)
                        Text("Tap + to register your cows", color = OnDarkSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Leaderboard header
                    if (state.cowStats.isNotEmpty()) {
                        item {
                            Text(
                                "This Month's Performance",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = OnDark,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                    items(state.cowStats, key = { it.cow.id }) { stat ->
                        CowStatCard(
                            stat  = stat,
                            rank  = state.cowStats.indexOf(stat) + 1,
                            onDeactivate = { viewModel.deactivateCow(stat.cow.id) },
                            onDelete     = { viewModel.deleteCow(stat.cow) }
                        )
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }

        if (!showForm) {
            FloatingActionButton(
                onClick = { showForm = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
                containerColor = TealAccent,
                contentColor   = Color.White
            ) { Icon(Icons.Filled.Add, "Add Cow") }
        }
    }
}

@Composable
private fun CowStatCard(stat: CowStat, rank: Int, onDeactivate: () -> Unit, onDelete: () -> Unit) {
    val rankColor = when (rank) {
        1    -> Color(0xFFFFD700)
        2    -> Color(0xFFC0C0C0)
        3    -> Color(0xFFCD7F32)
        else -> OnDarkSecondary
    }
    val rankEmoji = when (rank) { 1 -> "🥇"; 2 -> "🥈"; 3 -> "🥉"; else -> "#$rank" }

    Card(
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (rank == 1) CardDark else MaterialTheme.colorScheme.surfaceVariant
        ),
        border = if (rank == 1) BorderStroke(1.dp, Color(0xFFFFD700).copy(alpha = 0.4f)) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Rank badge
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(rankColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(rankEmoji, style = MaterialTheme.typography.bodyLarge)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            stat.cow.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnDark
                        )
                        if (!stat.cow.isActive) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = LossRed.copy(alpha = 0.15f)
                            ) {
                                Text("Inactive", style = MaterialTheme.typography.labelSmall, color = LossRed, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                    }
                    if (stat.cow.breed.isNotBlank()) {
                        Text(stat.cow.breed, style = MaterialTheme.typography.bodySmall, color = OnDarkSecondary)
                    }
                    if (stat.cow.tagNumber.isNotBlank()) {
                        Text("Tag: ${stat.cow.tagNumber}", style = MaterialTheme.typography.bodySmall, color = OnDarkSecondary)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = Divider)
            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                MiniStat("Milk (Month)", "%.1fL".format(stat.totalLiters), IncomeBlue)
                MiniStat("Income", stat.totalIncome.toRupeesInt(), ProfitGreen)
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                if (stat.cow.isActive) {
                    TextButton(onClick = onDeactivate) {
                        Icon(Icons.Filled.PauseCircle, null, tint = ExpenseOrange, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Retire", color = ExpenseOrange, style = MaterialTheme.typography.labelLarge)
                    }
                }
                TextButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, null, tint = LossRed, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Remove", color = LossRed, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.bodySmall, color = OnDarkSecondary)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCowForm(onSave: (Cow) -> Unit, onCancel: () -> Unit) {
    var name   by remember { mutableStateOf("") }
    var breed  by remember { mutableStateOf("") }
    var tagNum by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        shape    = RoundedCornerShape(20.dp),
        colors   = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Register New Cow", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OnDark)
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Cow Name *") },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                colors = cowFieldColors()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = breed, onValueChange = { breed = it },
                    label = { Text("Breed") },
                    modifier = Modifier.weight(1f), singleLine = true,
                    colors = cowFieldColors()
                )
                OutlinedTextField(
                    value = tagNum, onValueChange = { tagNum = it },
                    label = { Text("Tag #") },
                    modifier = Modifier.weight(1f), singleLine = true,
                    colors = cowFieldColors()
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text("Cancel") }
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSave(Cow(name = name.trim(), breed = breed.trim(), tagNumber = tagNum.trim()))
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors   = ButtonDefaults.buttonColors(containerColor = TealAccent)
                ) { Text("Add Cow") }
            }
        }
    }
}

@Composable
private fun cowFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor   = TealAccent,
    unfocusedBorderColor = Divider,
    focusedLabelColor    = TealAccent,
    cursorColor          = TealAccent,
    focusedTextColor     = OnDark,
    unfocusedTextColor   = OnDark,
    unfocusedLabelColor  = OnDarkSecondary
)
