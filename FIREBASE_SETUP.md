# Firebase Setup for CarePal

CarePal uses **Firebase Authentication** (email/password) and **Cloud Firestore** for user profiles, medications, and appointments.

## 1. Create a Firebase project

1. Go to [Firebase Console](https://console.firebase.google.com/).
2. Click **Add project** (or use an existing project).
3. Follow the steps (enable/disable Google Analytics as you prefer).

## 2. Register the Android app

1. In the project overview, click **Add app** → **Android**.
2. **Android package name:** `com.example.carepal` (must match your app).
3. (Optional) App nickname and Debug signing certificate SHA-1.
4. Click **Register app**.

## 3. Download `google-services.json`

1. Download the **google-services.json** file from the Firebase Console.
2. **Replace** the placeholder file at `app/google-services.json` with your downloaded file.
   - The project ships with a placeholder so Gradle can sync; the app will **not** connect to Firebase until you use the real file from the Firebase Console.
   - **Do not commit real API keys to public repos.**

## 4. Enable Authentication (Email/Password)

1. In Firebase Console, go to **Build** → **Authentication**.
2. Click **Get started**.
3. Open the **Sign-in method** tab.
4. Enable **Email/Password** (first option).

## 5. Enable Cloud Firestore

1. Go to **Build** → **Firestore Database**.
2. Click **Create database**.
3. Choose **Start in test mode** (for development) or **production mode** (set rules later).
4. Pick a location and enable.

## 6. Firestore security rules (recommended)

In **Firestore** → **Rules**, use rules like these so only the signed-in user can read/write their data:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
      match /medications/{medId} {
        allow read, write: if request.auth != null && request.auth.uid == userId;
      }
      match /appointments/{appointmentId} {
        allow read, write: if request.auth != null && request.auth.uid == userId;
      }
    }
  }
}
```

## 7. Build and run

1. Sync Gradle (the Google Services plugin will process `google-services.json`).
2. Run the app; sign up and sign in use Firebase Auth; profile, medications, and appointments use Firestore.

## Data structure in Firestore

- **users/{uid}** – User profile (email, fullName, dateOfBirth, allergies, etc.). No password (handled by Auth).
- **users/{uid}/medications/{docId}** – Medications (name, dosage, times).
- **users/{uid}/appointments/{docId}** – Appointments (doctorName, dateTimeMillis, notes, location).

## Troubleshooting

- **Build error about google-services.json:** Ensure the file is at `app/google-services.json` and has the correct `package_name`: `com.example.carepal`.
- **Auth errors:** Confirm Email/Password is enabled in Authentication → Sign-in method.
- **Firestore permission denied:** Check Firestore rules and that the user is signed in (`request.auth != null`).
