# Global CodeLearn

An e-learning Android app for teaching programming and computer science to students worldwide.
Kotlin, Jetpack Compose, Material 3, MVVM + Clean-style layering, Firebase (Auth, Firestore, Storage), Room, DataStore.

> **Status:** this project was generated without access to Gradle or the Android SDK, so it has **not been compiled or run yet**.
> Expect to fix a few small compile errors on first build. See "First build" below.

## Requirements

- Android Studio Koala (2024.1) or newer, JDK 17 (bundled with Android Studio)
- Android SDK 34
- A Firebase project (free Spark plan is enough)
- A device or emulator with Android 8.0 (API 26) or higher

## Quick start

1. **Open the project**: *File > Open*, select the `GlobalCodeLearn` folder, wait for Gradle sync.
   (`gradle/wrapper/gradle-wrapper.properties` pins Gradle 8.7; Android Studio downloads it. The wrapper JAR and
   `gradlew` scripts are not included; run *Tools > Gradle wrapper* or `gradle wrapper` once if you want CLI builds.)
2. **Connect Firebase** (required for login, profiles and sync, see below).
3. **Run** the `app` configuration.

The bundled `app/google-services.json` is a **placeholder** so the project can sync. Until you replace it, the UI runs,
but registration and login will fail with a "Firebase is not configured" message.

## Firebase setup

1. Create a project at <https://console.firebase.google.com>.
2. *Add app > Android*, package name **`com.example.codelearn`** (change `applicationId`/`namespace` in `app/build.gradle.kts` if you rename it).
3. Download `google-services.json` and **replace** `app/google-services.json`.
4. Enable **Authentication > Sign-in method > Email/Password**.
5. Create a **Firestore** database (production mode), then paste `firebase/firestore.rules` into *Rules* and publish.
6. Enable **Storage**, paste `firebase/storage.rules` into its *Rules*, publish (needed for profile photos).
7. Sync Gradle and run.

### Creating the first admin / instructor

Self-registered users are always `STUDENT` (rules block self-promotion). To promote someone, open
Firestore > `users/{uid}` in the Firebase console and set `role` to `ADMIN` or `INSTRUCTOR`.
Admins can then change roles inside the app (Profile > Admin dashboard).

## Code execution (Judge0)

The code editor sends code to a **real execution service** ([Judge0](https://judge0.com)); nothing is simulated.
If the service is unreachable you get an error, not fake output.

- Default: the public instance `https://ce.judge0.com` (rate limited, no SLA, fine for testing).
- For production, use your own Judge0 or the RapidAPI offering. Copy `local.properties.example` entries into `local.properties`:
  ```
  JUDGE0_BASE_URL=https://your-judge0-host
  JUDGE0_API_KEY=your-key
  ```
  A key is sent as `X-RapidAPI-Key` when the URL contains `rapidapi`, otherwise as `X-Auth-Token`.
- Supported languages: Python, JavaScript (Node), Java, C++, PHP, Kotlin, SQL (SQLite).
  Judge0 ships older compilers (for example Kotlin 1.3, Java 13), so exercises avoid newer syntax.

## What needs external configuration

| Feature | Needs |
|---|---|
| Login, register, reset password, roles, cloud sync, reviews, announcements | Firebase project + `google-services.json` + Firestore rules |
| Profile photo upload | Firebase Storage + storage rules |
| Run / Submit code | Judge0 endpoint (public default works for testing) |
| Lesson videos | Sample lesson 1 of every course uses a public test clip (Big Buck Bunny from the ExoPlayer test bucket). Replace `VIDEO_URL` or per-lesson `videoUrl` in `SampleData.kt` with your own hosted videos |
| Currency conversion | Static approximate rates in `utils/Fmt.kt`; connect a live FX API for real prices |

## Architecture

```
app/src/main/java/com/example/codelearn/
  CodeLearnApp.kt            Application, creates AppContainer
  data/
    AppContainer.kt          Manual dependency container
    local/                   Room (entities, DAO, database) + DataStore settings
    remote/                  CloudSync (Firestore), Judge0Client (REST)
    sample/SampleData.kt     Bundled catalog: 15 courses, lessons, quizzes, exercises
  domain/model/              Pure Kotlin models
  repository/                AuthRepository, LearningRepository
  viewmodel/                 Auth, Main, Code, Admin view models + factory
  navigation/                Routes and NavHost
  presentation/              MainActivity, AppRoot (bottom bar, snackbars)
  screens/                   All screens
  components/                Reusable composables
  theme/                     Colors, typography, Material 3 theme
  utils/                     Formatting, progress/streak maths, syntax highlighter, icons
```

Offline-first: progress, enrollments, wishlist, quiz results, submissions and certificates are written to Room first,
then pushed to Firestore in the background and pulled again after login on another device.

## Screens (28)

Splash, Onboarding, Login, Register, Forgot password, Home dashboard, Explore, Categories (+ category course list),
Course details, Video lesson, Reading lesson, Interactive code editor, Coding practice list, Quiz, Quiz results,
Progress dashboard, My courses, Certificates, Profile, Edit profile, Notifications, Search, Saved courses, Settings,
Language selection, Help and support, Instructor dashboard, Admin dashboard.

## Data model

Local (Room): `enrollments`, `lesson_progress`, `wishlist`, `submissions`, `quiz_results`, `certificates`, `reviews`, `notifications`.
Bundled content (Kotlin): Categories, Instructors, Courses, Lessons (with video URLs), Quizzes, Questions (with answer options), CodingExercises (with test cases).

Firestore:

```
users/{uid}                     profile: name, email, country, bio, photoUrl, role, timezone
users/{uid}/progress/{lessonId}
users/{uid}/wishlist/{courseId}
users/{uid}/submissions/{id}
users/{uid}/quizResults/{id}
users/{uid}/certificates/{courseId}
enrollments/{uid_courseId}      uid, courseId, enrolledAt
reviews/{courseId_uid}          courseId, uid, userName, rating, comment, createdAt
announcements/{id}              title, body, createdAt            (admin write)
courseDrafts/{id}               ownerUid, title, categoryId, status (instructor create, admin review)
```

Security rules are in `firebase/firestore.rules` and `firebase/storage.rules`.

## Roles

- **Student**: register, enroll, learn, practice, take quizzes, track progress, earn certificates.
- **Instructor**: enrollment counts per course, submit course drafts for review.
- **Admin**: platform statistics, change user roles, approve/reject drafts, publish announcements.

## Known limitations (be aware before shipping)

- The course catalog is bundled in the app. Instructors can submit **drafts**, and admins can approve them, but approved
  drafts are not yet merged into the catalog, and lessons cannot be uploaded from the app. A Firestore- or CMS-backed
  catalog is the natural next step (`courses` rules are already provided).
- Instructor "monitor student progress" is limited to enrollment counts.
- Ratings, student counts and prices are fictional sample data. Reviews you add are real.
- Interface strings are translated to Khmer (`values-km/strings.xml`, machine-assisted; have a native speaker review it).
  Course content is English only.
- Dates use the device time zone; prices use static exchange rates.
- No payment processing: "Enroll now" is free for every course.
- Certificates are in-app records with a code, not verifiable PDFs.
- No automated tests are included.

## First build

If Gradle sync or compilation reports errors, they will most likely be minor API or version mismatches
(Compose BOM 2024.09.00, Kotlin 2.0.20, AGP 8.5.2, Room 2.6.1, Navigation 2.8.1, Media3 1.4.1, Firebase BoM 33.3.0).
Android Studio's *Build > Make Project* output points at the exact line. Version numbers are all in
`build.gradle.kts` and `app/build.gradle.kts`.

## Changing language

Profile > Settings > Language. The choice persists and uses AndroidX per-app locales.
