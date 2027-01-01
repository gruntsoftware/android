# Brainwallet: Android

**Brainwallet** is a free, open-source, self-custodial [Litecoin](https://litecoin.org) wallet for Android. Your seed phrase and keys stay on your device — Brainwallet never has custody of your funds.

### CircleCI status  
[![Release](https://img.shields.io/github/v/release/gruntsoftware/android?style=plastic)](https://github.com/gruntsoftware/android/releases)
[![CircleCI](https://dl.circleci.com/status-badge/img/gh/gruntsoftware/android/tree/main.svg?style=svg)](https://dl.circleci.com/status-badge/redirect/gh/gruntsoftware/android/tree/main)
[![Tests](https://img.shields.io/endpoint?url=https://gist.githubusercontent.com/grunt-claude-bot/ae4830cb1b5da4611598d20a517fd933/raw/tests-badge.json)](https://dl.circleci.com/status-badge/redirect/gh/gruntsoftware/android/tree/develop)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## Play Store
[![Get it on Google Play](images/google-play-badge-en.png)](https://play.google.com/store/apps/details?id=ltd.grunt.brainwallet)

## Important Links & Download
- **iOS Repo**: [gruntsoftware/ios](https://github.com/gruntsoftware/ios)
- **Website**: [brainwallet.co](https://brainwallet.co)
- **Support**: [brainwallet.co/support](https://www.brainwallet.co/support)

## Why Brainwallet

**Standalone, not a client of our servers.** Brainwallet connects directly to the Litecoin peer-to-peer network using [SPV](https://github.com/bitcoin/bips/blob/master/bip-0037.mediawiki) (simplified payment verification) — checking balances and broadcasting transactions doesn't depend on any Brainwallet-run backend. An already-installed copy keeps working even if Brainwallet the company disappeared.

**Deterministic recovery.** Brainwallet is a [BIP32](https://github.com/bitcoin/bips/blob/master/bip-0032.mediawiki) hierarchical-deterministic wallet — one seed phrase (paper key) recovers your full balance and transaction history on any device, forever.

**Keys never leave your device.** Private keys are generated and held in the Android Keystore, not in Brainwallet's infrastructure — we never have custody of your funds and no backend path to recover them for you.

**Built on open standards**, not a proprietary protocol:
- SPV for fast sync without running a full node, using [BIP157](https://github.com/bitcoin/bips/blob/master/bip-0157.mediawiki)/[BIP158](https://github.com/bitcoin/bips/blob/master/bip-0158.mediawiki) compact block filters by default, or [BIP37](https://github.com/bitcoin/bips/blob/master/bip-0037.mediawiki) bloom filters
- [BIP32](https://github.com/bitcoin/bips/blob/master/bip-0032.mediawiki) deterministic wallets
- [BIP38](https://github.com/bitcoin/bips/blob/master/bip-0038.mediawiki) import of password-protected paper wallets
- [BIP70](https://github.com/bitcoin/bips/blob/master/bip-0070.mediawiki) payment protocol support

## Features

- Self-custodial Litecoin wallet — your seed phrase never leaves your device
- Send/receive LTC with real-time fee estimation and fiat conversion
- Games to help you memorize your seed phrase (Check out Fallinmoji!)
- PIN app lock
- Choose Compact or Bloom filter sync in Settings
- Tells you when a newer version is on Google Play
- Invite friends from the Share tab by Messages or WhatsApp
- Buy/sell LTC and gift cards via in-app widgets
- Modern Jetpack Compose UI, with a legacy Java/UIKit-era codebase still being progressively migrated

## Auditing code

### Prerequisites
- Android Studio (current stable) with SDK 36 installed, NDK `25.1.8937393`, CMake `3.22.1`
- `minSdk 29`, `targetSdk 36`

## Architecture

- **Language/UI**: Kotlin, Jetpack Compose (legacy screens still in Java/`View`-based UIKit-era code under `presenter/`, being migrated incrementally)
- **DI**: [Koin](https://insert-koin.io/)
- **Concurrency**: Kotlin Coroutines & `StateFlow`
- **Wallet core**: native C/C++ (`app/src/main/jni/core`), elliptic curve crypto via [`secp256k1`](https://github.com/bitcoin-core/secp256k1)
- **Modules**: `app` (main app), `bw-gdlib` (mini-games, LibGDX, composite build), `modules/private-general-purpose` (in-app purchases + general-purpose features), `android-build-logic` (shared Gradle convention plugins)

## Testing

Unit tests live under `app/src/test/{java,kotlin}`. Run them with `./gradlew test`, or a specific variant with `./gradlew testBrainwalletDebugUnitTest`. CI runs on CircleCI (`.circleci/config.yml`).

## Security

Found a security vulnerability? Please **do not** open a public issue — see [SECURITY.md](SECURITY.md) for how to report it privately.


## License

Brainwallet Android is released under the [MIT License](LICENSE).

---

## Release Notes

For the full, up-to-date changelog see [GitHub Releases](https://github.com/gruntsoftware/android/releases) and the [compare view](https://github.com/gruntsoftware/android/compare). Highlights from recent versions:

---

### **v4.17.0**
---
#### 📣 What's New
Enjoying Brainwallet? You can now rate us right from the app! Open Settings and tap "Rate Brainwallet 😍" to go to our Google Play page and leave a review. Your feedback helps more people find Brainwallet.

#### ✨ New Features
**Rate Brainwallet row in Settings** — a new **Rate Brainwallet 😍** row under Support opens Brainwallet's Google Play page, or the web page when no store app is installed. This matches iOS (gruntsoftware/ios#288). Taps are tracked in analytics as `user_did_tap_rate_app`, and the row is translated into all 21 app languages (#356).

#### 🔧 Chores
- Version bumped: **v4.16.1 (202506385) → v4.17.0 (202506388)**

**Full Changelog**: https://github.com/gruntsoftware/android/compare/v4.16.1...v4.17.0

---

### **v4.16.1**
---
#### ✨ New Features
**Share tab** — a new **Share** tab in the bottom bar opens an invite with an editable message linking to https://download.brainwallet.co, which sends Android phones to Google Play and iPhones to the App Store. **Copy** puts it on the clipboard, **Messages** opens Google Messages (or the default SMS app), and **WhatsApp** opens WhatsApp's contact picker when WhatsApp or WhatsApp Business is installed. The message comes from the `share_message_content` Remote Config key, with a bundled default (#354).

#### 🐛 Bug Fixes
- **Remote Config updates now reach the app** — the app never fetched Remote Config at launch and fell back to Firebase's 12-hour fetch interval, so published changes rarely arrived. It now fetches and activates at launch and applies real-time publishes straight away (#354).

#### 🔧 Improvements
- **Buy tab and Receive modal** — the Buy tab has a money-bag icon and the label "Buy", the Receive modal is titled "Buy or Receive LTC" with a full-width **Tap to copy this address** button, and the MoonPay button is restyled (#354).
- The new strings are translated into all 21 app languages (#354).

#### 🔧 Chores
- Removed an unused duplicate Remote Config source and the old Buy/Receive tab icon (#354).
- Version bumped: **v4.16.0 (202506384) → v4.16.1 (202506385)**

**Full Changelog**: https://github.com/gruntsoftware/android/compare/v4.16.0...v4.16.1

---

### **v4.16.0**
---
#### ✨ New Features
**Compact block filter sync** — the wallet now syncs with BIP157/158 compact block filters by default, using peers from the nodes API's compact-filter list. Core moves to `72f85a6`, the same pin as iOS. A new **Filter mode** switch in Settings picks Compact or Bloom and applies straight away by reconnecting, and the balance bento shows "Syncing: Compact" or "Syncing: Bloom". The new strings are translated into all 21 locales (#346, #347).

**Update available notice** — when a newer version of Brainwallet is on Google Play, the main screen shows an **Update available!** dialog three seconds after it opens. **Update** opens the Play Store page and **Later** closes it. Each Play version is announced only once, and the dialog is translated into all 22 app languages (#350).

#### 🐛 Bug Fixes
- **A full resync started before a relaunch now resumes** instead of showing 100% (#346).
- **Fixed a crash at the end of a full resync** — core now walks a chain of out-of-order blocks in a loop instead of recursing, which overflowed the peer thread's stack (core `31cca6e`, gruntsoftware/core#47, #348).
- **Disconnecting from peers can no longer hang** right after a connect, and peer sockets are never closed twice (gruntsoftware/core#48, #348).
- **No wasted peer request at launch** — a network-up event could load peers before core's peer manager existed, fetching bloom peers that core then rejected. Peers now load only once the peer manager exists (#348).

#### 🔧 Improvements
- **Simpler full sync** — the screen that asked for a bloom filter false-positive rate is gone. Tapping Sync in Settings now shows a confirm dialog and starts the full sync. Bloom syncs always start at core's default rate (0.001), and compact filter syncs are unaffected (#349).
- Peer connection methods renamed to say what they do: `wrapConnectV2()` → `loadPeerFilters()`, native `connect()` → `connectToPeers()` (#348).

#### 🔧 Chores
- Version bumped: **v4.15.0 (202506379) → v4.16.0 (202506382)**

**Full Changelog**: https://github.com/gruntsoftware/android/compare/v4.15.0...v4.16.0

---

### **v4.15.0**
---
#### ✨ New Features
**Shop bento pager** — the Shop bento is now an auto-scrolling pager with four pages: MoonPay, Export Transactions, Trusted Node and Card Refills. Each page holds for 5 seconds and the pager loops back to the start. MoonPay gets an animated promo, and the Trusted Node and Export pages open their sheets straight from the home screen (#338). Trusted Node and Export Transactions have their own designs, with shared shrink-to-fit text (#340, #342). Taps on the MoonPay, Export and Trusted Node pages are tracked in analytics, logged on tap rather than on page view (#344).

**Prepare-to-restore screen** — the Welcome screen's Restore button now opens an intro screen before seed entry. It explains that a Litewallet seed phrase works here too. Large button labels now match across the onboarding screens, and the new strings are translated into all 21 locales (#335).

**Sync with fresh peers from the nodes API** — the app now fetches the nodes API and passes its peers to the core before connecting, with the hardcoded peers kept as backup. This also fixes a string leak in the `setFixedPeer` JNI wrapper. A missing Remote Config default skipped the API on fresh installs until the first fetch; it now has a value (#336).

#### 🐛 Bug Fixes
- **Fixed a game-launch crash in release builds** — R8 stripped the gdx-miniaudio callbacks that the native audio library looks up by name, so starting a game aborted. They are now kept (#334).
- **Seed-word fields on the Restore screen keep focus reliably** — the 12 `FocusRequester`s are now `remember`ed, so they are no longer recreated on every keystroke, which could leave focus requests pointing at detached nodes. Unused layout values were removed as well.

#### 🔧 Chores
- Core bumped to the tagged v10.5.0 release (`7523c2a`); no code changes from the previous pointer (#337).
- Routine i18n auto-translation syncs (#341, #343).
- Version bumped: **v4.14.0 (202506372) → v4.15.0**

**Full Changelog**: https://github.com/gruntsoftware/android/compare/v4.14.0...v4.15.0

---

### **v4.14.0**
---
#### ✨ New Features
**Sync keeps running in the background** — Android freezes an app soon after it leaves the screen, which dropped every peer connection and stalled the sync. While a sync is below 99%, a foreground service (with a sync notification) now keeps it going. It starts 5 seconds into the sync and stays until 100%. It reconnects on network changes or if the sync stops early, and gives up after 10 minutes without a new block (#328). Tapping the notification opens the wallet (#332).

**Lock button in the top nav** — a new lock button sits next to the theme button in a shared bento capsule. Tapping it crossfades the open lock to a closed one, then locks the wallet the same way the Settings drawer's Lock row does (#317).

**Six-emoji level-up and game score history (iOS parity)** — after 2 games, you can confirm your PIN and pick emojis for seed words 4–6 from the Game Hub or Game tab. Each finished game's score and timestamp is saved to the Keystore and wiped with the wallet. The in-app review prompt now appears after 3 recorded games instead of 2 sends (#305). Fallinmoji is updated to build 16 (`bw-gdlib` → `5aa8b8b`) (#310).

**Better peer selection** — the core now prefers API-listed peers, keeps 2 connections for other peers, and has a refreshed list of hardcoded backup peers. Peer sockets use `TCP_NODELAY`, and the trusted-peer bloom false-positive rate is set at 0.0005 (#302, #329).

#### 🐛 Bug Fixes
- **Sends are reported as sent only once the network relays them** — the app now waits for the core's publish result instead of treating a handed-off transaction as sent. It shows a sending state and says why a send failed. A pending publish is no longer cancelled when a peer times out while connecting (#329).
- **Fixed a native crash on peer disconnect** — `BRPeerManagerDisconnect` no longer double-decrements `peerThreadCount` for peers still mid-handshake. Teardown now waits for live peer threads before the manager is freed (core `6935cc1`, #319).
- **Fixed a `ConcurrentModificationException` in the sync/balance listeners** — `BRPeerManager.statusUpdateListeners` and `BRWalletManager.balanceListeners` are now `CopyOnWriteArrayList`s, so screens can add or remove themselves while native callbacks iterate (#326).
- The seed "prove it" completion button now reads **"Done"** instead of "Game & Sync". Wallet-confirmed analytics now fire when the seed is confirmed, not on unlock (#315).
- Kept nav route and game payload names safe from R8 so release builds navigate correctly (#308).
- `translate_strings.py` now escapes bare apostrophes before writing, fixing an `aapt2` resource-compile failure from auto-translations (#313).

#### 🔒 Privacy & Build
- Release builds now get R8 shrinking, obfuscation and optimization, with targeted keep rules for classes the JNI core looks up by name. Line numbers are kept for crash reports. Resource shrinking is on, and the unused Unstoppable Domains dependency is removed (#306).
- The AppsFlyer SDK moved out of the public app into a private module that the app launches through `AFLauncher`. The Android ID is no longer collected (#311).
- Release build configuration hardening (#325).

#### 🧪 Test Coverage
- `LockButtonTest` (5 Compose UI tests) (#317), wallet-confirmed event tests (#315), and listener-list regression tests that reproduce the old crash deterministically (#326).
- `AppInitializerTest` now waits for its background-thread init calls instead of racing them (#308).

#### 🔧 Chores
- History ViewModels moved from Orbit to `BrainwalletViewModel` (#312).
- `scripts/firebase-debug-devices.sh` marks test devices as Firebase developer traffic (#318). Removed the stale `android/scripts/translate_strings.py` (#314).
- CI: added a beta-build job on develop and fixed the unit-test OOM. Tests now run on PRs only, with a once-a-day deploy (#322, #323, #324, #327, #331).
- Routine i18n auto-translation syncs (#309, #330).
- Version bumped: **v4.13.0 (202506360) → v4.14.0**

**Full Changelog**: https://github.com/gruntsoftware/android/compare/v4.13.0...release/v4.14.0

---

### **v4.13.0**  [PR [#301](https://github.com/gruntsoftware/android/pull/301)]
---
#### ✨ New Features
**Set a trusted peer node to speed syncing** — the wallet's blockchain sync can now be pinned to a specific trusted Litecoin node instead of random mainnet peers. Under **Settings → Blockchain: Litecoin → Peer sync mode**, toggle between "Litecoin mainnet" (default random peer discovery) and a trusted node whose IPv4 address and port you enter. Flipping the toggle stops the running sync and restarts it in the chosen mode.

- `BRKeyStore` gains dedicated fields for the trusted‑node host, port, and sync‑mode preference (#298).
- `BRPeerManager.resolveTrustedFixedPeer()` is gated on that preference, so "Litecoin mainnet" mode clears any pinned peer even when a trusted address is still stored; `updateFixedPeer()` does an explicit stop → re‑resolve → restart (`SyncThreadManager.stopSyncing()` before `setFixedPeer` + `loadPeerFilters`) in both directions, and `SettingsViewModel.OnTrustedNodeToggle` applies it to the live sync rather than only on next launch (#300).
- `core` submodule `7b88d54` → `683d7e2` ([gruntsoftware/core#24](https://github.com/gruntsoftware/core/pull/24)): `_BRPeerManagerFindPeersV2` now honours `manager->fixedPeer` — previously a fixed peer was set but never used, so sync still went out to random hardcoded peers. The bloom‑filter false‑positive rate is also tied to the mode: `BLOOM_TRUSTED_FALSEPOSITIVE_RATE` (0.1) while pinned to a single trusted node so it can't tell which addresses are yours, `BLOOM_DEFAULT_FALSEPOSITIVE_RATE` (0.001) on a mainnet (re)start.

#### 🐛 Bug Fixes
- Escaped unescaped `'` in the fr/it/tr auto‑translations of `set_node_ip_address` / `trusted_node_entry_description` / `peer_sync_description`, which were failing `aapt2`'s resource compile (regression from the `[skip ci]` auto‑translation sync in #299).

#### 🧪 Test Coverage
`TrustedNodeTest` (host/port parsing + validation), `BRPeerManagerTest` (fixed‑peer resolution, mode gating, port fallback, stop‑before‑restart ordering), and `BWAIKeyStoreTests` (the new trusted‑node Keystore fields) (#298, #300).

#### 🔧 Chores
- Routine i18n auto‑translation sync of the new trusted‑node strings across all locales (#299).
- Version bumped: **v4.12.4 (202506359) → v4.13.0 (202506360)**

**Full Changelog**: https://github.com/gruntsoftware/android/compare/v4.12.4...v4.13.0

---

### **v4.12.4**  [PR [#297](https://github.com/gruntsoftware/android/pull/297)]
---
#### 🎮 Fallinmoji Bug Fix
**Exclude system gesture nav during gameplay** — Fallinmoji reads swipes and taps near the screen edges as gameplay input, which raced against Android's edge-swipe gesture navigation (back / predictive back) during a round, occasionally exiting the game or eating touches meant for it. `GdxFallinmojiGameFragment` now claims the whole game view via `systemGestureExclusionRects` for the duration of gameplay (cleared again in `onDestroyView`), so every edge touch reaches the game while it's on screen instead of the system. Ships with `bw-gdlib` bumped to v1.8.0 (#294).

#### 🧪 Test Coverage
Added 32 new unit tests across 5 new test classes, closing coverage gaps on previously-untested pure-logic utilities: `CryptoHelperTest` (`sha256`/`doubleSha256`/`md5`/`base58ofSha256` against known cross-checked hash vectors), `BRCurrencyTest` (decimal-place rules and currency symbol/name resolution), `ExtensionTest` (the pure functions in `Extension.kt`), `ExportedTransactionsMapperTest` (`TxItem` → `ExportedTransaction` field mapping and ordering), and `CountryHelperTest` (ISO country list construction and sorting) (#296).

#### 🔧 Chores
- Version bumped: **v4.12.3 (202506357) → v4.12.4 (202506358)**

**Full Changelog**: https://github.com/gruntsoftware/android/compare/v4.12.3...v4.12.4

---

### **v4.12.2**  [PR [#286](https://github.com/gruntsoftware/android/pull/286)]
---
#### 🐛 Bug Fixes
Fixes a v4.12.1 regression where scanning a QR code from the Send screen's own "Scan" button tore down the screen and forced re-authentication, then rebuilds the external `litecoin:` deep-link flow (a recipient's QR code scanned by the device camera) so it correctly copies the address, unlocks, and lands the address in Send's recipient field via the existing `MainScreen` modal instead of a disconnected top-level screen.

- `LitecoinURIHandler` (moved from `tools.security` to `tools.util`) now takes an `isExternalDeepLink` flag so the in-app "Scan" button can no longer be routed through the external deep-link path — the actual regression.
- New `com.brainwallet.navigation.DeepLink` sealed class routes an already-verified external `litecoin:` deep link through Compose Navigation, replacing an inline `LegacyNavigation`/`Route` call.
- `Route.Main` is now a data class carrying an optional `pendingSendAddress`, so `BrainwalletActivity.onUnlock` lands a synced deep link there instead of on a disconnected top-level `Route.Send` (which has been removed — Send is only ever reached as a modal inside `MainScreen`).
- `BrainwalletActivity`'s `EventBus` subscription is now gated on `repeatOnLifecycle(Lifecycle.State.STARTED)` instead of a bare `lifecycleScope.launch`, fixing a race where a stale, backgrounded activity instance could clobber the correct instance's post-unlock destination.
- Fixed two `LaunchedEffect` timing bugs in `SendScreen`/`PreSendAddressRow` that stopped the deep-linked address from actually rendering in the recipient field.

#### 🧪 Test Coverage
New `DeepLinkTest.kt`, plus updated `LitecoinURIHandlerTest.kt` coverage for the external vs. in-app deep-link paths (#286).

#### 🔧 Chores
- Version bumped: **v4.12.1 (202506354) → v4.12.2 (202506355)**

**Full Changelog**: https://github.com/gruntsoftware/android/compare/v4.12.1...v4.12.2

---

### **v4.12.1**  [PR [#284](https://github.com/gruntsoftware/android/pull/284)]
---
#### 🐛 Bug Fixes
- **Scanned Litecoin QR codes now deep link to Send** — scanning the `litecoin:` QR code shown on the Receive screen with an external camera/QR app resolved into the app but silently did nothing useful: a cold start dropped the deep link entirely, and even a warm start never actually navigated anywhere. The scanned address is now always copied to the clipboard, routed through the existing Unlock/PIN screen, and — once the wallet is fully synced — lands on Send with the address pre-filled, so a stale/mid-sync balance is never shown (#281, #280).
- **Hardened native library loading** — `BrainwalletApp` now tries `System.loadLibrary` first and only falls back to ReLinker if that fails, logging a non-fatal (installer package name + supported ABIs) to Crashlytics instead of crashing startup outright if both loaders fail (Crashlytics `a8879835192b57ce682e7a76f3c16a88`) (#278).
- **Sync-duration analytics now measure real wall-clock time** — the sync-completion metric previously measured blockchain chain-time covered, not elapsed real time, and wasn't scoped to foreground time or reset on wallet wipe. It now accumulates real foreground-only elapsed time per wallet and reports `sync_duration_seconds`, matching iOS's methodology so both platforms produce directly comparable numbers (#284).

#### 🧹 Dead Code Cleanup
Removed 6 unreachable legacy Activities/Fragments (`RecoverActivity`, `TestActivity`, `NodesActivity`, `NotificationActivity`, `CameraActivity`, `FragmentMenu`) and their exclusive layouts, plus 11 orphaned layouts, 33 unused drawables, 78 unused strings across all locales, and a handful of unused styles/animations — all verified unreferenced via Android Lint's `UnusedResources` check and manual cross-referencing (#279).

#### 🧪 Test Coverage
- New `StringsXmlEscapingTest` catches unescaped `'`/`"` in `strings.xml` before they break `aapt2`'s resource compile at build time — a real risk given this repo's automated translation workflow. It also caught and fixed one pre-existing bug: mismatched German quote characters in `values-de` (#283).
- 28 new unit tests for `LitecoinURIHandler`, covering URI parsing, address/amount validation, and the new deep-link + sync-gating behavior (#281).

#### 🔧 Chores
- `bw-gdlib` bumped to v1.6.8 (Fallinmoji font-manager crash fix on Indonesian locale) and the `core` submodule updated for a peer-thread `SIGSEGV` fix on peer disconnect (#276, #277).
- Game-exit analytics now decode the full wrapped event payload and forward every collected event to Firebase, not just the flat exit summary (#275).
- Routine i18n auto-translation sync (#282).
- Version bumped: **v4.12.0 (202506353) → v4.12.1 (202506354)**

**Full Changelog**: https://github.com/gruntsoftware/android/compare/v4.12.0...v4.12.1

---

### **v4.12.0**  [PR [#270](https://github.com/gruntsoftware/android/pull/270)]
---
#### ✨ In-App Review Activated
Google Play's in-app review prompt is now actually wired up after sitting dormant — `InAppReviewService` is registered in Koin and `showInAppReviewDialogIfNeeded()` is called from five placements: after a successful send, the game hub exit flow, the balance-visibility toggle, and two tutorial pages (#260). A follow-up fix decouples the prompt from the social-share flow so it fires on every game exit, not just when the player taps Twitter/Instagram share (#263).

#### 🐛 Bug Fixes
- **Native `SIGSEGV` crash in `BRPeerManager`** — several accessors (`BRPeerManagerEstimatedBlockHeight`, `LastBlockHeight`, `LastBlockTimestamp`, `SyncProgress`) dereferenced `lastBlock` without a null check, crashing the process if a checkpoint block was ever missing from the persisted block set. `core`'s `BRPeerManager.c` now guards every access and reports the recovery back to the app via a new `BRPeerManagerSetIntegrityWarningCallback`, surfaced through `BRPeerManager.onIntegrityWarning()` to Crashlytics instead of crashing (#269).
- **RSA public key parsing in `getEncryptedAgentString`** — the provisioned key is an OpenSSH `ssh-rsa <base64-blob> <comment>` line, not base64-encoded PEM; the old PEM-stripping logic corrupted the payload by merging the `ssh-rsa` prefix and comment into it, failing on every call. Now parses the OpenSSH wire format (RFC 4253) directly (#265).
- **MoonPay signed-url `ipAddress` race** — the Buy button in `ReceiveDialog` could reach MoonPay's signed-url request before the async ipify lookup resolved, sending an empty `ipAddress`. The lookup now happens fresh inside `fetchMoonpaySignedUrl` itself, awaited right before use (#264).

#### 🎮 Fallinmoji v1.6.2
"How To Play" screen update and a bento corner-radius fix, plus a bw-gdlib bump to pick it up (#268).

#### 📊 Analytics Cleanup
Removed excess/duplicate events (`app_launched`, `home_open`, a double-firing `did_skip_top_up`) and stopped logging `did_request_rating`/`user_completed_rating` as Firebase events — the Play Core API gives no guarantee a review request actually shows the dialog, so these overstated what happened. Replaced with local `Timber.d` traces (#266).

#### 🧪 Test Coverage
Added coverage for `InAppReviewService` (gating + Play Core success/failure branches), `UtilsAgentString`'s new OpenSSH parsing path, MoonPay ip-fetch success/failure, and `BRPeerManager.onIntegrityWarning`'s Crashlytics reporting.

#### 🔧 Chores
- Bumped `targetSdk` to 36 (#267)
- Version bumped: **v4.11.0 (202506346) → v4.12.0 (202506350)**

**Full Changelog**: https://github.com/gruntsoftware/android/compare/v4.11.0...v4.12.0

---

### **v4.11.0**  [PR [#259](https://github.com/gruntsoftware/android/pull/259)]
---
#### 🎮 Fallinmoji v1.6.0 — Ready, Set, GO!
Tapping **Play** (or **Play Again** from the end screen) now runs a short intro sequence before the round begins instead of dropping straight into gameplay:
- **Ready dialog** — shows the round's 3 target emojis on star icons alongside the bonus-scoring rules for ~4.8s
- **3-2-1-GO! countdown** — a rewired full-screen countdown over a looping 6-frame ray-burst flipbook and center star accent, replacing the old libGDX `ParticleEffect`-driven burst for more reliable screen coverage and consistent timing
- Main menu button artwork polished (Play / How-To buttons)

#### 🧪 Test Coverage
Added 48 new unit tests across 7 new test classes, closing coverage gaps on previously-untested pure-logic utilities and the `gameinterface` package:
- `Base58Test`, `TypesConverterTest`, `BytesUtilTest`, `BRCompressorTest`, `BRDateUtilTest` — encode/decode round-trips, gzip/bz2 compression round-trips, and relative-time formatting edge cases
- `GameKoinModuleTest` — verifies the `gameModule` Koin DI wiring resolves `GameSlot` to `GdxGameSlot` as a singleton
- `GdxGameViewTest` — covers `GameExitData` JSON parsing (defaults, unknown-key tolerance) and the social-share dispatch logic in `handleGameExit` (Twitter/Instagram screenshot sharing, missing/empty screenshots, malformed JSON, unrecognized networks)

#### 🔧 Chores
- Added `skills-lock.json` to track installed Claude Code skills (`aso`, `mobile-android-design`)
- `.gitignore`: also exclude `CLAUDE.local.md`
- Version bumped: **v4.10.6 (202506345) → v4.11.0 (202506346)**

**Full Changelog**: https://github.com/gruntsoftware/android/compare/v4.10.6...v4.11.0

---

### **v4.10.6**  [PR [#253](https://github.com/gruntsoftware/android/pull/253)]
---
#### 🐛 Crash Fixes
- **`UnsatisfiedLinkError` on `core-lib` load** — `BRActivity`/`SyncReceiver` loaded the native wallet library via unguarded `System.loadLibrary()` static initializers, crashing every screen on launch if the OS failed to extract the `.so` (a common install/update failure mode on some OEMs). Native lib loading is now centralized in `BrainwalletApp.onCreate()` via [ReLinker](https://github.com/KeepSafe/ReLinker), which falls back to manual extraction from the APK when the system loader fails.
- **Ghost launcher icon crash** — the LibGDX game module's `AndroidLauncher` was accidentally exported with its own `MAIN`/`LAUNCHER` intent-filter, producing a second home-screen icon that crashed with `UnsatisfiedLinkError: libgdx.so not found` when tapped (it bypassed the app's real startup path). Fixed by removing the exported intent-filter.
- **`BreadActivity` NPE fix (#248)** — removed dead bottom-nav/toolbar code left over from an earlier refactor that deleted the view-binding logic but not the code still referencing those views, guaranteeing a `NullPointerException` on every launch.

#### 🧪 Test Reliability
- Fixed a flaky `BWSender` reentrancy test that relied on `Thread.sleep()` racing real-time against a `StandardTestDispatcher` — replaced with deterministic `CountDownLatch` synchronization.
- Eliminated a flaky `ShopBentoViewModelTest` (#250).
- Removed a stale `modules/bw-gdlib` gitlink that was breaking CI (#249).

#### 📚 Docs
- Real `SECURITY.md` with an actual vulnerability disclosure process, replacing GitHub's unfilled default template.
- Restructured `README.md` for external visitors/contributors (#251).

**Full Changelog**: https://github.com/gruntsoftware/android/compare/v4.10.4...v4.10.6

---

### **v4.10.4**  [PR [#236](https://github.com/gruntsoftware/android/pull/236)]
---
A feature-rich release centered on the Game Hub / emoji mini-game experience and an MVI refactor of the main screens:

- **New screens**: emoji pager/picker (`EmojiPagerScreen`, `PickEmojisScreen`, `YourEmojisScreen`, `HowToSetEmojisScreen`) and Game Hub bento screens (`GameHubBentoScreen`, `GameHubBentoPagerScreen`)
- **MVI refactor**: `MainScreen`, `SettingsScreen`, and `GameHub` all restructured into Event/State/ViewModel patterns (`MainScreenEvent`/`MainScreenState`/`MainViewModel`, `SettingsEvent`/`SettingsState`/`SettingsViewModel`, `GameHubEvent`/`GameHubState`/`GameHubViewModel`)
- **In-app review**: Google Play in-app review integration (`InAppReviewService`)
- Design system, font (`Bolden Van`, `Lilita One`, `Open Sauce One`), and localization updates alongside the above

**Full Changelog**: https://github.com/gruntsoftware/android/compare/v4.9.3...v4.10.4

---

### **v4.9.4 & v4.9.3**  [PRs [#236](https://github.com/gruntsoftware/android/pull/236), [#222](https://github.com/gruntsoftware/android/pull/222)–[#229](https://github.com/gruntsoftware/android/pull/229)]
---
- Fixed a crash in the send flow (`sendModelOnEvent`)
- Fixed the LTC/fiat picker layout
- Refactored analytics and reduced sync rate polling frequency (techdebt)
- Switched release tagging from release branches to tags going forward

**Full Changelog**: https://github.com/gruntsoftware/android/compare/v4.9.1...v4.9.4

---

### **v4.9.1**  [PR [#211](https://github.com/gruntsoftware/android/pull/211)]
---
- Fixed `BreadActivity.initializeViews` crash
- Added `WalletManager`, made `validateAddress` an instance method
- Expanded Send flow test coverage for better stability

---

### **v4.9.0**  [PR [#201](https://github.com/gruntsoftware/android/pull/201)]
---
#### ✨ New Features

##### 📋 Copy Transaction Details to Clipboard
Transaction details can now be copied directly to the clipboard from the transaction detail view. A new `BRClipboardManager.putDetailsClipboard()` method handles the copy action with full analytics tracking, making it easy to share or reference transaction information outside the app.

##### 📊 Analytics Tracking for Key Interactions
Firebase analytics events are now fired for core user interactions — fiat/LTC toggle, balance visibility toggle, and transaction detail copy — giving the team better insight into how users engage with the wallet's main screens.

---

#### 🎨 UI / Design System

##### 🧱 Unified `bentoSurface` Design System
A new `bentoSurface()` modifier in `BentoModifiers.kt` consolidates gradient and border styling across the entire bento UI. Previously hardcoded values like `1.dp` borders are now driven by shared constants (`bentoBorderWidth`, `bentoCornerRadius`, `bentoSpacer`, `transactionActionHt`, `transactionDetailHt`), making the visual system consistent and easy to maintain going forward.

##### 🃏 Bento Section Refactors
- **GameHub** — migrated from `Card` to `Box` with `bentoSurface()`, with a `clickable` modifier added
- **Favourites** — refactored to `bentoSurface()` with improved `Spacer` layout
- **LTC Picker** — label repositioned to top, spacing and item heights adjusted
- **Transactions** — `TransactionFilter`, `TransactionsBentoScreen`, `ConfirmationStatus`, `CopyTransactionWidget`, `ExportTransactionsWidget`, `NoTxRow`, `TransactionDetail`, `TransactionFilterWidget`, `TransactionRow` all updated to unified styling
- **Tutorials & Bottom Nav Bar** — updated to use unified theme system

---

#### 🔧 Technical Changes
- `MainScreen`, `MainScreenEvent`, and `MainViewModel` updated for new event handling and state management
- `NoWifiBalanceAlertScreen` and `ReceiveDialog` border widths replaced with `bentoBorderWidth` constant
- `strings.xml` updated with new/updated string resources
- `gradle/libs.versions.toml` and `app/build.gradle.kts` dependencies updated
- `detekt-app-baseline.xml` baseline updated
- Version bumped: **v4.8.4 (202506314) → v4.9.0 (202506315)**
- Release/v4.7.2 202506296 by @kcw-grunt in https://github.com/gruntsoftware/android/pull/134
- Release/v4.8.0 by @kcw-grunt in https://github.com/gruntsoftware/android/pull/145

**Full Changelog**: https://github.com/gruntsoftware/android/compare/v4.7.2...v4.9.0

---

### **v4.8.3**
---
#### ✨ New UI — Favourites & Tutorials Bento Sections
**PR [#191](https://github.com/gruntsoftware/android/pull/191)**
The main screen now features two new purpose-built bento panels replacing the generic placeholder container. The **Favourites** panel displays a set of coloured circular indicators using the app's design theme colours (affirm, info, warn, error) with full dark/light mode support. The **Tutorials** panel shows a "Coming Soon" placeholder consistent with the broader bento design language. The old `HomeBentoContainer` has been removed. String resources for both sections have been translated across 19 locales including Arabic, Chinese (Traditional & Simplified), French, German, Farsi, Hindi, Indonesian, Italian, Japanese, Korean, Polish, Punjabi, Brazilian Portuguese, Russian, Spanish, Swedish, Turkish, and Ukrainian.

#### 🔧 Send Screen Overhaul & Financial Precision
**PR [#182](https://github.com/gruntsoftware/android/pull/182)**
The send transaction flow has been fully redesigned as a multi-step paged screen (Pre-send → Confirm → Authenticate). All monetary values have been migrated from `Float` to `BigDecimal` with explicit rounding modes, eliminating floating-point precision issues in fiat/LTC conversions. Transaction fees are now calculated dynamically using `getFeePerKb()` rather than a static default. The pre-send composable has been broken into focused sub-components (`PreSendAddressRow`, `PreSendAmountRow`, `PreSendMemoRow`), and passcode UI components have been extracted into a dedicated package. QR code scanning is now wired into the send flow via an `EventBus` event. A `BWSender` class handles transaction preparation with proper error handling and activity context management.

#### 🧪 Test Coverage Expanded to 309 Tests
**PR [#182](https://github.com/gruntsoftware/android/pull/182)**
Unit test coverage has been significantly expanded alongside the send screen work, bringing the total suite to **309 tests**. New test classes include `AppModuleTest`, `SendStateTest`, and `BrainwalletAppTest`, covering the Koin DI module wiring, send state logic, and core app initialisation paths.

---

### **v3.9.0 – v3.9.1**
---
- Update README for improved description by @kcw-grunt in #78
- Beta Release [ 🚀 ] Merge Develop into Main by @kcw-grunt in #81
- Current fiat preference from Settings needs to be reset if set in the TickerBento
- Localizations are covered to 100%
- Mini game FALLINMOJI is present in the Welcome and Game Hub
- Theme applied from Settings/Lock Screen/Main screen made consistent
- Fonts made consistent across the app
- Mini game sounds set to a nominal level
- Layout fixes for iPhone 8 – iPhone 17 Pro Max on the Welcome Screen
- Support.brainwallet.co link fixed

---

### **v3.6.0**
---
- 🚀 [Release v3.5.0] merged into Main by @kcw-grunt in #51
- Full Changelog: v3.4.2...v3.6.0
- Switched to `bundle exec fastlane single_unit_test_all`
- Downgraded Firebase to 11.12.0
- CI config polish
- 🦾 Chore/migrate ready onboarding
- Fix/login view crash
- 🧰 Fix: removed thread blocking in the lock screen transaction loading
- Epic/settings migration (#50)
- Chore/refactor Firebase analytics
- Chore/activate test coverage

---

### **v3.3.1**
---
- Added locale filter
- UI improvements
- Various fixes
