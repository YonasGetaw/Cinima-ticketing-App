package com.example.cinetix.data.repository

import android.util.Log
import com.example.cinetix.core.network.SupabaseClientModule
import com.example.cinetix.domain.model.NotificationItem
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
private data class NotificationDto(
    @SerialName("id") val id: String,
    @SerialName("user_id") val userId: String? = "usr_001",
    @SerialName("title") val title: String,
    @SerialName("message") val message: String,
    @SerialName("timestamp") val timestamp: String,
    @SerialName("is_read") val isRead: Boolean = false,
    @SerialName("target_route") val targetRoute: String? = null
)

object NotificationRepository {

    private val scope = CoroutineScope(Dispatchers.IO)
    private val supabase = SupabaseClientModule.client

    private val _notifications = MutableStateFlow<List<NotificationItem>>(MockDataRepository.sampleNotifications)
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    init {
        fetchFromSupabase()
    }

    fun fetchFromSupabase() {
        scope.launch {
            try {
                val list = supabase.from("notifications")
                    .select()
                    .decodeList<NotificationDto>()

                if (list.isNotEmpty()) {
                    _notifications.value = list.map { dto ->
                        NotificationItem(
                            id = dto.id,
                            title = dto.title,
                            message = dto.message,
                            timestamp = dto.timestamp,
                            isRead = dto.isRead,
                            targetRoute = dto.targetRoute
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e("NotificationRepo", "Fetch Supabase notifications note (local active): ${e.message}")
            }
        }
    }

    fun markAsRead(id: String) {
        _notifications.value = _notifications.value.map { item ->
            if (item.id == id) item.copy(isRead = true) else item
        }

        scope.launch {
            try {
                supabase.from("notifications").update({
                    set("is_read", true)
                }) {
                    filter { eq("id", id) }
                }
            } catch (e: Exception) {
                Log.e("NotificationRepo", "Mark read error: ${e.message}")
            }
        }
    }

    fun markAllAsRead() {
        _notifications.value = _notifications.value.map { item ->
            item.copy(isRead = true)
        }

        scope.launch {
            try {
                supabase.from("notifications").update({
                    set("is_read", true)
                }) {
                    filter { eq("is_read", false) }
                }
            } catch (e: Exception) {
                Log.e("NotificationRepo", "Mark all read error: ${e.message}")
            }
        }
    }

    fun clearAll() {
        val idsToDelete = _notifications.value.map { it.id }
        _notifications.value = emptyList()

        scope.launch {
            try {
                idsToDelete.forEach { id ->
                    supabase.from("notifications").delete {
                        filter { eq("id", id) }
                    }
                }
            } catch (e: Exception) {
                Log.e("NotificationRepo", "Clear all error: ${e.message}")
            }
        }
    }

    fun addNotification(title: String, message: String, targetRoute: String? = null) {
        val newDto = NotificationDto(
            id = "n_${UUID.randomUUID().toString().take(8)}",
            title = title,
            message = message,
            timestamp = "Just now",
            isRead = false,
            targetRoute = targetRoute
        )

        val newItem = NotificationItem(
            id = newDto.id,
            title = newDto.title,
            message = newDto.message,
            timestamp = newDto.timestamp,
            isRead = newDto.isRead,
            targetRoute = newDto.targetRoute
        )

        _notifications.value = listOf(newItem) + _notifications.value

        scope.launch {
            try {
                supabase.from("notifications").upsert(newDto)
            } catch (e: Exception) {
                Log.e("NotificationRepo", "Insert notification error: ${e.message}")
            }
        }
    }
}
