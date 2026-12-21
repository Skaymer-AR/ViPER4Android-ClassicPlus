# ClassicPlus — engineering instructions

## Goal
Create a functional Android fork of ViPER4Android Frontier with a compact, classic-inspired audio-effect list and all modern Frontier functionality. Keep the design visually distinct (do not reproduce the proprietary classic APK pixel for pixel).

Upstream: https://github.com/dungxnd/ViPER4Android-Frontier
Initial upstream commit: 968e168158697bc7e097eec91eea5a2dc3ddaae6
License: retain GPL-3.0, upstream attribution and source availability.

## Phase 1 — UI only (first PR)
- Start from Frontier's existing Kotlin/Jetpack Compose code. Do not decompile the proprietary APK.
- Replace large effect cards with a compact list, small icons, clearly labeled switches, and dark neutral styling with an original accent palette. Use accessible 48dp minimum touch targets, good contrast and support for font scaling.
- Each effect opens a dedicated settings panel (dialog, sheet or detail route); switches toggle the real effect without opening details. Keep toggle-only effects usable. Keep all 24 existing section entries, controls and help text. Provide a separate Advanced view or grouping for modern options, without hiding enabled state or removing functionality.
- Preserve master power, driver status, presets, device profiles, global/per-app mode, and settings. Keep localization functional.
- Reuse existing effect content and ViewModel actions. Do not alter parameters, DSP behavior, HAL detection, dispatchers, serialization or service behavior in the first UI PR.
- Avoid concurrent use of two apps controlling the same audio effect. Assess package identity, driver compatibility, privileged installation and signing before changing applicationId. Do not promise in-place upgrade over upstream's differently signed build.
- Rename app display name to ClassicPlus. Keep the original source attribution. Audit update checker so it cannot suggest installing an incompatible upstream APK.

## Phase 2 — preset compatibility
- Implement native XML import in addition to Frontier's JSON import. Use the official upstream mapping as a reference: https://github.com/likelikeslike/ViPER4Android/blob/main/tools/convert_preset.py
- Audit exact schema and units of the pinned Frontier branch before mapping. Validate old decimal EQ values, bass/clarity, enable flags, grouped IDs, missing fields and unsupported values. Do not multiply values arbitrarily. Fill absent effects with safe neutral defaults rather than copying unrelated active effects. Validate JSON schema and arrays; reject malformed input visibly.
- Add regression fixtures using synthetic non-private presets and verify round-trip; do not publish personal presets or device data. Support batch import via SAF, preserve distinct names and report per-file failures.

## Phase 3 — sound and hardware
- Keep the Frontier-compatible driver and DSP as the modern default; separate UI changes from DSP changes.
- Driver: https://github.com/dungxnd/ViPERFX_RE ; DSP: https://github.com/dungxnd/ViPERDSP.
- Compare classic vs modern DSP empirically using matched levels and identical effect settings; investigate EQ units, limiter/gain staging, bass and clipping. A newer engine is not proof of better audio. Do not claim classic sound parity without tests.
- Target Android 16, ARM64, KernelSU Next, AIDL/HIDL as supported by the actual device. Avoid installing or flashing any module automatically. Document driver compatibility and safe rollback; do not modify boot images or make unsupported SELinux changes.

## ChatGPT Work and Codex workflow
- Use the Work chat to plan scope, priorities, architecture, acceptance criteria, research and review.
- Use the Codex chat in the shared project environment to inspect and edit the repository, implement agreed work, build, run checks and debug failures.
- Treat these project notes, the active feature branch and its pull request as shared sources of truth. Each handoff should identify the repository, branch, current commit, task, acceptance criteria, checks to run, blockers and items out of scope.
- Keep changes on the shared feature branch. When both chats use the same worktree, coordinate file edits so one chat does not overwrite the other's in-progress changes.
- Codex reports the exact files changed, commands run and results. Work reviews the result against the acceptance criteria and records only evidence-backed status changes here.
- Device testing remains separate from compilation and static checks. Get explicit user confirmation before testing on the phone.

## Build, verification and delivery
- Use existing Gradle wrapper and dependency versions initially. Inspect CI, disable inherited automatic upstream-style releases until verified, add/adjust build-only CI for PRs (debug APK artifact) if necessary.
- Build and run available checks, plus UI and preset tests. Report exact commands, results and blockers. Test on-device only with explicit confirmation; distinguish runtime verification from compilation/static validation.
- Work on a feature branch and open a PR for review; do not merge or publish a release automatically. Keep changes small, reviewable, and do not include secrets, APK signing keys or personal user data.
- First deliverable: working UI refactor, preserved behavior, build artifact if build succeeds, concise change report and hardware test checklist.

## Codex task status — 2026-12-21
- Modified for this task: `app/build.gradle.kts`, `app/src/main/java/com/dxnd/viper4android/ui/screens/main/EffectSections.kt`, `app/src/main/java/com/dxnd/viper4android/utils/UpdateChecker.kt`; this status note is in `AGENTS.md`.
- KtLint 1.8.0 baseline: 339 findings. Fixed 14 in PR files (`app/build.gradle.kts` 3; `EffectSections.kt` 10; `UpdateChecker.kt` 1). The remaining 325 are only in unchanged files: `AudioOutputDetector.kt` 21, `ViperRepository.kt` 3, `AppModule.kt` 1, `EffectStates.kt` 5, `ViperService.kt` 3, `ScrollHintBox.kt` 1, `DebugLogDialog.kt` 2, `DeviceDialog.kt` 55, `MainViewModel.kt` 6, `PresetDialog.kt` 28, `SettingsDialog.kt` 115, `UpdateDialog.kt` 74, `DriverStatusDialog.kt` 3, `ConfigChannel.kt` 1, `ViperParams.kt` 6, and `ViperParamsLayout.kt` 1.
- `git fetch origin ui/classicplus-v1` succeeded with TLS verification; the local branch was aligned to PR head `25362f55199d011cad59de01a072b378f09737c5` before these edits. The branch delta is limited to this status note and the three files above. `9b814e1` is unavailable in this checkout and was not found on GitHub.
- `git diff --check` passes. Full `/workspace/classicplus-tools/ktlint --relative` exits nonzero only for the 325 out-of-scope findings; the same binary on the six PR-touched Kotlin/Kotlin-script files exits 0. `PATH=/workspace/classicplus-tools/jdk21/bin:$PATH ./gradlew assembleDebug` is blocked because no Android SDK is installed and `ANDROID_HOME` is unset.
- No merge or release was performed. The KtLint fixes are a direct child of the verified PR head. Next: Work reviews the four-file diff and decides whether to leave the unrelated KtLint findings; provide an Android SDK before rerunning the build.

## Codex task status — 2026-12-21 (classic main screen and Spanish UI)
- Modified: `MainScreen.kt`, `EffectSections.kt`, `DriverStatusDialog.kt`, `DebugLogDialog.kt`, `LabeledSlider.kt`, `EqGraphView.kt`, `app/src/main/res/values/strings.xml`, and new `app/src/main/res/values-es/strings.xml` plus `strings_help.xml`. This status note is in `AGENTS.md`.
- Reworked the main screen to a black background with title and top actions, removed effect cards and group headers, and kept the existing effect list and controls with Master Limiter first. Localized all 275 interface strings and all 24 effect-help descriptions, including confirmation buttons, update/debug errors, driver status fallback, and switch accessibility text. Driver, DSP, HAL, service, and parameter persistence behavior were not changed.
- `git diff --check` passes. `/workspace/classicplus-tools/ktlint --relative` passes on the six modified Kotlin files. XML validation passes; Spanish resources contain all 275/275 interface keys and 24/24 help keys with matching format placeholders.
- `./gradlew assembleDebug` is blocked because this environment has no Android SDK (`ANDROID_HOME` and `ANDROID_SDK_ROOT` are unset and no `local.properties` exists). No physical test was run. The user-provided capture path was unavailable; implementation used the written layout and the classic ViPER4Android panel reference found by web search.
- No merge, release, or PR state change. Next: Work reviews the diff; rerun `assembleDebug` when an Android SDK is available and compare against the exact capture if it is attached to the shared workspace.

## Codex task status — 2026-12-21 (capture-based classic screen)
- Implemented the attached capture layout on `ui/classicplus-v1`: black background, ViPER4Android title, three top actions (presets, driver status, settings), and a flat icon/name/switch list with Master Limiter first. Settings keeps device profiles and debug log reachable from its menu. The missing-driver dialog has Spanish guidance and a GitHub action.
- Files changed: `MainScreen.kt`, `EffectSections.kt`, `DriverStatusDialog.kt`, `DebugLogDialog.kt`, `LabeledSlider.kt`, `EqGraphView.kt`, `app/src/main/res/values/strings.xml`, `app/src/main/res/values-es/strings.xml`, `app/src/main/res/values-es/strings_help.xml`, and this file. Spanish resource parity: 277/277 interface strings and 24/24 help strings, including matching format placeholders.
- Verified: `git diff --check` passes; `/workspace/classicplus-tools/ktlint --relative` passes on all six modified Kotlin files; XML parse and string-key/placeholder parity check passes. `./gradlew assembleDebug` was attempted and is blocked because no Android SDK is configured (`ANDROID_HOME`/`sdk.dir` missing).
- The prior note that the uploaded capture was unavailable applied to the earlier checkpoint; the latest user message included the capture inline and this revision follows it. No physical test was run. No driver, DSP, HAL, service, or parameter-persistence code was changed; `DriverStatusDialog.kt` is UI only. No merge or release was performed.
- The remote branch was fetched with TLS verification and confirmed at `f54bf6c5eb5acbd4b0e046eb31f35fd23ed3bcc9` before this work. Next: provide an Android SDK to run the build; Work can review the branch diff.
