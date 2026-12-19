package com.example.indianinsta.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OtherProfileScreen(onBack: () -> Unit = {}) {
    var following by remember { mutableStateOf(false) }
    var followers by remember { mutableIntStateOf(1240) }
    var showChat by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf("Hi Rohit! 👋") }

    if (showChat) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { showChat = false }) { Text("← Back") }
                Text("Meera", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                items(messages) { m ->
                    Box(
                        Modifier.fillMaxWidth().padding(4.dp),
                        contentAlignment = if (m.startsWith("Me:")) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Text(
                            m.removePrefix("Me: "),
                            Modifier.clip(RoundedCornerShape(16.dp))
                                .background(if (m.startsWith("Me:")) Color(0xFFFF6B00) else Color(0xFFEEEEEE))
                                .padding(12.dp),
                            color = if (m.startsWith("Me:")) Color.White else Color.Black
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(text, { text = it }, Modifier.weight(1f), placeholder = { Text("Message likho...") })
                Spacer(Modifier.width(8.dp))
                Button(onClick = {
                    if (text.isNotBlank()) { messages.add("Me: $text"); text = "" }
                }) { Text("Send") }
            }
        }
        return
    }

    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth()) {
            TextButton(onClick = onBack) { Text("← Back") }
        }
        Box(
            Modifier.size(100.dp).clip(CircleShape).background(Color(0xFFFF6B00)),
            contentAlignment = Alignment.Center
        ) { Text("M", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(12.dp))
        Text("Meera Sharma", fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Text("@meera.sharma", color = Color.Gray)
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("86", fontWeight = FontWeight.Bold); Text("Posts", color = Color.Gray)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$followers", fontWeight = FontWeight.Bold); Text("Followers", color = Color.Gray)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("210", fontWeight = FontWeight.Bold); Text("Following", color = Color.Gray)
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    following = !following
                    followers += if (following) 1 else -1
                },
                Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (following) Color(0xFFEEEEEE) else Color(0xFFFF6B00),
                    contentColor = if (following) Color.Black else Color.White
                )
            ) { Text(if (following) "Following" else "Follow") }
            Spacer(Modifier.width(12.dp))
            OutlinedButton(onClick = { showChat = true }, Modifier.weight(1f)) { Text("Message") }
        }
    }
}
