package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FeedDrawables
import com.example.ui.components.PostPhoto
import com.example.ui.components.TricolorStripe
import com.example.ui.theme.IndiaGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronOrange

@Composable
fun CreatePostScreen(
  defaultLocation: String,
  onPublish: (imageUri: String, caption: String, location: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var selectedImageUri by remember { mutableStateOf(FeedDrawables.KEY_JAIPUR) }
  var caption by remember { mutableStateOf("") }
  var location by remember(defaultLocation) { mutableStateOf(defaultLocation) }
  var showCaptionError by remember { mutableStateOf(false) }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        runCatching {
          context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
          )
        }
        selectedImageUri = uri.toString()
      }
    }

  val scrollState = rememberScrollState()

  Column(modifier = modifier.fillMaxSize()) {
    Surface(color = PureWhite, modifier = Modifier.fillMaxWidth()) {
      Column {
        Text(
          text = stringResource(R.string.create_post_title),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
        )
        TricolorStripe()
      }
    }

    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(scrollState)
          .padding(horizontal = 20.dp, vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Surface(
          modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f),
          shape = MaterialTheme.shapes.medium,
          color = PureWhite,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          PostPhoto(
            imageUri = selectedImageUri,
            contentDescription = stringResource(R.string.create_post_title),
            modifier = Modifier.fillMaxSize(),
          )
        }

        OutlinedButton(
          onClick = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          modifier =
            Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("create_pick_photo_button"),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.5.dp, IndiaGreen),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = IndiaGreen),
        ) {
          Icon(
            imageVector = Icons.Rounded.AddPhotoAlternate,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.create_pick_photo),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = stringResource(R.string.create_or_preset),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            FeedDrawables.presetChoices.forEach { (key, resId) ->
              val isSelected = selectedImageUri == key
              Surface(
                modifier =
                  Modifier.weight(1f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { selectedImageUri = key },
                shape = RoundedCornerShape(12.dp),
                border =
                  BorderStroke(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    color = if (isSelected) SaffronOrange else MaterialTheme.colorScheme.outline,
                  ),
              ) {
                Box(modifier = Modifier.fillMaxSize()) {
                  Image(
                    painter = painterResource(id = resId),
                    contentDescription = key,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                  if (isSelected) {
                    Icon(
                      imageVector = Icons.Rounded.CheckCircle,
                      contentDescription = null,
                      tint = SaffronOrange,
                      modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(18.dp),
                    )
                  }
                }
              }
            }
          }
        }

        OutlinedTextField(
          value = caption,
          onValueChange = {
            caption = it
            showCaptionError = false
          },
          label = { Text(stringResource(R.string.create_caption_label)) },
          placeholder = { Text(stringResource(R.string.create_caption_placeholder)) },
          minLines = 3,
          maxLines = 5,
          shape = RoundedCornerShape(14.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = SaffronOrange,
              unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
          modifier = Modifier.fillMaxWidth().testTag("create_caption_input"),
        )

        AnimatedVisibility(visible = showCaptionError) {
          Text(
            text = stringResource(R.string.create_error_caption),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
          )
        }

        OutlinedTextField(
          value = location,
          onValueChange = { location = it },
          label = { Text(stringResource(R.string.create_location_label)) },
          placeholder = { Text(stringResource(R.string.create_location_placeholder)) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.LocationOn,
              contentDescription = null,
              tint = IndiaGreen,
            )
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = IndiaGreen,
              unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
          modifier = Modifier.fillMaxWidth().testTag("create_location_input"),
        )

        Button(
          onClick = {
            if (caption.isBlank()) {
              showCaptionError = true
            } else {
              onPublish(selectedImageUri, caption, location)
              caption = ""
            }
          },
          modifier =
            Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("create_publish_button"),
          shape = RoundedCornerShape(16.dp),
          contentPadding = PaddingValues(vertical = 14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = SaffronOrange,
              contentColor = PureWhite,
            ),
        ) {
          Text(
            text = stringResource(R.string.create_publish_button),
            style = MaterialTheme.typography.titleMedium,
          )
        }
      }
    }
  }
}
