# GitVanity

<a href="https://play.google.com/store/apps/details?id=dev.alsatianconsulting.gitvanity"><img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" alt="Get it on Google Play" height="80"></a>

GitVanity is an Android app that connects to the GitHub API with a personal access token and surfaces traffic analytics, commit history, contributor rankings, language composition, and community health data for any repository you have access to. It is aimed at open-source maintainers and developers who want a mobile view of repository insights without opening a browser.

## What It Does

### Token setup

On first launch, GitVanity prompts for a GitHub Personal Access Token. The token is verified against the GitHub API before being saved. Required scopes are `repo` and `read:user`. The token is stored with Android Keystore encryption and never leaves the device.

### Repository list

A scrollable list of repositories you have added to your watch list. Supports search by name, sort by last viewed / last updated / name / date added, and filter by public or private. The list scrolls to the top whenever sort or filter changes.

### Manage repositories

A browseable list of all repositories your token can see — your own, organizations you belong to, and collaborations. Filter by All, Public, or Private. Sort by name, updated date, or stars. Check a repository to add it to your watch list; uncheck to remove it. Tap View on an already-added repository to jump straight to its dashboard.

### Dashboard

The main view for a selected repository. Ten data cards load in parallel on open and on manual refresh:

| Card | Contents |
|---|---|
| Overview | Stars, forks, open issues, watchers, primary language, license, default branch, and full description |
| Visitors | Total and unique visitor counts over the last 14 days, with split line charts |
| Git Clones | Total and unique clone counts over the last 14 days, with split line charts |
| Popular Paths | Up to five content paths ranked by total views, with unique-visitor counts |
| Popular Referrers | Up to five inbound referrers ranked by total visits, with unique-visitor counts |
| Commit Activity | 52-week column chart of weekly commit totals |
| Contributors | Up to ten contributors ranked by total commit count |
| Forks | Up to 30 most recent forks with fork date and star count |
| Languages | Each language as a percentage of total bytes, with a filled progress bar |
| Community Profile | Health score 0–100%, presence checklist for README, license, contributing guide, code of conduct, issue template, and PR template |

Cards that return data show results immediately. Cards backed by GitHub's cached stats endpoints (Commit Activity, Contributors) show a computing state if GitHub is still generating the data, then poll automatically every 15 seconds for up to three minutes.

Traffic cards (Visitors, Git Clones, Popular Paths, Popular Referrers) require push access to the repository. For repositories you can read but not write, those cards show a push-access notice. All other cards load for any readable repository.

### Settings

Displays a note that the token is stored with Android Keystore encryption. Provides a Remove Token & Sign Out action that clears the stored token and returns to the token setup screen. The About card shows the installed version, company links, and a manual update check against the latest `AlsatianConsulting/GitVanity` GitHub release.

## How It Does It

**Language and framework:** Kotlin, Jetpack Compose, MVVM.

**Dependency injection:** Hilt. The application class is `GitVanityApp`. The main activity is `MainActivity`.

**Networking:** Retrofit 2 with OkHttp and `kotlinx.serialization`. All requests go to `https://api.github.com`. The `AuthInterceptor` reads the stored token from `AuthStore` and attaches it as a Bearer header on every request. The `GitHubApi` interface defines repository-insight endpoints and the production repository's latest-release endpoint used by the manual update check.

**Stats endpoint polling:** The GitHub stats endpoints (`/stats/commit_activity`, `/stats/contributors`) return HTTP 202 while GitHub computes the data. When a 202 is received, `GitHubInsightsRepository` checks for a cached copy in Room. If one exists, it is shown with a stale indicator; otherwise the card shows a computing state. `DashboardViewModel` then polls every 15 seconds up to 12 times (three minutes total) until both cards resolve.

**Local storage:** Room database (`AppDatabase`, version 2) with two tables:
- `saved_repos` — repositories the user has added, with owner, name, visibility, timestamps, and the ISO-8601 `updatedAt` from GitHub
- `cached_api_data` — JSON responses keyed by `(repoId, endpoint)`, used for offline fallback and 202 responses

**Authentication storage:** `AuthStore` stores the token in `EncryptedSharedPreferences` backed by a AES256-GCM `MasterKey` from the Android Keystore. Selected repository ID is stored in `DataStore<Preferences>`.

**Navigation:** Jetpack Navigation Compose (`AppNavigation`). Four destinations: token setup, repository list, manage repositories, dashboard. Settings is a modal destination reachable from both the repository list and the dashboard.

**Permissions:** `INTERNET` only. No camera, location, microphone, contacts, or background permissions.

**Main source folders:**

```
app/src/main/java/dev/alsatianconsulting/gitvanity/
  data/
    api/           GitHubApi interface, AuthInterceptor, response models
    auth/          AuthStore (token + selected repo ID)
    local/         Room database, DAOs, entities
    model/         Domain models (ApiResult, SavedRepo)
    repository/    GitHubInsightsRepository
  di/              Hilt modules (NetworkModule, AppModule)
  ui/
    components/    ApiResultCard (shared loading/error/success wrapper)
    navigation/    AppNavigation
    screens/       TokenSetupScreen, RepoListScreen, AddRepoScreen, DashboardScreen, SettingsScreen
    theme/         Color, Type, Theme
    viewmodel/     AuthViewModel, RepoListViewModel, AddRepoViewModel, DashboardViewModel, SettingsViewModel
  util/            VersionComparator for release-tag checks
  GitVanityApp.kt
  MainActivity.kt
```

## How to Install

### Prerequisites

- Git
- JDK 17
- Android SDK Platform 36 and Build Tools 36.x — install via Android Studio or `sdkmanager`
- ADB (included with Android SDK platform tools)
- A connected Android device or emulator running Android 8.0 (API 26) or later

### Recommended installation

```bash
git clone https://github.com/AlsatianConsulting/GitVanity.git
cd GitVanity
```

Set `ANDROID_HOME` to your SDK path or create `local.properties`:

```
sdk.dir=/path/to/Android/Sdk
```

Build and install the development APK:

```bash
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

Launch:

```bash
adb shell am start -n dev.alsatianconsulting.gitvanity/.MainActivity
```

### Manual installation

If the Gradle build fails, reproduce what `assembleDebug` does step by step:

1. Install dependencies: `./gradlew dependencies`
2. Run code generation (Hilt + Room KSP): `./gradlew kspDebugKotlin`
3. Compile Kotlin: `./gradlew compileDebugKotlin`
4. Package APK: `./gradlew packageDebug`
5. Install the output from `app/build/outputs/apk/debug/`

### Files to edit or create

If you cloned the repository without an `ANDROID_HOME` environment variable set, create `local.properties` in the project root:

```
sdk.dir=/Users/<your-user>/Library/Android/sdk
```

No other environment-specific files are required for debug builds.

To produce a signed release, create an ignored `gitvanity-signing.properties` file in the project root or point `GITVANITY_SIGNING_PROPERTIES` (or the Gradle property `gitvanitySigningProperties`) at a properties file containing:

```properties
storeFile=/absolute/path/to/keystore.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=YOUR_KEY_ALIAS
keyPassword=YOUR_KEY_PASSWORD
```

Then build both release formats:

```bash
GITVANITY_SIGNING_PROPERTIES=/path/to/gitvanity-signing.properties \
  ./gradlew assembleRelease bundleRelease
```

Without signing properties, Gradle can compile an unsigned release for inspection, but it cannot produce an installable or Play-ready signed release. Keystores and `*-signing.properties` files are excluded by `.gitignore` and must never be committed.

### Additional install modes

**Run instrumented tests on a connected device:**

```bash
./gradlew connectedAndroidTest
```

**Install on a specific device when multiple are connected:**

```bash
adb -s <device-serial> install app/build/outputs/apk/debug/app-debug.apk
```

List connected devices: `adb devices`

## How to Use It

### First run

1. Open GitVanity.
2. On the token setup screen, paste a GitHub Personal Access Token with `repo` and `read:user` scopes.
3. Tap **Save Token**. GitVanity verifies the token against the GitHub API before saving. An error is shown if the token is invalid or the network is unreachable.
4. On success, the Manage Repositories screen opens automatically.

### Adding repositories

1. From the repository list, tap the `+` button (floating action button) to open Manage Repositories.
2. Your GitHub repositories load in a scrollable list. Search by name, description, or language. Filter by All, Public, or Private. Sort by name, updated date, or stars.
3. Check any repository to add it to your watch list. The change is immediate.
4. Tap **View** on an already-added repository to navigate to its dashboard.
5. Tap the back arrow to return to the repository list.

### Viewing a dashboard

1. From the repository list, tap **View** on any saved repository.
2. All ten data cards load in parallel. Cards transition from loading to their data state as responses arrive.
3. If Commit Activity or Contributors shows a computing state, the app retries automatically every 15 seconds for up to three minutes.
4. Tap the refresh icon in the top bar to reload all data manually.
5. Tap the list icon to return to the repository list.

### Removing a repository

On the repository list screen, tap the delete icon on any row and confirm. The repository is removed from the watch list but no data is deleted from GitHub.

### Signing out

Go to Settings (gear icon in the top bar) and tap **Remove Token & Sign Out**. This clears the stored token from the Android Keystore and returns to the token setup screen. The local Room cache is retained on disk and will be reused if the same token is entered again.

### About and app updates

Open Settings to see the installed version, Alsatian Consulting links, and the **Check for Updates** action. The check compares the installed version with the latest published release from `AlsatianConsulting/GitVanity`; it only opens the GitHub release page and never downloads or installs an update automatically.

## Configuration

GitVanity has one user-facing configuration item: the GitHub Personal Access Token, managed from the Settings screen.

There are no in-app rule files, threshold settings, or per-feature toggles. All behavior is determined by what the GitHub API returns for the authenticated token.

The version source of truth is `versionName` and `versionCode` in `app/build.gradle.kts`. Android package metadata and the in-app About card derive their displayed version from that configuration.

**Token scopes required:**

| Scope | Used for |
|---|---|
| `repo` | Repository details, traffic, stats, languages, community profile, forks |
| `read:user` | Verifying the token and listing repositories |

**Traffic data access:** The GitHub API requires push access to a repository to return traffic metrics (visitor counts and clone activity). For repositories where you have read-only access, the Visitors, Git Clones, Popular Paths, and Popular Referrers cards will show a push-access notice. This is a constraint of the GitHub API.

**Stats computation delay:** GitHub computes commit activity and contributor statistics asynchronously. A newly added repository or one not accessed recently will show a computing state for those cards while GitHub generates the data. The app polls every 15 seconds for up to three minutes. If the data is still not available after three minutes, the computing state persists until the next manual refresh.

## Data Storage and Exports

### What is stored

- **Saved repositories:** Owner, name, full name, visibility, date added, last viewed timestamp, and last updated timestamp (from GitHub). Stored in `saved_repos` table in Room.
- **API response cache:** JSON responses from every GitHub API call, keyed by repository ID and endpoint path. Stored in `cached_api_data` table in Room.
- **GitHub Personal Access Token:** Stored in `EncryptedSharedPreferences` inside the Android Keystore. Not accessible to other apps.
- **Selected repository ID:** Stored in `DataStore<Preferences>`.

### Where it is stored

All data is stored on-device in the app's private data directory. No data is written to shared storage or transmitted to any server other than `api.github.com`.

### Offline behavior

When a network request fails and a cached response exists for that endpoint, GitVanity displays the cached data with a stale indicator. No data is lost. If there is no cached response, the card shows an error state with a retry option.

### Clearing data

- To remove your token: Settings → Remove Token & Sign Out.
- To clear the full cache and saved repository list: Uninstall the app, or clear app data via Android Settings → Apps → GitVanity → Storage → Clear data.

### Exports

GitVanity does not have an export feature. All data visible in the app can be accessed directly from the GitHub API or the GitHub website.

## Screenshots

Screenshots taken from a Pixel 7 (1080×2400) device.

**Repository list — public filter active**

![Repository list](docs/screenshots/01-repos.png)

**Dashboard — Overview, Visitors, and Git Clones cards**

![Dashboard overview](docs/screenshots/02-overview.png)

**Dashboard — Popular Paths and Popular Referrers cards**

![Paths and referrers](docs/screenshots/03-paths-referrers.png)

**Dashboard — Languages and Community Profile cards**

![Languages and community](docs/screenshots/04-languages-community.png)

**Settings — About and update check**

![Settings and About](docs/screenshots/05-settings-about.png)

## About

```
GitVanity
Version 1.0.1

(c) Alsatian Consulting, LLC 2026

GitHub:
https://github.com/AlsatianConsulting

Website:
https://www.alsatian.consulting
```


## Troubleshooting

**Build fails with "SDK location not found"**

Create `local.properties` in the project root:

```
sdk.dir=/path/to/your/Android/sdk
```

**Build fails with "Unsupported class file major version"**

Gradle requires JDK 17. Run `java -version` and confirm you are on JDK 17. Set `JAVA_HOME` if you have multiple JDK installations.

**`adb: error: failed to install`**

Ensure USB debugging is enabled on the device: Settings → Developer options → USB debugging. Run `adb devices` to confirm the device is listed as authorized.

**Token is rejected on the setup screen**

Confirm the token has both `repo` and `read:user` scopes selected. Tokens with only `public_repo` scope cannot read private repositories and may fail the user verification call. Generate a new token at GitHub Settings → Developer settings → Personal access tokens.

**App opens but the dashboard shows only loading states**

This can happen when the device has no internet connection, or when the GitHub API rate limit is reached (60 unauthenticated / 5,000 authenticated requests per hour). Check connectivity and try again after a few minutes.

**Traffic cards show "push access required"**

This is expected for repositories you can read but cannot write to. The GitHub traffic API is restricted to repository collaborators with push access. There is no workaround within the GitHub API.

**Commit Activity and Contributors stay in computing state**

GitHub computes these statistics asynchronously on their side. The app polls every 15 seconds for up to three minutes. For a repository with no recent activity, GitHub may return an empty result set after computation, which the app displays as "No commits in the last 52 weeks" or "No contributors found." If the computing state persists beyond three minutes, tap the refresh icon to start a new polling cycle.

**All cards show errors after re-installing**

The Room database and encrypted preferences are cleared when the app is uninstalled. Re-enter your token on first launch. The app will re-fetch all data from the GitHub API.

## Project Layout

```
GitVanity-dev/
├── app/
│   ├── build.gradle.kts          version, SDK levels, dependencies
│   ├── proguard-rules.pro        R8 keep rules for Retrofit, Vico, Hilt
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           └── java/dev/alsatianconsulting/gitvanity/
│               ├── data/
│               │   ├── api/      GitHubApi, AuthInterceptor, response models
│               │   ├── auth/     AuthStore
│               │   ├── local/    AppDatabase, DAOs, entities
│               │   ├── model/    ApiResult, SavedRepo
│               │   └── repository/  GitHubInsightsRepository
│               ├── di/           NetworkModule, AppModule
│               ├── ui/
│               │   ├── components/  ApiResultCard
│               │   ├── navigation/  AppNavigation
│               │   ├── screens/  TokenSetup, RepoList, AddRepo, Dashboard, Settings
│               │   ├── theme/    Color, Type, Theme
│               │   └── viewmodel/  Auth, RepoList, AddRepo, Dashboard ViewModels
│               ├── GitVanityApp.kt
│               └── MainActivity.kt
├── gradle/
│   ├── libs.versions.toml        version catalog
│   └── wrapper/
├── play-store/
│   ├── listing.md                Play Console copy
│   ├── feature-graphic.html      1024×500 feature graphic template
│   └── screenshots/              device screenshots
├── docs/screenshots/             README screenshots, including Settings/About
├── release-notes/                GitHub release notes by version
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
└── LICENSE
```

## Known Limitations

- **Traffic data requires push access.** The GitHub API restricts traffic endpoint access to repository collaborators with push permissions. Repositories you can read but not write to will not show visitor counts, clone counts, popular paths, or referrers.

- **Stats data depends on GitHub computation.** Commit activity and contributor data are computed asynchronously by GitHub. Repositories with no recent activity may return empty data sets. The app retries for up to three minutes but cannot force GitHub to compute sooner.

- **Traffic data covers the last 14 days only.** The GitHub traffic API does not provide historical data beyond a 14-day rolling window. GitVanity caches the most recent response, but there is no long-term trend storage.

- **Repository limit.** The Manage Repositories screen fetches up to 100 repositories per page and paginates automatically. Very large accounts (hundreds of repositories) will load incrementally.

- **No background refresh.** GitVanity does not run a background service. Data is only updated when the app is open and you navigate to a dashboard or tap the refresh button.

- **Forks list is capped at 30.** The Forks card shows the 30 most recent forks. Repositories with many forks will not show the full list.

- **Offline mode is read-only.** Cached data can be displayed when offline, but no repository management actions (add, remove) are possible without a network connection.

## Privacy and Security

- Detection and analysis are performed entirely on-device using data returned by the GitHub API.
- No account registration is required beyond a GitHub personal access token.
- No data is uploaded to any server other than `api.github.com` to fulfill API requests.
- No analytics, crash reporting, or telemetry of any kind is included.
- The GitHub personal access token is stored in `EncryptedSharedPreferences` backed by the Android Keystore with AES256-GCM encryption. It is not accessible to other apps.
- Cached API responses are stored in the app's private Room database, accessible only to GitVanity.
- To remove all locally stored data, clear app data via Android Settings or uninstall the app.
- Do not hardcode tokens, signing keys, or credentials in source files. The repository does not and must not contain any secrets.

## Release Notes

**Version 1.0.1 (version code 2)**

- Application ID: `dev.alsatianconsulting.gitvanity`
- minSdk: 26 (Android 8.0 Oreo)
- targetSdk: 36 (Android 16)
- compileSdk: 36
- Android Gradle Plugin: 8.10.1
- Gradle: 8.11.1

Changes:

- Added full Android 16 / API 36 build and target support.
- Added an in-app About panel with the installed version, company links, and a manual GitHub release update check.
- Added version comparison unit coverage and a scroll-safe Settings layout.
- Included the repository-list refresh action and tappable stars, watchers, and forks user lists developed since version 1.0.

SHA-256:

```text
4b88a108384dbd8154f789b850082619b24e33a733f76af9773fd7b7e189a4e8  GitVanity-release-1.0.1-20260824230849Z.apk
d4e2e90a84d4ea5457bbaf0e7ea9b095dd8ffb3ac342706653ebe4ca9fb11335  GitVanity-release-1.0.1-20260824230849Z.aab
```

**Version 1.0 (version code 1)**

- Application ID: `dev.alsatianconsulting.gitvanity`
- minSdk: 26 (Android 8.0 Oreo)
- targetSdk: 35
- compileSdk: 35

Initial release.

- Dashboard: stars, forks, open issues, and watchers
- 14-day traffic views and clones with total/unique split charts
- 52-week commit activity chart
- Top contributors
- Language breakdown
- Popular paths and referrers
- Community profile health score
- Forks listing
- Repository watch list with search, sort, and filter
- Offline caching with stale indicators
- Secure Android Keystore token storage
- Auto-retry polling for GitHub stats computation (12 attempts, 15-second interval)

## License

Apache-2.0. See [LICENSE](LICENSE).
