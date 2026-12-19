package com.example.ui.screens
import com.example.indianinsta.ui.screens.Lang
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FeedPost
import com.example.model.UserProfile
import com.example.ui.components.PostPhoto
import com.example.ui.components.TricolorAvatar
import com.example.ui.components.TricolorStripe
import com.example.ui.theme.IndiaGreen
import com.example.ui.theme.IndiaGreenContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronOrange

@Composable
fun ProfileScreen(
  user: UserProfile,
  allPosts: List<FeedPost>,
  onEditProfile: (displayName: String, bio: String, location: String) -> Unit,
  onSignOut: () -> Unit,
  onOpenComments: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val myPosts = remember(allPosts, user.handle) { allPosts.filter { it.authorHandle == user.handle } }
  val savedPosts = remember(allPosts) { allPosts.filter { it.isBookmarkedByMe } }
  val totalLikesReceived = remember(myPosts) { myPosts.sumOf { it.likesCount } }

  var selectedTab by remember { mutableIntStateOf(0) }
  var showEditDialog by remember { mutableStateOf(false) }

  val displayedPosts = if (selectedTab == 0) myPosts else savedPosts

  Column(modifier = modifier.fillMaxSize()) {
    Surface(color = PureWhite, modifier = Modifier.fillMaxWidth()) {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "@${user.handle}",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          IconButton(
            onClick = onSignOut,
            modifier = Modifier.testTag("profile_sign_out_icon"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Logout,
              contentDescription = stringResource(R.string.profile_sign_out_button),
              tint = SaffronOrange,
            )
          }
        }
        TricolorStripe()
      }
    }

    LazyVerticalGrid(
      columns = GridCells.Fixed(3),
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 24.dp),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      item(span = { GridItemSpan(3) }, key = "profile_header") {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Surface(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = PureWhite,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Column(modifier = Modifier.padding(18.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
              ) {
                TricolorAvatar(
                  displayName = user.displayName,
                  avatarKey = user.avatarKey,
                  size = 76.dp,
                )

                Row(
                  modifier = Modifier.weight(1f),
                  horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                  ProfileStat(
                    value = myPosts.size.toString(),
                    label = stringResource(R.string.profile_posts_stat),
                    accent = SaffronOrange,
                  )
                  ProfileStat(
                    value = totalLikesReceived.toString(),
                    label = stringResource(R.string.profile_likes_stat),
                    accent = MaterialTheme.colorScheme.onSurface,
                  )
                  ProfileStat(
                    value = savedPosts.size.toString(),
                    label = stringResource(R.string.profile_saved_stat),
                    accent = IndiaGreen,
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              Text(
                text = user.displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )

              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.LocationOn,
                  contentDescription = null,
                  tint = IndiaGreen,
                  modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = user.location,
                  style = MaterialTheme.typography.labelMedium,
                  color = IndiaGreen,
                )
              }

              if (user.bio.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = user.bio,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              Spacer(modifier = Modifier.height(16.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                FilledTonalButton(
                  onClick = { showEditDialog = true },
                  modifier =
                    Modifier.weight(1f)
                      .heightIn(min = 48.dp)
                      .testTag("profile_edit_button"),
                  shape = RoundedCornerShape(14.dp),
                  colors =
                    ButtonDefaults.filledTonalButtonColors(
                      containerColor = IndiaGreenContainer,
                      contentColor = IndiaGreen,
                    ),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(stringResource(R.string.profile_edit_button))
                }

                OutlinedButton(
                  onClick = onSignOut,
                  modifier =
                    Modifier.weight(1f)
                      .heightIn(min = 48.dp)
                      .testTag("profile_sign_out_button"),
                  shape = RoundedCornerShape(14.dp),
                  border = BorderStroke(1.dp, SaffronOrange),
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = SaffronOrange),
                ) {
                  Text(stringResource(R.string.profile_sign_out_button))
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))
var showOther by remember { mutableStateOf(false) }
if (showOther) { var showReels by remember { mutableStateOf(false) }
if (showReels) {
com.example.indianinsta.ui.screens.OtherProfileScreen(onBack = { showOther = false })
} else {
Button(onClick = { showOther = true }) { Text("Meera ki Profile + Message") }
Text("Meera ki Profile + Message") }
if (showReels) {
com.example.indianinsta.ui.screens.ReelsScreen(onBack = { showReels = false })
} else {
Button(onClick = { showReels = true }) { Lang.t("Reels dekho", "Watch Reels")) }
Text(Lang.t("Reels dekho", "Watch Reels")) }
}Button(onClick = { com.example.indianinsta.ui.screens.Lang.hindi = !com.example.indianinsta.ui.screens.Lang.hindi }) { Text(if (com.example.indianinsta.ui.screens.Lang.hindi) "English me karo" else "Hindi me karo") }
Spacer(modifier = Modifier.height(14.dp))
          // Grid Tab Switcher
          Surface(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Row(modifier = Modifier.padding(4.dp).fillMaxWidth()) {
              ProfileGridTab(
                icon = Icons.Rounded.GridOn,
                label = stringResource(R.string.profile_tab_posts),
                selected = selectedTab == 0,
                accent = SaffronOrange,
                container = SaffronContainer,
                testTag = "profile_tab_posts",
                onClick = { selectedTab = 0 },
                modifier = Modifier.weight(1f),
              )
              ProfileGridTab(
                icon = Icons.Rounded.Bookmark,
                label = stringResource(R.string.profile_tab_saved),
                selected = selectedTab == 1,
                accent = IndiaGreen,
                container = IndiaGreenContainer,
                testTag = "profile_tab_saved",
                onClick = { selectedTab = 1 },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      if (displayedPosts.isEmpty()) {
        item(span = { GridItemSpan(3) }, key = "profile_empty") {
          Box(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text =
                stringResource(
                  if (selectedTab == 0) R.string.profile_empty_posts
                  else R.string.profile_empty_saved
                ),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
      } else {
        items(displayedPosts, key = { "${selectedTab}_${it.id}" }) { post ->
          Box(
            modifier =
              Modifier.aspectRatio(1f)
                .clickable { onOpenComments(post.id) }
                .testTag("profile_grid_post_${post.id}"),
          ) {
            PostPhoto(
              imageUri = post.imageUri,
              contentDescription = post.caption,
              modifier = Modifier.fillMaxSize(),
            )
            Surface(
              color = Color.Black.copy(alpha = 0.45f),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Favorite,
                  contentDescription = null,
                  tint = SaffronOrange,
                  modifier = Modifier.size(12.dp),
                )
                Text(
                  text = post.likesCount.toString(),
                  style = MaterialTheme.typography.labelSmall,
                  color = PureWhite,
                )
              }
            }
          }
        }
      }
    }
  }

  if (showEditDialog) {
    EditProfileDialog(
      user = user,
      onDismiss = { showEditDialog = false },
      onSave = { name, bio, location ->
        onEditProfile(name, bio, location)
        showEditDialog = false
      },
    )
  }
}

@Composable
private fun ProfileStat(
  value: String,
  label: String,
  accent: Color,
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      style = MaterialTheme.typography.headlineSmall,
      color = accent,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun ProfileGridTab(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  selected: Boolean,
  accent: Color,
  container: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(12.dp))
        .testTag(testTag)
        .clickable(onClick = onClick),
    shape = RoundedCornerShape(12.dp),
    color = if (selected) container else Color.Transparent,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun EditProfileDialog(
  user: UserProfile,
  onDismiss: () -> Unit,
  onSave: (displayName: String, bio: String, location: String) -> Unit,
) {
  var name by remember { mutableStateOf(user.displayName) }
  var bio by remember { mutableStateOf(user.bio) }
  var location by remember { mutableStateOf(user.location) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = PureWhite,
    title = {
      Text(
        text = stringResource(R.string.profile_edit_title),
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text(stringResource(R.string.auth_name_label)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("edit_profile_name"),
        )
        OutlinedTextField(
          value = location,
          onValueChange = { location = it },
          label = { Text(stringResource(R.string.create_location_label)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("edit_profile_location"),
        )
        OutlinedTextField(
          value = bio,
          onValueChange = { bio = it },
          label = { Text(stringResource(R.string.profile_bio_label)) },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth().testTag("edit_profile_bio"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(name, bio, location) },
        colors = ButtonDefaults.buttonColors(containerColor = IndiaGreen, contentColor = PureWhite),
        modifier = Modifier.testTag("edit_profile_save"),
      ) {
        Text(stringResource(R.string.profile_save_changes))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.profile_cancel), color = SaffronOrange)
      }
    },
  )
}
