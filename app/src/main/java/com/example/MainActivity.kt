package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.SessionStore
import com.example.data.SocialRepository
import com.example.data.local.IndianInstaDatabase
import com.example.ui.IndianInstaApp
import com.example.ui.theme.IndianInstaTheme
import com.example.viewmodel.IndianInstaViewModel

class MainActivity : ComponentActivity() {

  private val viewModel: IndianInstaViewModel by viewModels {
    val db = IndianInstaDatabase.getInstance(applicationContext)
    val repo =
      SocialRepository(
        userDao = db.userDao(),
        postDao = db.postDao(),
        commentDao = db.commentDao(),
        sessionStore = SessionStore(applicationContext),
      )
    IndianInstaViewModel.Factory(repo)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      IndianInstaTheme {
        IndianInstaApp(viewModel = viewModel)
      }
    }
  }
}
