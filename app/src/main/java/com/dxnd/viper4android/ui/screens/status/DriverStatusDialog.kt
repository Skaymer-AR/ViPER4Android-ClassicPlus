package com.dxnd.viper4android.ui.screens.status

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dxnd.viper4android.R
import com.dxnd.viper4android.ui.screens.main.DriverStatus

@Composable
fun DriverStatusDialog(
    driverStatus: DriverStatus,
    onDismiss: () -> Unit,
    onOpenDriverRepository: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (driverStatus.installed) R.string.menu_driver_status else R.string.driver_not_found,
                ),
            )
        },
        text = {
            if (!driverStatus.installed) {
                Text(
                    text = stringResource(R.string.driver_not_found_help),
                    style = MaterialTheme.typography.bodyLarge,
                )
            } else {
                Column {
                    StatusRow(
                        label = stringResource(R.string.driver_version_code),
                        value = driverStatus.versionCode.toString(),
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    StatusRow(
                        label = stringResource(R.string.driver_version_name),
                        value =
                            when (driverStatus.versionName) {
                                "Driver Active" -> stringResource(R.string.driver_active_no_version)
                                else -> driverStatus.versionName
                            },
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    StatusRow(
                        label = stringResource(R.string.driver_architecture),
                        value = driverStatus.architecture,
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    StatusRow(
                        label = stringResource(R.string.driver_streaming),
                        value =
                            if (driverStatus.streaming) {
                                stringResource(R.string.status_active)
                            } else {
                                stringResource(R.string.status_inactive)
                            },
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    StatusRow(
                        label = stringResource(R.string.driver_sampling_rate),
                        value =
                            if (driverStatus.samplingRate > 0) {
                                "${driverStatus.samplingRate} Hz"
                            } else {
                                stringResource(R.string.status_unknown)
                            },
                    )
                    if (driverStatus.halMode.isNotEmpty()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        StatusRow(
                            label = stringResource(R.string.settings_hal_mode),
                            value =
                                if (driverStatus.halMode == "A") {
                                    stringResource(R.string.settings_hal_mode_aidl)
                                } else {
                                    stringResource(R.string.settings_hal_mode_hidl)
                                },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (driverStatus.installed) {
                        onDismiss()
                    } else {
                        onOpenDriverRepository()
                        onDismiss()
                    }
                },
            ) {
                Text(
                    stringResource(
                        if (driverStatus.installed) R.string.action_close else R.string.driver_github,
                    ),
                )
            }
        },
    )
}

@Composable
private fun StatusRow(
    label: String,
    value: String,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
