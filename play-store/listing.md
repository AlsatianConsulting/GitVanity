# GitVanity — Google Play Store Listing

---

## Title
GitVanity

---

## Short description
*(80 characters max — 57 used)*

GitHub repository traffic, stats, and insights.

---

## Full description
*(4000 characters max)*

GitVanity connects to GitHub with a personal access token and surfaces the traffic and analytics data for any repository you have push access to.

**Traffic**
The last 14 days of visitor counts and git clone activity. Views and clones are each split into total and unique charts so you can tell whether a traffic spike is a new audience or one heavy user.

**Commit activity**
A 52-week column chart of weekly commit frequency. Top contributors ranked by total commit count.

**Repository composition**
Language breakdown by bytes of code, shown as labeled percentage bars. Stars, forks, open issues, and watchers in a single row.

**Community profile**
A health score from 0 to 100%, derived from the presence of a README, license, contributing guide, code of conduct, issue templates, and PR templates. Useful for open-source maintainers tracking repository standards.

**Referrers and popular paths**
Where visitors came from (GitHub.com, Google, direct links, etc.) and which files and directories within the repository drew the most traffic.

**Repository watch list**
Add any repository you have push access to. Search by name, description, or language. Sort by last viewed, last updated, name, or date added. Filter by public or private. Browse all repositories in your account across organizations and collaborations.

**Offline fallback**
When a request fails or the network is unavailable, GitVanity shows the last cached result with a stale indicator. No blank screens while traveling.

**Authentication**
Uses a GitHub personal access token with the repo and read:user scopes. The token is stored in Android Keystore on your device. No account registration, no external server, no telemetry.

Key features:
· Stars, forks, open issues, watchers
· 14-day traffic views — total and unique
· 14-day git clones — total and unique
· 52-week commit activity chart
· Top contributors by commit count
· Language breakdown by bytes
· Popular content paths with view counts
· Traffic referrer sources
· Community profile health score
· README, license, and template checklist
· Repository forks listing
· Offline caching with stale indicators
· Secure token storage via Android Keystore

Requires Android 8.0 (API 26) or later. Internet access only — no camera, location, microphone, or contacts.

---

## What's new
*(Release notes — initial release)*

Initial release.

· Dashboard: stars, forks, issues, and watchers
· 14-day traffic views and clones with total/unique split charts
· 52-week commit activity chart
· Top contributors
· Language breakdown
· Popular paths and referrers
· Community profile health score
· Forks listing
· Repository watch list with search, sort, and filter
· Offline caching with stale indicators
· Secure Android Keystore token storage

---

## Category
Tools

## Content rating
Everyone

## Tags / keywords
github, repository analytics, developer tools, git stats, traffic, open source, commit history, code insights

---

## Contact

**Email:** geoff@alsatian.consulting
**Website:** https://alsatian.consulting

---

## Privacy policy

GitVanity does not collect, transmit, or store any data on external servers. All repository data fetched from the GitHub API is cached locally on your device. The personal access token you provide is stored with Android Keystore encryption and is used solely to authenticate requests to the GitHub API on your behalf. No analytics, no crash reporting, no tracking of any kind.

---

## App access instructions for the Google Play review team

GitVanity requires a GitHub account and a personal access token. To review the app:

1. Create a free GitHub account at github.com if you do not have one.
2. Go to Settings → Developer settings → Personal access tokens → Tokens (classic).
3. Click "Generate new token (classic)".
4. Give it any name, select the **repo** and **read:user** scopes, and click Generate token.
5. Copy the generated token and paste it into GitVanity on first launch.
6. Tap "Save token & continue."
7. Tap "Add repository" and add any public repository — for example: **google/guava** or **square/retrofit**.
8. Tap the repository to open its dashboard.

Note: The GitHub API requires push access to return traffic metrics (visitor counts and clone counts). For repositories you do not own, the Traffic Views and Traffic Clones cards will show "push access required for traffic data." This is expected — it is a constraint of the GitHub API, not an app error. All other data (commit activity, languages, community profile, contributors, forks) loads for any repository your token can read.
