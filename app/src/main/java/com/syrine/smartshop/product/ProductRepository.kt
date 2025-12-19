package com.syrine.smartshop.product

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await

class ProductRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val collection = db.collection("products")

    // Create: adds and returns generated doc id
    suspend fun addProduct(product: Product): String {
        val ref = collection.add(product).await()
        return ref.id
    }

    // Update by id (partial update)
    suspend fun updateProduct(id: String, updated: Map<String, Any>) {
        collection.document(id).update(updated).await()
    }

    // Delete by id
    suspend fun deleteProduct(id: String) {
        collection.document(id).delete().await()
    }

    // Start listening to collection; call back with latest snapshot converted to Product (with id)
    fun listenProducts(onChange: (List<Product>) -> Unit): ListenerRegistration {
        return collection.addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            if (snapshot != null) {
                val list = snapshot.documents.map { doc ->
                    val p = doc.toObject(Product::class.java) ?: Product()
                    p.copy(id = doc.id)
                }
                onChange(list)
            }
        }
    }
    suspend fun decreaseProductQuantity(
        productId: String,
        quantityToRemove: Int
    ) {
        val docRef = collection.document(productId)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            val currentQuantity = snapshot.getLong("quantity") ?: 0L

            val newQuantity = currentQuantity - quantityToRemove

            if (newQuantity < 0) {
                throw Exception("Stock insuffisant")
            }

            transaction.update(docRef, "quantity", newQuantity)
        }.await()
    }

}
