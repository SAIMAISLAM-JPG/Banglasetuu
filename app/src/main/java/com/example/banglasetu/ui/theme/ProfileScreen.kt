package com.example.banglasetu.ui

import android.content.Context
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.example.banglasetu.model.User

@Composable
fun ProfileScreen(user: User, onBack: () -> Unit) {
    // ── DATA PERSISTENCE LOGIC ───────────────────────────────────────────────
    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE) }

    var isEditing by remember { mutableStateOf(false) }

    // Load saved values from storage, or use the default from the 'user' object
    var name by remember { mutableStateOf(sharedPrefs.getString("user_name", user.name) ?: user.name) }
    var email by remember { mutableStateOf(sharedPrefs.getString("user_email", user.email) ?: user.email) }

    fun saveProfile() {
        sharedPrefs.edit()
            .putString("user_name", name)
            .putString("user_email", email)
            .apply()
        isEditing = false
    }
    // ─────────────────────────────────────────────────────────────────────────

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0A3880)).padding(24.dp).verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            IconButton(onClick = {
                if (isEditing) saveProfile() else isEditing = true
            }) {
                Icon(if (isEditing) Icons.Default.Check else Icons.Default.Edit, null, tint = Color(0xFFFFD54F))
            }
        }

        Spacer(Modifier.height(20.dp))
        Box(Modifier.size(100.dp).background(Color.White.copy(0.1f), CircleShape).align(Alignment.CenterHorizontally), contentAlignment = Alignment.Center) {
            Text(name.take(1), fontSize = 40.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(24.dp))

        if (isEditing) {
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Name", color = Color.White.copy(0.6f)) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFFD54F))
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = email, onValueChange = { email = it },
                label = { Text("Email", color = Color.White.copy(0.6f)) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFFD54F))
            )
        } else {
            Text(name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.align(Alignment.CenterHorizontally))
            Text(email, color = Color.White.copy(0.6f), modifier = Modifier.align(Alignment.CenterHorizontally))
        }

        Spacer(Modifier.height(40.dp))
        ProfileItem("Language (ভাষা)", user.preferredLanguage)
        ProfileItem("Detections (শনাক্তকরণ)", user.detectionCount.toString())
        ProfileItem("র‍্যাঙ্ক (Rank)", user.rank)
        ProfileItem("যোগদান (Joined)", user.joinedDate)

        if (isEditing) {
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = { saveProfile() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD54F))
            ) { Text("Save Changes", color = Color(0xFF0A3880), fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun ProfileItem(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp).background(Color.White.copy(0.05f), RoundedCornerShape(12.dp)).padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.White.copy(0.7f))
        Text(value, color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
    }
}