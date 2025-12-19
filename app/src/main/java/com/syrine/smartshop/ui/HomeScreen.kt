package com.syrine.smartshop.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.syrine.smartshop.cart.CartViewModel
import com.syrine.smartshop.product.Product
import com.syrine.smartshop.product.ProductState
import com.syrine.smartshop.product.ProductViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    navController: NavController,
    productViewModel: ProductViewModel = viewModel(),
    cartViewModel: CartViewModel
) {
    val products by productViewModel.products.collectAsState()
    val state by productViewModel.state.collectAsState()
    val cartItems by cartViewModel.cartItems.collectAsState()

    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {

        // 📦 LISTE DES PRODUITS
        if (products.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("Aucun produit disponible")
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(products) { product ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            // 🖼 Image
                            Image(
                                painter = rememberAsyncImagePainter(product.imageUrl),
                                contentDescription = null,
                                modifier = Modifier.size(80.dp)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            // 📄 Infos produit
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text("${product.price} DT")
                                Text(
                                    text = "Stock : ${product.quantity}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            // 🎛 Actions
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {

                                // 🛒 Ajouter au panier
                                Button(
                                    enabled = product.quantity > 0,
                                    onClick = {
                                        cartViewModel.addToCart(product)
                                    }
                                ) {
                                    Text(if (product.quantity > 0) "Ajouter" else "Rupture")
                                }

                                Row {
                                    TextButton(onClick = {
                                        editingProduct = product
                                        showEditDialog = true
                                    }) {
                                        Text("Edit")
                                    }

                                    TextButton(onClick = {
                                        productViewModel.deleteProduct(product.id)
                                    }) {
                                        Text("Delete")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ⚠️ ETAT
        when (state) {
            is ProductState.Loading -> Text("Chargement...")
            is ProductState.Error ->
                Text("Erreur : ${(state as ProductState.Error).message}")
            else -> {}
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 🔘 BOUTONS BAS
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { navController.navigate("addProduct") },
                modifier = Modifier.weight(1f)
            ) {
                Text("Ajouter produit")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = { navController.navigate("cart") },
                modifier = Modifier.weight(1f)
            ) {
                Text("Panier (${cartItems.size})")
            }
        }
    }

    // ✏️ DIALOG EDIT
    if (showEditDialog && editingProduct != null) {
        EditProductDialog(
            product = editingProduct!!,
            onDismiss = {
                showEditDialog = false
                editingProduct = null
            },
            onSave = { id, name, description, price, quantity, imageUrl ->
                productViewModel.updateProduct(
                    id,
                    name,
                    description,
                    price,
                    quantity,
                    imageUrl
                )
                showEditDialog = false
                editingProduct = null
            }
        )
    }
}
@Composable
fun EditProductDialog(
    product: Product,
    onDismiss: () -> Unit,
    onSave: (
        id: String,
        name: String,
        description: String,
        price: Double,
        quantity: Int,
        imageUrl: String
    ) -> Unit
) {
    var name by remember { mutableStateOf(product.name) }
    var description by remember { mutableStateOf(product.description) }
    var priceText by remember { mutableStateOf(product.price.toString()) }
    var quantityText by remember { mutableStateOf(product.quantity.toString()) }
    var imageUrl by remember { mutableStateOf(product.imageUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit product") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Price") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it },
                    label = { Text("Quantity") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Image URL") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    product.id,
                    name.trim(),
                    description.trim(),
                    priceText.toDoubleOrNull() ?: 0.0,
                    quantityText.toIntOrNull() ?: 0,
                    imageUrl.trim()
                )
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
