package com.example.indianinsta.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ReelsScreen(onBack: () -> Unit = {}) {
    val reels = listOf(
        Triple("Meera Sharma", "Patna ki shaam", Color(0xFFFF6B00)),
        Triple("Rohit Yadav", "Meri pehli reel", Color(0xFF6A00FF)),
        Triple("Aarav", "Dance challenge", Color(0xFF009688)),
        Triple("Priya", "Khana banana seekho", Color(0xFFE91E63))
    )
    var index by remember { mutableIntStateOf(0) }
    var liked by remember { mutableStateOf(false) }
    var likes by remember { mutableIntStateOf(1240) }
    val reel = reels[index]
    Box(
        Modifier.fillMaxSize().background(reel.third)
            .pointerInput(index) {
                detectVerticalDragGestures { _, drag ->
                    if (drag < -30 && index < reels.lastIndex) { index++; liked = false; likes = 1240 + index * 100 }
                    if (drag > 30 && index > 0) { index--; liked = false; likes = 1240 + index * 100 }
                }
            }.padding(16.dp)
    ) {
        TextButton(onClick = onBack, Modifier.align(Alignment.TopStart)) { Text("← Back", color = Color.White) }
        Text("Reels", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp, modifier = Modifier.align(Alignment.TopCenter))
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("▶", color = Color.White, fontSize = 70.sp)
            Text(reel.second, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.align(Alignment.BottomStart)) {
            Text("@${reel.first}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(reel.second, color = Color.White)
            Text("Upar ghisao, agli reel", color = Color.White)
        }
        Column(Modifier.align(Alignment.BottomEnd), horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = { liked = !liked; likes += if (liked) 1 else -1 }) {
                Text(if (liked) "❤️" else "🤍", fontSize = 32.sp)
            }
            Text("$likes", color = Color.White)
            Spacer(Modifier.height(12.dp))
            Text("💬", fontSize = 30.sp)
            Text("86", color = Color.White)
        }
    }
}
