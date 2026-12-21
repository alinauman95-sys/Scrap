# Malik Mobile IC v3.1 (Build 9) — Release Notes

**Release Date:** December 2026  
**Package:** `com.aistudio.apscraprates.oappee`  
**Tag:** `v3.1`

## What's New
- **Batch IC Tray Scanner:** Pick a flat-lay IC tray photo (zero storage permission) to detect chip codes on-device with ML Kit OCR, view GB breakdown pills, and add all verified chips straight to the bill.
- **Counter Safe Margin Buy Limit:** Calculate your secret maximum safe purchase price after risk cut & profit margin, check Seller Ask risk status (`SAFE BUY` / `TIGHT MARGIN` / `LOSS RISK`), and whisper the limit privately to Bluetooth earbuds.
- **Photo Proof & Lot Condition Archive:** Attach up to 3 condition photos with captions directly to any bill/invoice using the Android Photo Picker.
- **2-Hour Rate-Lock Deal Tokens:** Lock any live rate with a unique `MLK-XXXX` deal code, live countdown timer, one-tap copy, and WhatsApp confirmation.
- **1-Tap Overdue Udhaar Reminders:** Filter pending Khata balances (`All / 3+ / 7+ / 15+ Days`) directly from Customer Khata and send polite Urdu/English WhatsApp reminders.
- **Saved Scrap Bundles (Quick Re-Quote):** Save frequent lot combinations, calculate today's live payout from city rates, and load into Calculator or share on WhatsApp.
- **Admin Audit Log & 1-Tap Undo:** Track the last 100 admin changes with actor email and timestamps, and undo the last batch/bulk rate update in one tap.
- **Morning Mandi Broadcast Poster:** Select up to 10 key rates with `▲`/`▼` deltas and generate/share a crisp 1080×1350 morning rate poster PNG.
- **Full JSON Backup & Restore:** Export and restore rates, city multipliers, Khata customers, invoices, and saved bundles via SAF with schema validation.
- **Daily Cash Drawer Closing Summary:** Track opening cash, auto-logged Wasooli, cash purchases paid, online transfers, Udhaar, and expenses, then share the daily closing report on WhatsApp.

## UI & Audit Hardening
- Replaced hardcoded hex colors across new components with centralized Material 3 theme tokens for crisp Light/Dark mode contrast.
- Upgraded deprecated icons (`Chat`, `PlaylistAddCheck`) to `AutoMirrored` variants and replaced deprecated `Locale` constructor with `Locale.forLanguageTag`.
- Framed the 2-hour Rate-Lock button on Rate Cards and placed the Overdue Reminders action cleanly in the Khata header to keep customer rows visible.
- Verified zero broad storage permissions (`READ_EXTERNAL_STORAGE` / `READ_MEDIA_*` absent), zero insecure `http://` endpoints, and 48dp accessible touch targets.
- Bumped `versionCode` to `9` and `versionName` to `3.1` (ready for `.github/workflows/release-apk.yml` automatic APK/AAB build & GitHub Release).
