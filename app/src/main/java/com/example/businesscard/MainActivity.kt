package com.example.businesscard // Updated to match your project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- Session 9: Generics & Data ---
data class InventoryItem<T>(
    val name: String,
    val category: String,
    val quantity: Int,
    val price: Double,
    val extraDetails: T? = null
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Using a simple Material Theme wrapper
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFFF0F4F8) // Light grey-blue background
            ) {
                InventoryScreen()
            }
        }
    }
}

@Composable
fun InventoryScreen() {
    // 1. Collections: Our List of data
    val inventory = listOf(
        InventoryItem("Laptop", "Electronics", 5, 1200.0, "i7"),
        InventoryItem("Phone", "Electronics", 0, 800.0, "OLED"),
        InventoryItem("Desk Chair", "Furniture", 12, 150.0),
        InventoryItem("Coffee Mug", "Kitchen", 25, 12.0),
        InventoryItem("Headphones", "Electronics", 8, 200.0)
    )

    // 2. Higher-Order Functions: Logic
    val outOfStock = inventory.filter { it.quantity == 0 }
    val categoryTotals = inventory.groupBy { it.category }.mapValues { entry ->
        entry.value.sumOf { it.quantity * it.price }
    }

    Column(modifier = Modifier.padding(20.dp)) {
        Text(
            text = "Inventory Manager",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A237E)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Maps: Showing Category Totals
        Text("Category Value Totals:", fontWeight = FontWeight.Bold)
        categoryTotals.forEach { (category, total) ->
            Text("$category: $${"%.2f".format(total)}", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 4. Filtering: Alerts
        if (outOfStock.isNotEmpty()) {
            Text("RESTOCK ALERT:", color = Color.Red, fontWeight = FontWeight.Bold)
            outOfStock.forEach { Text("• ${it.name} is missing!", color = Color.Red) }
            Spacer(modifier = Modifier.height(20.dp))
        }

        Text("Current Stock List:", fontWeight = FontWeight.Bold)

        // 5. Loops: LazyColumn acts as a high-performance loop
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(inventory) { item ->
                InventoryRow(item)
            }
        }
    }
}

@Composable
fun InventoryRow(item: InventoryItem<*>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(item.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(item.category, color = Color.Gray, fontSize = 14.sp)
            }
            Text(
                text = if (item.quantity == 0) "OUT" else "Qty: ${item.quantity}",
                color = if (item.quantity == 0) Color.Red else Color(0xFF2E7D32),
                fontWeight = FontWeight.Bold
            )
        }
    }
}