# Publishing to Google Play

The signed release **AAB** is produced by the project and verified. The Play Console steps
below require your Google Play developer account and must be done by you — they involve
account authentication and irreversible public publishing.

## 1. Signing (already wired)

A release keystore was generated at `keystore/release.jks` and credentials live in
`local.properties` (git-ignored) under `RELEASE_STORE_FILE` / `RELEASE_STORE_PASSWORD` /
`RELEASE_KEY_ALIAS` / `RELEASE_KEY_PASSWORD`. `app/build.gradle.kts` reads them (falling back to
environment variables of the same names for CI).

> Back up `keystore/release.jks` and its passwords securely. If you enroll in Play App Signing,
> Google manages the app-signing key and this keystore becomes your *upload* key.

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew :app:bundleRelease
# → app/build/outputs/bundle/release/app-release.aab   (R8 minify + resource shrinking on)
```

Verify the signature:
```bash
"$JAVA_HOME/bin/jarsigner" -verify -verbose:summary app/build/outputs/bundle/release/app-release.aab
```

## 2. App identity

- **Package (applicationId):** `dev.abhinav.tenniscalendar`
- **versionCode:** 2 · **versionName:** 1.0.0 (bump versionCode for each upload)
- **minSdk:** 24 · **targetSdk:** 36

## 3. Store listing copy (final — paste into Play Console)

**Title (≤30 chars):** Tennis Calendar

**Short description (≤80 chars):**
> ATP & WTA tennis calendar: results, rankings, player stats, alerts & a widget.

**Full description (≤4000 chars):**
> Follow the whole tennis season in one place. Tennis Calendar puts every ATP and WTA tournament on
> a clean, colour-coded month grid — Grand Slams, the Tour Finals, 1000s, 500s and 250s — so you
> always know what's on and who won.
>
> Switch between the men's and women's tours with a single tap, see this week's tournaments at a
> glance, and tap any finished event for the champion, runner-up and final score.
>
> CALENDAR AND RESULTS
> • Full ATP and WTA calendars, including the 2027 season
> • Davis Cup, Billie Jean King Cup and exhibition events too
> • This week's tournaments at the top of the screen
> • Month Results summary and a Champions Wall for each season
>
> RANKINGS AND RACE TO THE FINALS
> • ATP and WTA rankings with ▲▼ movement since the last update
> • Race to the Finals standings, with points, the gap to the top-8 cutoff and who has qualified
> • A simple guide to how ranking points work
>
> PLAYERS
> • Player profiles with current ranking, career high, age, height and playing hand where available
> • Every title and runner-up finish, finals win rate and best surface
> • Season-by-season view and a ranking history chart
> • Player Stats leaderboard for the season so far
> • Quick search for any player or tournament
>
> HOME SCREEN WIDGET
> • This week's events, the latest finals results and the world No. 1
> • Switch between ATP and WTA right on the widget
>
> ALERTS YOU CONTROL
> • Get notified when a tournament finishes, a new No. 1 takes over, a player enters the top 10 or someone qualifies for the Finals
> • Choose which alerts you want and when the app checks for updates
>
> MADE TO FIT YOU
> • Light and dark themes, or follow your system setting
> • Pick ATP or WTA as your default tour
> • Works in portrait and landscape, on phones and tablets
>
> WORKS OFFLINE
> Data is saved on your device, so the calendar keeps working with no connection. It refreshes
> automatically when you're back online — or just pull down to refresh.
>
> PRIVATE BY DESIGN
> No account. No ads. No tracking. The app only downloads public tennis data and keeps a copy on
> your device for offline use. Nothing about you is collected or shared.
>
> Whether you're following the race to the season finals or just want to know who lifted the trophy
> last week, Tennis Calendar keeps the whole tour at your fingertips.

## 4. Data safety form

- Data collected/shared: **None.**
- The app makes read-only HTTPS requests to a public GitHub Gist and stores only a copy of that
  public tournament/ranking data on the device for offline use. No personal or device data is
  collected, and nothing is sent anywhere.

## 5. Content rating

Questionnaire answers: no objectionable content → **Everyone / PEGI 3**.

## 6. Privacy policy (required)

A privacy policy URL is mandatory even though the app collects nothing. Host a short page
stating: "Tennis Calendar does not collect, store, or share any personal data. It reads a public
tennis data file over HTTPS and caches it on your device for offline use." Put that URL in the
Play Console *App content → Privacy policy* field. (GitHub Pages or a Gist works.)

## 7. Upload flow (you perform these)

1. Play Console → **Create app** (`dev.abhinav.tenniscalendar`, default language, app, free).
2. **Testing → Internal testing → Create release** → upload `app-release.aab`.
3. Complete: store listing (copy above), graphics (icon 512×512, feature graphic 1024×500,
   ≥2 phone screenshots), content rating, data safety, privacy policy URL, target audience.
4. Add internal testers, roll out, and install via the opt-in link on a physical device to
   verify (`bundletool build-apks --mode=universal` also works for a local check).
5. When satisfied, **promote** the internal release to **Production**.

## 8. Local device check from the AAB (optional)

```bash
bundletool build-apks --bundle=app/build/outputs/bundle/release/app-release.aab \
  --output=app-release.apks --mode=universal \
  --ks=keystore/release.jks --ks-key-alias=tennis \
  --ks-pass="pass:$RELEASE_STORE_PASSWORD" --key-pass="pass:$RELEASE_KEY_PASSWORD"
bundletool install-apks --apks=app-release.apks
```
