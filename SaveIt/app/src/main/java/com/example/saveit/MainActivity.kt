package com.example.saveit

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.saveit.ui.theme.SaveItTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseException
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

private val Ink = Color(0xFF17233A)
private val Accent = Color(0xFF3157D5)
private val Canvas = Color(0xFFF5F7FC)
private const val DATABASE_URL = "https://saveit-abfa3-default-rtdb.firebaseio.com"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SaveItTheme(dynamicColor = false) {
                SaveItScreen(
                    entriesReference = ::getEntriesReference,
                    showMessage = { message ->
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    }
                )
            }
        }
    }

    private fun getEntriesReference(): DatabaseReference? {
        if (FirebaseApp.getApps(this).isEmpty()) return null

        return try {
            FirebaseDatabase.getInstance(DATABASE_URL).reference.child("entries")
        } catch (_: IllegalStateException) {
            null
        } catch (_: DatabaseException) {
            null
        }
    }
}

@androidx.compose.runtime.Composable
private fun SaveItScreen(
    entriesReference: () -> DatabaseReference?,
    showMessage: (String) -> Unit
) {
    var firstField by rememberSaveable { mutableStateOf("") }
    var secondField by rememberSaveable { mutableStateOf("") }
    var entries by remember { mutableStateOf(emptyList<String>()) }
    var status by remember { mutableStateOf("Your saved entries will appear here.") }
    var isSaving by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Canvas
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "SaveIt",
                    color = Ink,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Save a pair of details and find them later.",
                    color = Color(0xFF65718A),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = firstField,
                        onValueChange = { firstField = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("First detail") },
                        placeholder = { Text("e.g. Name or title") },
                        singleLine = true,
                        enabled = !isSaving,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences
                        )
                    )
                    OutlinedTextField(
                        value = secondField,
                        onValueChange = { secondField = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Second detail") },
                        placeholder = { Text("e.g. Note or description") },
                        singleLine = true,
                        enabled = !isSaving,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences
                        )
                    )
                    Button(
                        onClick = {
                            val first = firstField.trim()
                            val second = secondField.trim()
                            if (first.isEmpty() || second.isEmpty()) {
                                val message = "Please fill in both fields."
                                status = message
                                showMessage(message)
                            } else {
                                val reference = entriesReference()
                                if (reference == null) {
                                    val message =
                                        "Firebase isn't configured. Add app/google-services.json and set up Realtime Database."
                                    status = message
                                    showMessage(message)
                                } else {
                                    isSaving = true
                                    reference.push().setValue(
                                        mapOf("first" to first, "second" to second)
                                    ).addOnCompleteListener { task ->
                                        isSaving = false
                                        if (task.isSuccessful) {
                                            firstField = ""
                                            secondField = ""
                                            status = "Entry saved. Load entries to view it."
                                            showMessage("Entry saved successfully.")
                                        } else {
                                            val message = task.exception?.localizedMessage
                                                ?: "Please check your connection and database rules."
                                            status = "Could not save entry: $message"
                                            showMessage("Could not save entry: $message")
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        enabled = !isSaving && !isLoading,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Accent)
                    ) {
                        Text(
                            text = if (isSaving) "Saving..." else "Save entry",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Saved entries",
                    modifier = Modifier.weight(1f),
                    color = Ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Button(
                    onClick = {
                        val reference = entriesReference()
                        if (reference == null) {
                            val message =
                                "Firebase isn't configured. Add app/google-services.json and set up Realtime Database."
                            status = message
                            showMessage(message)
                        } else {
                            isLoading = true
                            reference.addListenerForSingleValueEvent(object : ValueEventListener {
                                override fun onDataChange(snapshot: DataSnapshot) {
                                    isLoading = false
                                    val loadedEntries = snapshot.children.mapNotNull { child ->
                                        val first = child.child("first")
                                            .getValue(String::class.java)
                                        val second = child.child("second")
                                            .getValue(String::class.java)
                                        if (first == null || second == null) {
                                            null
                                        } else {
                                            "$first\n$second"
                                        }
                                    }
                                    entries = loadedEntries
                                    status = if (loadedEntries.isEmpty()) {
                                        "No saved entries yet. Save one to get started."
                                    } else {
                                        "${loadedEntries.size} saved entr${if (loadedEntries.size == 1) "y" else "ies"} loaded."
                                    }
                                }

                                override fun onCancelled(error: DatabaseError) {
                                    isLoading = false
                                    val message = "Could not load entries: ${error.message}"
                                    status = message
                                    showMessage(message)
                                }
                            })
                        }
                    },
                    enabled = !isLoading && !isSaving,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Ink)
                ) {
                    Text(if (isLoading) "Loading..." else "Load entries")
                }
            }

            Text(
                text = status,
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF65718A),
                style = MaterialTheme.typography.bodySmall
            )

            if (entries.isEmpty()) {
                Spacer(modifier = Modifier.weight(1f))
            } else {
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    factory = { viewContext ->
                        ListView(viewContext).apply {
                            divider = android.graphics.drawable.ColorDrawable(
                                android.graphics.Color.LTGRAY
                            )
                            dividerHeight = (1 * viewContext.resources.displayMetrics.density).toInt()
                            adapter = ArrayAdapter(
                                viewContext,
                                android.R.layout.simple_list_item_1,
                                entries.toMutableList()
                            )
                        }
                    },
                    update = { listView ->
                        @Suppress("UNCHECKED_CAST")
                        val adapter = listView.adapter as ArrayAdapter<String>
                        adapter.clear()
                        adapter.addAll(entries)
                    }
                )
            }
        }
    }
}
