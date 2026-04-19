package com.example.myapplication

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Expense(
    val amount: Int,
    val category: String,
    val description: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ExpenseApp()
        }
    }
}

// CATEGORY LOGIC
fun getCategory(description: String): String {
    return when {
        description.contains("pizza", true) -> "Food"
        description.contains("burger", true) -> "Food"

        description.contains("milk", true) -> "Groceries"
        description.contains("vegetable", true) -> "Groceries"

        description.contains("electricity", true) -> "Bills"
        description.contains("bill", true) -> "Bills"

        description.contains("rent", true) -> "Rent"

        description.contains("doctor", true) -> "Health"
        description.contains("hospital", true) -> "Health"

        description.contains("medicine", true) -> "Medicine"
        description.contains("tablet", true) -> "Medicine"

        description.contains("cream", true) -> "Skincare"
        description.contains("lotion", true) -> "Skincare"

        description.contains("petrol", true) -> "Travel"
        description.contains("uber", true) -> "Travel"

        description.contains("movie", true) -> "Entertainment"
        description.contains("netflix", true) -> "Entertainment"

        else -> "Others"
    }
}

// SAVE / LOAD
fun expenseToString(expense: Expense): String {
    return "${expense.amount}|${expense.category}|${expense.description}"
}

fun stringToExpense(value: String): Expense? {
    val parts = value.split("|")
    if (parts.size != 3) return null
    val amount = parts[0].toIntOrNull() ?: return null
    return Expense(amount, parts[1], parts[2])
}

@Composable
fun ExpenseApp() {

    val context = LocalContext.current
    val sharedPref = context.getSharedPreferences("expenses", Context.MODE_PRIVATE)

    val expenseList = remember { mutableStateListOf<Expense>() }

    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var expenseToDelete by remember { mutableStateOf<Expense?>(null) }
    var budget by remember { mutableStateOf("") }

    // LOAD DATA
    LaunchedEffect(Unit) {
        val savedData = sharedPref.getString("expense_data", "") ?: ""
        if (savedData.isNotEmpty()) {
            expenseList.addAll(savedData.split("||ITEM||").mapNotNull { stringToExpense(it) })
        }
        budget = sharedPref.getString("budget", "") ?: ""
    }

    val total = expenseList.sumOf { it.amount }
    val filteredExpenses =
        if (selectedCategory == "All") expenseList else expenseList.filter { it.category == selectedCategory }
    val filteredTotal = filteredExpenses.sumOf { it.amount }
    val budgetValue = budget.toIntOrNull() ?: 0

    // DELETE POPUP
    if (expenseToDelete != null) {
        AlertDialog(
            onDismissRequest = { expenseToDelete = null },
            title = { Text("Delete Expense") },
            text = { Text("Are you sure you want to delete?") },
            confirmButton = {
                TextButton(onClick = {
                    expenseList.remove(expenseToDelete)

                    val data = expenseList.joinToString("||ITEM||") { expenseToString(it) }
                    sharedPref.edit().putString("expense_data", data).apply()

                    expenseToDelete = null
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { expenseToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFEDE7F6),
                        Color.White
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Text("Hello 👋", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Expense Tracker",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            ),
            color = Color(0xFF4A148C)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // TOTAL CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFB39DDB))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Total Expense")
                Text("₹$total", style = MaterialTheme.typography.headlineSmall)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // BUDGET
        OutlinedTextField(
            value = budget,
            onValueChange = {
                budget = it
                sharedPref.edit().putString("budget", it).apply()
            },
            label = { Text("Set Budget") },
            modifier = Modifier.fillMaxWidth()
        )

        if (budgetValue > 0) {
            Text("Budget: ₹$budgetValue")
        }

        if (budgetValue > 0 && total > budgetValue) {
            Text("⚠ Budget Exceeded!", color = Color.Red)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // INPUTS
        OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount") })
        OutlinedTextField(
            value = description,
            onValueChange = {
                description = it
                category = getCategory(it)
            },
            label = { Text("Description") })

        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") })

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                val amt = amount.toIntOrNull()
                if (amt != null && description.isNotBlank()) {
                    val exp = Expense(amt, getCategory(description), description)
                    expenseList.add(exp)

                    val data = expenseList.joinToString("||ITEM||") { expenseToString(it) }
                    sharedPref.edit().putString("expense_data", data).apply()

                    amount = ""
                    description = ""
                    category = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
            shape = RoundedCornerShape(30.dp)
        ) {
            Text("Add Expense")
        }

        Spacer(modifier = Modifier.height(20.dp))

        // CATEGORY FILTER
        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            listOf(
                "All", "Food", "Groceries", "Bills", "Rent",
                "Health", "Medicine", "Skincare", "Travel", "Entertainment", "Others"
            ).forEach {
                CategoryChip(it, selectedCategory) { selectedCategory = it }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text("$selectedCategory Expenses")
        Text("Section Total: ₹$filteredTotal")

        Spacer(modifier = Modifier.height(10.dp))

        // LIST
        filteredExpenses.forEach { expense ->
            ExpenseCard(expense) {
                expenseToDelete = expense
            }
        }
    }
}

@Composable
fun CategoryChip(label: String, selected: String, onClick: (String) -> Unit) {

    val icon = when (label) {
        "Food" -> "🍕"
        "Groceries" -> "🛒"
        "Bills" -> "💡"
        "Rent" -> "🏠"
        "Health" -> "🏥"
        "Medicine" -> "💊"
        "Skincare" -> "🧴"
        "Travel" -> "🚗"
        "Entertainment" -> "🎬"
        else -> "📦"
    }

    Surface(
        modifier = Modifier
            .padding(4.dp)
            .clickable { onClick(label) },
        shape = RoundedCornerShape(50.dp),
        color = if (label == selected) Color(0xFFD1C4E9) else Color.LightGray
    ) {
        Text("$icon $label", modifier = Modifier.padding(10.dp))
    }
}

@Composable
fun ExpenseCard(expense: Expense, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(6.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(expense.description, fontWeight = FontWeight.Bold)
            Text("₹${expense.amount}")
            Text(expense.category)

            Spacer(modifier = Modifier.height(6.dp))

            Button(onClick = onDelete) {
                Text("Delete 🗑️")
            }
        }
    }
}