package com.example.banglasetu.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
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
import com.example.banglasetu.data.local.entity.SignHistoryEntity
import java.text.SimpleDateFormat
import java.util.*

private val BgTop = Color(0xFF0A3880)
private val BgBottom = Color(0xFF1565C0)
private val CardSurface = Color(0x1EFFFFFF)
private val White = Color.White
private val WhiteDim = Color(0xCCFFFFFF)
private val AccentGold = Color(0xFFFFD54F)

@Composable
fun HistoryScreen(viewModel: DetectionViewModel) {
    val historyList by viewModel.allHistory.collectAsState()

    val bg = Brush.verticalGradient(listOf(BgTop, BgBottom))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp, top = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Detection History",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = White
            )
            
            if (historyList.isNotEmpty()) {
                IconButton(onClick = { viewModel.clearHistory() }) {
                    Icon(Icons.Default.Delete, contentDescription = "Clear History", tint = WhiteDim)
                }
            }
        }

        if (historyList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No detections recorded yet", color = WhiteDim)
                    Spacer(Modifier.height(16.dp))
                    Text("Try detecting signs in the Camera tab!", color = WhiteDim.copy(alpha = 0.5f), fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(historyList) { item ->
                    HistoryCard(item)
                }
            }
        }
    }
}

@Composable
fun HistoryCard(item: SignHistoryEntity) {
    val sdf = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
    val dateString = sdf.format(Date(item.timestamp))
    val confidencePct = (item.confidence * 100).toInt()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurface)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.englishWord,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = White
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = dateString,
                        fontSize = 11.sp,
                        color = WhiteDim
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "• $confidencePct% match",
                        fontSize = 11.sp,
                        color = if (item.confidence > 0.8f) Color(0xFF81C784) else AccentGold
                    )
                }
            }
            
            Text(
                text = "→",
                color = AccentGold,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Text(
                text = item.bengaliWord,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AccentGold
            )
        }
    }
}
