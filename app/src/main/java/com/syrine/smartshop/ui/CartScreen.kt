package com.syrine.smartshop.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.syrine.smartshop.cart.CartItem
import com.syrine.smartshop.cart.CartViewModel

@Composable
fun CartScreen(
    viewModel: CartViewModel,
    productViewModel: com.syrine.smartshop.product.ProductViewModel = viewModel(),
    onOrderSuccess: () -> Unit
) {
    val items by viewModel.cartItems.collectAsState()
    var showSuccessDialog by remember { mutableStateOf(false) }

    // ✅ Calculer le total dynamiquement quand items change
    val total = remember(items) {
        items.sumOf { it.product.price * it.quantity }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        Text("🛒 Panier", style = MaterialTheme.typography.headlineSmall)

        Spacer(Modifier.height(16.dp))

        if (items.isEmpty()) {
            Text("Panier vide")
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(items) { item ->
                    CartItemRow(item, viewModel)
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "Total : ${String.format("%.2f", total)} DT",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    productViewModel.decreaseStockAfterOrder(items)
                    showSuccessDialog = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Commander")
            }
        }
    }

    // ✅ Dialog de confirmation
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("✅ Commande réussie !") },
            text = {
                Text("Votre commande a été passée avec succès.\nTotal : ${String.format("%.2f", total)} DT")
            },
            confirmButton = {
                Button(onClick = {
                    showSuccessDialog = false
                    viewModel.clearCart()
                    onOrderSuccess()
                }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun CartItemRow(item: CartItem, viewModel: CartViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.product.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${item.product.price} DT",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Sous-total : ${String.format("%.2f", item.product.price * item.quantity)} DT",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = { viewModel.decreaseQuantity(item) }
                ) {
                    Text("-", style = MaterialTheme.typography.titleLarge)
                }

                Text(
                    text = item.quantity.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                IconButton(
                    onClick = { viewModel.increaseQuantity(item) }
                ) {
                    Text("+", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}