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

@Composable
fun HomeScreen(
    navController: NavController,
    productViewModel: ProductViewModel = viewModel(),
    cartViewModel: CartViewModel  // ✅ ENLEVER = viewModel() - maintenant c'est passé en paramètre
) {
    val products by productViewModel.products.collectAsState()
    val state by productViewModel.state.collectAsState()
    val cartItems by cartViewModel.cartItems.collectAsState()  // ✅ Observer le panier

    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {

        // 📦 Product list
        if (products.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("No products yet")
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
                            Image(
                                painter = rememberAsyncImagePainter(product.imageUrl),
                                contentDescription = null,
                                modifier = Modifier.size(80.dp)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text("${product.price} DT")
                            }

                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                // 🛒 Add to cart
                                Button(
                                    onClick = {
                                        cartViewModel.addToCart(product)
                                        // ✅ Optionnel: afficher un message de confirmation
                                    }
                                ) {
                                    Text("Ajouter")
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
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

        // ⚙️ Status messages
        when (state) {
            is ProductState.Loading -> Text("Loading...")
            is ProductState.Error ->
                Text("Error: ${(state as ProductState.Error).message}")
            else -> {}
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 🔝 Bottom buttons
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { navController.navigate("addProduct") },
                modifier = Modifier.weight(1f)
            ) {
                Text("Add product")
            }

            Spacer(Modifier.width(8.dp))

            Button(
                onClick = { navController.navigate("cart") },
                modifier = Modifier.weight(1f)
            ) {
                // ✅ Afficher le nombre d'articles dans le panier
                Text("Voir le panier (${cartItems.size})")
            }
        }
    }

    // ✏️ Edit dialog
    if (showEditDialog && editingProduct != null) {
        EditProductDialog(
            product = editingProduct!!,
            onDismiss = {
                showEditDialog = false
                editingProduct = null
            },
            onSave = { id, name, description, price, imageUrl ->
                productViewModel.updateProduct(
                    id,
                    name,
                    description,
                    price,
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
        imageUrl: String
    ) -> Unit
) {
    var name by remember { mutableStateOf(product.name) }
    var description by remember { mutableStateOf(product.description) }
    var priceText by remember { mutableStateOf(product.price.toString()) }
    var imageUrl by remember { mutableStateOf(product.imageUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit product") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Price") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Image URL") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val price = priceText.toDoubleOrNull() ?: 0.0
                onSave(
                    product.id,
                    name.trim(),
                    description.trim(),
                    price,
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