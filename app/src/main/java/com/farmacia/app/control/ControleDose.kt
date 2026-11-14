package com.farmacia.app.control

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.farmacia.app.data.FarmaciaDatabase
import com.farmacia.app.model.Dose
import com.farmacia.app.model.Remedio
import com.farmacia.app.service.ServicoNotificacao
import java.time.LocalDateTime

class ControleDose(
    private val servicoNotificacao: ServicoNotificacao = ServicoNotificacao()
) {
    var dosesPendentes by mutableStateOf<List<Dose>>(emptyList())
        private set

    var historicoDoses by mutableStateOf<List<Dose>>(emptyList())
        private set

    var remediosDisponiveis by mutableStateOf<List<Remedio>>(emptyList())
        private set

    var mensagemAtual by mutableStateOf<String?>(null)
        private set

    var remedioSemEstoqueId by mutableStateOf<Int?>(null)
        private set

    var remedioSemEstoqueNome by mutableStateOf<String>("")
        private set

    suspend fun carregarDados() {
        val db = FarmaciaDatabase.instance()
        val todas = db.doseDao().listarTodas()
        historicoDoses = todas
        dosesPendentes = todas
            .filter { it.status == "PENDENTE" || it.status == "ADIADA" }
            .sortedBy { it.dataHoraPrevista }
        remediosDisponiveis = db.remedioDao().listarTodos()
    }

    suspend fun agendarDoseParaRemedio(remedio: Remedio, minutosAPartirDeAgora: Long = 0) {
        val volumeMl = remedio.calcularVolumeLiquidoMl()
        val descDose = if (volumeMl != null) {
            "${Remedio.formatarDecimal(volumeMl)} ml (${Remedio.formatarDecimal(remedio.dosagem)}mg)"
        } else {
            "1 unidade (${Remedio.formatarDecimal(remedio.dosagem)}mg)"
        }

        val dataPrevista = LocalDateTime.now().plusMinutes(minutosAPartirDeAgora)
        val novaDose = Dose(
            remedioId = remedio.id,
            remedioNomeSnapshot = remedio.nome,
            descricaoDoseSnapshot = descDose,
            dataHoraPrevista = dataPrevista.toString(),
            status = "PENDENTE",
            qtdAdiamentos = 0
        )

        if (novaDose.registrar()) {
            carregarDados()
            mensagemAtual = "Dose de '${remedio.nome}' adicionada à agenda."
        }
    }

    // + processarTomadaDose(idDose : int) : boolean (Passo 2 ao 5 do SD03)
    suspend fun processarTomadaDose(idDose: Int): Boolean {
        val db = FarmaciaDatabase.instance()
        val dose = db.doseDao().buscarPorId(idDose) ?: return false
        val remedio = dose.remedioId?.let { Remedio.gerenciar(it) }

        if (remedio == null) {
            dose.alterarStatus("TOMADA")
            servicoNotificacao.cancelarAlarmeAtual(idDose)
            carregarDados()
            mensagemAtual = "Dose registrada no histórico."
            return true
        }

        val quantidadeAbater = remedio.calcularVolumeLiquidoMl() ?: 1.0

        // UC03 - Fluxo Alternativo A1 / RN04: Estoque nulo ou insuficiente
        if (remedio.estoqueZerado() || remedio.qtdEstoque < quantidadeAbater) {
            remedioSemEstoqueId = remedio.id
            remedioSemEstoqueNome = remedio.nome
            return false
        }

        // Passo 3 do SD03: reduzirEstoque() na Entidade E - REMÉDIO
        val baixou = remedio.reduzirEstoque(quantidadeAbater)
        if (!baixou) {
            mensagemAtual = "Não foi possível dar baixa no estoque."
            return false
        }

        // Passo 4 do SD03: alterarStatus(novoStatus) na Entidade E - DOSE
        dose.alterarStatus("TOMADA")
        servicoNotificacao.cancelarAlarmeAtual(idDose)

        // Agenda a próxima dose automaticamente conforme a frequência do remédio
        if (remedio.frequenciaHoras > 0) {
            val proximaData = LocalDateTime.now().plusHours(remedio.frequenciaHoras.toLong())
            Dose(
                remedioId = remedio.id,
                remedioNomeSnapshot = remedio.nome,
                descricaoDoseSnapshot = dose.descricaoDoseSnapshot,
                dataHoraPrevista = proximaData.toString(),
                status = "PENDENTE",
                qtdAdiamentos = 0
            ).registrar()
        }

        carregarDados()

        // Passo 5 do SD03: preparar mensagem para exibirMensagem(mensagem) na Fronteira
        mensagemAtual = if (remedio.estoqueBaixo()) {
            "Dose tomada! Atenção: estoque de '${remedio.nome}' atingiu o mínimo (recomprar)."
        } else {
            "Dose de '${remedio.nome}' confirmada e estoque atualizado!"
        }
        return true
    }

    // + calcularNovoHorario(dataHoraOriginal : DateTime, minutos : int) : DateTime (Passo 6 do SD04)
    fun calcularNovoHorario(dataHoraOriginal: LocalDateTime, minutos: Int): LocalDateTime {
        val agora = LocalDateTime.now()
        val baseCalculo = if (dataHoraOriginal.isBefore(agora)) agora else dataHoraOriginal
        return baseCalculo.plusMinutes(minutos.toLong())
    }

    // + adiarDose(idDose : int, minutos : int) : boolean (Passos 5 a 9 do SD04)
    suspend fun adiarDose(idDose: Int, minutos: Int): Boolean {
        val db = FarmaciaDatabase.instance()
        val dose = db.doseDao().buscarPorId(idDose) ?: return false

        // RN06: Limite máximo de 3 adiamentos por dose
        if (dose.qtdAdiamentos >= 3) {
            mensagemAtual = "Limite de 3 adiamentos atingido (RN06). Por favor, tome a dose."
            return false
        }

        val dataOriginal = try {
            LocalDateTime.parse(dose.dataHoraPrevista)
        } catch (e: Exception) {
            LocalDateTime.now()
        }

        // Passo 6 do SD04: calcularNovoHorario(dataHoraOriginal, minutos)
        val novaDataHora = calcularNovoHorario(dataOriginal, minutos)

        // Passo 7 do SD04: cancelarAlarmeAtual(idDose)
        servicoNotificacao.cancelarAlarmeAtual(idDose)

        // Passo 8 do SD04: agendarNovoAlarme(idDose, novaDataHora)
        servicoNotificacao.agendarNovoAlarme(idDose, novaDataHora)

        // Passo 9 do SD04: atualizarDataHora(novaDataHora) na Entidade E - DOSE
        dose.qtdAdiamentos += 1
        dose.atualizarDataHora(novaDataHora)
        dose.alterarStatus("ADIADA")

        carregarDados()
        mensagemAtual = "Dose adiada em $minutos min (${dose.qtdAdiamentos}/3 adiamentos)."
        return true
    }

    fun fecharDialogoSemEstoque() {
        remedioSemEstoqueId = null
        remedioSemEstoqueNome = ""
    }

    fun consumirMensagem() {
        mensagemAtual = null
    }
}
