# SaveIt

SaveIt is an Android app for saving two text fields as entries in Firebase Realtime Database and loading them into a ListView.

## Firebase setup

1. Create a Firebase project and register an Android app with package name `com.example.saveit`.
2. Create a Realtime Database in that project.
3. Download that app's `google-services.json` and place it at `app\google-services.json`.
4. Sync Gradle and run the app.

The Google Services Gradle plugin is applied automatically when that JSON file is present. The app connects to `https://saveit-abfa3-default-rtdb.firebaseio.com` and writes to and reads from the `/entries` path. Each entry has `first` and `second` string values.

Database access is controlled by your Realtime Database security rules. Configure rules appropriate to your use case before using real data; this app does not currently implement user sign-in.
