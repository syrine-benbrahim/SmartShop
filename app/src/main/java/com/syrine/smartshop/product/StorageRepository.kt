package com.syrine.smartshop.product

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID

class StorageRepository(
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    suspend fun uploadImage(uri: Uri): String {
        val fileName = "product_${UUID.randomUUID()}.jpg"
        val ref = storage.reference.child("products/$fileName")
        ref.putFile(uri).await()
        return ref.downloadUrl.await().toString()
    }
}
