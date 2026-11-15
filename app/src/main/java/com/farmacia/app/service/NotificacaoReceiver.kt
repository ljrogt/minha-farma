package com.farmacia.app.service

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.farmacia.app.control.ControleDose
import com.farmacia.app.control.ControleNotificacao
import com.farmacia.app.data.FarmaciaDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificacaoReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_ALARME_DOSE = "com.farmacia.app.ACTION_ALARME_DOSE"
        const val ACTION_TOMAR_DOSE = "com.farmacia.app.ACTION_TOMAR_DOSE"
        const val ACTION_ADIAR_DOSE = "com.farmacia.app.ACTION_ADIAR_DOSE"
        const val ACTION_DESCARTAR_NOTIFICACAO = "com.farmacia.app.ACTION_DESCARTAR_NOTIFICACAO"

        const val EXTRA_ACAO_CLIQUE = "extra_acao_clique"
        const val EXTRA_TIPO_EVENTO = "extra_tipo_evento"
        const val EXTRA_ID_DOSE = "extra_id_dose"
        const val EXTRA_ID_LEMBRETE = "extra_id_lembrete"
        const val EXTRA_ID_NOTIFICACAO = "extra_id_notificacao"
        const val EXTRA_ID_REMEDIO = "extra_id_remedio"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        FarmaciaDatabase.init(appContext)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_ALARME_DOSE -> {
                        val idDose = intent.getIntExtra(EXTRA_ID_DOSE, 0)
                        val idLembrete = intent.getIntExtra(EXTRA_ID_LEMBRETE, 0)
                        val controle = ControleNotificacao(appContext)
                        val dados = controle.buscarDadosMensagem(idLembrete = idLembrete, idDose = idDose)
                        if (dados != null) {
                            AvisoNotificacao.exibirNotificacao(appContext, dados)
                        } else {
                            controle.verificarAlertasDiarios(dispararNoSistema = true)
                        }
                    }

                    ACTION_TOMAR_DOSE -> {
                        val idDose = intent.getIntExtra(EXTRA_ID_DOSE, 0)
                        val idNotif = intent.getIntExtra(EXTRA_ID_NOTIFICACAO, 1000 + idDose)
                        cancelarNotificacaoBarra(appContext, idNotif)

                        val controleDose = ControleDose(ServicoNotificacao(appContext))
                        val sucesso = controleDose.processarTomadaDose(idDose)
                        if (!sucesso && controleDose.remedioSemEstoqueId != null) {
                            AvisoNotificacao.exibirNotificacao(
                                appContext,
                                DadosNotificacao(
                                    idNotificacao = 8000 + idDose,
                                    tipoEvento = "ESTOQUE_BAIXO",
                                    titulo = "Estoque Insuficiente (RN04)",
                                    mensagem = "Não foi possível dar baixa em '${controleDose.remedioSemEstoqueNome}'. Toque para atualizar o estoque.",
                                    idRemedio = controleDose.remedioSemEstoqueId ?: 0
                                )
                            )
                        }
                    }

                    ACTION_ADIAR_DOSE -> {
                        val idDose = intent.getIntExtra(EXTRA_ID_DOSE, 0)
                        val idNotif = intent.getIntExtra(EXTRA_ID_NOTIFICACAO, 1000 + idDose)
                        cancelarNotificacaoBarra(appContext, idNotif)

                        val controleDose = ControleDose(ServicoNotificacao(appContext))
                        val adiada = controleDose.adiarDose(idDose, minutos = 15)
                        if (!adiada) {
                            AvisoNotificacao.exibirNotificacao(
                                appContext,
                                DadosNotificacao(
                                    idNotificacao = 8500 + idDose,
                                    tipoEvento = "DOSE",
                                    titulo = "Limite de Adiamentos Atingido (RN06)",
                                    mensagem = controleDose.mensagemAtual ?: "Esta dose já foi adiada 3 vezes. Tome a dose.",
                                    idDose = idDose
                                )
                            )
                        }
                    }

                    ACTION_DESCARTAR_NOTIFICACAO -> {
                        val idDose = intent.getIntExtra(EXTRA_ID_DOSE, 0)
                        AvisoNotificacao.descartarNotificacao(idDose)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun cancelarNotificacaoBarra(context: Context, idNotificacao: Int) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.cancel(idNotificacao)
    }
}
