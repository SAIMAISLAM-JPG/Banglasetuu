package com.example.banglasetu.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Design tokens ─────────────────────────────────────────────────────────────
private val BgTop        = Color(0xFF0A3880)
private val BgBottom     = Color(0xFF1565C0)
private val GlowBlue     = Color(0xFF64B5F6)   // icon ring colour
private val IconBg       = Color(0x1AFFFFFF)   // white 10 %
private val AccentGold   = Color(0xFFFFD54F)   // softer yellow
private val CardSurface  = Color(0x1EFFFFFF)   // white 12 %
private val White        = Color.White
private val WhiteDim     = Color(0xCCFFFFFF)
private val WhiteFaint   = Color(0x80FFFFFF)

@Composable
fun HomeScreen(onStartCamera: () -> Unit, onViewProfile: () -> Unit) {
    // ── DATA PERSISTENCE: Load saved name for the initial ────────────────────
    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE) }
    val savedName = sharedPrefs.getString("user_name", "Mark") ?: "Mark"
    // ─────────────────────────────────────────────────────────────────────────

    val bg = Brush.verticalGradient(listOf(BgTop, BgBottom))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .verticalScroll(rememberScrollState())
    ) {

        // ── TOP BAR ───────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(GlowBlue.copy(alpha = .7f), BgTop))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("🤟", fontSize = 20.sp)
            }
            Spacer(Modifier.width(10.dp))
            Text(
                "বাংলা সেতু",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = White
            )
            Spacer(Modifier.weight(1f))

            // PROFILE INTEGRATION: Shows the saved name initial
            IconButton(onClick = onViewProfile) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(AccentGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = savedName.take(1).uppercase(),
                        color = BgTop,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(GlowBlue.copy(alpha = .20f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text("BSL", color = GlowBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        // ── GESTURE ICONS ROW ─────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            GestureIcon("🤚", "স")
            GestureIcon("☝️", "ত")
            GestureIcon("🤙", "ব")
            GestureIcon("✌️", "ক")
        }

        Spacer(Modifier.height(24.dp))

        // ── HERO HEADLINE ─────────────────────────────────────────────────────
        Text(
            text = "বাংলা ইশারা ভাষার মাধ্যমে\nযোগাযোগ করুন",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = White,
            textAlign = TextAlign.Center,
            lineHeight = 38.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        )

        Spacer(Modifier.height(14.dp))

        Text(
            text = "বাধাহীন যোগাযোগের জন্য এক নতুন উদ্যোগ।\nস্বাধীনভাবে যোগাযোগ করুন।",
            fontSize = 14.sp,
            color = WhiteDim,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
        )

        Spacer(Modifier.height(28.dp))

        // ── CTA BUTTON (CAMERA INTEGRATION) ───────────────────────────────────
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Button(
                onClick = onStartCamera, // Opens Camera
                colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                shape = RoundedCornerShape(50.dp),
                contentPadding = PaddingValues(horizontal = 40.dp, vertical = 14.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    "শুরু করুন  →",
                    color = Color(0xFF0A3262),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }
        }

        Spacer(Modifier.height(36.dp))

        // ── STATS ROW ─────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CardSurface)
                .padding(vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatItem("৩৬ কোটি+", "বাংলা ভাষাভাষী")
            Box(
                Modifier
                    .width(1.dp)
                    .height(36.dp)
                    .background(WhiteFaint)
            )
            StatItem("১৩০+", "ইশারা শিক্ষার্থী")
            Box(
                Modifier
                    .width(1.dp)
                    .height(36.dp)
                    .background(WhiteFaint)
            )
            StatItem("১ কোটি+", "BSL ব্যবহারকারী")
        }

        Spacer(Modifier.height(20.dp))

        // ── APP INFO CARD ─────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(CardSurface)
                .padding(20.dp)
        ) {
            Text(
                "সেতু: একটি অ্যাপ্লিকেশন",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = AccentGold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "বাংলা সেতু এমন একটি শিক্ষামূলক প্ল্যাটফর্ম যা বাংলা ইশারা ভাষা (BdSL) শেখাকে সহজ ও আনন্দময় করে তোলে।",
                fontSize = 13.sp,
                color = WhiteDim,
                lineHeight = 21.sp
            )
        }

        Spacer(Modifier.height(100.dp)) // Padding for the Bottom Bar
    }
}

@Composable
private fun GestureIcon(emoji: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    ambientColor = GlowBlue,
                    spotColor = GlowBlue
                )
                .clip(CircleShape)
                .background(IconBg),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color.Transparent, GlowBlue.copy(alpha = .35f))
                        )
                    )
            )
            Text(emoji, fontSize = 26.sp)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            label,
            color = White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun StatItem(number: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            number,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = AccentGold
        )
        Spacer(Modifier.height(3.dp))
        Text(
            label,
            fontSize = 10.sp,
            color = WhiteDim,
            textAlign = TextAlign.Center
        )
    }
}