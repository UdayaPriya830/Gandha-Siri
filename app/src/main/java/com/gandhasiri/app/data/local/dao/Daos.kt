package com.gandhasiri.app.data.local.dao

import androidx.room.*
import com.gandhasiri.app.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TreeDao {
    @Query("SELECT * FROM trees ORDER BY registeredAt DESC")
    fun getAllTrees(): Flow<List<TreeEntity>>

    @Query("SELECT * FROM trees WHERE treeId = :treeId")
    suspend fun getTreeById(treeId: String): TreeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTree(tree: TreeEntity)

    @Delete
    suspend fun deleteTree(tree: TreeEntity)

    @Query("SELECT COUNT(*) FROM trees")
    suspend fun getTreeCount(): Int

    @Query("SELECT MAX(CAST(SUBSTR(treeId, -5) AS INTEGER)) FROM trees")
    suspend fun getLastSerial(): Int?
}

@Dao
interface GirthLogDao {
    @Query("SELECT * FROM girth_logs WHERE treeId = :treeId ORDER BY loggedAt ASC")
    fun getLogsForTree(treeId: String): Flow<List<GirthLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: GirthLogEntity)

    @Query("SELECT * FROM girth_logs WHERE treeId = :treeId ORDER BY loggedAt DESC LIMIT 1")
    suspend fun getLatestLog(treeId: String): GirthLogEntity?
}

@Dao
interface SecurityEventDao {
    @Query("SELECT * FROM security_events ORDER BY timestamp DESC")
    fun getAllEvents(): Flow<List<SecurityEventEntity>>

    @Insert
    suspend fun insertEvent(event: SecurityEventEntity)

    @Query("SELECT * FROM security_events WHERE eventType = 'PANIC' ORDER BY timestamp DESC LIMIT 10")
    fun getPanicEvents(): Flow<List<SecurityEventEntity>>
}

@Dao
interface EmergencyContactDao {
    @Query("SELECT * FROM emergency_contacts")
    fun getAllContacts(): Flow<List<EmergencyContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: EmergencyContactEntity)

    @Delete
    suspend fun deleteContact(contact: EmergencyContactEntity)
}
