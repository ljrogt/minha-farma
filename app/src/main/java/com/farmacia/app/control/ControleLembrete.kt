package com.farmacia.app.control

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.farmacia.app.data.FarmaciaDatabase
import com.farmacia.app.model.Dose
import com.farmacia.app.model.Lembrete
import com.farmacia.app.model.Remedio
import com.farmacia.app.service.ServicoNotificacao
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class ControleLembrete(
    private val servicoNotificacao: ServicoNotificacao = ServicoNotificacao()
) {
    companion object {
        const val TIPO_HORARIO_FIXO = "Horário Fixo"
        const val TIPO_INTERVALO_HORAS = "Intervalo em Horas"
        const val TIPO_DIAS_SEMANA = "Dias da Semana"

        val TIPOS_AGENDAMENTO = listOf(
            TIPO_HORARIO_FIXO,
            TIPO_INTERVALO_HORAS,
            TIPO_DIAS_SEMANA
        )

        val ORDEM_DIAS_SEMANA = listOf(
            DayOfWeek.SUNDAY,
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY,
            DayOfWeek.SATURDAY
        )

        private val CODIGO_POR_DIA = mapOf(
            DayOfWeek.SUNDAY to "DOM",
            DayOfWeek.MONDAY to "SEG",
            DayOfWeek.TUESDAY to "TER",
            DayOfWeek.WEDNESDAY to "QUA",
            DayOfWeek.THURSDAY to "QUI",
            DayOfWeek.FRIDAY to "SEX",
            DayOfWeek.SATURDAY to "SAB"
        )

        private val DIA_POR_CODIGO = CODIGO_POR_DIA.entries.associate { (dia, codigo) -> codigo to dia }

        private val ROTULO_CURTO_POR_DIA = mapOf(
            DayOfWeek.SUNDAY to "Dom",
            DayOfWeek.MONDAY to "Seg",
            DayOfWeek.TUESDAY to "Ter",
            DayOfWeek.WEDNESDAY to "Qua",
            DayOfWeek.THURSDAY to "Qui",
            DayOfWeek.FRIDAY to "Sex",
            DayOfWeek.SATURDAY to "Sáb"
        )

        private val REGEX_INTERVALO = Regex("""^Intervalo em Horas\s*\((\d+)h\)$""")
        private val REGEX_DIAS_SEMANA = Regex("""^Dias da Semana\s*\(([^)]+)\)$""")
        private val FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm")

        fun rotuloCurtoDia(dia: DayOfWeek): String = ROTULO_CURTO_POR_DIA[dia] ?: dia.name

        fun extrairTipoBase(tipo: String): String {
            val limpo = tipo.trim()
            return when {
                limpo == TIPO_HORARIO_FIXO -> TIPO_HORARIO_FIXO
                limpo.startsWith(TIPO_INTERVALO_HORAS) -> TIPO_INTERVALO_HORAS
                limpo.startsWith(TIPO_DIAS_SEMANA) -> TIPO_DIAS_SEMANA
                else -> limpo
            }
        }

        fun formatarTipoIntervalo(intervaloHoras: Int): String {
            return if (intervaloHoras > 0) {
                "$TIPO_INTERVALO_HORAS (${intervaloHoras}h)"
            } else {
                TIPO_INTERVALO_HORAS
            }
        }

        fun extrairIntervaloHoras(tipo: String): Int? {
            return REGEX_INTERVALO.matchEntire(tipo.trim())
                ?.groupValues
                ?.getOrNull(1)
                ?.toIntOrNull()
        }

        fun formatarTipoDiasSemana(dias: Set<DayOfWeek>): String {
            if (dias.isEmpty()) return TIPO_DIAS_SEMANA
            val codigos = ORDEM_DIAS_SEMANA
                .filter { it in dias }
                .mapNotNull { CODIGO_POR_DIA[it] }
                .joinToString(",")
            return if (codigos.isBlank()) TIPO_DIAS_SEMANA else "$TIPO_DIAS_SEMANA ($codigos)"
        }

        fun extrairDiasSemana(tipo: String): Set<DayOfWeek> {
            val conteudo = REGEX_DIAS_SEMANA.matchEntire(tipo.trim())
                ?.groupValues
                ?.getOrNull(1)
                ?: return emptySet()

            val tokens = conteudo.split(",").map { it.trim().uppercase() }.filter { it.isNotEmpty() }
            if (tokens.isEmpty()) return emptySet()

            val dias = linkedSetOf<DayOfWeek>()
            for (token in tokens) {
                val dia = DIA_POR_CODIGO[token] ?: return emptySet()
                dias.add(dia)
            }
            return dias
        }

        fun formatarResumoTipo(tipo: String): String {
            return when (extrairTipoBase(tipo)) {
                TIPO_INTERVALO_HORAS -> {
                    val horas = extrairIntervaloHoras(tipo)
                    if (horas != null) "Intervalo em Horas (a cada ${horas}h)" else TIPO_INTERVALO_HORAS
                }
                TIPO_DIAS_SEMANA -> {
                    val dias = extrairDiasSemana(tipo)
                    if (dias.isEmpty()) {
                        TIPO_DIAS_SEMANA
                    } else if (dias.size == ORDEM_DIAS_SEMANA.size) {
                        "Dias da Semana (Todos os dias)"
                    } else {
                        val textoDias = ORDEM_DIAS_SEMANA
                            .filter { it in dias }
                            .joinToString(", ") { rotuloCurtoDia(it) }
                        "Dias da Semana ($textoDias)"
                    }
                }
                else -> TIPO_HORARIO_FIXO
            }
        }

        fun calcularProximaOcorrencia(
            lembrete: Lembrete,
            referencia: LocalDateTime = LocalDateTime.now()
        ): LocalDateTime? {
            val horaBase = try {
                LocalTime.parse(lembrete.horario.trim(), FORMATO_HORA)
            } catch (_: Exception) {
                return null
            }

            val inicio = parseDataHora(lembrete.dataInicio)
            val fim = parseDataHora(lembrete.dataFim)
            val piso = if (inicio != null && inicio.isAfter(referencia)) inicio else referencia

            val proxima: LocalDateTime? = when (extrairTipoBase(lembrete.tipo)) {
                TIPO_HORARIO_FIXO -> {
                    var candidata = piso.toLocalDate().atTime(horaBase)
                    if (candidata.isBefore(piso)) {
                        candidata = candidata.plusDays(1)
                    }
                    candidata
                }

                TIPO_INTERVALO_HORAS -> {
                    val intervalo = extrairIntervaloHoras(lembrete.tipo) ?: return null
                    if (intervalo <= 0) return null

                    val dataAncora = (inicio ?: piso).toLocalDate()
                    var candidata = dataAncora.atTime(horaBase)
                    if (candidata.isBefore(piso)) {
                        val segundosPorIntervalo = intervalo.toLong() * 3600L
                        val diffSegundos = Duration.between(candidata, piso).seconds
                        val passos = maxOf(1L, diffSegundos / segundosPorIntervalo)
                        candidata = candidata.plusHours(passos * intervalo.toLong())
                        while (candidata.isBefore(piso)) {
                            candidata = candidata.plusHours(intervalo.toLong())
                        }
                    }
                    candidata
                }

                TIPO_DIAS_SEMANA -> {
                    val diasSelecionados = extrairDiasSemana(lembrete.tipo)
                    if (diasSelecionados.isEmpty()) return null

                    val dataBase = piso.toLocalDate()
                    var encontrada: LocalDateTime? = null
                    for (deslocamento in 0..7) {
                        val dataCandidata = dataBase.plusDays(deslocamento.toLong())
                        if (dataCandidata.dayOfWeek in diasSelecionados) {
                            val candidata = dataCandidata.atTime(horaBase)
                            if (!candidata.isBefore(piso)) {
                                encontrada = candidata
                                break
                            }
                        }
                    }
                    encontrada
                }

                else -> {
                    var candidata = piso.toLocalDate().atTime(horaBase)
                    if (candidata.isBefore(piso)) {
                        candidata = candidata.plusDays(1)
                    }
                    candidata
                }
            }

            if (proxima == null) return null
            if (fim != null && proxima.isAfter(fim)) return null
            return proxima
        }

        private fun parseDataHora(valor: String): LocalDateTime? = try {
            LocalDateTime.parse(valor)
        } catch (_: Exception) {
            null
        }
    }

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

            var periodoExpirado = false
            if (status) {
                val horarioAgendado = calcularProximaOcorrencia(lembrete)
                if (horarioAgendado != null) {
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
                } else {
                    periodoExpirado = true
                }
            }

            carregarDados()
            // Passo 8 do SD09: mensagem para exibirMensagem(mensagem)
            mensagemAtual = when {
                !status -> "Notificação do lembrete pausada."
                periodoExpirado -> "Lembrete ativado, mas o período já expirou. Edite para renovar a duração."
                else -> "Notificação do lembrete ativada."
            }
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
            LocalTime.parse(lembrete.horario.trim(), FORMATO_HORA)
            true
        } catch (_: Exception) {
            false
        }
        if (!horarioValido) {
            return "Horário inválido. Use o formato HH:mm, ex: 08:30."
        }

        when (extrairTipoBase(lembrete.tipo)) {
            TIPO_HORARIO_FIXO -> {
                if (lembrete.tipo.trim() != TIPO_HORARIO_FIXO) {
                    return "Tipo de agendamento inválido."
                }
            }
            TIPO_INTERVALO_HORAS -> {
                val intervalo = extrairIntervaloHoras(lembrete.tipo)
                if (intervalo == null || intervalo !in 1..168) {
                    return "Informe um intervalo válido entre 1 e 168 horas."
                }
            }
            TIPO_DIAS_SEMANA -> {
                val dias = extrairDiasSemana(lembrete.tipo)
                if (dias.isEmpty()) {
                    return "Selecione pelo menos um dia da semana."
                }
            }
            else -> return "Tipo de agendamento inválido."
        }

        if (calcularProximaOcorrencia(lembrete) == null) {
            return "Nenhuma ocorrência encontrada dentro do período de ${lembrete.qtdDias} dia(s). Ajuste a duração ou os dias selecionados."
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
            val lembreteComId = lembrete.copy(id = idLembreteGerado)
            val proximaDataHora = calcularProximaOcorrencia(lembreteComId)

            if (lembrete.status && proximaDataHora != null) {
                val idDoseGerada = criarDosePendenteParaLembrete(lembreteComId, proximaDataHora)

                servicoNotificacao.agendarNovoAlarme(
                    idDose = idDoseGerada,
                    novaDataHora = proximaDataHora,
                    idLembrete = idLembreteGerado
                )
            }

            carregarDados()
            exibindoFormulario = false
            mensagemAtual = "Lembrete cadastrado: ${formatarResumoTipo(lembrete.tipo)} às ${lembrete.horario}!"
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
                val novaDataHora = calcularProximaOcorrencia(lembrete)
                if (novaDataHora != null) {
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
