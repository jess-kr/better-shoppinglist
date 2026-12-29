package at.fhj.bettershopping.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName

@IgnoreExtraProperties
data class Item(
    @DocumentId var documentId: String = "",
    @get:PropertyName("name") @set:PropertyName("name") var name: String = "",
    @get:PropertyName("category") @set:PropertyName("category") var category: DocumentReference? = null,
    @get:PropertyName("done") @set:PropertyName("done") var done: Boolean = false,
    @get:PropertyName("needed") @set:PropertyName("needed") var needed: Boolean = false
)
