package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.FeedDrawables
import com.example.ui.theme.IndiaGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronOrange

@Composable
fun TricolorStripe(modifier: Modifier = Modifier) {
  Row(modifier = modifier.fillMaxWidth().height(3.dp)) {
    Box(modifier = Modifier.weight(1f).height(3.dp).background(SaffronOrange))
    Box(modifier = Modifier.weight(1f).height(3.dp).background(PureWhite))
    Box(modifier = Modifier.weight(1f).height(3.dp).background(IndiaGreen))
  }
}

@Composable
fun TricolorAvatar(
  displayName: String,
  avatarKey: String,
  size: Dp = 44.dp,
  isSelected: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val ringBrush =
    Brush.linearGradient(
      colors = listOf(SaffronOrange, PureWhite, IndiaGreen),
    )

  val innerFill =
    when (avatarKey) {
      "jaipur" -> SaffronOrange.copy(alpha = 0.16f)
      "kerala" -> IndiaGreen.copy(alpha = 0.16f)
      "varanasi" -> SaffronOrange.copy(alpha = 0.22f)
      "chai" -> IndiaGreen.copy(alpha = 0.20f)
      else -> MaterialTheme.colorScheme.primaryContainer
    }

  val initials =
    displayName
      .trim()
      .split(" ")
      .filter { it.isNotBlank() }
      .take(2)
      .joinToString("") { it.first().uppercase() }
      .ifBlank { "IN" }

  Box(
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .border(width = if (isSelected) 3.dp else 2.dp, brush = ringBrush, shape = CircleShape)
        .padding(3.dp)
        .clip(CircleShape)
        .background(PureWhite)
        .padding(1.dp)
        .clip(CircleShape)
        .background(innerFill),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = initials,
      style =
        MaterialTheme.typography.labelLarge.copy(
          fontSize = (size.value * 0.34f).sp,
          fontWeight = FontWeight.Bold,
        ),
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
fun PostPhoto(
  imageUri: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val drawableRes = FeedDrawables.resolveDrawableRes(imageUri)
  if (drawableRes != null) {
    Image(
      painter = painterResource(id = drawableRes),
      contentDescription = contentDescription,
      contentScale = ContentScale.Crop,
      modifier = modifier.fillMaxSize(),
    )
  } else {
    AsyncImage(
      model = imageUri,
      contentDescription = contentDescription,
      contentScale = ContentScale.Crop,
      modifier = modifier.fillMaxSize(),
    )
  }
}

fun formatRelativeTime(timestampMillis: Long): String {
  val diff = (System.currentTimeMillis() - timestampMillis).coerceAtLeast(0L)
  val minutes = diff / 60_000L
  val hours = diff / 3_600_000L
  val days = diff / 86_400_000L
  return when {
    minutes < 1 -> "Just now"
    minutes < 60 -> "${minutes}m ago"
    hours < 24 -> "${hours}h ago"
    else -> "${days}d ago"
  }
}
