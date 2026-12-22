package com.dxnd.viper4android.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dxnd.viper4android.R
import java.util.Locale
import kotlin.math.roundToInt

private const val MAX_NATIVE_SLIDER_STEPS = 100

data class SliderEdit(
    val displayValue: Double,
    val displayRange: ClosedFloatingPointRange<Double>,
    val decimals: Int,
    val onCommit: (Double) -> Unit,
    val unit: String = "",
)

@Composable
fun LabeledSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    enabled: Boolean = true,
    valueLabel: String? = null,
    edit: SliderEdit? = null,
) {
    var showEditDialog by remember { mutableStateOf(false) }
    val canEdit = enabled && edit != null

    Column(modifier = modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Normal,
            color = if (enabled) Color(0xFFF2F2F2) else Color(0xFF737373),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = valueLabel ?: value.roundToInt().toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = if (enabled) Color(0xFFBDBDBD) else Color(0xFF686868),
            modifier = if (canEdit) Modifier.clickable { showEditDialog = true } else Modifier,
        )
        Spacer(modifier = Modifier.height(4.dp))
        ThinTrackSlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
        )
    }

    if (showEditDialog && edit != null) {
        NumberInputDialog(
            label = label,
            edit = edit,
            onDismiss = { showEditDialog = false },
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ThinTrackSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    enabled: Boolean = true,
) {
    val useNativeSteps = steps in 0..MAX_NATIVE_SLIDER_STEPS
    val interactionSource = remember { MutableInteractionSource() }
    val activeColor = if (enabled) Color(0xFF00D982) else Color(0xFF686868)
    val inactiveColor = if (enabled) Color(0xFF4B4B4B) else Color(0xFF383838)
    val sliderColors =
        SliderDefaults.colors(
            thumbColor = Color.Transparent,
            activeTrackColor = Color.Transparent,
            inactiveTrackColor = Color.Transparent,
            activeTickColor = Color.Transparent,
            inactiveTickColor = Color.Transparent,
            disabledThumbColor = Color.Transparent,
            disabledActiveTrackColor = Color.Transparent,
            disabledInactiveTrackColor = Color.Transparent,
            disabledActiveTickColor = Color.Transparent,
            disabledInactiveTickColor = Color.Transparent,
        )

    Slider(
        value = value,
        onValueChange = { proposedValue ->
            if (useNativeSteps) {
                onValueChange(proposedValue)
            } else {
                val intervalCount = steps + 1
                val intervalSize = (valueRange.endInclusive - valueRange.start) / intervalCount
                if (intervalSize > 0f) {
                    val stepIndex = ((proposedValue - valueRange.start) / intervalSize).roundToInt()
                    val quantizedValue =
                        (valueRange.start + (stepIndex * intervalSize))
                            .coerceIn(valueRange.start, valueRange.endInclusive)
                    if (quantizedValue != value) onValueChange(quantizedValue)
                }
            }
        },
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
        enabled = enabled,
        valueRange = valueRange,
        steps = if (useNativeSteps) steps else 0,
        interactionSource = interactionSource,
        colors = sliderColors,
        thumb = { _: SliderState ->
            Box(
                modifier = Modifier.size(12.dp).background(activeColor, CircleShape),
            )
        },
        track = { state ->
            Canvas(modifier = Modifier.fillMaxWidth().height(2.dp)) {
                val fraction =
                    if (valueRange.endInclusive == valueRange.start) {
                        0f
                    } else {
                        ((state.value - valueRange.start) / (valueRange.endInclusive - valueRange.start))
                            .coerceIn(0f, 1f)
                    }
                val activeEnd = size.width * fraction
                val centerY = size.height / 2f
                val start = Offset(0f, centerY)
                val end = Offset(size.width, centerY)
                val trackWidth = 2.dp.toPx()
                drawLine(inactiveColor, start, end, trackWidth, StrokeCap.Round)
                drawLine(activeColor, start, Offset(activeEnd, centerY), trackWidth, StrokeCap.Round)
            }
        },
    )
}

@Composable
fun NumberInputDialog(
    label: String,
    edit: SliderEdit,
    onDismiss: () -> Unit,
) {
    val min = edit.displayRange.start
    val max = edit.displayRange.endInclusive

    fun fmt(v: Double): String =
        if (edit.decimals <= 0) {
            v.roundToInt().toString()
        } else {
            String.format(Locale.US, "%.${edit.decimals}f", v)
        }

    var text by remember { mutableStateOf(fmt(edit.displayValue)) }
    val parsed = text.trim().toDoubleOrNull()
    val isValid = parsed != null

    val rangeHint =
        if (edit.unit.isNotEmpty()) {
            stringResource(
                R.string.dialog_value_range_unit,
                fmt(min),
                fmt(max),
                edit.unit,
            )
        } else {
            stringResource(R.string.dialog_value_range, fmt(min), fmt(max))
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(label) },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    isError = !isValid,
                    suffix = if (edit.unit.isNotEmpty()) ({ Text(edit.unit) }) else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    supportingText = { Text(rangeHint) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val clamped = parsed!!.coerceIn(min, max)
                    edit.onCommit(clamped)
                    onDismiss()
                },
                enabled = isValid,
            ) { Text(stringResource(R.string.action_ok)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
