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

class ItemListModel : ViewModel() {
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val items: StateFlow<List<Item>> = callbackFlow {
        var registration: ListenerRegistration? = null

        val authListener = FirebaseAuth.AuthStateListener { auth ->
            registration?.remove()
            registration = null
            _isLoading.value = true
            trySend(emptyList())

            val uid = auth.currentUser?.uid
            Log.d("Items", "Current uid: $uid")
            if (uid == null) {
                _isLoading.value = false
                return@AuthStateListener
            }

            registration = Firebase.firestore
                .collection("items")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("Items", "Loading failed", error)
                        _isLoading.value = false
                    } else if (snapshot != null) {
                        Log.d("Items", "Loaded ${snapshot.size()} docs, fromCache=${snapshot.metadata.isFromCache}")
                        val loadedItems = snapshot.documents.mapNotNull { doc ->
                            val item = doc.toObject(Item::class.java)
                            item?.apply {
                                if (documentId.isBlank()) {
                                    documentId = doc.id
                                }
                            }
                        }
                        trySend(loadedItems)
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

    fun toggleNeeded(item: Item) {
        if (item.documentId.isBlank()) return
        val newNeeded = !item.needed
        val updates = mutableMapOf<String, Any>(
            "needed" to newNeeded,
            "isNeeded" to newNeeded
        )
        if (newNeeded) {
            updates["done"] = false
            updates["isDone"] = false
        }
        Firebase.firestore
            .collection("items")
            .document(item.documentId)
            .update(updates)
            .addOnFailureListener { e ->
                Log.e("Items", "Failed to update needed state", e)
            }
    }

    fun toggleDone(item: Item) {
        if (item.documentId.isBlank()) return
        val newDone = !item.done
        val updates = mapOf<String, Any>(
            "done" to newDone,
            "isDone" to newDone
        )
        Firebase.firestore
            .collection("items")
            .document(item.documentId)
            .update(updates)
            .addOnFailureListener { e ->
                Log.e("Items", "Failed to update done state", e)
            }
    }

    fun resetDoneState(item: Item) {
        if (item.documentId.isBlank()) return
        val updates = mapOf<String, Any>(
            "done" to false,
            "isDone" to false
        )
        Firebase.firestore
            .collection("items")
            .document(item.documentId)
            .update(updates)
            .addOnFailureListener { e ->
                Log.e("Items", "Failed to reset item state", e)
            }
    }


    fun resetItemState(item: Item) {
        if (item.documentId.isBlank()) return
        val updates = mapOf<String, Any>(
            "needed" to false,
            "isNeeded" to false,
            "done" to false,
            "isDone" to false
        )
        Firebase.firestore
            .collection("items")
            .document(item.documentId)
            .update(updates)
            .addOnFailureListener { e ->
                Log.e("Items", "Failed to reset item state", e)
            }
    }

    fun addItem(name: String, categoryId: String, needed: Boolean = true, onSuccess: () -> Unit = {}) {
        if (name.isBlank()) return
        val categoryRef = if (categoryId.isNotBlank()) {
            Firebase.firestore.collection("category").document(categoryId)
        } else null

        val newItemData = hashMapOf(
            "name" to name.trim(),
            "category" to categoryRef,
            "done" to false,
            "isDone" to false,
            "needed" to needed,
            "isNeeded" to needed
        )

        Firebase.firestore
            .collection("items")
            .add(newItemData)
            .addOnSuccessListener {
                Log.d("Items", "Item added successfully")
                onSuccess()
            }
            .addOnFailureListener { e ->
                Log.e("Items", "Error adding item", e)
            }
    }

}
