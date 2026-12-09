/**
 * Meta Auto Pro - License Server (Google Apps Script)
 * -------------------------------------------------
 * SETUP:
 * 1. Create a new Google Sheet
 * 2. Extensions > Apps Script → paste this entire file
 * 3. Change SECRET_TOKEN below
 * 4. Deploy > New deployment > Web app
 *    - Execute as: Me
 *    - Who has access: Anyone
 * 5. Copy the Web App URL into LicenseConfig.kt (LICENSE_SERVER_URL)
 *    and set the same SECRET_TOKEN there
 *
 * Sheet tab name: Licenses
 * Columns (row 1 = header):
 *   A: LicenseKey | B: Status | C: Expiry | D: DeviceId | E: BoundAt | F: UserNote | G: LastSeen
 *
 * Status: active | inactive
 * Expiry: YYYY-MM-DD (empty = never expires)
 */

// ========== CONFIG ==========
const SECRET_TOKEN = "CHANGE_THIS_TO_A_LONG_RANDOM_STRING";
const SHEET_NAME = "Licenses";

// ========== ENTRY ==========
function doGet(e) {
  return handleRequest(e);
}

function doPost(e) {
  return handleRequest(e);
}

function handleRequest(e) {
  try {
    const params = e.parameter || {};
    const token = params.token || "";
    if (SECRET_TOKEN && token !== SECRET_TOKEN) {
      return jsonResponse({ ok: false, message: "Invalid token" });
    }

    const action = (params.action || "check").toLowerCase();
    const key = (params.key || "").trim().toUpperCase();
    const deviceId = (params.deviceId || "").trim();

    if (!key) {
      return jsonResponse({ ok: false, message: "License key required" });
    }

    const sheet = getSheet();
    const data = sheet.getDataRange().getValues();
    let rowIndex = -1;
    for (let i = 1; i < data.length; i++) {
      if (String(data[i][0]).trim().toUpperCase() === key) {
        rowIndex = i + 1;
        break;
      }
    }

    if (rowIndex === -1) {
      return jsonResponse({ ok: false, message: "Invalid license key" });
    }

    const status = String(data[rowIndex - 1][1] || "").toLowerCase().trim();
    const expiry = String(data[rowIndex - 1][2] || "").trim();
    const boundDevice = String(data[rowIndex - 1][3] || "").trim();

    if (expiry) {
      const expDate = new Date(expiry + "T23:59:59");
      if (isNaN(expDate.getTime()) || expDate < new Date()) {
        return jsonResponse({ ok: false, message: "License expired", expiry: expiry });
      }
    }

    if (status !== "active") {
      return jsonResponse({ ok: false, message: "License is inactive", expiry: expiry });
    }

    if (action === "activate" || action === "check") {
      if (boundDevice && boundDevice !== deviceId) {
        return jsonResponse({
          ok: false,
          message: "This key is already bound to another device",
          expiry: expiry,
        });
      }

      if (!boundDevice && deviceId) {
        sheet.getRange(rowIndex, 4).setValue(deviceId);
        sheet.getRange(rowIndex, 5).setValue(new Date().toISOString());
      }

      sheet.getRange(rowIndex, 7).setValue(new Date().toISOString());

      return jsonResponse({
        ok: true,
        message: "License valid",
        expiry: expiry || null,
        deviceId: deviceId,
      });
    }

    if (action === "unbind") {
      sheet.getRange(rowIndex, 4).setValue("");
      sheet.getRange(rowIndex, 5).setValue("");
      return jsonResponse({ ok: true, message: "Unbound" });
    }

    return jsonResponse({ ok: false, message: "Unknown action" });
  } catch (err) {
    return jsonResponse({ ok: false, message: "Server error: " + err.toString() });
  }
}

function getSheet() {
  const ss = SpreadsheetApp.getActiveSpreadsheet();
  let sheet = ss.getSheetByName(SHEET_NAME);
  if (!sheet) {
    sheet = ss.insertSheet(SHEET_NAME);
    sheet.appendRow(["LicenseKey", "Status", "Expiry", "DeviceId", "BoundAt", "UserNote", "LastSeen"]);
    sheet.getRange(1, 1, 1, 7).setFontWeight("bold");
  }
  return sheet;
}

function jsonResponse(obj) {
  return ContentService.createTextOutput(JSON.stringify(obj)).setMimeType(
    ContentService.MimeType.JSON
  );
}

/** Run from Apps Script editor to add a key quickly */
function addLicense(key, status, expiry, note) {
  const sheet = getSheet();
  sheet.appendRow([
    String(key).toUpperCase().trim(),
    status || "active",
    expiry || "",
    "",
    "",
    note || "",
    "",
  ]);
}
