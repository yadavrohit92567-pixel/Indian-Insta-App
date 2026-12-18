package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    UserEntity::class,
    PostEntity::class,
    PostLikeEntity::class,
    PostBookmarkEntity::class,
    CommentEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class IndianInstaDatabase : RoomDatabase() {
  abstract fun userDao(): UserDao

  abstract fun postDao(): PostDao

  abstract fun commentDao(): CommentDao

  companion object {
    @Volatile private var INSTANCE: IndianInstaDatabase? = null

    fun getInstance(context: Context): IndianInstaDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                IndianInstaDatabase::class.java,
                "indian_insta_db",
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
