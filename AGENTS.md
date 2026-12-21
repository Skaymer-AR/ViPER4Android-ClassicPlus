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
- The earlier checkpoints mentioning commits `25362f5`/`f54bf6c`, `8772483`, KtLint counts 339/325/320, Android SDK absence, the old screenshot path, and artifacts from runs `50741763914` or `50754489185` are historical. Build run `50754489185` validated commit `8772483`; initial build run `50835572329` failed on a corrected `RectangleShape` import. Both are superseded by the current results below.

## Current status — ui/classicplus-v1
- The latest 5 green images in the attached `Archive.zip` guide the UI; the first 16 gold images show the earlier layout. The 18 classic rows are ordered: Limitador maestro, Control de ganancia de reproducción, Compresor FET, ViPER-DDC, Extensión del espectro, Ecualizador FIR, Convolucionador, Field Surround, Surround diferencial, Headphone Surround+, Reverberación, Sistema dinámico, Simulador de válvula, ViPER Bass, ViPER Clarity, Protección auditiva, AnalogX, Optimización de altavoces. LUFS, Compresor multibanda, Ecualizador dinámico, Imagen estéreo, Graves psicoacústicos and ViPER Bass Mono are under “Funciones nuevas”.
- Existing effect bodies and ViewModel actions remain in place. The screen uses stable LazyColumn keys, per-row saveable expansion, typed per-effect UI state inputs, and creates the FIR graph only while its row is expanded and composed. Scrolling does not call parameter dispatch; sliders and controls retain their existing callbacks. These changes reduce avoidable composition and graph work, but no device or emulator was available to measure frame performance.
- Compared public classic UI labels/settings only at `https://github.com/vipersaudio/viper4android_fx/tree/master/android_4.x-5.x`; no APK was decompiled and no source copied. Confirmed UI additions are marked “— Nuevo”: spectrum Exciter; FIR 15/25/31 bands (10 remains unmarked); Field Surround depth; Differential Surround reverse, wet/dry mix and low-pass cutoff; Dynamic System direct X/Y and side-gain controls plus save/delete/reset for custom presets; Tube Simulator WDF/type/drive/mix/HPF controls; ViPER Bass fade-in. Dynamic System X/Y and side coefficients also appeared inside old profiles, so the newer distinction is direct editing and custom-preset handling. FIR preset save/delete/reset remain unmarked because the public strings do not confirm whether equivalent actions existed. FET settings are not marked because the green reference shows its row but not its expanded controls. AnalogX appears in the green reference but not the 4.x/5.x settings resources, so its classic comparison remains uncertain.
- Changed files: `MainScreen.kt`, `EffectSections.kt`, `EqGraphView.kt`; `values/strings.xml`, `values-es/strings.xml`, `values-ru/strings.xml`, `values-zh-rCN/strings.xml`; and this file. No driver, DSP, HAL, service, or parameter-persistence file changed.
- Commits: `0f0a59a` implements the redesign; `3a2ff38` fixes the FIR graph shape import. The branch is pushed and PR #1 remains open as draft.
- Checks: `git diff --check` passed. KtLint 1.8.0 `--relative` passed on `MainScreen.kt`, `EffectSections.kt` and `EqGraphView.kt`; repository-wide `ktlint --relative` and GitHub KtLint run `50836020076` report 320 findings, all outside those files. XML parsing passed; default/Spanish resources have 284/284 string keys and Spanish help descriptions 24/24. No unit or instrumentation test sources exist under `app/src/test` or `app/src/androidTest`.
- Local `./gradlew compileDebugKotlin` and `./gradlew assembleDebug` are blocked because there is no Android SDK (`ANDROID_HOME` and `ANDROID_SDK_ROOT` are empty; no `local.properties` or `sdkmanager`). GitHub `assembleDebug` run `50836020345` passed on commit `3a2ff38`; its artifact is [ViPER4Android-ClassicPlus-debug](https://api.github.com/repos/Skaymer-AR/ViPER4Android-ClassicPlus/actions/artifacts/17454020091/zip), expiring 2026-12-28 15:38 UTC. Downloaded APK: `/workspace/classicplus-delivery/ViPER4Android-ClassicPlus-debug.apk`; SHA-256 `70954f83384e7739983b44bc49257190251d9d6a12cf2b570e9baf63bdfb369a`. No device/emulator was available for performance measurement; physical-device testing has not happened. No merge or release.
