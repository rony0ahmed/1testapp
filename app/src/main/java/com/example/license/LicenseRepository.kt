package com.example.license

import android.content.Context
import android.provider.Settings
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private val Context.licenseDataStore: DataStore<Preferences> by preferencesDataStore(name = "license_prefs")

class LicenseRepository(private val context: Context) {

  private val client =
    OkHttpClient.Builder()
      .connectTimeout(20, TimeUnit.SECONDS)
      .readTimeout(20, TimeUnit.SECONDS)
      .followRedirects(true)
      .followSslRedirects(true)
      .build()

  private val KEY_LICENSE = stringPreferencesKey("license_key")
  private val KEY_LAST_OK_AT = longPreferencesKey("last_ok_at")
  private val KEY_EXPIRY = stringPreferencesKey("expiry")

  val savedLicenseKey: Flow<String?> =
    context.licenseDataStore.data.map { prefs -> prefs[KEY_LICENSE] }

  fun getDeviceId(): String {
    return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
      ?: "unknown-device"
  }

  suspend fun getSavedKey(): String? {
    return context.licenseDataStore.data.first()[KEY_LICENSE]
  }

  suspend fun getLastOkAt(): Long {
    return context.licenseDataStore.data.first()[KEY_LAST_OK_AT] ?: 0L
  }

  suspend fun saveLicense(key: String, expiry: String?) {
    context.licenseDataStore.edit { prefs ->
      prefs[KEY_LICENSE] = key.trim().uppercase()
      prefs[KEY_LAST_OK_AT] = System.currentTimeMillis()
      if (expiry != null) {
        prefs[KEY_EXPIRY] = expiry
      } else {
        prefs.remove(KEY_EXPIRY)
      }
    }
  }

  suspend fun clearLicense() {
    context.licenseDataStore.edit { prefs ->
      prefs.remove(KEY_LICENSE)
      prefs.remove(KEY_LAST_OK_AT)
      prefs.remove(KEY_EXPIRY)
    }
  }

  /**
   * Online check against Google Apps Script.
   * action = "activate" on first entry, "check" for periodic validation.
   */
  suspend fun checkLicense(key: String, action: String = "check"): LicenseCheckResult {
    return withContext(Dispatchers.IO) {
      try {
        val deviceId = getDeviceId()
        val url = buildUrl(key, deviceId, action)
        val request =
          Request.Builder()
            .url(url)
            .get()
            .header("User-Agent", "MetaAutoPro-Android")
            .build()

        client.newCall(request).execute().use { response ->
          val body = response.body?.string().orEmpty()
          if (!response.isSuccessful) {
            return@withContext LicenseCheckResult(false, "Server error: HTTP ${response.code}")
          }
          val json = JSONObject(body)
          val ok = json.optBoolean("ok", false)
          val message = json.optString("message", if (ok) "OK" else "Failed")
          val expiry = if (json.isNull("expiry")) null else json.optString("expiry", null)
          LicenseCheckResult(ok, message, expiry)
        }
      } catch (e: Exception) {
        LicenseCheckResult(false, "Network error: ${e.message ?: "unknown"}")
      }
    }
  }

  private fun buildUrl(key: String, deviceId: String, action: String): String {
    val base = LicenseConfig.LICENSE_SERVER_URL
    val q =
      listOf(
          "action" to action,
          "key" to key,
          "deviceId" to deviceId,
          "token" to LicenseConfig.SECRET_TOKEN,
        )
        .joinToString("&") { (k, v) ->
          "${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}"
        }
    return if (base.contains("?")) "$base&$q" else "$base?$q"
  }

  /** Decide overall license state (called on start + periodically). */
  suspend fun resolveState(forceOnline: Boolean = false): LicenseState {
    val key = getSavedKey()
    if (key.isNullOrBlank()) return LicenseState.NOT_ACTIVATED

    val lastOk = getLastOkAt()
    val now = System.currentTimeMillis()
    val needsOnline = forceOnline || (now - lastOk > LicenseConfig.RECHECK_INTERVAL_MS)

    if (!needsOnline) {
      return LicenseState.VALID
    }

    val result = checkLicense(key, action = "check")
    if (result.ok) {
      saveLicense(key, result.expiry)
      return LicenseState.VALID
    }

    // Network error → grace period
    if (result.message.startsWith("Network error")) {
      if (now - lastOk <= LicenseConfig.OFFLINE_GRACE_MS) {
        return LicenseState.VALID
      }
      return LicenseState.NETWORK_ERROR
    }

    // Explicitly invalid
    clearLicense()
    return LicenseState.INVALID
  }
}
