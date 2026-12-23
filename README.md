# SleepTracker & MealPlan

An Android application that combines **sleep tracking**, **meal planning**, and a **wellness community** into a single habit-building app. Users can log and review their sleep, plan and track meals against calorie/protein goals, follow guided wellness audio, earn achievements, and share progress with other users.

Built as a university project (UPH, Semester 5).

---

## Tech Stack

| Area | Technology |
|------|-----------|
| Language | Kotlin |
| Min / Target SDK | 24 / 36 |
| UI | Android Views + XML layouts with **ViewBinding** (Jetpack Compose + Material 3 dependencies also enabled) |
| Architecture | MVVM (Fragments → ViewModels → Repositories) |
| Navigation | Jetpack Navigation Component (single-activity, bottom navigation) |
| Backend | **Firebase** — Authentication, Cloud Firestore, Storage |
| Auth | Email/Password + Google Sign-In (Play Services Auth) |
| Networking | Retrofit 2 + OkHttp + Gson (ImgBB image hosting API) |
| Image loading | Glide |
| Notifications | AlarmManager + BroadcastReceiver (meal & sleep reminders) |
| Build | Gradle (Kotlin DSL) with version catalog |

---

## Features

- **Authentication & Onboarding** — welcome flow, login, and a multi-step sign-up wizard (credentials, gender, age, goal, calorie/protein intake, sleep & meal challenges).
- **Sleep Tracker** — start/track an active sleep session, view sleep graphs and sleep-quality progress over time.
- **Meal Plan** — browse daily meal plans and recipes, pick foods, and track meal-plan progress against goals.
- **Wellness** — guided audio sessions (calm, focus, meditation, nature, rain) bundled as raw resources.
- **Progress & Daily Review** — daily/weekly reviews, summaries, and progress statistics.
- **Achievements** — unlockable achievements stored per-user in Firestore.
- **Community** — create posts (with photos), a feed ("For You" / "Following"), likes, user rankings, and public profiles.
- **Profile & Settings** — editable profile with avatar picker, notification/reminder settings, sound settings, units, and theme options.

---

## Project Structure

```
SleepTracker-MealPlan/
├── app/
│   ├── google-services.json          # Firebase config (required, not committed to public repos)
│   ├── build.gradle.kts              # App module dependencies & config
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/sleeptrackermealplan/
│       │   ├── data/                 # Data models (UserProfile, SleepSession, FoodItem, Post, …)
│       │   ├── repository/           # Firestore/data access (UserRepository, MealPlanRepository, …)
│       │   ├── network/              # Retrofit service (ImgBB image upload)
│       │   ├── ui/                   # UI helpers
│       │   ├── sleeptracker/         # Sleep-tracker specific code
│       │   ├── *Fragment.kt          # Screens
│       │   ├── *ViewModel.kt         # Screen state / logic
│       │   ├── *Adapter.kt           # RecyclerView adapters
│       │   └── MainActivity.kt       # Single host activity + bottom nav
│       └── res/
│           ├── layout/               # XML layouts
│           ├── navigation/           # nav_graph + nav_graph_main_tabs
│           ├── drawable/ mipmap/     # Icons, images, vector assets
│           ├── raw/                  # Wellness audio (mp3)
│           └── values/               # colors, styles, themes, strings
├── build.gradle.kts                  # Root build script
├── settings.gradle.kts
└── gradle/                           # Wrapper & version catalog
```

---

## Getting Started

### Prerequisites
- Android Studio (latest stable recommended)
- JDK 11
- An Android device or emulator running API 24+

### Setup

1. **Clone the repository**
   ```bash
   git clone <repo-url>
   cd SleepTracker-MealPlan
   ```

2. **Firebase configuration**
   This project uses Firebase. Place a valid `google-services.json` in the `app/` directory. Create a project in the [Firebase Console](https://console.firebase.google.com/) and enable:
   - Authentication (Email/Password and Google Sign-In)
   - Cloud Firestore
   - Storage

3. **`local.properties`**
   This file is generated automatically by Android Studio and must **not** be committed. It only needs your Android SDK location:
   ```properties
   sdk.dir=/path/to/Android/Sdk
   ```

4. **Image hosting (ImgBB)**
   Post/profile images are uploaded via the ImgBB API. Supply your own ImgBB API key where the upload is called.

5. **Build & run**
   ```bash
   ./gradlew assembleDebug      # build
   ./gradlew installDebug       # install on a connected device/emulator
   ```
   Or simply open the project in Android Studio and press **Run**.

---

## Permissions

The app requests the following at runtime / in the manifest:

- `INTERNET` — Firebase & image uploads
- `CAMERA` — take photos for posts/profile
- `POST_NOTIFICATIONS` — reminders
- `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM` / `WAKE_LOCK` — exact meal & sleep reminders

---

## Notes

- `google-services.json`, `local.properties`, and any API keys are environment-specific. Do not commit real secrets to a public repository.
- Despite living in a folder named "Project UAS WEB", this is a **native Android** application, not a web app.
