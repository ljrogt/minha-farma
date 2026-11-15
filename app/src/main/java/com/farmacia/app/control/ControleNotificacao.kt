package com.farmacia.app.control

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.farmacia.app.data.FarmaciaDatabase
import com.farmacia.app.model.Lembrete
import com.farmacia.app.model.Remedio
import com.farmacia.app.service.AvisoNotificacao
import com.farmacia.app.service.DadosNotificacao
import java.time.LocalDateTime

data class AcaoPendenteNotificacao(
    val tipoEvento: String,
    val idDose: Int,
    val idRemedio: Int
)

class ControleNotificacao(private val context: Context? = null) {

    // Avisos visíveis dentro do app (UC11 - Fluxo Alternativo A3 caso notificações estejam desabilitadas)
    var avisosInternos by mutableStateOf<List<DadosNotificacao>>(emptyList())
        private set

    // Evento disparado quando o utilizador clica na notificação (Passo 8 do SD11)
    var acaoEncaminhada by mutableStateOf<AcaoPendenteNotificacao?>(null)
        private set

    // + verificarAlertasDiarios() : void (Passo 1 do SD11)
    suspend fun verificarAlertasDiarios(dispararNoSistema: Boolean = false) {
        val db = FarmaciaDatabase.instance()
        val remedios = db.remedioDao().listarTodos()
        val dosesPendentes = db.doseDao().listarTodas()
            .filter { it.status == "PENDENTE" || it.status == "ADIADA" }

        val listaAlertas = mutableListOf<DadosNotificacao>()
        val agora = LocalDateTime.now()

        // Verifica doses vencidas/pendentes para hoje
        for (dose in dosesPendentes) {
            val prevista = try {
                LocalDateTime.parse(dose.dataHoraPrevista)
            } catch (e: Exception) {
                null
            }
            if (prevista != null && !prevista.isAfter(agora.plusMinutes(5))) {
                val dados = DadosNotificacao(
                    idNotificacao = 1000 + dose.id,
                    tipoEvento = "DOSE",
                    titulo = "Hora do Medicamento: ${dose.remedioNomeSnapshot}",
                    mensagem = "Tomar ${dose.descricaoDoseSnapshot} (previsto para ${dose.dataHoraPrevistaFormatada()}).",
                    idDose = dose.id,
                    idRemedio = dose.remedioId ?: 0
                )
                listaAlertas.add(dados)
            }
        }

        // Passos 4 e 5 do SD11: estoqueBaixo() e validadeProxima(dataAtual)
        for (remedio in remedios) {
            if (remedio.estoqueBaixo()) {
                val unidade = if (remedio.ehLiquido) "ml" else "un."
                listaAlertas.add(
                    DadosNotificacao(
                        idNotificacao = 2000 + remedio.id,
                        tipoEvento = "ESTOQUE_BAIXO",
                        titulo = "Estoque Baixo: ${remedio.nome}",
                        mensagem = "Restam ${Remedio.formatarDecimal(remedio.qtdEstoque)} $unidade. Toque para atualizar o estoque.",
                        idRemedio = remedio.id
                    )
                )
            }

            if (remedio.validadeProxima(agora)) {
                listaAlertas.add(
                    DadosNotificacao(
                        idNotificacao = 3000 + remedio.id,
                        tipoEvento = "VALIDADE_PROXIMA",
                        titulo = "Validade Próxima: ${remedio.nome}",
                        mensagem = "O lote ${remedio.lote} vence em ${remedio.validadeFormatada()}.",
                        idRemedio = remedio.id
                    )
                )
            }
        }

        avisosInternos = listaAlertas

        if (dispararNoSistema && context != null) {
            // Passo 6 do SD11: exibirNotificacao() na Fronteira F - AVISO_NOTIFICAÇÃO
            listaAlertas.forEach { AvisoNotificacao.exibirNotificacao(context, it) }
        }
    }

    // + buscarDadosMensagem() : void (Passos 2 e 3 do SD11)
    suspend fun buscarDadosMensagem(idLembrete: Int = 0, idDose: Int = 0): DadosNotificacao? {
        val db = FarmaciaDatabase.instance()

        // Passo 3 do SD11: consultar(idLembrete) na Entidade E - LEMBRETE
        val lembrete = if (idLembrete > 0) Lembrete.consultar(idLembrete) else null

        if (idDose > 0) {
            val dose = db.doseDao().buscarPorId(idDose) ?: return null
            val textoComplementar = lembrete?.mensagem ?: "Tomar ${dose.descricaoDoseSnapshot}."
            return DadosNotificacao(
                idNotificacao = 1000 + dose.id,
                tipoEvento = "DOSE",
                titulo = "Hora de tomar ${dose.remedioNomeSnapshot}",
                mensagem = textoComplementar,
                idDose = dose.id,
                idLembrete = lembrete?.id ?: 0,
                idRemedio = dose.remedioId ?: 0
            )
        }

        if (lembrete != null) {
            val remedio = Remedio.gerenciar(lembrete.remedioId)
            return DadosNotificacao(
                idNotificacao = 4000 + lembrete.id,
                tipoEvento = "DOSE",
                titulo = "Lembrete (${lembrete.horario}): ${remedio?.nome ?: "Medicamento"}",
                mensagem = lembrete.mensagem,
                idLembrete = lembrete.id,
                idRemedio = lembrete.remedioId
            )
        }

        return null
    }

    // Dispara uma notificação imediata para teste no aparelho
    suspend fun dispararNotificacaoTeste() {
        val ctx = context ?: return
        val db = FarmaciaDatabase.instance()
        val primeiraDose = db.doseDao().listarTodas()
            .firstOrNull { it.status == "PENDENTE" || it.status == "ADIADA" }

        val dados = if (primeiraDose != null) {
            buscarDadosMensagem(idDose = primeiraDose.id)
        } else {
            val primeiroRemedio = db.remedioDao().listarTodos().firstOrNull()
            DadosNotificacao(
                idNotificacao = 9999,
                tipoEvento = if (primeiroRemedio != null) "ESTOQUE_BAIXO" else "DOSE",
                titulo = "Minha Farma • Teste de Alerta",
                mensagem = if (primeiroRemedio != null) {
                    "Verifique o estoque de ${primeiroRemedio.nome} (${primeiroRemedio.validadeFormatada()})."
                } else {
                    "Notificações ativas! Cadastre um remédio e uma dose para testar as ações rápidas."
                },
                idRemedio = primeiroRemedio?.id ?: 0
            )
        }

        if (dados != null) {
            AvisoNotificacao.exibirNotificacao(ctx, dados)
        }
    }

    // + encaminharParaAcao() : void (Passo 8 do SD11)
    fun encaminharParaAcao(tipoEvento: String, idDose: Int, idRemedio: Int) {
        acaoEncaminhada = AcaoPendenteNotificacao(tipoEvento, idDose, idRemedio)
    }

    fun consumirAcaoEncaminhada() {
        acaoEncaminhada = null
    }

    fun dispensarAvisoInterno(idNotificacao: Int) {
        avisosInternos = avisosInternos.filterNot { it.idNotificacao == idNotificacao }
    }
}
