# ClassicPlus — engineering instructions

## Goal
Create a functional Android fork of ViPER4Android Frontier with a compact, classic-inspired audio-effect list and all modern Frontier functionality. Keep the design visually distinct (do not reproduce the proprietary classic APK pixel for pixel).

Upstream: https://github.com/dungxnd/ViPER4Android-Frontier
Initial upstream commit: 968e168158697bc7e097eec91eea5a2dc3ddaae6
License: retain GPL-3.0, upstream attribution and source availability.

## Phase 1 — UI only (first PR)
- Start from Frontier's existing Kotlin/Jetpack Compose code. Do not decompile the proprietary APK.
- Use a flat dark vertical list with a small icon, title and independent switch per effect. Keep accessible 48dp minimum touch targets, good contrast and font scaling.
- Tapping a title expands or collapses its controls directly below the row. Multiple effects can stay expanded; the switch changes only effect activation. Do not use bottom sheets for effect settings. Toggle-only effects keep a switch and do not open an empty settings area.
- Keep the classic 18-effect order recorded in the current status. Keep all 24 section entries, controls and help text. Place modern effects in the expandable “Funciones nuevas” section at the end. Show the FIR curve in the expanded equalizer row.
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

## Historical status
- Earlier status for `25362f5`, `f54bf6c`, `8772483`, `3a2ff38`, `85c1506`, `aae1ea1`, their screenshot references, and older CI runs is historical. Intermediate slider commits `71ba9f5`, `8cd5347`, `cc9aa36`, `d36c898` and `bb65a61` exposed Compose API, composable-call and missing-import errors; these were fixed before the current successful build below.

## Historical implementation status — slider pass (`630bc6d`)
Snapshot from that pass; commit, validation, localization and artifact values below are historical.

- The latest app-code commit is `630bc6d86ee494caeca24d1ad6591c820749d009` on `ui/classicplus-v1`. The 18 classic effects remain in this order: Limitador maestro, Control de ganancia de reproducción, Compresor FET, ViPER-DDC, Extensión del espectro, Ecualizador FIR, Convolucionador, Field Surround, Surround diferencial, Headphone Surround+, Reverberación, Sistema dinámico, Simulador de válvula, ViPER Bass, ViPER Clarity, Protección auditiva, AnalogX, Optimización de altavoces. LUFS, Compresor multibanda, Ecualizador dinámico, Imagen estéreo, Graves psicoacústicos and ViPER Bass Mono remain in the expandable “Funciones nuevas” section.
- This visual pass changed `app/src/main/java/com/dxnd/viper4android/ui/components/LabeledSlider.kt`, `app/src/main/java/com/dxnd/viper4android/ui/components/EqGraphView.kt` and `app/src/main/java/com/dxnd/viper4android/ui/screens/main/EffectSections.kt`. All effect sliders and FIR band sliders now place a regular white label above a left-aligned gray value and a 2dp track with a 12dp circular green thumb. Their interactive hit areas remain at least 48dp. The main effect switch uses a thin 8dp track and 20dp circle inside a 48dp touch target; active rows use regular white text and off rows remain dimmed. Slider ranges, steps, value-entry dialogs and callbacks are unchanged. Spanish resources, order, inline multi-expansion, FIR curve, “— Nuevo” labels, presets/imports and settings remain intact. No driver, DSP, HAL, service or persistence code changed.
- Compared public classic UI labels/settings only at `https://github.com/vipersaudio/viper4android_fx/tree/master/android_4.x-5.x`; no APK was decompiled and no source copied. Confirmed additions remain marked “— Nuevo”: spectrum Exciter; FIR 15/25/31 bands (10 remains unmarked); Field Surround depth; Differential Surround reverse, wet/dry mix and low-pass cutoff; Dynamic System direct X/Y and side-gain controls plus custom-preset save/delete/reset; Tube Simulator WDF/type/drive/mix/HPF controls; ViPER Bass fade-in. X/Y and side coefficients appeared in old Dynamic System profiles, so the newer distinction is direct editing and custom-preset handling. FIR preset save/delete/reset remain unmarked because public strings do not establish whether equivalent actions existed. FET settings and AnalogX comparisons remain uncertain for the reasons recorded above.
- The list retains stable LazyColumn keys, saveable per-row expansion, existing ViewModel actions, and only composes the FIR graph while its row is expanded. No device or emulator is available, so no runtime screenshot comparison or scroll benchmark was performed. The supplied screenshots were reviewed; this limitation is not a claim of physical fluency.
- Checks for commit `630bc6d`: `git diff --check` passed; KtLint 1.8.0 `--relative` passed on all three changed Kotlin files. GitHub KtLint run [50929686486](https://github.com/Skaymer-AR/ViPER4Android-ClassicPlus/actions/runs/50929686486) reports 320 repository-wide findings outside those files. GitHub `assembleDebug` run [50929686480](https://github.com/Skaymer-AR/ViPER4Android-ClassicPlus/actions/runs/50929686480) passed. Local `./gradlew assembleDebug` is blocked because `ANDROID_HOME`/`ANDROID_SDK_ROOT`, `adb` and the Android SDK are absent. Spanish resources were previously checked at 284/284 keys and 24/24 help descriptions; this pass did not change resources. No unit or instrumentation tests exist under `app/src/test` or `app/src/androidTest`.
- Debug artifact at that time: [ViPER4Android-ClassicPlus-debug](https://api.github.com/repos/Skaymer-AR/ViPER4Android-ClassicPlus/actions/artifacts/17492004784/zip), built from `630bc6d86ee494caeca24d1ad6591c820749d009`, expires 2026-12-28 23:55 UTC. Downloaded APK: `/workspace/classicplus-delivery-slider/app-debug.apk`; SHA-256 `affdbc637be6f460f3460dceec2dcc13460437fe71fe25786ef7a25bc99a435f`. PR #1 was open and draft. No physical-device test, merge or release had occurred.

## Current status — ui/classicplus-v1
- The UI implementation is in commit `87b05fd794930b19ecb8e7e91d13350fa8e19cc2`, based on `f7c0ce268ba1a71676d1792131254f6b7be29314`. The final app build and artifact were reconfirmed against PR head `ffc3e436038f5b4dc621d124a0c84f02c3cd316e`, which contains only status updates after the app change. PR #1 is open and draft. App changes are limited to `app/src/main/java/com/dxnd/viper4android/ui/components/EqGraphView.kt`, `app/src/main/java/com/dxnd/viper4android/ui/components/LabeledSlider.kt`, and `app/src/main/java/com/dxnd/viper4android/ui/screens/main/EffectSections.kt`; no resources, DSP, driver, HAL, service or persistence files changed.
- Multiband Compressor tabs now scroll horizontally and keep each Spanish label on one line. Dynamic System and FIR preset actions use wrapping rows with single-line labels. The FIR dialog composes band controls in a keyed `LazyColumn`. Sliders with more than 100 steps use a continuous Compose slider with callback values quantized to the original step intervals, avoiding thousands of native tick positions while retaining ranges and precision. Sliders with 100 or fewer steps keep native steps. Reverberation has no action-button row and its sliders use the same shared implementation.
- `git diff --check` passed. KtLint 1.8.0 `--relative` passed for all three changed Kotlin files. Repository-wide KtLint run [50934524615](https://github.com/Skaymer-AR/ViPER4Android-ClassicPlus/actions/runs/50934524615) reports 320 findings, all outside those three files. GitHub Actions `assembleDebug` run [50934524623](https://github.com/Skaymer-AR/ViPER4Android-ClassicPlus/actions/runs/50934524623) passed. Local `./gradlew assembleDebug` is blocked because no Android SDK is installed (`ANDROID_HOME`/`sdk.dir` missing). There are no `app/src/test` or `app/src/androidTest` directories.
- Debug artifact [ViPER4Android-ClassicPlus-debug](https://api.github.com/repos/Skaymer-AR/ViPER4Android-ClassicPlus/actions/artifacts/17495296314/zip), built from PR head `ffc3e436038f5b4dc621d124a0c84f02c3cd316e`, expires 2026-12-29 00:25 UTC. Downloaded APK: `/workspace/classicplus-delivery-ffc3e43/app-debug.apk`; SHA-256 `b35794fb61a9be9d1f69f318796ceecd3957ba69fd8b70fdc031477a201f754f`.
- No emulator or device is available. Narrow-screen/font-scale appearance, screenshot comparison, physical scroll fluency and frame times remain unmeasured. Confirm them on a device when available; do not claim physical fluency from static checks. No physical test, merge or release has occurred.
