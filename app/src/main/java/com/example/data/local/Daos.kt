package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
  @Query("SELECT * FROM users WHERE handle = :handle LIMIT 1")
  fun observeUser(handle: String): Flow<UserEntity?>

  @Query("SELECT * FROM users WHERE handle = :handle LIMIT 1")
  suspend fun getUserByHandle(handle: String): UserEntity?

  @Query("SELECT * FROM users")
  fun observeAllUsers(): Flow<List<UserEntity>>

  @Query("SELECT COUNT(*) FROM users")
  suspend fun getUserCount(): Int

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertUser(user: UserEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertSeedUsers(users: List<UserEntity>)

  @Update
  suspend fun updateUser(user: UserEntity)
}

@Dao
interface PostDao {
  @Query("SELECT * FROM posts ORDER BY createdAtMillis DESC")
  fun observeAllPosts(): Flow<List<PostEntity>>

  @Query("SELECT COUNT(*) FROM posts")
  suspend fun getPostCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPost(post: PostEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSeedPosts(posts: List<PostEntity>)

  @Query("SELECT * FROM post_likes")
  fun observeAllLikes(): Flow<List<PostLikeEntity>>

  @Query("SELECT * FROM post_likes WHERE postId = :postId AND userHandle = :userHandle LIMIT 1")
  suspend fun findLike(postId: Long, userHandle: String): PostLikeEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLike(like: PostLikeEntity)

  @Query("DELETE FROM post_likes WHERE postId = :postId AND userHandle = :userHandle")
  suspend fun deleteLike(postId: Long, userHandle: String)

  @Query("SELECT * FROM post_bookmarks WHERE userHandle = :userHandle")
  fun observeUserBookmarks(userHandle: String): Flow<List<PostBookmarkEntity>>

  @Query("SELECT * FROM post_bookmarks WHERE postId = :postId AND userHandle = :userHandle LIMIT 1")
  suspend fun findBookmark(postId: Long, userHandle: String): PostBookmarkEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBookmark(bookmark: PostBookmarkEntity)

  @Query("DELETE FROM post_bookmarks WHERE postId = :postId AND userHandle = :userHandle")
  suspend fun deleteBookmark(postId: Long, userHandle: String)
}

@Dao
interface CommentDao {
  @Query("SELECT * FROM comments ORDER BY createdAtMillis ASC")
  fun observeAllComments(): Flow<List<CommentEntity>>

  @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY createdAtMillis ASC")
  fun observeCommentsForPost(postId: Long): Flow<List<CommentEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertComment(comment: CommentEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSeedComments(comments: List<CommentEntity>)
}
