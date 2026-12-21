Warning: truncated output (original token count: 25451)
Total output lines: 2521

package com.dxnd.viper4android.ui.screens.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.BlurCircular
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SettingsInputComponent
import androidx.compose.material.icons.filled.SpatialAudio
import androidx.compose.material.icons.filled.SpeakerPhone
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerticalAlignCenter
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dxnd.viper4android.R
import com.dxnd.viper4android.effect.EffectState
import com.dxnd.viper4android.effect.Effects
import com.dxnd.viper4android.ui.components.EqCurveGraph
import com.dxnd.viper4android.ui.components.EqEditDialog
import com.dxnd.viper4android.ui.components.LabeledDropdown
import com.dxnd.viper4android.ui.components.LabeledSlider
import com.dxnd.viper4android.ui.components.LabeledSwitch
import com.dxnd.viper4android.ui.components.RichText
import com.dxnd.viper4android.ui.components.SliderEdit
import com.dxnd.viper4android.ui.components.resolvePresetName
import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt

private fun rawToDb(raw: Number): Double = 20.0 * log10(raw.toDouble() / 100.0)

private fun dbToRaw(db: Double): Int = (10.0.pow(db / 20.0) * 100.0).roundToInt()

@OptIn(
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class,
)
@Composable
fun EffectSection(
    title: String,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    descriptionRes: Int,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    hasEnableSwitch: Boolean = true,
    toggleOnly: Boolean = false,
    content: @Composable () -> Unit,
) {
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showHelpDialog by rememberSaveable { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    Card(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 2.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
    ) {
        Column {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .heightIn(min = 52.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .combinedClickable(
                            role = Role.Button,
                            onClick = {
                                if (toggleOnly) {
                                    onEnabledChange(!enabled)
                                } else {
                                    showSettings = true
                                }
                            },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showHelpDialog = true
                            },
                        ),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (!toggleOnly) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                if (hasEnableSwitch) {
                    Switch(
                        modifier = Modifier.semantics { contentDescription = title },
                        checked = enabled,
                        onCheckedChange = onEnabledChange,
                    )
                } else if (toggleOnly) {
                    Spacer(modifier = Modifier.height(48.dp))
                }
            }

        }
    }

    if (showSettings && !toggleOnly) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val maxHeight =
            with(LocalDensity.current) {
                (LocalWindowInfo.current.containerSize.height.toDp() * 0.82f)
            }
        ModalBottomSheet(
            onDismissRequest = { showSettings = false },
            sheetState = sheetState,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxHeight)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { showSettings = false }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.action_close),
                        )
                    }
                }
                content()
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text(text = title) },
            text = {
                val maxHeight =
                    with(LocalDensity.current) {
                        LocalWindowInfo.current.containerSize.height
                            .toDp() / 2
                    }
                Column(
                    modifier = Modifier.heightIn(max = maxHeight).verticalScroll(rememberScrollState()),
                ) { RichText(text = stringResource(descriptionRes)) }
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text(text = stringResource(android.R.string.ok))
                }
            },
        )
    }
}

@Composable
fun MasterLimiterRows(
    state: EffectState,
    viewModel: MainViewModel,
) {
    val outputVolume = state.out.volume
    val channelPan = state.out.channelPan
    val limiter = state.out.limiter
    val gainDb = if (outputVolume > 0) rawToDb(outputVolume) else -99.9
    val limDb = if (limiter > 0) rawToDb(limiter) else -99.9
    val left = 50 - channelPan / 2
    val right = 50 + channelPan / 2
    EffectSection(
        title = stringResource(R.string.section_master_limiter),
        enabled = true,
        onEnabledChange = {},
        descriptionRes = R.string.effect_desc_master_limiter,
        icon = Icons.Default.Tune,
        hasEnableSwitch = false,
    ) {
        LabeledSlider(
            label = stringResource(R.string.label_output_volume),
            value = outputVolume.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.masterLimiter.outputVolume, it.roundToInt()) },
            valueRange = 1f..200f,
            valueLabel = "${"%.1f".format(gainDb)}dB",
            edit =
                SliderEdit(
                    displayValue = gainDb,
                    displayRange = rawToDb(1)..rawToDb(200),
                    decimals = 1,
                    unit = "dB",
                    onCommit = { viewModel.applyPref(Effects.masterLimiter.outputVolume, dbToRaw(it).coerceIn(1, 200)) },
                ),
        )
        LabeledSlider(
            label = stringResource(R.string.label_output_pan),
            value = channelPan.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.masterLimiter.channelPan, it.roundToInt()) },
            valueRange = -100f..100f,
            valueLabel = "$left:$right",
            edit =
                SliderEdit(
                    displayValue = channelPan.toDouble(),
                    displayRange = -100.0..100.0,
                    decimals = 0,
                    onCommit = { viewModel.applyPref(Effects.masterLimiter.channelPan, it.roundToInt()) },
                ),
        )
        LabeledSlider(
            label = stringResource(R.string.label_output_limiter),
            value = limiter.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.masterLimiter.threshold, it.roundToInt()) },
            valueRange = 30f..100f,
            valueLabel = "${"%.1f".format(limDb)}dB",
            edit =
                SliderEdit(
                    displayValue = limDb,
                    displayRange = rawToDb(30)..rawToDb(100),
                    decimals = 1,
                    unit = "dB",
                    onCommit = { viewModel.applyPref(Effects.masterLimiter.threshold, dbToRaw(it).coerceIn(30, 100)) },
                ),
        )
    }
}

@Composable
fun PlaybackGainSection(
    state: EffectState,
    viewModel: MainViewModel,
) {
    val vals = state.playbackGainControl
    val enabled = vals.enable
    val strength = vals.strength
    val maxGain = vals.maxGain
    val threshold = vals.outputThreshold

    EffectSection(
        title = stringResource(R.string.section_agc),
        enabled = enabled,
        onEnabledChange = viewModel::setPlaybackGainControlEnabled,
        descriptionRes = R.string.effect_desc_playback_gain_control,
        icon = Icons.AutoMirrored.Filled.TrendingUp,
    ) {
        LabeledSlider(
            label = stringResource(R.string.label_strength),
            value = strength.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.playbackGainControl.strength, it.roundToInt()) },
            valueRange = 50f..300f,
            valueLabel = "${"%.1f".format(strength / 100.0)}x",
            edit =
                SliderEdit(
                    displayValue = strength / 100.0,
                    displayRange = 0.5..3.0,
                    decimals = 1,
                    unit = "x",
                    onCommit = { viewModel.applyPref(Effects.playbackGainControl.strength, (it * 100).roundToInt().coerceIn(50, 300)) },
                ),
        )
        LabeledSlider(
            label = stringResource(R.string.label_max_gain),
            value = maxGain.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.playbackGainControl.maxGain, it.roundToInt()) },
            valueRange = 100f..1000f,
            valueLabel = "${"%.1f".format(maxGain / 100.0)}x",
            edit =
                SliderEdit(
                    displayValue = maxGain / 100.0,
                    displayRange = 1.0..10.0,
                    decimals = 1,
                    unit = "x",
                    onCommit = { viewModel.applyPref(Effects.playbackGainControl.maxGain, (it * 100).roundToInt().coerceIn(100, 1000)) },
                ),
        )
        val threshDb = if (threshold > 0) rawToDb(threshold) else -99.9
        LabeledSlider(
            label = stringResource(R.string.label_agc_output_threshold),
            value = threshold.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.playbackGainControl.outputThreshold, it.roundToInt()) },
            valueRange = 30f..100f,
            valueLabel = "${"%.1f".format(threshDb)}dB",
            edit =
                SliderEdit(
                    displayValue = threshDb,
                    displayRange = rawToDb(30)..rawToDb(100),
                    decimals = 1,
                    unit = "dB",
                    onCommit = { viewModel.applyPref(Effects.playbackGainControl.outputThreshold, dbToRaw(it).coerceIn(30, 100)) },
                ),
        )
    }
}

@Composable
fun LUFSTargetingSection(
    state: EffectState,
    viewModel: MainViewModel,
) {
    val vals = state.lufs
    val enabled = vals.enable
    val target = vals.target
    val maxGain = vals.maxGain
    val speed = vals.speed

    val speedNames =
        listOf(
            stringResource(R.string.label_lufs_speed_slow),
            stringResource(R.string.label_lufs_speed_medium),
            stringResource(R.string.label_lufs_speed_fast),
        )

    EffectSection(
        title = stringResource(R.string.section_lufs_targeting),
        enabled = enabled,
        onEnabledChange = viewModel::setLufsEnabled,
        descriptionRes = R.string.effect_desc_lufs_targeting,
        icon = Icons.Default.CrisisAlert,
    ) {
        LabeledSlider(
            label = stringResource(R.string.label_lufs_target_lufs),
            value = target.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.lufs.target, it.roundToInt()) },
            valueRange = 80f..240f,
            valueLabel = String.format(Locale.US, "%.1f LUFS", target / -10f),
            edit =
                SliderEdit(
                    displayValue = target / -10.0,
                    displayRange = -24.0..-8.0,
                    decimals = 1,
                    unit = "LUFS",
                    onCommit = { viewModel.applyPref(Effects.lufs.target, (it * -10).roundToInt().coerceIn(80, 240)) },
                ),
        )
        LabeledSlider(
            label = stringResource(R.string.label_max_gain),
            value = maxGain.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.lufs.maxGain, it.roundToInt()) },
            valueRange = 0f..120f,
            valueLabel = String.format(Locale.US, "%.1f dB", maxGain / 10f),
            edit =
                SliderEdit(
                    displayValue = maxGain / 10.0,
                    displayRange = 0.0..12.0,
                    decimals = 1,
                    unit = "dB",
                    onCommit = { viewModel.applyPref(Effects.lufs.maxGain, (it * 10).roundToInt().coerceIn(0, 120)) },
                ),
        )
        LabeledSlider(
            label = stringResource(R.string.label_lufs_speed),
            value = speed.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.lufs.speed, it.roundToInt()) },
            valueRange = 0f..2f,
            steps = 1,
            valueLabel = speedNames.getOrElse(speed) { speedNames[1] },
        )
    }
}

@Composable
fun FetCompressorSection(
    state: EffectState,
    viewModel: MainViewModel,
) {
    val vals = state.fetCompressor
    val enabled = vals.enable
    val threshold = vals.threshold
    val ratio = vals.ratio
    val kneeAuto = vals.kneeAuto
    val knee = vals.knee
    val kneeMulti = vals.kneeMulti
    val gainAuto = vals.gainAuto
    val gain = vals.gain
    val attackAuto = vals.attackAuto
    val attack = vals.attack
    val maxAttack = vals.maxAttack
    val releaseAuto = vals.releaseAuto
    val release = vals.release
    val maxRelease = vals.maxRelease
    val crest = vals.crest
    val adapt = vals.adapt
    val noClip = vals.noClip

    EffectSection(
        title = stringResource(R.string.section_fet_compressor),
        enabled = enabled,
        onEnabledChange = viewModel::setFetCompressorEnabled,
        descriptionRes = R.string.effect_desc_fet_compressor,
        icon = Icons.Default.VerticalAlignCenter,
    ) {
   …15451 tokens truncated…200f,
            steps = 199,
            valueLabel = "$yLow Hz",
            edit =
                SliderEdit(
                    displayValue = yLow.toDouble(),
                    displayRange = 0.0..200.0,
                    decimals = 0,
                    unit = "Hz",
                    onCommit = { onYLowChange(it.roundToInt().coerceIn(0, 200)) },
                ),
        )

        LabeledSlider(
            label = stringResource(R.string.label_dynamic_system_y_high_freq),
            value = yHigh.toFloat(),
            onValueChange = { onYHighChange(it.roundToInt()) },
            valueRange = 0f..300f,
            steps = (300 / 5) - 1,
            valueLabel = "$yHigh Hz",
            edit =
                SliderEdit(
                    displayValue = yHigh.toDouble(),
                    displayRange = 0.0..300.0,
                    decimals = 0,
                    unit = "Hz",
                    onCommit = { onYHighChange(it.roundToInt().coerceIn(0, 300)) },
                ),
        )

        LabeledSlider(
            label = stringResource(R.string.label_dynamic_system_side_gain_low),
            value = sideGainLow.toFloat(),
            onValueChange = { onSideGainLowChange(it.roundToInt()) },
            valueRange = 0f..100f,
            valueLabel = "$sideGainLow%",
            edit =
                SliderEdit(
                    displayValue = sideGainLow.toDouble(),
                    displayRange = 0.0..100.0,
                    decimals = 0,
                    unit = "%",
                    onCommit = { onSideGainLowChange(it.roundToInt().coerceIn(0, 100)) },
                ),
        )

        LabeledSlider(
            label = stringResource(R.string.label_dynamic_system_side_gain_high),
            value = sideGainHigh.toFloat(),
            onValueChange = { onSideGainHighChange(it.roundToInt()) },
            valueRange = 0f..100f,
            valueLabel = "$sideGainHigh%",
            edit =
                SliderEdit(
                    displayValue = sideGainHigh.toDouble(),
                    displayRange = 0.0..100.0,
                    decimals = 0,
                    unit = "%",
                    onCommit = { onSideGainHighChange(it.roundToInt().coerceIn(0, 100)) },
                ),
        )
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(stringResource(R.string.preset_save_title)) },
            text = {
                OutlinedTextField(
                    value = presetNameInput,
                    onValueChange = { presetNameInput = it },
                    label = { Text(stringResource(R.string.preset_name_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (presetNameInput.isNotBlank()) {
                            onPresetAdd(presetNameInput.trim())
                            presetNameInput = ""
                            showSaveDialog = false
                        }
                    },
                ) {
                    Text(stringResource(android.R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
        )
    }
}

@Composable
fun TubeSimulatorSection(
    state: EffectState,
    viewModel: MainViewModel,
) {
    val vals = state.tubeSimulator
    val enabled = vals.enable
    val model = vals.model
    val drive = vals.drive
    val mix = vals.mix
    val hpfCutoff = vals.hpfCutoff
    val mode = vals.mode

    val tubeNames = listOf("12AX7", "6N1P", "12AU7", "12AT7", "6DJ8")

    EffectSection(
        title = stringResource(R.string.section_tube_simulator),
        enabled = enabled,
        onEnabledChange = viewModel::setTubeSimulatorEnabled,
        descriptionRes = R.string.effect_desc_tube_simulator,
        icon = Icons.Default.MusicNote,
    ) {
        LabeledSwitch(
            label = stringResource(R.string.label_tube_wdf_mode),
            checked = mode == 1,
            onCheckedChange = { checked ->
                viewModel.applyPref(Effects.tubeSimulator.mode, if (checked) 1 else 0)
            },
            subtitle = stringResource(
                if (mode == 1) R.string.label_tube_wdf_on else R.string.label_tube_wdf_off,
            ),
        )
        LabeledDropdown(
            label = stringResource(R.string.label_tube_type),
            selectedValue = tubeNames.getOrElse(model) { tubeNames[0] },
            options = tubeNames,
            onOptionSelected = { index, _ -> viewModel.applyPref(Effects.tubeSimulator.model, index) },
        )
        LabeledSlider(
            label = stringResource(R.string.label_tube_drive),
            value = drive.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.tubeSimulator.drive, it.roundToInt()) },
            valueRange = 100f..1000f,
            valueLabel = "${"%.1f".format(drive / 100.0)}",
            edit =
                SliderEdit(
                    displayValue = drive / 100.0,
                    displayRange = 1.0..10.0,
                    decimals = 1,
                    unit = "",
                    onCommit = { viewModel.applyPref(Effects.tubeSimulator.drive, (it * 100).roundToInt().coerceIn(100, 1000)) },
                ),
        )
        LabeledSlider(
            label = stringResource(R.string.label_tube_mix),
            value = mix.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.tubeSimulator.mix, it.roundToInt()) },
            valueRange = 0f..100f,
            valueLabel = "$mix%",
            edit =
                SliderEdit(
                    displayValue = mix.toDouble(),
                    displayRange = 0.0..100.0,
                    decimals = 0,
                    unit = "%",
                    onCommit = { viewModel.applyPref(Effects.tubeSimulator.mix, it.roundToInt().coerceIn(0, 100)) },
                ),
        )
        LabeledSlider(
            label = stringResource(R.string.label_tube_hpf_cutoff),
            value = hpfCutoff.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.tubeSimulator.hpfCutoff, it.roundToInt()) },
            valueRange = 20f..250f,
            valueLabel = "$hpfCutoff Hz",
            edit =
                SliderEdit(
                    displayValue = hpfCutoff.toDouble(),
                    displayRange = 20.0..250.0,
                    decimals = 0,
                    unit = "Hz",
                    onCommit = { viewModel.applyPref(Effects.tubeSimulator.hpfCutoff, it.roundToInt().coerceIn(20, 250)) },
                ),
        )
    }
}

@Composable
fun PsychoacousticBassSection(
    state: EffectState,
    viewModel: MainViewModel,
) {
    val vals = state.psychoacousticBass
    val enabled = vals.enable
    val cutoff = vals.cutoff
    val intensity = vals.intensity
    val harmonicOrder = vals.harmonicOrder
    val originalLevel = vals.originalLevel

    val harmonicNames =
        listOf(
            stringResource(R.string.harmonic_2nd),
            stringResource(R.string.harmonic_3rd),
            stringResource(R.string.harmonic_4th),
            stringResource(R.string.harmonic_5th),
        )
    val harmonicValues = listOf(2, 3, 4, 5)
    val harmonicIndex = harmonicValues.indexOf(harmonicOrder).coerceAtLeast(0)

    EffectSection(
        title = stringResource(R.string.section_psycho_bass),
        enabled = enabled,
        onEnabledChange = viewModel::setPsychoacousticBassEnabled,
        descriptionRes = R.string.effect_desc_psychoacoustic_bass,
        icon = Icons.Default.Psychology,
    ) {
        LabeledSlider(
            label = stringResource(R.string.label_psycho_bass_cutoff),
            value = cutoff.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.psychoacousticBass.cutoff, it.roundToInt()) },
            valueRange = 60f..150f,
            valueLabel = "$cutoff Hz",
            edit =
                SliderEdit(
                    displayValue = cutoff.toDouble(),
                    displayRange = 60.0..150.0,
                    decimals = 0,
                    unit = "Hz",
                    onCommit = { viewModel.applyPref(Effects.psychoacousticBass.cutoff, it.roundToInt().coerceIn(60, 150)) },
                ),
        )
        LabeledSlider(
            label = stringResource(R.string.label_psycho_bass_intensity),
            value = intensity.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.psychoacousticBass.intensity, it.roundToInt()) },
            valueRange = 0f..100f,
            valueLabel = "$intensity%",
            edit =
                SliderEdit(
                    displayValue = intensity.toDouble(),
                    displayRange = 0.0..100.0,
                    decimals = 0,
                    unit = "%",
                    onCommit = { viewModel.applyPref(Effects.psychoacousticBass.intensity, it.roundToInt().coerceIn(0, 100)) },
                ),
        )
        LabeledSlider(
            label = stringResource(R.string.label_psycho_bass_harmonic_order),
            value = harmonicOrder.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.psychoacousticBass.harmonicOrder, it.roundToInt()) },
            valueRange = 2f..5f,
            steps = 2,
            valueLabel = harmonicNames[harmonicIndex],
        )
        LabeledSlider(
            label = stringResource(R.string.label_psycho_bass_ori_bass_level),
            value = originalLevel.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.psychoacousticBass.originalLevel, it.roundToInt()) },
            valueRange = 0f..100f,
            valueLabel = "$originalLevel%",
            edit =
                SliderEdit(
                    displayValue = originalLevel.toDouble(),
                    displayRange = 0.0..100.0,
                    decimals = 0,
                    unit = "%",
                    onCommit = { viewModel.applyPref(Effects.psychoacousticBass.originalLevel, it.roundToInt().coerceIn(0, 100)) },
                ),
        )
    }
}

@Composable
fun ViperBassSection(
    state: EffectState,
    viewModel: MainViewModel,
) {
    val vals = state.bass
    val enabled = vals.enable
    val mode = vals.mode
    val frequency = vals.frequency
    val gain = vals.gain
    val antiPop = vals.antiPop

    val modeNames =
        listOf(
            stringResource(R.string.bass_mode_natural),
            stringResource(R.string.bass_mode_pure),
            stringResource(R.string.bass_mode_subwoofer),
        )

    EffectSection(
        title = stringResource(R.string.section_viper_bass),
        enabled = enabled,
        onEnabledChange = viewModel::setBassEnabled,
        descriptionRes = R.string.effect_desc_viper_bass,
        icon = Icons.Default.GraphicEq,
    ) {
        LabeledDropdown(
            label = stringResource(R.string.label_mode),
            selectedValue = modeNames.getOrElse(mode) { modeNames[0] },
            options = modeNames,
            onOptionSelected = { index, _ -> viewModel.applyPref(Effects.bass.mode, index) },
        )
        if (mode != 2) {
            LabeledSlider(
                label = stringResource(R.string.label_frequency),
                value = frequency.toFloat(),
                onValueChange = { viewModel.applyPref(Effects.bass.frequency, it.roundToInt()) },
                valueRange = 0f..135f,
                steps = 134,
                valueLabel = "${frequency + 15}Hz",
                edit =
                    SliderEdit(
                        displayValue = (frequency + 15).toDouble(),
                        displayRange = 15.0..150.0,
                        decimals = 0,
                        unit = "Hz",
                        onCommit = { viewModel.applyPref(Effects.bass.frequency, (it - 15).roundToInt().coerceIn(0, 135)) },
                    ),
            )
        }
        LabeledSlider(
            label = stringResource(R.string.label_gain),
            value = gain.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.bass.gain, it.roundToInt()) },
            valueRange = 50f..1000f,
            valueLabel = "${"%.1f".format(gain / 100.0)}x",
            edit =
                SliderEdit(
                    displayValue = gain / 100.0,
                    displayRange = 0.5..10.0,
                    decimals = 1,
                    unit = "x",
                    onCommit = { viewModel.applyPref(Effects.bass.gain, (it * 100).roundToInt().coerceIn(50, 1000)) },
                ),
        )
        LabeledSwitch(
            label = stringResource(R.string.label_bass_anti_pop),
            checked = antiPop,
            onCheckedChange = { viewModel.applyPref(Effects.bass.antiPop, it) },
        )
    }
}

@Composable
fun ViperBassMonoSection(
    state: EffectState,
    viewModel: MainViewModel,
) {
    val vals = state.bassMono
    val enabled = vals.enable
    val mode = vals.mode
    val frequency = vals.frequency
    val gain = vals.gain
    val antiPop = vals.antiPop

    val modeNames =
        listOf(
            stringResource(R.string.bass_mode_natural),
            stringResource(R.string.bass_mode_pure),
            stringResource(R.string.bass_mode_subwoofer),
        )

    EffectSection(
        title = stringResource(R.string.section_viper_bass_mono),
        enabled = enabled,
        onEnabledChange = viewModel::setBassMonoEnabled,
        descriptionRes = R.string.effect_desc_viper_bass_mono,
        icon = Icons.Default.GraphicEq,
    ) {
        LabeledDropdown(
            label = stringResource(R.string.label_mode),
            selectedValue = modeNames.getOrElse(mode) { modeNames[0] },
            options = modeNames,
            onOptionSelected = { index, _ -> viewModel.applyPref(Effects.bassMono.mode, index) },
        )
        if (mode != 2) {
            LabeledSlider(
                label = stringResource(R.string.label_frequency),
                value = frequency.toFloat(),
                onValueChange = { viewModel.applyPref(Effects.bassMono.frequency, it.roundToInt()) },
                valueRange = 0f..135f,
                steps = 134,
                valueLabel = "${frequency + 15}Hz",
                edit =
                    SliderEdit(
                        displayValue = (frequency + 15).toDouble(),
                        displayRange = 15.0..150.0,
                        decimals = 0,
                        unit = "Hz",
                        onCommit = { viewModel.applyPref(Effects.bassMono.frequency, (it - 15).roundToInt().coerceIn(0, 135)) },
                    ),
            )
        }
        LabeledSlider(
            label = stringResource(R.string.label_gain),
            value = gain.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.bassMono.gain, it.roundToInt()) },
            valueRange = 50f..1000f,
            valueLabel = "${"%.1f".format(gain / 100.0)}x",
            edit =
                SliderEdit(
                    displayValue = gain / 100.0,
                    displayRange = 0.5..10.0,
                    decimals = 1,
                    unit = "x",
                    onCommit = { viewModel.applyPref(Effects.bassMono.gain, (it * 100).roundToInt().coerceIn(50, 1000)) },
                ),
        )
        LabeledSwitch(
            label = stringResource(R.string.label_bass_anti_pop),
            checked = antiPop,
            onCheckedChange = { viewModel.applyPref(Effects.bassMono.antiPop, it) },
        )
    }
}

@Composable
fun ViperClaritySection(
    state: EffectState,
    viewModel: MainViewModel,
) {
    val vals = state.clarity
    val enabled = vals.enable
    val mode = vals.mode
    val gain = vals.gain

    val modeNames =
        listOf(
            stringResource(R.string.clarity_mode_natural),
            stringResource(R.string.clarity_mode_ozone),
            stringResource(R.string.clarity_mode_xhifi),
        )

    EffectSection(
        title = stringResource(R.string.section_viper_clarity),
        enabled = enabled,
        onEnabledChange = viewModel::setClarityEnabled,
        descriptionRes = R.string.effect_desc_viper_clarity,
        icon = Icons.Default.Hearing,
    ) {
        LabeledDropdown(
            label = stringResource(R.string.label_mode),
            selectedValue = modeNames.getOrElse(mode) { modeNames[0] },
            options = modeNames,
            onOptionSelected = { index, _ -> viewModel.applyPref(Effects.clarity.mode, index) },
        )
        LabeledSlider(
            label = stringResource(R.string.label_gain),
            value = gain.toFloat(),
            onValueChange = { viewModel.applyPref(Effects.clarity.gain, it.roundToInt()) },
            valueRange = 0f..450f,
            valueLabel = "${"%.1f".format(gain / 100.0)}x",
            edit =
                SliderEdit(
                    displayValue = gain / 100.0,
                    displayRange = 0.0..4.5,
                    decimals = 1,
                    unit = "x",
                    onCommit = { viewModel.applyPref(Effects.clarity.gain, (it * 100).roundToInt().coerceIn(0, 450)) },
                ),
        )
    }
}

@Composable
fun AuditoryProtectionSection(
    state: EffectState,
    viewModel: MainViewModel,
) {
    val vals = state.cure
    val enabled = vals.enable
    val crossfeedPreset = vals.crossfeedPreset

    val strengthNames =
        listOf(
            stringResource(R.string.label_mild),
            stringResource(R.string.label_medium),
            stringResource(R.string.label_strong),
        )

    EffectSection(
        title = stringResource(R.string.section_cure),
        enabled = enabled,
        onEnabledChange = viewModel::setCureEnabled,
        descriptionRes = R.string.effect_desc_cure,
        icon = Icons.Default.HealthAndSafety,
    ) {
        LabeledDropdown(
            label = stringResource(R.string.label_cure_strength),
            selectedValue = strengthNames.getOrElse(crossfeedPreset) { strengthNames[0] },
            options = strengthNames,
            onOptionSelected = { index, _ ->
                viewModel.applyPref(Effects.cure.crossfeedPreset, index)
            },
        )
    }
}

@Composable
fun AnalogXSection(
    state: EffectState,
    viewModel: MainViewModel,
) {
    val vals = state.analogX
    val enabled = vals.enable
    val mode = vals.mode

    val modeNames =
        listOf(
            stringResource(R.string.label_mild),
            stringResource(R.string.label_medium),
            stringResource(R.string.label_strong),
        )

    EffectSection(
        title = stringResource(R.string.section_analogx),
        enabled = enabled,
        onEnabledChange = viewModel::setAnalogXEnabled,
        descriptionRes = R.string.effect_desc_analogx,
        icon = Icons.Default.Memory,
    ) {
        LabeledDropdown(
            label = stringResource(R.string.label_mode),
            selectedValue = modeNames.getOrElse(mode) { modeNames[0] },
            options = modeNames,
            onOptionSelected = { index, _ -> viewModel.applyPref(Effects.analogX.mode, index) },
        )
    }
}

@Composable
fun SpeakerOptSection(
    state: EffectState,
    viewModel: MainViewModel,
) {
    EffectSection(
        title = stringResource(R.string.section_speaker_optimization),
        enabled = state.speakerCorrection.enable,
        onEnabledChange = viewModel::setSpeakerCorrectionEnabled,
        descriptionRes = R.string.effect_desc_speaker_correction,
        icon = Icons.Default.SpeakerPhone,
        toggleOnly = true,
    ) {}
}
