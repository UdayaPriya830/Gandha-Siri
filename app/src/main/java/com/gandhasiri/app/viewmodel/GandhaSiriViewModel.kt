package com.gandhasiri.app.viewmodel

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.telephony.SmsManager
import androidx.core.app.NotificationCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gandhasiri.app.data.local.entities.*
import com.gandhasiri.app.data.repository.GandhaSiriRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GandhaSiriViewModel @Inject constructor(
    private val repo: GandhaSiriRepository,
    @ApplicationContext private val ctx: Context
) : ViewModel() {

    val trees        = repo.allTrees.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val events       = repo.allSecurityEvents.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val contacts     = repo.allContacts.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _toastMsg = MutableSharedFlow<String>()
    val toastMsg = _toastMsg.asSharedFlow()

    // ── Tree Registration ──────────────────────────────────────────────────
    fun registerTree(
        farmerName: String, village: String, photoPath: String,
        lat: Double, lng: Double, girth: Float, year: Int,
        nickname: String = "", notes: String = "",
        onDone: (String) -> Unit
    ) = viewModelScope.launch {
        val id = repo.registerTree(farmerName, village, photoPath, lat, lng, girth, year, nickname, notes)
        _toastMsg.emit("Tree registered! ID: $id")
        onDone(id)
    }

    fun deleteTree(tree: TreeEntity) = viewModelScope.launch { repo.deleteTree(tree) }

    // ── Girth Logs ─────────────────────────────────────────────────────────
    fun getGirthLogs(treeId: String) = repo.getGirthLogs(treeId)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addGirthMeasurement(treeId: String, girth: Float, note: String = "") =
        viewModelScope.launch {
            repo.addGirthLog(treeId, girth, note)
            _toastMsg.emit("Measurement saved!")
        }

    // ── Maturity ───────────────────────────────────────────────────────────
    fun estimateHarvest(girth: Float, year: Int) = repo.estimateHarvestYear(girth, year)
    fun maturityPercent(girth: Float)             = repo.maturityPercent(girth)

    // ── Contacts ───────────────────────────────────────────────────────────
    fun addContact(name: String, phone: String, relation: String = "Neighbour") =
        viewModelScope.launch { repo.addContact(EmergencyContactEntity(name = name, phone = phone, relation = relation)) }

    fun deleteContact(c: EmergencyContactEntity) = viewModelScope.launch { repo.deleteContact(c) }

    // ── Panic Alert ────────────────────────────────────────────────────────
    fun sendPanicAlert(lat: Double, lng: Double) = viewModelScope.launch {
        val contactList = contacts.value
        val msg = "GANDHA-SIRI ALERT: Suspicious activity near your farm! Location: https://maps.google.com/?q=$lat,$lng"

        // Log the event
        repo.logSecurityEvent(
            SecurityEventEntity(eventType = "PANIC", description = "Panic button activated", latitude = lat, longitude = lng)
        )

        // Simulated SMS — real SMS requires SEND_SMS permission granted at runtime
        contactList.forEach { contact ->
            try {
                val smsManager = SmsManager.getDefault()
                smsManager.sendTextMessage(contact.phone, null, msg, null, null)
            } catch (e: Exception) {
                // Fallback: open SMS intent
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data  = Uri.parse("smsto:${contact.phone}")
                    putExtra("sms_body", msg)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                ctx.startActivity(intent)
            }
        }

        // Push notification
        showPanicNotification()
        val count = contactList.size
        _toastMsg.emit("Alert sent to $count neighbour(s)!")
    }

    private fun showPanicNotification() {
        val nm      = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel("panic_ch", "Panic Alerts", NotificationManager.IMPORTANCE_HIGH)
        nm.createNotificationChannel(channel)
        val notif = NotificationCompat.Builder(ctx, "panic_ch")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("GANDHA-SIRI: Panic Alert Sent!")
            .setContentText("Your neighbours have been notified of suspicious activity.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        nm.notify(1001, notif)
    }
}
