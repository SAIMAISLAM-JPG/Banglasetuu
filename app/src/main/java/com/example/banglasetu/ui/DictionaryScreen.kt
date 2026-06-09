package com.example.banglasetu.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglasetu.data.local.entity.DictionaryEntity

private val BgTop = Color(0xFF0A3880)
private val BgBottom = Color(0xFF1565C0)
private val CardSurface = Color(0x1EFFFFFF)
private val White = Color.White
private val WhiteDim = Color(0xCCFFFFFF)
private val AccentGold = Color(0xFFFFD54F)

@Composable
fun DictionaryScreen(viewModel: DetectionViewModel) {
    val signs by viewModel.dictionary.collectAsState()

    val bg = Brush.verticalGradient(listOf(BgTop, BgBottom))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(16.dp)
    ) {
        Text(
            text = "Sign Dictionary",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = White,
            modifier = Modifier.padding(bottom = 20.dp, top = 10.dp)
        )

        if (signs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No signs in dictionary", color = WhiteDim)
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { 
                            // Add some sample data if empty
                            viewModel.updateProfile("Demo User", "demo@example.com") // Just to trigger something if needed
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGold)
                    ) {
                        Text("Add Sample Signs", color = BgTop)
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(signs) { sign ->
                    DictionaryCard(sign)
                }
            }
        }
    }
}

@Composable
fun DictionaryCard(sign: DictionaryEntity) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurface)
            .padding(16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(0.1f)),
                contentAlignment = Alignment.Center
            ) {
                // Placeholder for sign image
                Text("🖼️", fontSize = 40.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = sign.signName,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AccentGold
            )
            Text(
                text = sign.meaningBengali,
                fontSize = 14.sp,
                color = White
            )
            Text(
                text = "(${sign.category})",
                fontSize = 11.sp,
                color = WhiteDim
            )
        }
    }
}
