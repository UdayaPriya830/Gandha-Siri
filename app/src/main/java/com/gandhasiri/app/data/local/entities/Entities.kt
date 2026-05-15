package com.gandhasiri.app.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "trees")
data class TreeEntity(
    @PrimaryKey val treeId: String,           // e.g. GS-KA-2024-00001
    val farmerName: String,
    val villageName: String,
    val photoPath: String,
    val latitude: Double,
    val longitude: Double,
    val girthCm: Float,
    val plantingYear: Int,
    val nickname: String = "",
    val registeredAt: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@Entity(
    tableName = "girth_logs",
    foreignKeys = [ForeignKey(
        entity = TreeEntity::class,
        parentColumns = ["treeId"],
        childColumns = ["treeId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class GirthLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val treeId: String,
    val girthCm: Float,
    val loggedAt: Long = System.currentTimeMillis(),
    val note: String = ""
)

@Entity(tableName = "security_events")
data class SecurityEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val treeId: String = "",
    val eventType: String,   // PANIC | CHECKLIST | NOTE
    val description: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val relation: String = "Neighbour"
)
