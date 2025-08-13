package com.example.myblind.data.source.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.myblind.data.model.entity.ContentEntity
import com.example.myblind.data.source.local.dao.ContentDao

@Database(entities = [ContentEntity::class], version = 1)
@TypeConverters(DataConverter::class)
abstract class AppDatabase: RoomDatabase() {

    abstract fun contentDao(): ContentDao
}