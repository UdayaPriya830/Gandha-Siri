package com.gandhasiri.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.gandhasiri.app.data.local.dao.*
import com.gandhasiri.app.data.local.entities.*

@Database(
    entities = [
        TreeEntity::class,
        GirthLogEntity::class,
        SecurityEventEntity::class,
        EmergencyContactEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GandhaSiriDatabase : RoomDatabase() {
    abstract fun treeDao(): TreeDao
    abstract fun girthLogDao(): GirthLogDao
    abstract fun securityEventDao(): SecurityEventDao
    abstract fun emergencyContactDao(): EmergencyContactDao
}
