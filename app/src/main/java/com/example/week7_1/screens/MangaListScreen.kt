package com.example.week7_1.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.week7_1.Manga
import com.example.week7_1.components.MangaCard
import com.example.week7_1.components.MangaFormDialog
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

@Composable
fun MangaListScreen() {
    var mangaList by remember { mutableStateOf<List<Manga>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // State for showing the Add/Edit Dialog
    var showDialog by remember { mutableStateOf(false) }
    var mangaToEdit by remember { mutableStateOf<Manga?>(null) }

    val db = Firebase.firestore

    // Use a SnapshotListener for REAL-TIME updates
    LaunchedEffect(Unit) {
        db.collection("mangas").addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.e("Firestore", "Listen failed.", e)
                isLoading = false
                return@addSnapshotListener
            }
            if (snapshot != null) {
                mangaList = snapshot.documents.mapNotNull { it.toObject(Manga::class.java) }
                isLoading = false
            }
        }
    }

    // Scaffold provides the structure for a Floating Action Button
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    mangaToEdit = null // Null means we are adding a NEW manga
                    showDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Manga")
            }
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(paddingValues)
            ) {
                items(mangaList) { manga ->
                    MangaCard(
                        manga = manga,
                        onEditClick = {
                            mangaToEdit = manga // Pass the selected manga to the dialog
                            showDialog = true
                        },
                        onDeleteClick = {
                            // DELETE operation
                            db.collection("mangas").document(manga.id).delete()
                        }
                    )
                }
            }
        }
    }

    // Show the dialog if the state is true
    if (showDialog) {
        MangaFormDialog(
            manga = mangaToEdit,
            onDismiss = { showDialog = false },
            onSave = { updatedManga ->
                if (mangaToEdit == null) {
                    // ADD operation (No ID yet)
                    db.collection("mangas").add(updatedManga)
                } else {
                    // UPDATE operation (Use existing ID)
                    db.collection("mangas").document(mangaToEdit!!.id).set(updatedManga)
                }
                showDialog = false
            }
        )
    }
}