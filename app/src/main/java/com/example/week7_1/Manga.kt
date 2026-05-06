package com.example.week7_1

import com.google.firebase.firestore.DocumentId

data class Manga(
    @DocumentId val id: String = "",
    val title: String = "",
    val type: String = "",
    val chaptersRead: Int = 0,
    val status: String = "",
    val rating: Double = 0.0
)
