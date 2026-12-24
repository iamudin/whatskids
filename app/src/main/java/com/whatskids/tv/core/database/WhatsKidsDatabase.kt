package com.whatskids.tv.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.whatskids.tv.data.local.ProfileDao
import com.whatskids.tv.data.local.ProfileEntity

@Database(entities = [ProfileEntity::class], version = 1, exportSchema = true)
abstract class WhatsKidsDatabase : RoomDatabase() {

    abstract fun profileDao(): ProfileDao

    companion object {
        fun create(context: Context): WhatsKidsDatabase =
            Room.databaseBuilder(context, WhatsKidsDatabase::class.java, "whatskids.db").build()
    }
}
