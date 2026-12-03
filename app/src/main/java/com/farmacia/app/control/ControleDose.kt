package com.farmacia.app.control

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.farmacia.app.data.FarmaciaDatabase
import com.farmacia.app.model.Dose
import com.farmacia.app.model.Remedio
import com.farmacia.app.service.ServicoNotificacao
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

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

        val idNovaDose = novaDose.registrarComId()
        if (idNovaDose > 0) {
            servicoNotificacao.agendarNovoAlarme(idDose = idNovaDose, novaDataHora = dataPrevista)
            carregarDados()
            mensagemAtual = "Dose de '${remedio.nome}' adicionada à agenda."
        }
    }

    // + processarTomadaDose(idDose : int) : boolean (SD03)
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

        if (remedio.estoqueZerado() || remedio.qtdEstoque < quantidadeAbater) {
            remedioSemEstoqueId = remedio.id
            remedioSemEstoqueNome = remedio.nome
            return false
        }

        val baixou = remedio.reduzirEstoque(quantidadeAbater)
        if (!baixou) {
            mensagemAtual = "Não foi possível dar baixa no estoque."
            return false
        }

        dose.alterarStatus("TOMADA")
        servicoNotificacao.cancelarAlarmeAtual(idDose)

        val lembretesAtivos = db.lembreteDao()
            .listarPorRemedio(remedio.id)
            .filter { it.status }

        if (lembretesAtivos.isNotEmpty()) {
            val dataPrevistaAtual = runCatching { LocalDateTime.parse(dose.dataHoraPrevista) }
                .getOrElse { LocalDateTime.now() }
            val referencia = maxOf(LocalDateTime.now(), dataPrevistaAtual).plusMinutes(1)

            val dosesAbertas = db.doseDao()
                .listarPendentesPorRemedio(remedio.id)
                .mapNotNull { runCatching { LocalDateTime.parse(it.dataHoraPrevista) }.getOrNull() }
                .map { it.withSecond(0).withNano(0) }

            val proximoAgendamento = lembretesAtivos
                .mapNotNull { lembrete ->
                    ControleLembrete.calcularProximaOcorrencia(lembrete, referencia)
                        ?.let { proximaDataHora -> lembrete to proximaDataHora }
                }
                .filter { (_, candidata) ->
                    val normalizada = candidata.withSecond(0).withNano(0)
                    dosesAbertas.none { it == normalizada }
                }
                .minByOrNull { it.second }

            if (proximoAgendamento != null) {
                val (lembreteEscolhido, proximaData) = proximoAgendamento
                val idProximaDose = Dose(
                    remedioId = remedio.id,
                    remedioNomeSnapshot = remedio.nome,
                    descricaoDoseSnapshot = dose.descricaoDoseSnapshot,
                    dataHoraPrevista = proximaData.toString(),
                    status = "PENDENTE",
                    qtdAdiamentos = 0
                ).registrarComId()

                if (idProximaDose > 0) {
                    servicoNotificacao.agendarNovoAlarme(
                        idDose = idProximaDose,
                        novaDataHora = proximaData,
                        idLembrete = lembreteEscolhido.id
                    )
                }
            }
        } else if (remedio.frequenciaHoras > 0) {
            val proximaData = LocalDateTime.now().plusHours(remedio.frequenciaHoras.toLong())
            val idProximaDose = Dose(
                remedioId = remedio.id,
                remedioNomeSnapshot = remedio.nome,
                descricaoDoseSnapshot = dose.descricaoDoseSnapshot,
                dataHoraPrevista = proximaData.toString(),
                status = "PENDENTE",
                qtdAdiamentos = 0
            ).registrarComId()

            if (idProximaDose > 0) {
                servicoNotificacao.agendarNovoAlarme(idDose = idProximaDose, novaDataHora = proximaData)
            }
        }

        carregarDados()

        mensagemAtual = if (remedio.estoqueBaixo()) {
            "Dose tomada! Atenção: estoque de '${remedio.nome}' atingiu o mínimo (recomprar)."
        } else {
            "Dose de '${remedio.nome}' confirmada e estoque atualizado!"
        }
        return true
    }

    // + calcularNovoHorario(dataHoraOriginal : DateTime, minutos : int) : DateTime (SD04)
    fun calcularNovoHorario(dataHoraOriginal: LocalDateTime, minutos: Int): LocalDateTime {
        val agora = LocalDateTime.now()
        val baseCalculo = if (dataHoraOriginal.isBefore(agora)) agora else dataHoraOriginal
        return baseCalculo.plusMinutes(minutos.toLong())
    }

    // + adiarDose(idDose : int, minutos : int) : boolean (SD04)
    suspend fun adiarDose(idDose: Int, minutos: Int): Boolean {
        val db = FarmaciaDatabase.instance()
        val dose = db.doseDao().buscarPorId(idDose) ?: return false

        if (dose.qtdAdiamentos >= 3) {
            mensagemAtual = "Limite de 3 adiamentos atingido. Por favor, tome a dose."
            return false
        }

        val dataOriginal = try {
            LocalDateTime.parse(dose.dataHoraPrevista)
        } catch (e: Exception) {
            LocalDateTime.now()
        }

        val novaDataHora = calcularNovoHorario(dataOriginal, minutos)

        servicoNotificacao.cancelarAlarmeAtual(idDose)
        servicoNotificacao.agendarNovoAlarme(idDose, novaDataHora)

        dose.qtdAdiamentos += 1
        dose.atualizarDataHora(novaDataHora)
        dose.alterarStatus("ADIADA")

        carregarDados()
        mensagemAtual = "Dose adiada em $minutos min (${dose.qtdAdiamentos}/3 adiamentos)."
        return true
    }

    // Modificar Dose (data/hora prevista, quantidade/descrição e status)
    suspend fun alterarDose(
        idDose: Int,
        novaDataTexto: String,
        novaHoraTexto: String,
        novaDescricao: String,
        novoStatus: String
    ): Boolean {
        val db = FarmaciaDatabase.instance()
        val dose = db.doseDao().buscarPorId(idDose) ?: return false

        if (novaDescricao.isBlank()) {
            mensagemAtual = "Informe a quantidade ou descrição da dose."
            return false
        }

        val novaDataHora = try {
            val data = LocalDate.parse(novaDataTexto.trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            val hora = LocalTime.parse(novaHoraTexto.trim(), DateTimeFormatter.ofPattern("HH:mm"))
            LocalDateTime.of(data, hora)
        } catch (e: Exception) {
            mensagemAtual = "Data ou horário inválido. Use DD/MM/AAAA e HH:mm."
            return false
        }

        dose.descricaoDoseSnapshot = novaDescricao.trim()
        dose.dataHoraPrevista = novaDataHora.toString()
        dose.status = novoStatus

        if (novoStatus == "TOMADA") {
            if (dose.dataHoraTomada == null) {
                dose.dataHoraTomada = LocalDateTime.now().toString()
            }
        } else {
            dose.dataHoraTomada = null
        }

        val salvo = dose.alterar()
        return if (salvo) {
            servicoNotificacao.cancelarAlarmeAtual(idDose)
            if (novoStatus == "PENDENTE" || novoStatus == "ADIADA") {
                servicoNotificacao.agendarNovoAlarme(idDose, novaDataHora)
            }
            carregarDados()
            mensagemAtual = "Dose atualizada com sucesso!"
            true
        } else {
            mensagemAtual = "Erro ao atualizar a dose."
            false
        }
    }

    // Excluir Dose (remove do banco e cancela o alarme vinculado)
    suspend fun excluirDose(idDose: Int): Boolean {
        val db = FarmaciaDatabase.instance()
        val dose = db.doseDao().buscarPorId(idDose) ?: return false

        servicoNotificacao.cancelarAlarmeAtual(idDose)
        val removida = dose.deletar()
        return if (removida) {
            carregarDados()
            mensagemAtual = "Dose de '${dose.remedioNomeSnapshot}' excluída."
            true
        } else {
            mensagemAtual = "Erro ao excluir a dose."
            false
        }
    }

    fun fecharDialogoSemEstoque() {
        remedioSemEstoqueId = null
        remedioSemEstoqueNome = ""
    }

    fun consumirMensagem() {
        mensagemAtual = null
    }
}
