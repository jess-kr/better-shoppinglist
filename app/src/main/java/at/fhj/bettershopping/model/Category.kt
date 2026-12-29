package at.fhj.bettershopping.model

import com.google.firebase.firestore.DocumentId

data class Category(
    @DocumentId val documentId: String = "",
    val name: String = "",
    val order: Int = 0
) {
    val displayName: String
        get() = name
            .replace("_", " ")
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
}
