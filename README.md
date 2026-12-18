# SRM TRANSPORT Android App

A simple offline-first native Android starter app for truck transport income and expense tracking.

## Features
- Truck registration (number, driver, phone, model)
- Trip income entries (date, truck, route, customer, amount)
- Expense entries (diesel, toll, bata, repair, etc.)
- Dashboard totals for income, expenses and net profit
- Income and expense lists
- CSV report sharing
- Local SQLite storage; no account or internet required

## Build APK in GitHub Actions (cloud)
1. Create a GitHub repository and upload all files in this project.
2. Open the repository's **Actions** tab.
3. Select **Build SRM TRANSPORT APK** and press **Run workflow** (or push to `main`).
4. When the run finishes, open the run and download the `SRM-TRANSPORT-APK` artifact.
5. Extract it and install `app-debug.apk` on your Android phone. Allow installation from that source if Android asks.

## Important
This is an initial functional build, not a production-audited release. Test with sample records and keep backups before using it for official accounts. The current report export shares CSV text; PDF, PIN lock, cloud backup, monthly filters and Tamil UI are planned enhancements.
