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
    var imageUrl by remember { mutableStateOf("") }

    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("Price") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Image URL (paste a Google image URL or any link)") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))

        // Preview image if URL entered
        if (imageUrl.isNotBlank()) {
            Image(
                painter = rememberAsyncImagePainter(imageUrl),
                contentDescription = null,
                modifier = Modifier
                    .height(140.dp)
                    .fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(onClick = {
            val price = priceText.toDoubleOrNull() ?: 0.0
            viewModel.addProduct(name.trim(), description.trim(), price, imageUrl.trim())
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Add Product")
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (state) {
            is ProductState.Loading -> Text("Processing...")
            is ProductState.Success -> {
                Text("Done")
                LaunchedEffect(Unit) { onDone() } // go back to home
            }
            is ProductState.Error -> Text((state as ProductState.Error).message)
            else -> {}
        }
    }
}
