package com.halhaplus.radar.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.halhaplus.radar.data.local.dao.HuntLogDao
import com.halhaplus.radar.data.local.dao.RuleDao
import com.halhaplus.radar.data.local.entity.HuntLogEntity
import com.halhaplus.radar.data.local.entity.RuleEntity

@Database(
    entities = [RuleEntity::class, HuntLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RadarDatabase : RoomDatabase() {
    abstract fun ruleDao(): RuleDao
    abstract fun huntLogDao(): HuntLogDao

    companion object {
        private const val DATABASE_NAME = "halhaplus_radar.db"

        fun create(context: Context): RadarDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                RadarDatabase::class.java,
                DATABASE_NAME
            ).fallbackToDestructiveMigration().build()
        }
    }
}
