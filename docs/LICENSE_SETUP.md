# License System Setup (Google Sheets)

## 1. Google Sheet

1. Create a new Google Sheet.
2. Rename the first tab to **Licenses**.
3. Header row:

| LicenseKey | Status | Expiry | DeviceId | BoundAt | UserNote | LastSeen |
|------------|--------|--------|----------|---------|----------|----------|

4. Add test keys, e.g.:

| DEMO-AAAA-BBBB-CCCC | active | 2027-12-31 | | | Test user | |
| DEMO-1111-2222-3333 | active | | | | Lifetime | |

- **Status**: `active` or `inactive`
- **Expiry**: `YYYY-MM-DD` (leave empty for no expiry)

## 2. Apps Script

1. **Extensions → Apps Script**
2. Paste contents of `scripts/LicenseServer.gs`
3. Change `SECRET_TOKEN` to a long random string
4. **Deploy → New deployment → Web app**
   - Execute as: **Me**
   - Who has access: **Anyone**
5. Copy the Web App URL

## 3. App config

Edit:

`app/src/main/java/com/example/license/LicenseConfig.kt`

```kotlin
const val LICENSE_SERVER_URL = "https://script.google.com/macros/s/XXXX/exec"
const val SECRET_TOKEN = "same_token_as_in_apps_script"
```

## 4. Admin actions (Sheet)

- **Disable a user**: set Status → `inactive` (app locks on next check / restart)
- **Move to new phone**: clear DeviceId + BoundAt columns
- **Extend**: edit Expiry
- **New key**: add a new row (or run `addLicense(...)` in Apps Script)

## 5. Behaviour

| Event | Result |
|-------|--------|
| App open, no key | Activation screen only |
| Wrong / expired / inactive key | Stays on activation, shows error |
| Valid key | Binds to device, opens full app |
| Same key on another phone | Rejected (already bound) |
| Admin sets inactive | Next recheck (≤6h) or restart → locked |
| Offline after valid check | Works up to 48h grace |

## 6. Security notes

- Change SECRET_TOKEN before production.
- Web app is “Anyone” — token prevents casual abuse.
- For higher security later, move to Firebase/Auth + Firestore.
