package com.example.indianinsta.ui.screens
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
object Lang {
var hindi by mutableStateOf(true)
fun t(hi: String, en: String): String {
return if (hindi) hi else en
}
}
