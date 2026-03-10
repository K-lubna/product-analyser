package com.example.businesscard // Ensure this matches your package name

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 1. Generic Product Data Class
data class Product(
    val id: Int,
    val name: String,
    val price: Double,
    val category: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                ProductAnalyzerScreen()
            }
        }
    }
}

@Composable
fun ProductAnalyzerScreen() {
    val products = remember {
        listOf(
            Product(1, "Pro Laptop", 1500.0, "Electronics"),
            Product(2, "Wireless Mouse", 50.0, "Electronics"),
            Product(3, "Office Desk", 300.0, "Furniture"),
            Product(4, "Designer Lamp", 120.0, "Home Decor"),
            Product(5, "Mechanical Keyboard", 100.0, "Electronics")
        )
    }

    // State to hold our dynamic discount logic (a lambda!)
    var discountLabel by remember { mutableStateOf("No Discount Applied") }
    var discountLambda by remember { mutableStateOf<(Double) -> Double>({ it }) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Product Analyzer",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3F51B5)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 2. High-Order Function demonstration: Filtering and Mapping
        val electronicsSummary = products
            .filter { it.category == "Electronics" }
            .map { it.name.uppercase() }
            .joinToString(", ")

        Text("Electronics Highlights:", fontWeight = FontWeight.Bold)
        Text(electronicsSummary, fontSize = 14.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Discount Controls (Changing the Lambda dynamically)
        Text("Apply Dynamic Discount:", fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = {
                discountLabel = "10% Off"
                discountLambda = { price -> price * 0.9 }
            }) { Text("10%") }

            Button(onClick = {
                discountLabel = "Flat $20 Off"
                discountLambda = { price -> if (price > 50) price - 20.0 else price }
            }) { Text("-$20") }

            Button(onClick = {
                discountLabel = "Reset"
                discountLambda = { it }
            }) { Text("Reset") }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text("Current Status: $discountLabel", color = Color(0xFFD81B60), fontWeight = FontWeight.Medium)

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        // 4. Product List
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(products) { product ->
                // Passing the lambda to the row to calculate price
                ProductRow(product, discountLambda)
            }
        }
    }
}

@Composable
fun ProductRow(product: Product, applyDiscount: (Double) -> Double) {
    val finalPrice = applyDiscount(product.price)

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(product.name, fontWeight = FontWeight.Bold)
                Text(product.category, fontSize = 12.sp, color = Color.Gray)
            }
            Column(horizontalAlignment = Alignment.End) {
                if (finalPrice < product.price) {
                    Text(
                        "$${product.price}",
                        fontSize = 12.sp,
                        color = Color.Red,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    "$${"%.2f".format(finalPrice)}",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
            }
        }
    }
}