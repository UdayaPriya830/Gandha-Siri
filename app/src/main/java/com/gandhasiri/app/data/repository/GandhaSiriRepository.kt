package com.gandhasiri.app.data.repository

import com.gandhasiri.app.data.local.dao.*
import com.gandhasiri.app.data.local.entities.*
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GandhaSiriRepository @Inject constructor(
    private val treeDao: TreeDao,
    private val girthLogDao: GirthLogDao,
    private val securityEventDao: SecurityEventDao,
    private val contactDao: EmergencyContactDao
) {
    // ── Trees ──────────────────────────────────────────────────────────────
    val allTrees: Flow<List<TreeEntity>> = treeDao.getAllTrees()

    suspend fun registerTree(
        farmerName: String, village: String, photoPath: String,
        lat: Double, lng: Double, girth: Float, year: Int, nickname: String, notes: String
    ): String {
        val serial   = (treeDao.getLastSerial() ?: 0) + 1
        val yearNow  = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
        val treeId   = "GS-KA-$yearNow-${serial.toString().padStart(5, '0')}"
        treeDao.insertTree(
            TreeEntity(treeId, farmerName, village, photoPath, lat, lng, girth, year, nickname, notes = notes)
        )
        // Also log the initial girth
        girthLogDao.insertLog(GirthLogEntity(treeId = treeId, girthCm = girth))
        return treeId
    }

    suspend fun getTree(treeId: String) = treeDao.getTreeById(treeId)
    suspend fun deleteTree(tree: TreeEntity) = treeDao.deleteTree(tree)
    suspend fun getTreeCount() = treeDao.getTreeCount()

    // ── Girth Logs ─────────────────────────────────────────────────────────
    fun getGirthLogs(treeId: String): Flow<List<GirthLogEntity>> = girthLogDao.getLogsForTree(treeId)
    suspend fun addGirthLog(treeId: String, girth: Float, note: String = "") =
        girthLogDao.insertLog(GirthLogEntity(treeId = treeId, girthCm = girth, note = note))
    suspend fun getLatestGirth(treeId: String) = girthLogDao.getLatestLog(treeId)

    // ── Security ───────────────────────────────────────────────────────────
    val allSecurityEvents: Flow<List<SecurityEventEntity>> = securityEventDao.getAllEvents()
    val panicEvents: Flow<List<SecurityEventEntity>> = securityEventDao.getPanicEvents()
    suspend fun logSecurityEvent(event: SecurityEventEntity) = securityEventDao.insertEvent(event)

    // ── Contacts ───────────────────────────────────────────────────────────
    val allContacts: Flow<List<EmergencyContactEntity>> = contactDao.getAllContacts()
    suspend fun addContact(contact: EmergencyContactEntity) = contactDao.insertContact(contact)
    suspend fun deleteContact(contact: EmergencyContactEntity) = contactDao.deleteContact(contact)

    // ── Heartwood Estimator ────────────────────────────────────────────────
    fun estimateHarvestYear(currentGirthCm: Float, plantingYear: Int): Int {
        // Sandalwood grows ~1.5–2 cm girth/year; heartwood ready at ~60 cm girth
        val targetGirth   = 60f
        val growthPerYear = 1.8f
        val yearsNeeded   = if (currentGirthCm >= targetGirth) 0
                            else ((targetGirth - currentGirthCm) / growthPerYear).toInt()
        val currentYear   = Calendar.getInstance().get(Calendar.YEAR)
        return currentYear + yearsNeeded
    }

    fun maturityPercent(currentGirthCm: Float): Int =
        ((currentGirthCm / 60f) * 100).toInt().coerceIn(0, 100)
}
