package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AuthErrorType
import com.example.model.AuthMode
import com.example.model.AuthUiState
import com.example.ui.components.TricolorStripe
import com.example.ui.theme.IndiaGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronOrange

@Composable
fun LoginScreen(
  state: AuthUiState,
  onModeChange: (AuthMode) -> Unit,
  onHandleChange: (String) -> Unit,
  onDisplayNameChange: (String) -> Unit,
  onCityChange: (String) -> Unit,
  onPasswordChange: (String) -> Unit,
  onSubmit: () -> Unit,
  onQuickDemoSignIn: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var passwordVisible by remember { mutableStateOf(false) }
  val scrollState = rememberScrollState()

  val errorMessage =
    when (state.error) {
      AuthErrorType.HANDLE_TOO_SHORT -> stringResource(R.string.auth_error_handle)
      AuthErrorType.PASSWORD_TOO_SHORT -> stringResource(R.string.auth_error_password)
      AuthErrorType.NAME_REQUIRED -> stringResource(R.string.auth_error_name)
      AuthErrorType.INVALID_CREDENTIALS -> stringResource(R.string.auth_error_invalid_credentials)
      AuthErrorType.HANDLE_TAKEN -> stringResource(R.string.auth_error_handle_taken)
      null -> null
    }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(PureWhite)
        .drawBehind {
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(SaffronOrange.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(size.width * 0.15f, size.height * 0.08f),
                radius = size.minDimension * 0.72f,
              ),
            radius = size.minDimension * 0.72f,
            center = Offset(size.width * 0.15f, size.height * 0.08f),
          )
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(IndiaGreen.copy(alpha = 0.12f), Color.Transparent),
                center = Offset(size.width * 0.88f, size.height * 0.92f),
                radius = size.minDimension * 0.72f,
              ),
            radius = size.minDimension * 0.72f,
            center = Offset(size.width * 0.88f, size.height * 0.92f),
          )
        }
        .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(scrollState)
          .padding(horizontal = 24.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Surface(
          modifier = Modifier.size(84.dp),
          shape = RoundedCornerShape(24.dp),
          color = PureWhite,
          shadowElevation = 4.dp,
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_indian_insta_icon_1797582609688),
            contentDescription = stringResource(R.string.app_name),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().padding(6.dp),
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.displaySmall,
          color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(8.dp))

        TricolorStripe(modifier = Modifier.width(120.dp).clip(RoundedCornerShape(50)))

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = stringResource(R.string.auth_tagline),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Main Auth Card
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          color = PureWhite,
          shadowElevation = 2.dp,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            // Mode Switcher
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(modifier = Modifier.padding(4.dp).fillMaxWidth()) {
                val isLogin = state.mode == AuthMode.LOGIN
                AuthModePill(
                  label = stringResource(R.string.auth_mode_login),
                  selected = isLogin,
                  accent = SaffronOrange,
                  testTag = "auth_tab_login",
                  onClick = { onModeChange(AuthMode.LOGIN) },
                  modifier = Modifier.weight(1f),
                )
                AuthModePill(
                  label = stringResource(R.string.auth_mode_register),
                  selected = !isLogin,
                  accent = IndiaGreen,
                  testTag = "auth_tab_register",
                  onClick = { onModeChange(AuthMode.REGISTER) },
                  modifier = Modifier.weight(1f),
                )
              }
            }

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
              value = state.handle,
              onValueChange = onHandleChange,
              label = { Text(stringResource(R.string.auth_handle_label)) },
              placeholder = { Text(stringResource(R.string.auth_handle_placeholder)) },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.AlternateEmail,
                  contentDescription = null,
                  tint = SaffronOrange,
                )
              },
              singleLine = true,
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
              shape = RoundedCornerShape(14.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = SaffronOrange,
                  unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
              modifier = Modifier.fillMaxWidth().testTag("auth_handle_input"),
            )

            AnimatedVisibility(visible = state.mode == AuthMode.REGISTER) {
              Column {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                  value = state.displayName,
                  onValueChange = onDisplayNameChange,
                  label = { Text(stringResource(R.string.auth_name_label)) },
                  placeholder = { Text(stringResource(R.string.auth_name_placeholder)) },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Rounded.Person,
                      contentDescription = null,
                      tint = IndiaGreen,
                    )
                  },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                  shape = RoundedCornerShape(14.dp),
                  colors =
                    OutlinedTextFieldDefaults.colors(
                      focusedBorderColor = IndiaGreen,
                      unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                  modifier = Modifier.fillMaxWidth().testTag("auth_name_input"),
                )

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                  value = state.city,
                  onValueChange = onCityChange,
                  label = { Text(stringResource(R.string.auth_city_label)) },
                  placeholder = { Text(stringResource(R.string.auth_city_placeholder)) },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Rounded.LocationOn,
                      contentDescription = null,
                      tint = IndiaGreen,
                    )
                  },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                  shape = RoundedCornerShape(14.dp),
                  colors =
                    OutlinedTextFieldDefaults.colors(
                      focusedBorderColor = IndiaGreen,
                      unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                  modifier = Modifier.fillMaxWidth().testTag("auth_city_input"),
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
              value = state.password,
              onValueChange = onPasswordChange,
              label = { Text(stringResource(R.string.auth_password_label)) },
              placeholder = { Text(stringResource(R.string.auth_password_placeholder)) },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.Lock,
                  contentDescription = null,
                  tint = SaffronOrange,
                )
              },
              trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                  Icon(
                    imageVector =
                      if (passwordVisible) Icons.Rounded.VisibilityOff
                      else Icons.Rounded.Visibility,
                    contentDescription = "Toggle password visibility",
                  )
                }
              },
              visualTransformation =
                if (passwordVisible) VisualTransformation.None
                else PasswordVisualTransformation(),
              singleLine = true,
              keyboardOptions =
                KeyboardOptions(
                  keyboardType = KeyboardType.Password,
                  imeAction = ImeAction.Done,
                ),
              keyboardActions = KeyboardActions(onDone = { onSubmit() }),
              shape = RoundedCornerShape(14.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = SaffronOrange,
                  unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
              modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
            )

            AnimatedVisibility(visible = errorMessage != null) {
              Text(
                text = errorMessage.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 10.dp),
              )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
              onClick = onSubmit,
              enabled = !state.isSubmitting,
              modifier =
                Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("auth_submit_button"),
              shape = RoundedCornerShape(16.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor =
                    if (state.mode == AuthMode.LOGIN) SaffronOrange else IndiaGreen,
                  contentColor = PureWhite,
                ),
              contentPadding = PaddingValues(vertical = 14.dp),
            ) {
              if (state.isSubmitting) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  strokeWidth = 2.dp,
                  color = PureWhite,
                )
              } else {
                Text(
                  text =
                    stringResource(
                      if (state.mode == AuthMode.LOGIN) R.string.auth_submit_login
                      else R.string.auth_submit_register
                    ),
                  style = MaterialTheme.typography.titleMedium,
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedButton(
          onClick = onQuickDemoSignIn,
          enabled = !state.isSubmitting,
          modifier =
            Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("auth_demo_button"),
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.5.dp, IndiaGreen),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = IndiaGreen),
        ) {
          Text(
            text = stringResource(R.string.auth_demo_button),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = stringResource(R.string.auth_local_notice),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
private fun AuthModePill(
  label: String,
  selected: Boolean,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(50))
        .testTag(testTag)
        .clickable(onClick = onClick),
    shape = RoundedCornerShape(50),
    color = if (selected) PureWhite else Color.Transparent,
    shadowElevation = if (selected) 1.dp else 0.dp,
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
