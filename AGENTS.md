# LIGHT APEX Repository Notes

## Release description policy
- All release descriptions must be written in **English**.
- Every release description must include the **complete cumulative feature list** of the app.
- **Never remove** existing feature bullets from the release description. Keep all existing features and only append descriptions of new features.
- For each release, add the new changes under `### What's New in <version>` and also add the new features to `### Full Feature List`.
- Keep the `<!-- CHANGELOG_START -->` and `<!-- CHANGELOG_END -->` markers in the release body; `scripts/send-fcm-update.mjs` extracts that block so the app's update dialog can show the changelog.
- The release workflow (`.github/workflows/release.yml`) automatically publishes the APK and sends the FCM update notification to topic `light_apex_updates`.
