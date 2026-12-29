package at.fhj.bettershopping.model

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.stateIn

class CategoryModel : ViewModel() {
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val categories: StateFlow<List<Category>> = callbackFlow {
        var registration: ListenerRegistration? = null

        val authListener = FirebaseAuth.AuthStateListener { auth ->
            registration?.remove()
            registration = null
            _isLoading.value = true
            trySend(emptyList())

            val uid = auth.currentUser?.uid
            Log.d("Categories", "Current uid: $uid")
            if (uid == null) {
                _isLoading.value = false
                return@AuthStateListener
            }

            registration = Firebase.firestore
                .collection("category")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("Category", "Loading failed", error)
                        _isLoading.value = false
                    } else if (snapshot != null) {
                        Log.d("Category", "Loaded ${snapshot.size()} docs, fromCache=${snapshot.metadata.isFromCache}")
                        val loadedCategories = snapshot.toObjects(Category::class.java)
                            .sortedWith(compareBy({ it.order }, { it.name }))
                        trySend(loadedCategories)
                        _isLoading.value = false
                    }
                }
        }

        val firebaseAuth = FirebaseAuth.getInstance()
        firebaseAuth.addAuthStateListener(authListener)
        awaitClose {
            firebaseAuth.removeAuthStateListener(authListener)
            registration?.remove()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateCategoryOrder(reorderedCategories: List<Category>) {
        if (reorderedCategories.isEmpty()) return
        val db = Firebase.firestore
        val batch = db.batch()

        reorderedCategories.forEachIndexed { index, category ->
            if (category.documentId.isNotBlank()) {
                val docRef = db.collection("category").document(category.documentId)
                batch.update(docRef, "order", index)
            }
        }

        batch.commit()
            .addOnSuccessListener {
                Log.d("Category", "Successfully updated category order in Firestore")
            }
            .addOnFailureListener { e ->
                Log.e("Category", "Failed to update category order", e)
            }
    }
}
