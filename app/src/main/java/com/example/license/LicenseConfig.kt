package com.example.license

/**
 * Google Apps Script Web App URL + shared secret.
 * Deploy LicenseServer.gs then paste the Web App URL here.
 */
object LicenseConfig {
  // Example: "https://script.google.com/macros/s/AKfycbyD5_5p-bX7HkIg_W0ECFXCk7TG_5NfN1MwibLhTHL4lAjfXQyxsinGsr1hepZyYc_WCQ/exec"
  const val LICENSE_SERVER_URL = "https://script.google.com/macros/s/AKfycbyD5_5p-bX7HkIg_W0ECFXCk7TG_5NfN1MwibLhTHL4lAjfXQyxsinGsr1hepZyYc_WCQ/exec"

  // Must match SECRET_TOKEN inside scripts/LicenseServer.gs
  const val SECRET_TOKEN = "CHANGE_THIS_TO_A_LONG_RANDOM_STRING"

  /** How often to re-validate online while the app is open */
  const val RECHECK_INTERVAL_MS = 6 * 60 * 60 * 1000L // 6 hours

  /** After last successful check, allow offline use for this long */
  const val OFFLINE_GRACE_MS = 48 * 60 * 60 * 1000L // 48 hours
}
