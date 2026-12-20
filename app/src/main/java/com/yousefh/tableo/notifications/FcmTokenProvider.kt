package com.yousefh.tableo.notifications

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FcmTokenProvider @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun getTokenOrNull(): String? {
        if (!hasNotificationPermission()) return null

        return try {
            withTimeoutOrNull(TOKEN_FETCH_TIMEOUT_MS) {
                FirebaseMessaging.getInstance().token.await()
            }?.trim()?.takeIf { it.isNotEmpty() && it.length <= MAX_TOKEN_LENGTH }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            null
        }
    }

    private fun hasNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    companion object {
        private const val TOKEN_FETCH_TIMEOUT_MS = 1_500L
        private const val MAX_TOKEN_LENGTH = 4096
    }
}