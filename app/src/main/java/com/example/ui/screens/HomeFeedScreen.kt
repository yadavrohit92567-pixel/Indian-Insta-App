package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ModeComment
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FeedPost
import com.example.model.UserProfile
import com.example.ui.components.PostPhoto
import com.example.ui.components.TricolorAvatar
import com.example.ui.components.TricolorStripe
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.IndiaGreen
import com.example.ui.theme.IndiaGreenContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronOrange
import kotlinx.coroutines.delay

@Composable
fun HomeFeedScreen(
  posts: List<FeedPost>,
  creators: List<UserProfile>,
  selectedCreatorFilter: String?,
  onSelectCreatorFilter: (String?) -> Unit,
  onToggleLike: (Long) -> Unit,
  onDoubleTapLike: (Long) -> Unit,
  onToggleBookmark: (Long) -> Unit,
  onOpenComments: (Long) -> Unit,
  onNavigateCreatePost: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val filteredPosts =
    remember(posts, selectedCreatorFilter) {
      if (selectedCreatorFilter == null) posts
      else posts.filter { it.authorHandle == selectedCreatorFilter }
    }

  Column(modifier = modifier.fillMaxSize()) {
    // Top Brand Header
    Surface(
      color = PureWhite,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              shape = RoundedCornerShape(50),
              color = SaffronContainer,
            ) {
              Text(
                text = "IN",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = SaffronOrange,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }

          IconButton(
            onClick = onNavigateCreatePost,
            modifier = Modifier.testTag("home_new_post_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.AddPhotoAlternate,
              contentDescription = stringResource(R.string.feed_new_post_desc),
              tint = IndiaGreen,
              modifier = Modifier.size(26.dp),
            )
          }
        }
        TricolorStripe()
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Featured Creators Stories Strip
      item(key = "creators_strip") {
        Surface(
          color = PureWhite,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        ) {
          Column(modifier = Modifier.padding(vertical = 12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.feed_stories_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (selectedCreatorFilter != null) {
                Surface(
                  modifier =
                    Modifier.heightIn(min = 36.dp)
                      .clip(RoundedCornerShape(50))
                      .clickable { onSelectCreatorFilter(null) },
                  shape = RoundedCornerShape(50),
                  color = IndiaGreenContainer,
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = stringResource(R.string.feed_filter_clear, selectedCreatorFilter),
                      style = MaterialTheme.typography.labelSmall,
                      color = IndiaGreen,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                      imageVector = Icons.Rounded.Close,
                      contentDescription = stringResource(R.string.feed_filter_all),
                      tint = IndiaGreen,
                      modifier = Modifier.size(14.dp),
                    )
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
              contentPadding = PaddingValues(horizontal = 16.dp),
              horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              items(creators, key = { it.handle }) { creator ->
                val isSelected = selectedCreatorFilter == creator.handle
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier =
                    Modifier.width(70.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .clickable { onSelectCreatorFilter(creator.handle) }
                      .padding(vertical = 4.dp),
                ) {
                  TricolorAvatar(
                    displayName = creator.displayName,
                    avatarKey = creator.avatarKey,
                    size = 58.dp,
                    isSelected = isSelected,
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = "@${creator.handle}",
                    style = MaterialTheme.typography.labelSmall,
                    color =
                      if (isSelected) SaffronOrange
                      else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }

      if (filteredPosts.isEmpty()) {
        item(key = "empty_feed") {
          Surface(
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(20.dp),
            shape = MaterialTheme.shapes.large,
            color = PureWhite,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Column(
              modifier = Modifier.padding(32.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(
                imageVector = Icons.Rounded.PhotoLibrary,
                contentDescription = null,
                tint = SaffronOrange,
                modifier = Modifier.size(44.dp),
              )
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = stringResource(R.string.feed_empty_title),
                style = MaterialTheme.typography.headlineSmall,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = stringResource(R.string.feed_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(filteredPosts, key = { it.id }) { post ->
          FeedPostCard(
            post = post,
            onToggleLike = { onToggleLike(post.id) },
            onDoubleTapLike = { onDoubleTapLike(post.id) },
            onToggleBookmark = { onToggleBookmark(post.id) },
            onOpenComments = { onOpenComments(post.id) },
            modifier =
              Modifier.widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun FeedPostCard(
  post: FeedPost,
  onToggleLike: () -> Unit,
  onDoubleTapLike: () -> Unit,
  onToggleBookmark: () -> Unit,
  onOpenComments: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showHeartBurst by remember { mutableStateOf(false) }

  LaunchedEffect(showHeartBurst) {
    if (showHeartBurst) {
      delay(650L)
      showHeartBurst = false
    }
  }

  val heartScale by
    animateFloatAsState(
      targetValue = if (post.isLikedByMe) 1.12f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "likeScale",
    )

  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    color = PureWhite,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shadowElevation = 1.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Author Header
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          TricolorAvatar(
            displayName = post.authorName,
            avatarKey = post.authorHandle,
            size = 40.dp,
          )
          Column {
            Text(
              text = post.authorName,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = IndiaGreen,
                modifier = Modifier.size(13.dp),
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = post.location,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        Text(
          text = formatRelativeTime(post.createdAtMillis),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      // Photo Canvas with double-tap to like
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(4f / 3f)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .pointerInput(post.id) {
              detectTapGestures(
                onDoubleTap = {
                  showHeartBurst = true
                  onDoubleTapLike()
                }
              )
            },
        contentAlignment = Alignment.Center,
      ) {
        PostPhoto(
          imageUri = post.imageUri,
          contentDescription = post.caption,
          modifier = Modifier.fillMaxSize(),
        )

        androidx.compose.animation.AnimatedVisibility(
          visible = showHeartBurst,
          enter = scaleIn(initialScale = 0.4f) + fadeIn(),
          exit = scaleOut(targetScale = 1.3f) + fadeOut(),
        ) {
          Icon(
            imageVector = Icons.Rounded.Favorite,
            contentDescription = null,
            tint = SaffronOrange,
            modifier = Modifier.size(84.dp),
          )
        }
      }

      // Action Bar (Like, Comment, Bookmark)
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onToggleLike,
            modifier = Modifier.testTag("like_button_${post.id}"),
          ) {
            Icon(
              imageVector =
                if (post.isLikedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
              contentDescription =
                stringResource(
                  if (post.isLikedByMe) R.string.feed_unlike_desc else R.string.feed_like_desc
                ),
              tint = if (post.isLikedByMe) SaffronOrange else MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(25.dp).scale(heartScale),
            )
          }
          Text(
            text = post.likesCount.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = if (post.isLikedByMe) SaffronOrange else MaterialTheme.colorScheme.onSurface,
          )

          Spacer(modifier = Modifier.width(8.dp))

          IconButton(
            onClick = onOpenComments,
            modifier = Modifier.testTag("comment_button_${post.id}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.ModeComment,
              contentDescription = stringResource(R.string.feed_comment_desc),
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(23.dp),
            )
          }
          Text(
            text = post.comments.size.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        IconButton(
          onClick = onToggleBookmark,
          modifier = Modifier.testTag("bookmark_button_${post.id}"),
        ) {
          Icon(
            imageVector =
              if (post.isBookmarkedByMe) Icons.Rounded.Bookmark
              else Icons.Outlined.BookmarkBorder,
            contentDescription =
              stringResource(
                if (post.isBookmarkedByMe) R.string.feed_unbookmark_desc
                else R.string.feed_bookmark_desc
              ),
            tint = if (post.isBookmarkedByMe) IndiaGreen else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(24.dp),
          )
        }
      }

      // Caption & Comment Preview
      Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)) {
        Text(
          text =
            buildAnnotatedString {
              withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                append("@${post.authorHandle}  ")
              }
              append(post.caption)
            },
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable(onClick = onOpenComments)
              .padding(vertical = 8.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          Column {
            Text(
              text =
                if (post.comments.isEmpty()) stringResource(R.string.feed_no_comments_yet)
                else stringResource(R.string.feed_comments_count, post.comments.size),
              style = MaterialTheme.typography.labelLarge,
              color = IndiaGreen,
            )
            post.comments.lastOrNull()?.let { latest ->
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "@${latest.authorHandle}: ${latest.text}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}
