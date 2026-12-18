package com.example.data

import com.example.data.local.CommentDao
import com.example.data.local.CommentEntity
import com.example.data.local.PostBookmarkEntity
import com.example.data.local.PostDao
import com.example.data.local.PostEntity
import com.example.data.local.PostLikeEntity
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.model.AuthErrorType
import com.example.model.FeedDrawables
import com.example.model.FeedPost
import com.example.model.PostComment
import com.example.model.UserProfile
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

sealed interface AuthResult {
  data class Success(val handle: String) : AuthResult

  data class Failure(val error: AuthErrorType) : AuthResult
}

@OptIn(ExperimentalCoroutinesApi::class)
class SocialRepository(
  private val userDao: UserDao,
  private val postDao: PostDao,
  private val commentDao: CommentDao,
  private val sessionStore: SessionStore,
) {

  val activeHandleFlow: Flow<String?> = sessionStore.activeHandleFlow

  val activeUserFlow: Flow<UserProfile?> =
    activeHandleFlow.flatMapLatest { handle ->
      if (handle.isNullOrBlank()) flowOf(null)
      else userDao.observeUser(handle).map { it?.toProfile() }
    }

  val allCreatorsFlow: Flow<List<UserProfile>> =
    userDao.observeAllUsers().map { list -> list.map { it.toProfile() } }

  val feedPostsFlow: Flow<List<FeedPost>> =
    activeHandleFlow.flatMapLatest { activeHandle ->
      val bookmarksFlow =
        if (activeHandle.isNullOrBlank()) flowOf(emptyList())
        else postDao.observeUserBookmarks(activeHandle)

      combine(
        postDao.observeAllPosts(),
        postDao.observeAllLikes(),
        commentDao.observeAllComments(),
        bookmarksFlow,
      ) { posts, likes, comments, bookmarks ->
        val likesByPost = likes.groupBy { it.postId }
        val commentsByPost = comments.groupBy { it.postId }
        val bookmarkedIds = bookmarks.map { it.postId }.toSet()

        posts.map { post ->
          val postLikes = likesByPost[post.id].orEmpty()
          val likedByMe =
            !activeHandle.isNullOrBlank() && postLikes.any { it.userHandle == activeHandle }
          val postComments =
            commentsByPost[post.id].orEmpty().map { c ->
              PostComment(
                id = c.id,
                postId = c.postId,
                authorHandle = c.authorHandle,
                authorName = c.authorName,
                text = c.text,
                createdAtMillis = c.createdAtMillis,
              )
            }
          FeedPost(
            id = post.id,
            authorHandle = post.authorHandle,
            authorName = post.authorName,
            location = post.location,
            caption = post.caption,
            imageUri = post.imageUri,
            createdAtMillis = post.createdAtMillis,
            likesCount = post.seedLikesCount + postLikes.size,
            isLikedByMe = likedByMe,
            isBookmarkedByMe = post.id in bookmarkedIds,
            comments = postComments,
          )
        }
      }
    }

  suspend fun ensureSeeded() =
    withContext(Dispatchers.IO) {
      if (userDao.getUserCount() == 0) {
        val demoHash = hashPassword("india123")
        userDao.insertSeedUsers(
          listOf(
            UserEntity(
              handle = "aarav_india",
              displayName = "Aarav Sharma",
              bio = "Chasing golden hours from Jaipur to Kerala. Heritage, street chai & stories.",
              location = "Jaipur, Rajasthan",
              avatarKey = "jaipur",
              passwordHash = demoHash,
            ),
            UserEntity(
              handle = "meera_lens",
              displayName = "Meera Nair",
              bio = "Documenting river towns, quiet ghats, and coastal backwaters.",
              location = "Kochi, Kerala",
              avatarKey = "kerala",
              passwordHash = demoHash,
            ),
            UserEntity(
              handle = "kabir_eats",
              displayName = "Kabir Verma",
              bio = "Kulhad chai hunter & monsoon street food explorer.",
              location = "Old Delhi",
              avatarKey = "chai",
              passwordHash = demoHash,
            ),
            UserEntity(
              handle = "ananya_ghats",
              displayName = "Ananya Mishra",
              bio = "Evening lamps, brass bells & timeless architecture.",
              location = "Varanasi, UP",
              avatarKey = "varanasi",
              passwordHash = demoHash,
            ),
          )
        )
      }

      if (postDao.getPostCount() == 0) {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        val jaipurId =
          postDao.insertPost(
            PostEntity(
              authorHandle = "aarav_india",
              authorName = "Aarav Sharma",
              location = "Hawa Mahal, Jaipur",
              caption =
                "Saffron evening light washing over 953 sandstone windows. Jaipur never loses its magic at sunset.",
              imageUri = FeedDrawables.KEY_JAIPUR,
              createdAtMillis = now - 2 * hour,
              seedLikesCount = 128,
            )
          )
        val keralaId =
          postDao.insertPost(
            PostEntity(
              authorHandle = "meera_lens",
              authorName = "Meera Nair",
              location = "Alleppey Backwaters, Kerala",
              caption =
                "Emerald palms, glassy lagoons, and the slowest morning cruise on the backwaters.",
              imageUri = FeedDrawables.KEY_KERALA,
              createdAtMillis = now - 5 * hour,
              seedLikesCount = 94,
            )
          )
        val varanasiId =
          postDao.insertPost(
            PostEntity(
              authorHandle = "ananya_ghats",
              authorName = "Ananya Mishra",
              location = "Dashashwamedh Ghat, Varanasi",
              caption =
                "Hundreds of earthen diyas drifting across the Ganga at twilight. Pure stillness.",
              imageUri = FeedDrawables.KEY_VARANASI,
              createdAtMillis = now - 9 * hour,
              seedLikesCount = 216,
            )
          )
        val chaiId =
          postDao.insertPost(
            PostEntity(
              authorHandle = "kabir_eats",
              authorName = "Kabir Verma",
              location = "Chandni Chowk, Delhi",
              caption =
                "Cardamom-spiced kulhad chai and crispy namkeen—the undisputed fuel of every Indian morning.",
              imageUri = FeedDrawables.KEY_CHAI,
              createdAtMillis = now - 14 * hour,
              seedLikesCount = 173,
            )
          )

        commentDao.insertSeedComments(
          listOf(
            CommentEntity(
              postId = jaipurId,
              authorHandle = "meera_lens",
              authorName = "Meera Nair",
              text = "The pink sandstone glow in this frame is unreal!",
              createdAtMillis = now - hour,
            ),
            CommentEntity(
              postId = jaipurId,
              authorHandle = "kabir_eats",
              authorName = "Kabir Verma",
              text = "Need to visit the rooftop cafe across the street next month.",
              createdAtMillis = now - 40 * 60_000L,
            ),
            CommentEntity(
              postId = keralaId,
              authorHandle = "aarav_india",
              authorName = "Aarav Sharma",
              text = "Those reflections in the green water look like a painting.",
              createdAtMillis = now - 3 * hour,
            ),
            CommentEntity(
              postId = varanasiId,
              authorHandle = "kabir_eats",
              authorName = "Kabir Verma",
              text = "Nothing matches evening Aarti on the ghats.",
              createdAtMillis = now - 6 * hour,
            ),
            CommentEntity(
              postId = chaiId,
              authorHandle = "ananya_ghats",
              authorName = "Ananya Mishra",
              text = "I can almost smell the crushed green cardamom from here!",
              createdAtMillis = now - 10 * hour,
            ),
          )
        )
      }
    }

  suspend fun login(rawHandle: String, password: String): AuthResult =
    withContext(Dispatchers.IO) {
      val handle = normalizeHandle(rawHandle)
      if (handle.length < 3) return@withContext AuthResult.Failure(AuthErrorType.HANDLE_TOO_SHORT)
      if (password.length < 4) return@withContext AuthResult.Failure(AuthErrorType.PASSWORD_TOO_SHORT)

      val existing = userDao.getUserByHandle(handle)
      if (existing == null || existing.passwordHash != hashPassword(password)) {
        return@withContext AuthResult.Failure(AuthErrorType.INVALID_CREDENTIALS)
      }
      sessionStore.setActiveHandle(handle)
      AuthResult.Success(handle)
    }

  suspend fun register(
    rawHandle: String,
    displayName: String,
    city: String,
    password: String,
  ): AuthResult =
    withContext(Dispatchers.IO) {
      val handle = normalizeHandle(rawHandle)
      val cleanName = displayName.trim()
      val cleanCity = city.trim().ifBlank { "India" }
      if (handle.length < 3) return@withContext AuthResult.Failure(AuthErrorType.HANDLE_TOO_SHORT)
      if (cleanName.isBlank()) return@withContext AuthResult.Failure(AuthErrorType.NAME_REQUIRED)
      if (password.length < 4) return@withContext AuthResult.Failure(AuthErrorType.PASSWORD_TOO_SHORT)

      if (userDao.getUserByHandle(handle) != null) {
        return@withContext AuthResult.Failure(AuthErrorType.HANDLE_TAKEN)
      }

      userDao.insertUser(
        UserEntity(
          handle = handle,
          displayName = cleanName,
          bio = "Sharing moments on Indian Insta from $cleanCity.",
          location = cleanCity,
          avatarKey = handle.first().toString(),
          passwordHash = hashPassword(password),
        )
      )
      sessionStore.setActiveHandle(handle)
      AuthResult.Success(handle)
    }

  suspend fun quickDemoLogin(): AuthResult =
    withContext(Dispatchers.IO) {
      ensureSeeded()
      sessionStore.setActiveHandle("aarav_india")
      AuthResult.Success("aarav_india")
    }

  suspend fun signOut() {
    sessionStore.clearSession()
  }

  suspend fun toggleLike(postId: Long, userHandle: String) =
    withContext(Dispatchers.IO) {
      val existing = postDao.findLike(postId, userHandle)
      if (existing == null) {
        postDao.insertLike(
          PostLikeEntity(
            postId = postId,
            userHandle = userHandle,
            createdAtMillis = System.currentTimeMillis(),
          )
        )
      } else {
        postDao.deleteLike(postId, userHandle)
      }
    }

  suspend fun setLiked(postId: Long, userHandle: String) =
    withContext(Dispatchers.IO) {
      if (postDao.findLike(postId, userHandle) == null) {
        postDao.insertLike(
          PostLikeEntity(
            postId = postId,
            userHandle = userHandle,
            createdAtMillis = System.currentTimeMillis(),
          )
        )
      }
    }

  suspend fun toggleBookmark(postId: Long, userHandle: String) =
    withContext(Dispatchers.IO) {
      val existing = postDao.findBookmark(postId, userHandle)
      if (existing == null) {
        postDao.insertBookmark(PostBookmarkEntity(postId = postId, userHandle = userHandle))
      } else {
        postDao.deleteBookmark(postId, userHandle)
      }
    }

  suspend fun addComment(postId: Long, user: UserProfile, text: String) =
    withContext(Dispatchers.IO) {
      val trimmed = text.trim()
      if (trimmed.isBlank()) return@withContext
      commentDao.insertComment(
        CommentEntity(
          postId = postId,
          authorHandle = user.handle,
          authorName = user.displayName,
          text = trimmed,
          createdAtMillis = System.currentTimeMillis(),
        )
      )
    }

  suspend fun createPost(
    user: UserProfile,
    imageUri: String,
    caption: String,
    location: String,
  ) =
    withContext(Dispatchers.IO) {
      postDao.insertPost(
        PostEntity(
          authorHandle = user.handle,
          authorName = user.displayName,
          location = location.trim().ifBlank { user.location },
          caption = caption.trim(),
          imageUri = imageUri,
          createdAtMillis = System.currentTimeMillis(),
          seedLikesCount = 0,
        )
      )
    }

  suspend fun updateProfile(handle: String, displayName: String, bio: String, location: String) =
    withContext(Dispatchers.IO) {
      val current = userDao.getUserByHandle(handle) ?: return@withContext
      userDao.updateUser(
        current.copy(
          displayName = displayName.trim().ifBlank { current.displayName },
          bio = bio.trim(),
          location = location.trim().ifBlank { current.location },
        )
      )
    }

  private fun normalizeHandle(raw: String): String =
    raw.trim().removePrefix("@").lowercase().replace(" ", "_")

  private fun hashPassword(password: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
  }

  private fun UserEntity.toProfile(): UserProfile =
    UserProfile(
      handle = handle,
      displayName = displayName,
      bio = bio,
      location = location,
      avatarKey = avatarKey,
    )
}
