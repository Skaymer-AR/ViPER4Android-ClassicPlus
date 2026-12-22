package com.dxnd.viper4android.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dxnd.viper4android.data.repository.ViperRepository
import com.dxnd.viper4android.service.ViperService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootCompletedReceiver : BroadcastReceiver() {
    @Inject
    lateinit var repository: ViperRepository

    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val autoStart = repository.getBooleanPreference("auto_start", true).first()
                if (autoStart) ViperService.startService(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
