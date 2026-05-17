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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ksheerasagara.data.entity.Expense
import com.example.ksheerasagara.data.entity.ExpenseCategory
import com.example.ksheerasagara.ui.theme.*
import com.example.ksheerasagara.ui.viewmodel.ExpenseViewModel
import com.example.ksheerasagara.util.CurrencyUtils.toRupees
import com.example.ksheerasagara.util.DateUtils.toDisplayDate
import com.example.ksheerasagara.util.DateUtils.todayStart

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseLogScreen(viewModel: ExpenseViewModel) {

    val state by viewModel.uiState.collectAsState()
    var showForm by remember { mutableStateOf(false) }

    LaunchedEffect(state.successMessage) {
        if (state.successMessage != null) {
            kotlinx.coroutines.delay(2000)
            viewModel.clearMessages()
            showForm = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        Column(modifier = Modifier.fillMaxSize()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {

                Row(verticalAlignment = Alignment.CenterVertically) {

                    Icon(
                        Icons.Filled.Receipt,
                        null,
                        tint = ExpenseOrange,
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(Modifier.width(10.dp))

                    Column {

                        Text(
                            "Expense Log",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OnDark
                        )

                        Text(
                            "Track fodder, medical & labor costs",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnDarkSecondary
                        )
                    }
                }
            }

            state.successMessage?.let {

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = ProfitGreen.copy(alpha = 0.15f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {

                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            Icons.Filled.CheckCircle,
                            null,
                            tint = ProfitGreen,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            it,
                            color = ProfitGreen,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            if (showForm) {

                ExpenseForm(
                    onSave = { viewModel.addExpense(it) },
                    onCancel = { showForm = false }
                )
            }

            if (state.expenses.isEmpty() && !showForm) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {

                        Icon(
                            Icons.Filled.Receipt,
                            null,
                            tint = OnDarkSecondary,
                            modifier = Modifier.size(64.dp)
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            "No expenses recorded",
                            color = OnDarkSecondary,
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Text(
                            "Tap + to log an expense",
                            color = OnDarkSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

            } else {

                LazyColumn(
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    items(state.expenses, key = { it.id }) { expense ->

                        ExpenseCard(
                            expense = expense,
                            onDelete = {
                                viewModel.deleteExpense(expense)
                            }
                        )
                    }

                    item {
                        Spacer(Modifier.height(80.dp))
                    }
                }
            }
        }

        if (!showForm) {

            FloatingActionButton(
                onClick = { showForm = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp),
                containerColor = ExpenseOrange,
                contentColor = Color.White
            ) {

                Icon(Icons.Filled.Add, "Add Expense")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseForm(
    onSave: (Expense) -> Unit,
    onCancel: () -> Unit
) {

    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ExpenseCategory.FODDER) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                "Add Expense",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OnDark
            )

            Text(
                "Category",
                style = MaterialTheme.typography.labelMedium,
                color = OnDarkSecondary
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                categoryItems.forEach { item ->

                    FilterChip(
                        selected = category == item.category,
                        onClick = {
                            category = item.category
                        },
                        label = {
                            Text(item.label)
                        },
                        leadingIcon = {
                            Icon(
                                item.icon,
                                null,
                                tint = if (category == item.category)
                                    item.color
                                else
                                    OnDarkSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = item.color.copy(alpha = 0.2f),
                            selectedLabelColor = item.color
                        )
                    )
                }
            }

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount (₹)") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = {
                    Text("₹", color = OnDarkSecondary)
                },
                colors = expenseFieldColors()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = expenseFieldColors()
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }

                Button(
                    onClick = {

                        val amt = amount.toDoubleOrNull()
                            ?: return@Button

                        onSave(
                            Expense(
                                date = todayStart(),
                                category = category,
                                amount = amt,
                                description = description
                            )
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ExpenseOrange
                    )
                ) {
                    Text("Save")
                }
            }
        }
    }
}

@Composable
private fun ExpenseCard(
    expense: Expense,
    onDelete: () -> Unit
) {

    val categoryItem = categoryItems.find {
        it.category == expense.category
    } ?: categoryItems.last()

    val label = categoryItem.label
    val color = categoryItem.color
    val icon = categoryItem.icon

    Card(
        shape = RoundedCornerShape(14.dp),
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
                    .background(
                        color.copy(alpha = 0.15f),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    icon,
                    null,
                    tint = color,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = color
                    )

                    Text(
                        expense.amount.toRupees(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = LossRed
                    )
                }

                Text(
                    expense.date.toDisplayDate(),
                    style = MaterialTheme.typography.bodySmall,
                    color = OnDarkSecondary
                )

                if (expense.description.isNotBlank()) {

                    Text(
                        expense.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnDarkSecondary
                    )
                }
            }

            IconButton(onClick = onDelete) {

                Icon(
                    Icons.Filled.Delete,
                    null,
                    tint = LossRed.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private data class CategoryItem(
    val category: ExpenseCategory,
    val label: String,
    val color: Color,
    val icon: ImageVector
)

private val categoryItems = listOf(

    CategoryItem(
        ExpenseCategory.FODDER,
        "Fodder",
        FodderColor,
        Icons.Filled.Grass
    ),

    CategoryItem(
        ExpenseCategory.MEDICAL,
        "Medical",
        MedicalColor,
        Icons.Filled.MedicalServices
    ),

    CategoryItem(
        ExpenseCategory.LABOR,
        "Labor",
        LaborColor,
        Icons.Filled.People
    ),

    CategoryItem(
        ExpenseCategory.ELECTRICITY,
        "Electricity",
        TealLight,
        Icons.Filled.ElectricBolt
    ),

    CategoryItem(
        ExpenseCategory.OTHER,
        "Other",
        OtherColor,
        Icons.Filled.Category
    )
)

@Composable
private fun expenseFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ExpenseOrange,
    unfocusedBorderColor = Divider,
    focusedLabelColor = ExpenseOrange,
    cursorColor = ExpenseOrange,
    focusedTextColor = OnDark,
    unfocusedTextColor = OnDark,
    unfocusedLabelColor = OnDarkSecondary
)