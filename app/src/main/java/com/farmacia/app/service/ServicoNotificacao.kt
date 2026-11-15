package com.farmacia.app.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.time.LocalDateTime
import java.time.ZoneId

class ServicoNotificacao(private val context: Context? = null) {

    fun cancelarAlarmeAtual(idDose: Int) {
        val ctx = context ?: return
        val alarmManager = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = criarPendingIntent(ctx, idDose, idLembrete = 0)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun agendarNovoAlarme(idDose: Int, novaDataHora: LocalDateTime, idLembrete: Int = 0) {
        val ctx = context ?: return
        val alarmManager = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerAtMillis = novaDataHora
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val pendingIntent = criarPendingIntent(ctx, idDose, idLembrete)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    private fun criarPendingIntent(ctx: Context, idDose: Int, idLembrete: Int): PendingIntent {
        val intent = Intent(ctx, NotificacaoReceiver::class.java).apply {
            action = NotificacaoReceiver.ACTION_ALARME_DOSE
            putExtra(NotificacaoReceiver.EXTRA_ID_DOSE, idDose)
            putExtra(NotificacaoReceiver.EXTRA_ID_LEMBRETE, idLembrete)
        }
        val requestCode = if (idDose > 0) idDose else (100000 + idLembrete)
        return PendingIntent.getBroadcast(
            ctx,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
