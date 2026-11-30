package com.farmacia.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.farmacia.app.control.ControleInicializacao
import com.farmacia.app.data.FarmaciaDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReceptorInicializacao : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val resultadoPendente = goAsync()
        val appContext = context.applicationContext
        FarmaciaDatabase.init(appContext)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                ControleInicializacao(appContext).restaurarAlarmes()
            } catch (erro: Exception) {
                Log.e(TAG, "Não foi possível restaurar os alarmes após a inicialização.", erro)
            } finally {
                resultadoPendente.finish()
            }
        }
    }

    private companion object {
        const val TAG = "ReceptorInicializacao"
    }
}
