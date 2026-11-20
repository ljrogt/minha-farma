package com.farmacia.app.control

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.farmacia.app.data.FarmaciaDatabase
import com.farmacia.app.model.Dose
import com.farmacia.app.model.Lembrete
import com.farmacia.app.model.Remedio
import com.farmacia.app.service.ServicoNotificacao
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class ControleLembrete(
    private val servicoNotificacao: ServicoNotificacao = ServicoNotificacao()
) {
    var listaLembretes by mutableStateOf<List<Lembrete>>(emptyList())
        private set

    var remediosDisponiveis by mutableStateOf<List<Remedio>>(emptyList())
        private set

    // Filtro ativo do SD09 (null = exibe todos; Int = filtra por idRemedio)
    var filtroRemedioId by mutableStateOf<Int?>(null)
        private set

    var exibindoFormulario by mutableStateOf(false)
        private set

    var lembreteEmEdicao by mutableStateOf<Lembrete?>(null)
        private set

    // Estado preparado por irParaDelecao() antes da confirmação do usuário (Passos 1 a 3 do SD10)
    var idsParaDelecao by mutableStateOf<List<Int>>(emptyList())
        private set

    var avisoDosePendenteNaDelecao by mutableStateOf(false)
        private set

    var mensagemAtual by mutableStateOf<String?>(null)
        private set

    suspend fun carregarDados() {
        val db = FarmaciaDatabase.instance()
        remediosDisponiveis = db.remedioDao().listarTodos()
        val idFiltro = filtroRemedioId
        listaLembretes = if (idFiltro != null) {
            listarLembretesPorRemedio(idFiltro)
        } else {
            db.lembreteDao().listarTodos()
        }
    }

    // + listarLembretesPorRemedio(idRemedio : int) : List<Lembrete> (Passos 2 e 3 do SD09)
    suspend fun listarLembretesPorRemedio(idRemedio: Int): List<Lembrete> {
        filtroRemedioId = idRemedio
        val filtrados = Lembrete.consultarPorRemedio(idRemedio)
        listaLembretes = filtrados
        return filtrados
    }

    suspend fun listarTodosLembretes() {
        filtroRemedioId = null
        listaLembretes = FarmaciaDatabase.instance().lembreteDao().listarTodos()
    }

    // + irParaCadastro() : void
    fun irParaCadastro() {
        lembreteEmEdicao = null
        mensagemAtual = null
        exibindoFormulario = true
    }

    // + irParaAlteracao(id : int) : void (Passos 2, 3, 4 e 5 do SD08)
    suspend fun irParaAlteracao(id: Int) {
        mensagemAtual = null
        val encontrado = buscarLembrete(id)
        if (encontrado != null) {
            lembreteEmEdicao = encontrado
            exibindoFormulario = true
        } else {
            mensagemAtual = "Lembrete não encontrado."
        }
    }

    // + irParaDelecao(id : int) : void (Passo 1 do SD10 - prepara confirmação sem apagar antes)
    suspend fun irParaDelecao(id: Int) {
        prepararDelecaoEmLote(listOf(id))
    }

    // Suporte ao UC10 (seleção de um ou mais lembretes para exclusão)
    suspend fun prepararDelecaoEmLote(ids: List<Int>) {
        if (ids.isEmpty()) return
        val temDosePendente = ids.any { id ->
            val lembrete = buscarLembrete(id)
            lembrete != null && verificarDosePendente(lembrete.remedioId)
        }
        avisoDosePendenteNaDelecao = temDosePendente
        idsParaDelecao = ids
    }

    // Passo 7 do SD10 (alt [Não]): cancelarExclusao()
    fun cancelarExclusao() {
        idsParaDelecao = emptyList()
        avisoDosePendenteNaDelecao = false
    }

    // + apagarLembrete(idLembrete : int) : boolean (Passos 4, 5 e 6 do SD10)
    suspend fun apagarLembrete(idLembrete: Int): Boolean {
        val lembrete = buscarLembrete(idLembrete) ?: return false
        val doseVinculada = buscarDosePendenteDoLembrete(lembrete)

        // Passo 5 do SD10: cancelarAlarmeAtual usando os IDs reais
        servicoNotificacao.cancelarAlarmeAtual(
            idDose = doseVinculada?.id ?: 0,
            idLembrete = idLembrete
        )

        // Passo 6 do SD10: apagar(id) na Entidade E - LEMBRETE
        val removido = lembrete.apagar(idLembrete)
        if (removido) {
            carregarDados()
            mensagemAtual = "Lembrete removido com sucesso."
        }
        return removido
    }

    suspend fun confirmarExclusaoSelecionados(): Boolean {
        val listaIds = idsParaDelecao
        cancelarExclusao()
        if (listaIds.isEmpty()) return false

        var removidos = 0
        for (id in listaIds) {
            if (apagarLembrete(id)) {
                removidos++
            }
        }
        if (removidos > 1) {
            mensagemAtual = "$removidos lembretes removidos com sucesso."
        }
        return removidos > 0
    }

    // + buscarLembrete(id : int) : Lembrete (Passos 3 e 4 do SD08)
    suspend fun buscarLembrete(id: Int): Lembrete? {
        return Lembrete.consultar(id)
    }

    // + atualizarStatusNotificacao(idLembrete : int, status : boolean) : boolean (Passos 6, 7 e 8 do SD09)
    suspend fun atualizarStatusNotificacao(idLembrete: Int, status: Boolean): Boolean {
        val lembrete = buscarLembrete(idLembrete) ?: return false
        val doseVinculada = buscarDosePendenteDoLembrete(lembrete)

        // Passo 7 do SD09: alterarStatus(status) na Entidade E - LEMBRETE
        val atualizado = lembrete.alterarStatus(status)
        if (atualizado) {
            servicoNotificacao.cancelarAlarmeAtual(
                idDose = doseVinculada?.id ?: 0,
                idLembrete = idLembrete
            )

            if (status) {
                val horarioAgendado = calcularProximaOcorrencia(lembrete.horario)
                val idDoseAgendar = if (doseVinculada != null) {
                    doseVinculada.atualizarDataHora(horarioAgendado)
                    doseVinculada.id
                } else {
                    criarDosePendenteParaLembrete(lembrete, horarioAgendado)
                }

                servicoNotificacao.agendarNovoAlarme(
                    idDose = idDoseAgendar,
                    novaDataHora = horarioAgendado,
                    idLembrete = idLembrete
                )
            }

            carregarDados()
            // Passo 8 do SD09: mensagem para exibirMensagem(mensagem)
            mensagemAtual = if (status) "Notificação do lembrete ativada." else "Notificação do lembrete pausada."
        }
        return atualizado
    }

    // + validarDados(lembrete : Lembrete) : boolean (Passo 4 do SD07 / Passo 8 do SD08)
    fun validarDados(lembrete: Lembrete): Boolean {
        return obterErroValidacao(lembrete) == null
    }

    private fun obterErroValidacao(lembrete: Lembrete): String? {
        if (lembrete.remedioId <= 0) return "Selecione um remédio cadastrado."
        if (lembrete.horario.isBlank()) return "Informe o horário do lembrete."
        if (lembrete.tipo.isBlank()) return "Selecione o tipo de agendamento."
        if (lembrete.qtdDias <= 0) return "A duração do tratamento deve ser de pelo menos 1 dia."

        val horarioValido = try {
            LocalTime.parse(lembrete.horario, DateTimeFormatter.ofPattern("HH:mm"))
            true
        } catch (e: Exception) {
            false
        }
        if (!horarioValido) {
            return "Horário inválido. Use o formato HH:mm, ex: 08:30."
        }

        return null
    }

    // + cadastrarLembrete(lembrete : Lembrete) : boolean (Passos 3 a 6 do SD07)
    suspend fun cadastrarLembrete(lembrete: Lembrete): Boolean {
        val erro = obterErroValidacao(lembrete)
        if (erro != null) {
            mensagemAtual = erro
            return false
        }

        val idLembreteGerado = lembrete.cadastrarComId(lembrete)
        return if (idLembreteGerado > 0) {
            val proximaDataHora = calcularProximaOcorrencia(lembrete.horario)

            if (lembrete.status) {
                val lembreteComId = lembrete.copy(id = idLembreteGerado)
                val idDoseGerada = criarDosePendenteParaLembrete(lembreteComId, proximaDataHora)

                servicoNotificacao.agendarNovoAlarme(
                    idDose = idDoseGerada,
                    novaDataHora = proximaDataHora,
                    idLembrete = idLembreteGerado
                )
            }

            carregarDados()
            exibindoFormulario = false
            mensagemAtual = "Lembrete cadastrado para às ${lembrete.horario}!"
            true
        } else {
            mensagemAtual = "Erro ao salvar o lembrete no banco local."
            false
        }
    }

    // + alterarLembrete(lembrete : Lembrete) : boolean (Passos 7, 8, 9 e 10 do SD08)
    suspend fun alterarLembrete(lembrete: Lembrete): Boolean {
        // Passo 8 do SD08: validarDados(lembrete)
        val erro = obterErroValidacao(lembrete)
        if (erro != null) {
            mensagemAtual = erro
            return false
        }

        val lembreteAnterior = buscarLembrete(lembrete.id)
        val doseVinculada = lembreteAnterior?.let { buscarDosePendenteDoLembrete(it) }

        // Passo 9 do SD08: alterar(lembrete) na Entidade E - LEMBRETE
        val alterado = lembrete.alterar(lembrete)
        return if (alterado) {
            servicoNotificacao.cancelarAlarmeAtual(
                idDose = doseVinculada?.id ?: 0,
                idLembrete = lembrete.id
            )

            if (lembrete.status) {
                val novaDataHora = calcularProximaOcorrencia(lembrete.horario)
                val idDoseAgendar = if (doseVinculada != null) {
                    doseVinculada.atualizarDataHora(novaDataHora)
                    doseVinculada.id
                } else {
                    criarDosePendenteParaLembrete(lembrete, novaDataHora)
                }

                servicoNotificacao.agendarNovoAlarme(
                    idDose = idDoseAgendar,
                    novaDataHora = novaDataHora,
                    idLembrete = lembrete.id
                )
            }

            carregarDados()
            lembreteEmEdicao = null
            exibindoFormulario = false
            // Passo 10 do SD08: mensagem para exibirMensagem(mensagem)
            mensagemAtual = "Lembrete atualizado com sucesso!"
            true
        } else {
            mensagemAtual = "Erro ao atualizar o lembrete."
            false
        }
    }

    fun verificarAlertaRemedio(remedio: Remedio): String? {
        val dataVal = Remedio.parseDataValidade(remedio.validade)
        val vencido = dataVal != null && dataVal.isBefore(LocalDate.now())
        val semEstoque = remedio.estoqueZerado()

        return when {
            vencido && semEstoque -> "O medicamento '${remedio.nome}' está vencido e com estoque zerado."
            vencido -> "O medicamento '${remedio.nome}' está com a validade vencida."
            semEstoque -> "O medicamento '${remedio.nome}' está com estoque zerado."
            else -> null
        }
    }

    suspend fun verificarDosePendente(remedioId: Int): Boolean {
        return FarmaciaDatabase.instance().doseDao().contarPendentesPorRemedio(remedioId) > 0
    }

    private fun calcularProximaOcorrencia(horarioTexto: String): LocalDateTime {
        return try {
            val hora = LocalTime.parse(horarioTexto, DateTimeFormatter.ofPattern("HH:mm"))
            val hoje = LocalDate.now().atTime(hora)
            if (hoje.isBefore(LocalDateTime.now())) hoje.plusDays(1) else hoje
        } catch (e: Exception) {
            LocalDateTime.now().plusHours(1)
        }
    }

    private suspend fun criarDosePendenteParaLembrete(
        lembrete: Lembrete,
        proximaDataHora: LocalDateTime
    ): Int {
        val remedio = Remedio.gerenciar(lembrete.remedioId) ?: return 0
        val volumeMl = remedio.calcularVolumeLiquidoMl()
        val descDose = if (volumeMl != null) {
            "${Remedio.formatarDecimal(volumeMl)} ml (${Remedio.formatarDecimal(remedio.dosagem)}mg)"
        } else {
            "1 unidade (${Remedio.formatarDecimal(remedio.dosagem)}mg)"
        }

        return Dose(
            remedioId = remedio.id,
            remedioNomeSnapshot = remedio.nome,
            descricaoDoseSnapshot = descDose,
            dataHoraPrevista = proximaDataHora.toString(),
            status = "PENDENTE",
            qtdAdiamentos = 0
        ).registrarComId()
    }

    private suspend fun buscarDosePendenteDoLembrete(lembrete: Lembrete): Dose? {
        val pendentes = FarmaciaDatabase.instance()
            .doseDao()
            .listarPendentesPorRemedio(lembrete.remedioId)

        return pendentes.firstOrNull { it.horaPrevistaInput() == lembrete.horario }
            ?: pendentes.firstOrNull()
    }

    fun cancelarFormulario() {
        exibindoFormulario = false
        lembreteEmEdicao = null
    }

    fun consumirMensagem() {
        mensagemAtual = null
    }
}
