package com.syrine.smartshop.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.syrine.smartshop.product.ProductState
import com.syrine.smartshop.product.ProductViewModel

@Composable
fun AddProductScreen(
    onDone: () -> Unit = {},
    viewModel: ProductViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("") }   // ✅
    var imageUrl by remember { mutableStateOf("") }

    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(description, { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(priceText, { priceText = it }, label = { Text("Price") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(quantityText, { quantityText = it }, label = { Text("Quantity (stock)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(imageUrl, { imageUrl = it }, label = { Text("Image URL") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                val price = priceText.toDoubleOrNull() ?: 0.0
                val quantity = quantityText.toIntOrNull() ?: 0

                viewModel.addProduct(
                    name.trim(),
                    description.trim(),
                    price,
                    quantity,
                    imageUrl.trim()
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Product")
        }

        when (state) {
            is ProductState.Loading -> Text("Processing...")
            is ProductState.Success -> {
                Text("Done")
                LaunchedEffect(Unit) { onDone() }
            }
            is ProductState.Error -> Text((state as ProductState.Error).message)
            else -> {}
        }
    }
}
