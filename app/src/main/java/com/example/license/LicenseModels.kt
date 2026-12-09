package com.example.license

data class LicenseCheckResult(
  val ok: Boolean,
  val message: String,
  val expiry: String? = null,
)

enum class LicenseState {
  UNKNOWN, // initial / still checking
  NOT_ACTIVATED,
  VALID,
  INVALID,
  NETWORK_ERROR,
}
