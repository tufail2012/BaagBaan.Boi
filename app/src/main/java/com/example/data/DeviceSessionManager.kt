package com.example.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.annotation.Keep
import com.example.util.SafeFirebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.util.Locale
import java.util.UUID

@Keep
@IgnoreExtraProperties
data class DeviceSession(
    val deviceId: String = "",
    val deviceName: String = "",
    val androidVersion: String = "",
    val appVersion: String = "",
    val active: Boolean = false,
    val revoked: Boolean = false,
    val loginAt: Long = 0L,
    val lastActiveAt: Long = 0L,
    val isCurrentDevice: Boolean = false
)

/**
 * Manages real-time active device sessions under `users/{uid}/sessions/{deviceId}`
 * in Firestore so users can inspect signed-in phones and remotely log out one or all
 * other devices instantaneously.
 */
object DeviceSessionManager {
    private const val TAG = "DeviceSessionManager"
    private const val PREFS_NAME = "device_session_prefs"
    private const val KEY_INSTALL_DEVICE_ID = "install_device_id"
    private const val COLLECTION_USERS = "users"
    private const val COLLECTION_SESSIONS = "sessions"

    fun getDeviceId(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_INSTALL_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val generated = UUID.randomUUID().toString()
        prefs.edit().putString(KEY_INSTALL_DEVICE_ID, generated).apply()
        return generated
    }

    fun getDeviceName(): String {
        val rawManufacturer = Build.MANUFACTURER?.trim().orEmpty()
        val rawModel = Build.MODEL?.trim().orEmpty()
        if (rawManufacturer.isEmpty() && rawModel.isEmpty()) return "Android Device"
        if (rawModel.startsWith(rawManufacturer, ignoreCase = true)) {
            return rawModel.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        }
        val cleanManufacturer = rawManufacturer.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
        return "$cleanManufacturer $rawModel".trim()
    }

    fun getAndroidVersionLabel(): String {
        val release = Build.VERSION.RELEASE?.takeIf { it.isNotBlank() } ?: Build.VERSION.SDK_INT.toString()
        return "Android $release"
    }

    @Suppress("DEPRECATION")
    fun getAppVersionLabel(context: Context): String {
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.applicationContext.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                context.applicationContext.packageManager.getPackageInfo(context.packageName, 0)
            }
            info.versionName?.takeIf { it.isNotBlank() } ?: "1.0"
        } catch (_: Exception) {
            "1.0"
        }
    }

    private fun getDb(context: Context? = null): FirebaseFirestore? {
        return SafeFirebase.getDb(context)
    }

    private fun sessionsCollection(db: FirebaseFirestore, uid: String) =
        db.collection(COLLECTION_USERS).document(uid).collection(COLLECTION_SESSIONS)

    /**
     * Creates or refreshes the current install's session document in Firestore.
     * Always clears any prior `revoked = true` state so re-signing in on a previously
     * logged-out device starts cleanly.
     */
    suspend fun registerOrRefreshSession(context: Context, uid: String) {
        if (uid.isBlank()) return
        val db = getDb(context) ?: return
        val deviceId = getDeviceId(context)
        val docRef = sessionsCollection(db, uid).document(deviceId)
        val now = System.currentTimeMillis()
        try {
            val existingLoginAt = try {
                val snap = docRef.get().await()
                if (snap.exists()) {
                    (snap.get("loginAt") as? Number)?.toLong()?.takeIf { it > 0L }
                } else null
            } catch (_: Exception) {
                null
            }

            val payload = hashMapOf<String, Any>(
                "deviceId" to deviceId,
                "deviceName" to getDeviceName(),
                "androidVersion" to getAndroidVersionLabel(),
                "appVersion" to getAppVersionLabel(context),
                "active" to true,
                "revoked" to false,
                "loginAt" to (existingLoginAt ?: now),
                "lastActiveAt" to now,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload, SetOptions.merge()).await()
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "Failed to register/refresh session: ${e.message}")
        }
    }

    /**
     * Checks the current session status on app startup/foreground WITHOUT overwriting
     * a remotely revoked session (`revoked == true`).
     *
     * Returns `true` if the session is active/valid, or `false` if another device
     * already revoked this install while the app was closed or offline.
     */
    suspend fun verifyOrRefreshSession(context: Context, uid: String): Boolean {
        if (uid.isBlank()) return true
        val db = getDb(context) ?: return true
        val deviceId = getDeviceId(context)
        val docRef = sessionsCollection(db, uid).document(deviceId)
        val now = System.currentTimeMillis()
        return try {
            val snap = try {
                docRef.get(Source.SERVER).await()
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                // Fall back to default/cache only when offline or server is unreachable.
                try {
                    docRef.get().await()
                } catch (ce: CancellationException) {
                    throw ce
                } catch (_: Exception) {
                    null
                }
            }

            if (snap != null && snap.exists() && snap.getBoolean("revoked") == true) {
                // Never un-revoke a remotely logged-out device on reopen.
                return false
            }

            val existingLoginAt = if (snap != null && snap.exists()) {
                (snap.get("loginAt") as? Number)?.toLong()?.takeIf { it > 0L }
            } else null

            val payload = hashMapOf<String, Any>(
                "deviceId" to deviceId,
                "deviceName" to getDeviceName(),
                "androidVersion" to getAndroidVersionLabel(),
                "appVersion" to getAppVersionLabel(context),
                "active" to true,
                "revoked" to false,
                "loginAt" to (existingLoginAt ?: now),
                "lastActiveAt" to now,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload, SetOptions.merge()).await()
            true
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "Failed to verify/refresh session: ${e.message}")
            true
        }
    }

    /**
     * Watches the current device's session doc for remote logout (`revoked == true`).
     * Anti-false-logout guard: ignores offline cache snapshots, missing documents,
     * and transient listener errors.
     */
    fun observeCurrentSessionRevocation(
        context: Context,
        uid: String,
        onRevoked: () -> Unit
    ): ListenerRegistration? {
        if (uid.isBlank()) return null
        val db = getDb(context) ?: return null
        val currentDeviceId = getDeviceId(context)
        return try {
            sessionsCollection(db, uid)
                .document(currentDeviceId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Session revocation listener error: ${error.message}")
                        return@addSnapshotListener
                    }
                    if (snapshot == null || !snapshot.exists()) return@addSnapshotListener
                    // Never trigger remote logout from stale offline cache snapshots.
                    if (snapshot.metadata.isFromCache) return@addSnapshotListener
                    if (snapshot.getBoolean("revoked") == true) {
                        onRevoked()
                    }
                }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to attach revocation listener: ${e.message}")
            null
        }
    }

    /**
     * Streams all active, non-revoked sessions for [uid], sorted with the current
     * device pinned first and other devices sorted by `lastActiveAt` descending.
     */
    fun observeActiveSessions(
        context: Context,
        uid: String,
        onUpdate: (List<DeviceSession>) -> Unit
    ): ListenerRegistration? {
        if (uid.isBlank()) {
            onUpdate(emptyList())
            return null
        }
        val db = getDb(context) ?: return null
        val currentDeviceId = getDeviceId(context)
        return try {
            sessionsCollection(db, uid)
                .whereEqualTo("active", true)
                .whereEqualTo("revoked", false)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Active sessions listener error: ${error.message}")
                        return@addSnapshotListener
                    }
                    if (snapshot == null) return@addSnapshotListener
                    val sessions = snapshot.documents.mapNotNull { doc ->
                        val id = doc.getString("deviceId")?.takeIf { it.isNotBlank() } ?: doc.id
                        val isCurrent = id == currentDeviceId
                        DeviceSession(
                            deviceId = id,
                            deviceName = doc.getString("deviceName")?.takeIf { it.isNotBlank() }
                                ?: if (isCurrent) getDeviceName() else "Android Device",
                            androidVersion = doc.getString("androidVersion")?.takeIf { it.isNotBlank() }
                                ?: "Android",
                            appVersion = doc.getString("appVersion")?.takeIf { it.isNotBlank() } ?: "",
                            active = doc.getBoolean("active") ?: true,
                            revoked = doc.getBoolean("revoked") ?: false,
                            loginAt = (doc.get("loginAt") as? Number)?.toLong() ?: 0L,
                            lastActiveAt = (doc.get("lastActiveAt") as? Number)?.toLong() ?: 0L,
                            isCurrentDevice = isCurrent
                        )
                    }.sortedWith(
                        compareByDescending<DeviceSession> { it.isCurrentDevice }
                            .thenByDescending { it.lastActiveAt }
                    )
                    onUpdate(sessions)
                }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to attach active sessions listener: ${e.message}")
            null
        }
    }

    /**
     * Remotely revokes a single target device session so that phone is signed out
     * immediately by its real-time revocation listener.
     */
    suspend fun revokeDeviceSession(uid: String, targetDeviceId: String) {
        if (uid.isBlank() || targetDeviceId.isBlank()) return
        val db = getDb() ?: return
        try {
            sessionsCollection(db, uid)
                .document(targetDeviceId)
                .set(
                    mapOf(
                        "active" to false,
                        "revoked" to true,
                        "revokedAt" to System.currentTimeMillis(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
                .await()
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "Failed to revoke session $targetDeviceId: ${e.message}")
            throw e
        }
    }

    /**
     * Batch-revokes every active device session except the current phone install.
     * Returns the count of revoked devices.
     */
    suspend fun revokeAllOtherDevices(context: Context, uid: String): Int {
        if (uid.isBlank()) return 0
        val db = getDb(context) ?: return 0
        val currentDeviceId = getDeviceId(context)
        return try {
            val snapshot = sessionsCollection(db, uid)
                .whereEqualTo("active", true)
                .whereEqualTo("revoked", false)
                .get()
                .await()
            val others = snapshot.documents.filter { doc ->
                val id = doc.getString("deviceId")?.takeIf { it.isNotBlank() } ?: doc.id
                id != currentDeviceId
            }
            if (others.isEmpty()) return 0

            val now = System.currentTimeMillis()
            val revokePayload = mapOf(
                "active" to false,
                "revoked" to true,
                "revokedAt" to now,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            // Firestore WriteBatch supports up to 500 writes per batch.
            others.chunked(450).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { doc ->
                    batch.set(doc.reference, revokePayload, SetOptions.merge())
                }
                batch.commit().await()
            }
            others.size
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "Failed to revoke all other devices: ${e.message}")
            throw e
        }
    }

    /**
     * Marks the current device's session inactive during a normal manual logout
     * before calling `FirebaseAuth.signOut()`.
     */
    suspend fun markCurrentSessionLoggedOut(context: Context, uid: String) {
        if (uid.isBlank()) return
        val db = getDb(context) ?: return
        val currentDeviceId = getDeviceId(context)
        try {
            sessionsCollection(db, uid)
                .document(currentDeviceId)
                .set(
                    mapOf(
                        "active" to false,
                        "lastActiveAt" to System.currentTimeMillis(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
                .await()
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "Failed to mark current session logged out: ${e.message}")
        }
    }

    fun formatRelativeLastActive(lastActiveAt: Long, isCurrentDevice: Boolean): String {
        if (isCurrentDevice) return "Active now"
        if (lastActiveAt <= 0L) return "Recently active"
        val diffMs = (System.currentTimeMillis() - lastActiveAt).coerceAtLeast(0L)
        val minutes = diffMs / 60_000L
        val hours = minutes / 60L
        val days = hours / 24L
        return when {
            minutes < 1L -> "Last active just now"
            minutes < 60L -> "Last active ${minutes}m ago"
            hours < 24L -> "Last active ${hours}h ago"
            days == 1L -> "Last active yesterday"
            days < 30L -> "Last active ${days}d ago"
            else -> "Last active ${days / 30L}mo ago"
        }
    }
}
