package com.whatskids.tv.core.database

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.whatskids.tv.data.local.ArtworkDao
import com.whatskids.tv.data.local.ArtworkEntity
import com.whatskids.tv.data.local.LessonProgressDao
import com.whatskids.tv.data.local.LessonProgressEntity
import com.whatskids.tv.data.local.ProfileDao
import com.whatskids.tv.data.local.ProfileEntity

@Database(
    entities = [ProfileEntity::class, LessonProgressEntity::class, ArtworkEntity::class],
    version = 3,
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3)],
    exportSchema = true,
)
abstract class WhatsKidsDatabase : RoomDatabase() {

    abstract fun profileDao(): ProfileDao

    abstract fun lessonProgressDao(): LessonProgressDao

    abstract fun artworkDao(): ArtworkDao

    companion object {
        fun create(context: Context): WhatsKidsDatabase =
            Room.databaseBuilder(context, WhatsKidsDatabase::class.java, "whatskids.db").build()
    }
}
