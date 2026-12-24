package com.whatskids.tv.core.database

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.whatskids.tv.data.local.ArtworkDao
import com.whatskids.tv.data.local.ArtworkEntity
import com.whatskids.tv.data.local.ChildSettingsEntity
import com.whatskids.tv.data.local.CloudVideoDao
import com.whatskids.tv.data.local.CloudVideoEntity
import com.whatskids.tv.data.local.DailyUsageEntity
import com.whatskids.tv.data.local.DeletedChildEntity
import com.whatskids.tv.data.local.HabitCheckDao
import com.whatskids.tv.data.local.HabitCheckEntity
import com.whatskids.tv.data.local.LessonProgressDao
import com.whatskids.tv.data.local.LessonProgressEntity
import com.whatskids.tv.data.local.ParentalControlsDao
import com.whatskids.tv.data.local.ProfileDao
import com.whatskids.tv.data.local.ProfileEntity
import com.whatskids.tv.data.local.SyncDao
import com.whatskids.tv.data.local.VideoProgressDao
import com.whatskids.tv.data.local.VideoProgressEntity

@Database(
    entities = [
        ProfileEntity::class,
        LessonProgressEntity::class,
        ArtworkEntity::class,
        VideoProgressEntity::class,
        HabitCheckEntity::class,
        CloudVideoEntity::class,
        DeletedChildEntity::class,
        ChildSettingsEntity::class,
        DailyUsageEntity::class,
    ],
    version = 6,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
    ],
    exportSchema = true,
)
abstract class WhatsKidsDatabase : RoomDatabase() {

    abstract fun profileDao(): ProfileDao

    abstract fun lessonProgressDao(): LessonProgressDao

    abstract fun artworkDao(): ArtworkDao

    abstract fun videoProgressDao(): VideoProgressDao

    abstract fun habitCheckDao(): HabitCheckDao

    abstract fun cloudVideoDao(): CloudVideoDao

    abstract fun syncDao(): SyncDao

    abstract fun parentalControlsDao(): ParentalControlsDao

    companion object {
        fun create(context: Context): WhatsKidsDatabase =
            Room.databaseBuilder(context, WhatsKidsDatabase::class.java, "whatskids.db").build()
    }
}
