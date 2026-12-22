# FABTEX Android APK build

This repository contains the GitHub Actions workflow for building the FABTEX Android source project.

## Add the source archive

Upload the file `FABTEX_Android_SQLite_FINAL_HANDOFF.zip` to the repository root (same level as this README).

The workflow expects the archive to contain `build.gradle` and an `app/` directory at its top level after extraction.

## Build the APK

1. Open the **Actions** tab.
2. Select **FABTEX Android APK**.
3. Press **Run workflow**.
4. Wait for the build job to finish.
5. Open the completed run and download the **FABTEX-Android-debug-APK** artifact.

## Important status

The current source handoff is a development foundation, not a completed production SQLite migration. Existing FABTEX modules still use IndexedDB. The native SQLite bridge is not yet wired to all ERP database operations, and Android local-drive backup/restore has not been completed or device-tested. A successful APK build alone does not mean the ERP is fully migrated or safe for production use.

Do not delete the existing IndexedDB data or uninstall the current working ERP until a complete migration and restore test has passed.
