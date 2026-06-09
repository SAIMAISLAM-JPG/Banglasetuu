package com.example.banglasetu.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.example.banglasetu.R

@Composable
fun HowItWorksScreen() {
    var enlarged by remember { mutableStateOf(false) }
    val bg = Brush.verticalGradient(listOf(Color(0xFF0A3880), Color(0xFF1565C0)))

    Box(modifier = Modifier.fillMaxSize().background(bg)) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(40.dp))
            Text("How It Works", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(10.dp))
            Text("Each hand gesture represents a unique Bangla letter. Tap the chart below to enlarge.", fontSize = 14.sp, color = Color.White.copy(0.8f), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(28.dp))

            StepCard("01", "Study the Alphabet", "Learn each hand gesture paired with its Bangla letter from the chart.")
            StepCard("02", "Practice Gestures", "Repeat each sign until it becomes natural — consistency is key.")
            StepCard("03", "Communicate Freely", "Start forming words and connect with the community.")

            Spacer(Modifier.height(28.dp))
            Text("বাংলা ইশারা ভাষা বর্ণমালা", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))

            // ── CHART CARD (Click to Enlarge) ─────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .clickable { enlarged = true }
                    .padding(8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.sign), // Ensure sign.png is in drawable
                    contentDescription = "BSL Chart",
                    modifier = Modifier.fillMaxWidth().height(280.dp),
                    contentScale = ContentScale.Fit
                )
                Box(modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xCC1565C0)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("⤢ Enlarge", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(100.dp))
        }

        // ── ENLARGED OVERLAY ──────────────────────────────────────────────────
        if (enlarged) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.9f)).clickable { enlarged = false },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.sign),
                    contentDescription = "Enlarged chart",
                    modifier = Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(20.dp)).background(Color.White).padding(8.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

@Composable
private fun StepCard(number: String, title: String, body: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(16.dp)).background(Color.White.copy(0.1f)).padding(16.dp)) {
        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF64B5F6).copy(0.2f)), contentAlignment = Alignment.Center) {
            Text(number, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF64B5F6))
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(body, fontSize = 13.sp, color = Color.White.copy(0.7f), lineHeight = 20.sp)
        }
    }
}