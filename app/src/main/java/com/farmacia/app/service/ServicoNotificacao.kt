package com.farmacia.app.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.time.LocalDateTime
import java.time.ZoneId

class ServicoNotificacao(private val context: Context? = null) {

    // + cancelarAlarmeAtual(idDose : int) : void (Passo 7 do SD04)
    fun cancelarAlarmeAtual(idDose: Int) {
        val ctx = context ?: return
        val alarmManager = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = criarPendingIntent(ctx, idDose)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    // + agendarNovoAlarme(idDose : int, novaDataHora : DateTime) : void (Passo 8 do SD04)
    fun agendarNovoAlarme(idDose: Int, novaDataHora: LocalDateTime) {
        val ctx = context ?: return
        val alarmManager = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerAtMillis = novaDataHora
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val pendingIntent = criarPendingIntent(ctx, idDose)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    private fun criarPendingIntent(ctx: Context, idDose: Int): PendingIntent {
        val intent = Intent("com.farmacia.app.ACTION_ALARME_DOSE").apply {
            setPackage(ctx.packageName)
            putExtra("idDose", idDose)
        }
        return PendingIntent.getBroadcast(
            ctx,
            idDose,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
