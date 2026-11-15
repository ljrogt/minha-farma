package com.farmacia.app.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.farmacia.app.MainActivity
import com.farmacia.app.control.ControleNotificacao

data class DadosNotificacao(
    val idNotificacao: Int,
    val tipoEvento: String, // "DOSE", "ESTOQUE_BAIXO", "VALIDADE_PROXIMA"
    val titulo: String,
    val mensagem: String,
    val idDose: Int = 0,
    val idLembrete: Int = 0,
    val idRemedio: Int = 0
)

object AvisoNotificacao {
    const val CHANNEL_ID = "canal_minha_farma"
    private const val CHANNEL_NAME = "Lembretes e Alertas Minha Farma"

    // + exibirNotificacao() : void (Passo 6 do SD11)
    fun exibirNotificacao(context: Context, dados: DadosNotificacao) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        garantirCanal(manager)

        // Verifica permissão no Android 13+ (se negada, UC11 - A3 mantém os avisos visíveis dentro do app)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permitida = context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (!permitida) return
        }

        // Intent ao clicar na notificação (Passo 7: clicarNotificacao)
        val clickIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(NotificacaoReceiver.EXTRA_ACAO_CLIQUE, true)
            putExtra(NotificacaoReceiver.EXTRA_TIPO_EVENTO, dados.tipoEvento)
            putExtra(NotificacaoReceiver.EXTRA_ID_DOSE, dados.idDose)
            putExtra(NotificacaoReceiver.EXTRA_ID_REMEDIO, dados.idRemedio)
        }
        val clickPendingIntent = PendingIntent.getActivity(
            context,
            dados.idNotificacao,
            clickIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Intent ao descartar/dispensar a notificação (Passo 9: descartarNotificacao)
        val deleteIntent = Intent(context, NotificacaoReceiver::class.java).apply {
            action = NotificacaoReceiver.ACTION_DESCARTAR_NOTIFICACAO
            putExtra(NotificacaoReceiver.EXTRA_ID_DOSE, dados.idDose)
        }
        val deletePendingIntent = PendingIntent.getBroadcast(
            context,
            dados.idNotificacao + 50000,
            deleteIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(dados.titulo)
            .setContentText(dados.mensagem)
            .setStyle(Notification.BigTextStyle().bigText(dados.mensagem))
            .setContentIntent(clickPendingIntent)
            .setDeleteIntent(deletePendingIntent)
            .setAutoCancel(true)

        // Botões de ação rápida diretamente na notificação para doses (UC11 Passo 3 / RNF02)
        if (dados.tipoEvento == "DOSE" && dados.idDose > 0) {
            val tomarIntent = Intent(context, NotificacaoReceiver::class.java).apply {
                action = NotificacaoReceiver.ACTION_TOMAR_DOSE
                putExtra(NotificacaoReceiver.EXTRA_ID_DOSE, dados.idDose)
                putExtra(NotificacaoReceiver.EXTRA_ID_NOTIFICACAO, dados.idNotificacao)
            }
            val tomarPending = PendingIntent.getBroadcast(
                context,
                dados.idDose + 10000,
                tomarIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val adiarIntent = Intent(context, NotificacaoReceiver::class.java).apply {
                action = NotificacaoReceiver.ACTION_ADIAR_DOSE
                putExtra(NotificacaoReceiver.EXTRA_ID_DOSE, dados.idDose)
                putExtra(NotificacaoReceiver.EXTRA_ID_NOTIFICACAO, dados.idNotificacao)
            }
            val adiarPending = PendingIntent.getBroadcast(
                context,
                dados.idDose + 20000,
                adiarIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            builder.addAction(
                Notification.Action.Builder(null, "Tomar", tomarPending).build()
            )
            builder.addAction(
                Notification.Action.Builder(null, "Adiar 15m", adiarPending).build()
            )
        }

        manager.notify(dados.idNotificacao, builder.build())
    }

    // + clicarNotificacao() : void (Passo 7 do SD11)
    fun clicarNotificacao(
        controle: ControleNotificacao,
        tipoEvento: String,
        idDose: Int,
        idRemedio: Int
    ) {
        controle.encaminharParaAcao(tipoEvento, idDose, idRemedio)
    }

    // + descartarNotificacao() : void (Passo 9 do SD11 / UC11 - A4)
    fun descartarNotificacao(idDose: Int) {
        // A dose permanece com status "PENDENTE" na tabela doses para registro no histórico
    }

    private fun garantirCanal(manager: NotificationManager) {
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            val canal = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alertas de horários de doses, estoque baixo e validade de medicamentos."
            }
            manager.createNotificationChannel(canal)
        }
    }
}
