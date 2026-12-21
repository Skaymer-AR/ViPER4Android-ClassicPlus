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
- Earlier status for `25362f5`, `f54bf6c`, `8772483`, `3a2ff38`, `85c1506`, their screenshot references, and runs `50741763914`, `50754489185`, `50836020345` is historical. The 320 global KtLint findings were already present in unrelated files; build run `50835572329` failed before the FIR `RectangleShape` import was corrected. Use the current results below for the active branch.

## Current status — ui/classicplus-v1
- The latest implementation commit is `aae1ea19f6b61ffa30b213564d21fd1db97aa3d7` on `ui/classicplus-v1`. The 18 classic effects remain in this order: Limitador maestro, Control de ganancia de reproducción, Compresor FET, ViPER-DDC, Extensión del espectro, Ecualizador FIR, Convolucionador, Field Surround, Surround diferencial, Headphone Surround+, Reverberación, Sistema dinámico, Simulador de válvula, ViPER Bass, ViPER Clarity, Protección auditiva, AnalogX, Optimización de altavoces. LUFS, Compresor multibanda, Ecualizador dinámico, Imagen estéreo, Graves psicoacústicos and ViPER Bass Mono remain in the expandable “Funciones nuevas” section.
- The latest visual pass changed only `app/src/main/java/com/dxnd/viper4android/ui/screens/main/MainScreen.kt` and `app/src/main/java/com/dxnd/viper4android/ui/screens/main/EffectSections.kt`: gray-black `#111111` surface, regular title typography, no row dividers, smaller individual icons with a DDC label, closer classic row proportions, and visually compact switches inside 48dp touch targets. Effect order, inline multi-row expansion, Spanish copy, “— Nuevo” labels, settings/imports and callbacks remain intact. No driver, DSP, HAL, service or persistence code changed.
- Compared public classic UI labels/settings only at `https://github.com/vipersaudio/viper4android_fx/tree/master/android_4.x-5.x`; no APK was decompiled and no source copied. Confirmed additions remain marked “— Nuevo”: spectrum Exciter; FIR 15/25/31 bands (10 remains unmarked); Field Surround depth; Differential Surround reverse, wet/dry mix and low-pass cutoff; Dynamic System direct X/Y and side-gain controls plus custom-preset save/delete/reset; Tube Simulator WDF/type/drive/mix/HPF controls; ViPER Bass fade-in. X/Y and side coefficients appeared in old Dynamic System profiles, so the newer distinction is direct editing and custom-preset handling. FIR preset save/delete/reset remain unmarked because public strings do not establish whether equivalent actions existed. FET settings and AnalogX comparisons remain uncertain for the reasons recorded above.
- The list retains stable LazyColumn keys, saveable per-row expansion, existing ViewModel actions, and only composes the FIR graph while its row is expanded. No frame benchmark or scroll test was possible because this environment has no device/emulator; visual comparison was limited to the provided references and source review.
- Checks for commit `aae1ea1`: `git diff --check` passed; KtLint 1.8.0 `--relative` passed on the two modified Kotlin files. GitHub KtLint run [50915421091](https://github.com/Skaymer-AR/ViPER4Android-ClassicPlus/actions/runs/50915421091) failed with 320 repository-wide findings outside the files modified by this visual pass. GitHub `assembleDebug` run [50915421111](https://github.com/Skaymer-AR/ViPER4Android-ClassicPlus/actions/runs/50915421111) passed. Local `./gradlew assembleDebug` is blocked by missing Android SDK variables/configuration in this environment. Spanish resources were previously checked at 284/284 keys and 24/24 help descriptions; this visual pass did not modify resource files. No unit or instrumentation test sources exist under `app/src/test` or `app/src/androidTest`.
- Current debug artifact: [ViPER4Android-ClassicPlus-debug](https://api.github.com/repos/Skaymer-AR/ViPER4Android-ClassicPlus/actions/artifacts/17486804698/zip), built from `aae1ea19f6b61ffa30b213564d21fd1db97aa3d7`, expires 2026-12-28 22:34 UTC. Downloaded APK: `/workspace/classicplus-delivery-visual/ViPER4Android-ClassicPlus-debug.apk`; APK SHA-256 `164f94c712f7a11a34589ae58f50798a1f0afe4af8d4a2e069de7740de9b1a9f`. PR #1 is open and remains draft. No physical-device test, merge or release has occurred.
