package com.example.week7_1.components
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.week7_1.Manga
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
@Composable
fun MangaFormDialog(manga: Manga?, onDismiss: () -> Unit, onSave: (Manga) -> Unit) {
    // If manga is null, start with empty fields. If not, fill them with existing data.
    var title by remember { mutableStateOf(manga?.title ?: "") }
    var type by remember { mutableStateOf(manga?.type ?: "Manhwa") }
    var chaptersRead by remember { mutableStateOf(manga?.chaptersRead?.toString() ?: "0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (manga == null) "Add Manga" else "Edit Manga") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = type,
                    onValueChange = { type = it },
                    label = { Text("Type") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = chaptersRead,
                    onValueChange = { chaptersRead = it },
                    label = { Text("Chapters Read") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                // Build the updated object and pass it back
                val updated = Manga(
                    id = manga?.id ?: "", // Keep existing ID if editing
                    title = title,
                    type = type,
                    chaptersRead = chaptersRead.toIntOrNull() ?: 0,
                    status = manga?.status ?: "Ongoing",
                    rating = manga?.rating ?: 0.0
                )
                onSave(updated)
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}