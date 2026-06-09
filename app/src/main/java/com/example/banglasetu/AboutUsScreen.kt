package com.example.banglasetu.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

@Composable
fun AboutUsScreen() {
    val bg = Brush.verticalGradient(listOf(Color(0xFF0A3880), Color(0xFF1565C0)))

    Column(modifier = Modifier.fillMaxSize().background(bg).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(44.dp))
        Box(modifier = Modifier.size(88.dp).background(Color.White.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) {
            Text("🤟", fontSize = 38.sp)
        }
        Spacer(Modifier.height(16.dp))
        Text("বাংলা সেতু", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFFD54F))
        Text("Bangla Setu", fontSize = 14.sp, color = Color(0xFF64B5F6), letterSpacing = 3.sp)

        Spacer(Modifier.height(28.dp))

        InfoCard("🎯", "Our Mission", "বাংলা সেতু is an educational app designed to make Bangla Sign Language (BdSL) accessible to everyone — breaking communication barriers.")
        Spacer(Modifier.height(14.dp))
        InfoCard("🌟", "Our Vision", "We envision a Bangladesh where every person can communicate freely and inclusively, regardless of hearing ability.")

        Spacer(Modifier.height(14.dp))
        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White.copy(0.1f)).padding(18.dp)) {
            Text("✦ What We Offer", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F))
            Spacer(Modifier.height(12.dp))
            FeatureRow("📖", "Complete BdSL alphabet chart")
            FeatureRow("🖼️", "Visual gesture recognition guide")
            FeatureRow("♿", "Accessibility-first design")
        }
        Spacer(Modifier.height(100.dp))
    }
}

@Composable
private fun InfoCard(icon: String, title: String, body: String) {
    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White.copy(0.1f)).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 20.sp)
            Spacer(Modifier.width(10.dp))
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F))
        }
        Spacer(Modifier.height(8.dp))
        Text(body, fontSize = 13.sp, color = Color.White.copy(0.8f), lineHeight = 21.sp)
    }
}

@Composable
private fun FeatureRow(icon: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 5.dp)) {
        Text(icon, fontSize = 16.sp)
        Spacer(Modifier.width(10.dp))
        Text(text, fontSize = 13.sp, color = Color.White.copy(0.8f))
    }
}