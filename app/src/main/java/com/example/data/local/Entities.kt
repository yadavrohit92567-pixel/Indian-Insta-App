package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
  @PrimaryKey val handle: String,
  val displayName: String,
  val bio: String,
  val location: String,
  val avatarKey: String,
  val passwordHash: String,
)

@Entity(tableName = "posts")
data class PostEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val authorHandle: String,
  val authorName: String,
  val location: String,
  val caption: String,
  val imageUri: String,
  val createdAtMillis: Long,
  val seedLikesCount: Int = 0,
)

@Entity(
  tableName = "post_likes",
  primaryKeys = ["postId", "userHandle"],
)
data class PostLikeEntity(
  val postId: Long,
  val userHandle: String,
  val createdAtMillis: Long,
)

@Entity(
  tableName = "post_bookmarks",
  primaryKeys = ["postId", "userHandle"],
)
data class PostBookmarkEntity(
  val postId: Long,
  val userHandle: String,
)

@Entity(tableName = "comments")
data class CommentEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val postId: Long,
  val authorHandle: String,
  val authorName: String,
  val text: String,
  val createdAtMillis: Long,
)
