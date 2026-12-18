package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

data class UserProfile(
  val handle: String,
  val displayName: String,
  val bio: String,
  val location: String,
  val avatarKey: String,
)

data class PostComment(
  val id: Long,
  val postId: Long,
  val authorHandle: String,
  val authorName: String,
  val text: String,
  val createdAtMillis: Long,
)

data class FeedPost(
  val id: Long,
  val authorHandle: String,
  val authorName: String,
  val location: String,
  val caption: String,
  val imageUri: String,
  val createdAtMillis: Long,
  val likesCount: Int,
  val isLikedByMe: Boolean,
  val isBookmarkedByMe: Boolean,
  val comments: List<PostComment>,
)

enum class AuthMode {
  LOGIN,
  REGISTER,
}

enum class AuthErrorType {
  HANDLE_TOO_SHORT,
  PASSWORD_TOO_SHORT,
  NAME_REQUIRED,
  INVALID_CREDENTIALS,
  HANDLE_TAKEN,
}

data class AuthUiState(
  val mode: AuthMode = AuthMode.LOGIN,
  val handle: String = "",
  val displayName: String = "",
  val city: String = "",
  val password: String = "",
  val error: AuthErrorType? = null,
  val isSubmitting: Boolean = false,
)

object FeedDrawables {
  const val SCHEME_DRAWABLE = "drawable://"
  const val KEY_JAIPUR = "drawable://img_feed_jaipur"
  const val KEY_VARANASI = "drawable://img_feed_varanasi"
  const val KEY_KERALA = "drawable://img_feed_kerala"
  const val KEY_CHAI = "drawable://img_feed_chai"

  val presetChoices: List<Pair<String, Int>> =
    listOf(
      KEY_JAIPUR to R.drawable.img_feed_jaipur_1797582612163,
      KEY_VARANASI to R.drawable.img_feed_varanasi_1797582611026,
      KEY_KERALA to R.drawable.img_feed_kerala_1797582610590,
      KEY_CHAI to R.drawable.img_feed_chai_1797582613856,
    )

  @DrawableRes
  fun resolveDrawableRes(imageUri: String): Int? =
    when (imageUri) {
      KEY_JAIPUR -> R.drawable.img_feed_jaipur_1797582612163
      KEY_VARANASI -> R.drawable.img_feed_varanasi_1797582611026
      KEY_KERALA -> R.drawable.img_feed_kerala_1797582610590
      KEY_CHAI -> R.drawable.img_feed_chai_1797582613856
      else -> null
    }
}
