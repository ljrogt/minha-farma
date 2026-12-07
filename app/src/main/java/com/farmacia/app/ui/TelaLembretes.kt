package com.farmacia.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.farmacia.app.control.ControleLembrete
import com.farmacia.app.model.Lembrete
import com.farmacia.app.model.Remedio
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FronteiraLembretes(controle: ControleLembrete) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // - novoLembrete : Lembrete (Atributo de F - CADASTRAR_LEMBRETE)
    var novoLembrete by remember { mutableStateOf<Lembrete?>(null) }

    // Seleção múltipla para apagar vários lembretes de uma vez (UC10 - Passo 1)
    var selecionadosParaExclusao by remember { mutableStateOf<Set<Int>>(emptySet()) }

    LaunchedEffect(Unit) {
        controle.carregarDados()
    }

    // + exibirMensagem(mensagem : String) : void (SD07 Passo 6, SD08 Passo 10, SD09 Passo 8)
    LaunchedEffect(controle.mensagemAtual) {
        controle.mensagemAtual?.let { msg ->
            exibirMensagemLembrete(msg, snackbarHostState)
            controle.consumirMensagem()
        }
    }

    // + carregarLembretesPorRemedio(idRemedio : int) : void (Passos 1, 2 e 3 do SD09)
    fun carregarLembretesPorRemedio(idRemedio: Int?) {
        selecionadosParaExclusao = emptySet()
        scope.launch {
            if (idRemedio == null) {
                controle.listarTodosLembretes()
            } else {
                controle.listarLembretesPorRemedio(idRemedio)
            }
        }
    }

    // + alternarStatusNotificacao(idLembrete : int) : void (Passos 5 e 6 do SD09)
    fun alternarStatusNotificacao(idLembrete: Int, novoStatus: Boolean) {
        scope.launch {
            controle.atualizarStatusNotificacao(idLembrete, novoStatus)
        }
    }

    // + solicitarCadastro() : void (Passos 2 e 3 do SD07)
    fun solicitarCadastro(lembretePreenchido: Lembrete) {
        novoLembrete = lembretePreenchido
        scope.launch {
            novoLembrete?.let { controle.cadastrarLembrete(it) }
        }
    }

    // + solicitarAlteracao() : void (Passos 1 e 2 do SD08)
    fun solicitarAlteracao(id: Int) {
        scope.launch {
            controle.irParaAlteracao(id)
        }
    }

    // + confirmarAlteracao() : void (Passos 6 e 7 do SD08)
    fun confirmarAlteracao(lembreteEditado: Lembrete) {
        scope.launch {
            controle.alterarLembrete(lembreteEditado)
        }
    }

    // + confirmarExclusao() : void (Passos 3 e 4 do SD10)
    fun confirmarExclusao() {
        selecionadosParaExclusao = emptySet()
        scope.launch {
            controle.confirmarExclusaoSelecionados()
        }
    }

    // + cancelarExclusao() : void (Passo 7 do SD10)
    fun cancelarExclusao() {
        controle.cancelarExclusao()
    }

    // + exibirConfirmacao() : void (Passo 2 do SD10)
    if (controle.idsParaDelecao.isNotEmpty()) {
        val qtd = controle.idsParaDelecao.size
        AlertDialog(
            onDismissRequest = { cancelarExclusao() },
            title = {
                Text(
                    if (controle.avisoDosePendenteNaDelecao) "Atenção: Dose Pendente"
                    else if (qtd > 1) "Apagar $qtd Lembretes"
                    else "Apagar Lembrete"
                )
            },
            text = {
                Text(
                    if (controle.avisoDosePendenteNaDelecao) {
                        "Há lembrete selecionado com dose pendente na agenda. O histórico de doses já registradas será preservado. Deseja apagar mesmo assim?"
                    } else if (qtd > 1) {
                        "Deseja apagar os $qtd lembretes selecionados? O histórico de doses já tomadas será preservado."
                    } else {
                        "Deseja apagar este lembrete? O histórico de doses já tomadas será preservado."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { confirmarExclusao() }) {
                    Text("Sim, Apagar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { cancelarExclusao() }) {
                    Text("Não")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when {
                            controle.exibindoFormulario && controle.lembreteEmEdicao != null -> "Alterar Lembrete"
                            controle.exibindoFormulario -> "Cadastrar Lembrete"
                            selecionadosParaExclusao.isNotEmpty() -> "${selecionadosParaExclusao.size} selecionado(s)"
                            else -> "Meus Lembretes"
                        }
                    )
                },
                navigationIcon = {
                    if (controle.exibindoFormulario) {
                        IconButton(onClick = { controle.cancelarFormulario() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                        }
                    } else if (selecionadosParaExclusao.isNotEmpty()) {
                        IconButton(onClick = { selecionadosParaExclusao = emptySet() }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpar Seleção")
                        }
                    }
                },
                actions = {
                    if (!controle.exibindoFormulario && selecionadosParaExclusao.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                val ids = selecionadosParaExclusao.toList()
                                scope.launch { controle.prepararDelecaoEmLote(ids) }
                            }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Apagar Selecionados",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (!controle.exibindoFormulario && selecionadosParaExclusao.isEmpty()) {
                FloatingActionButton(onClick = { controle.irParaCadastro() }) {
                    Icon(Icons.Default.Add, contentDescription = "Novo Lembrete")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (controle.exibindoFormulario) {
                // + exibirFormulario() (SD07 Passo 1) / + carregarDados(id) (SD08 Passo 5)
                ExibirFormularioLembrete(
                    remedios = controle.remediosDisponiveis,
                    lembreteParaEditar = controle.lembreteEmEdicao,
                    verificarAlertaRemedio = { remedio -> controle.verificarAlertaRemedio(remedio) },
                    onSalvar = { lembrete ->
                        if (controle.lembreteEmEdicao != null) {
                            confirmarAlteracao(lembrete)
                        } else {
                            solicitarCadastro(lembrete)
                        }
                    }
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Barra de filtro por remédio (Passos 1 a 4 do SD09)
                    if (controle.remediosDisponiveis.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = controle.filtroRemedioId == null,
                                onClick = { carregarLembretesPorRemedio(null) },
                                label = { Text("Todos") }
                            )
                            controle.remediosDisponiveis.forEach { remedio ->
                                FilterChip(
                                    selected = controle.filtroRemedioId == remedio.id,
                                    onClick = { carregarLembretesPorRemedio(remedio.id) },
                                    label = { Text(remedio.nome) }
                                )
                            }
                        }
                    }

                    // P03: barra de ação contextual para exclusão em lote
                    if (selecionadosParaExclusao.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            tonalElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${selecionadosParaExclusao.size} selecionado(s)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Button(
                                    onClick = {
                                        val ids = selecionadosParaExclusao.toList()
                                        scope.launch { controle.prepararDelecaoEmLote(ids) }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Excluir em lote")
                                }
                            }
                        }
                    }

                    // + exibirListaLembretes() : void (Passo 4 do SD09)
                    ExibirListaLembretes(
                        lembretes = controle.listaLembretes,
                        remedios = controle.remediosDisponiveis,
                        selecionados = selecionadosParaExclusao,
                        onAlternarSelecao = { id ->
                            selecionadosParaExclusao = if (selecionadosParaExclusao.contains(id)) {
                                selecionadosParaExclusao - id
                            } else {
                                selecionadosParaExclusao + id
                            }
                        },
                        onAlternarStatusNotificacao = { id, status ->
                            alternarStatusNotificacao(id, status)
                        },
                        onSolicitarAlteracao = { id ->
                            solicitarAlteracao(id)
                        },
                        onIrParaDelecao = { id ->
                            // Passo 1 do SD10: irParaDelecao(id)
                            scope.launch { controle.irParaDelecao(id) }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExibirFormularioLembrete(
    remedios: List<Remedio>,
    lembreteParaEditar: Lembrete?,
    verificarAlertaRemedio: (Remedio) -> String?,
    onSalvar: (Lembrete) -> Unit
) {
    if (remedios.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                "Cadastre pelo menos um remédio na aba 'Remédios' antes de criar um lembrete (Pré-condição UC07).",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        return
    }

    // Carrega os dados do lembrete quando em modo alteração (Passo 5 do SD08)
    var remedioSelecionadoId by remember(lembreteParaEditar, remedios) {
        mutableIntStateOf(lembreteParaEditar?.remedioId ?: remedios.first().id)
    }
    var horario by remember(lembreteParaEditar) {
        mutableStateOf(lembreteParaEditar?.horario ?: "08:00")
    }
    var tipoBase by remember(lembreteParaEditar) {
        mutableStateOf(
            lembreteParaEditar?.let { ControleLembrete.extrairTipoBase(it.tipo) }
                ?: ControleLembrete.TIPO_HORARIO_FIXO
        )
    }
    var intervaloHorasTexto by remember(lembreteParaEditar, remedios) {
        val intervaloInicial = lembreteParaEditar?.let {
            ControleLembrete.extrairIntervaloHoras(it.tipo)
        } ?: remedios.find { it.id == (lembreteParaEditar?.remedioId ?: remedios.first().id) }
            ?.frequenciaHoras
            ?.takeIf { it > 0 }
            ?: 8
        mutableStateOf(intervaloInicial.toString())
    }
    var intervaloEditadoManualmente by remember(lembreteParaEditar) {
        mutableStateOf(lembreteParaEditar != null)
    }
    var diasSelecionados by remember(lembreteParaEditar) {
        mutableStateOf(
            lembreteParaEditar?.let { ControleLembrete.extrairDiasSemana(it.tipo) }
                ?: emptySet()
        )
    }
    var qtdDias by remember(lembreteParaEditar) {
        mutableStateOf((lembreteParaEditar?.qtdDias ?: 7).toString())
    }
    var mensagem by remember(lembreteParaEditar) {
        mutableStateOf(lembreteParaEditar?.mensagem ?: "")
    }
    var statusAtivo by remember(lembreteParaEditar) {
        mutableStateOf(lembreteParaEditar?.status ?: true)
    }

    var alertaConfirmacaoA3 by remember { mutableStateOf<String?>(null) }
    var lembretePendenteConfirmacao by remember { mutableStateOf<Lembrete?>(null) }

    val remedioAtual = remedios.find { it.id == remedioSelecionadoId }
    val tiposAgendamento = ControleLembrete.TIPOS_AGENDAMENTO
    val atalhosIntervalo = remember(remedioAtual) {
        val padrao = listOf(4, 6, 8, 12, 24)
        val freqRemedio = remedioAtual?.frequenciaHoras?.takeIf { it in 1..168 }
        if (freqRemedio != null && freqRemedio !in padrao) {
            (padrao + freqRemedio).sorted()
        } else {
            padrao
        }
    }

    if (alertaConfirmacaoA3 != null && lembretePendenteConfirmacao != null) {
        AlertDialog(
            onDismissRequest = {
                alertaConfirmacaoA3 = null
                lembretePendenteConfirmacao = null
            },
            title = { Text("Atenção") },
            text = { Text("${alertaConfirmacaoA3}\n\nDeseja cadastrar o lembrete mesmo assim?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val l = lembretePendenteConfirmacao!!
                        alertaConfirmacaoA3 = null
                        lembretePendenteConfirmacao = null
                        onSalvar(l)
                    }
                ) {
                    Text("Continuar e Salvar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        alertaConfirmacaoA3 = null
                        lembretePendenteConfirmacao = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("1. Escolha o Medicamento", fontWeight = FontWeight.Bold)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            remedios.forEach { remedio ->
                FilterChip(
                    selected = remedio.id == remedioSelecionadoId,
                    onClick = {
                        remedioSelecionadoId = remedio.id
                        if (!intervaloEditadoManualmente && remedio.frequenciaHoras > 0) {
                            intervaloHorasTexto = remedio.frequenciaHoras.toString()
                        }
                    },
                    label = {
                        val doseTxt = remedio.calcularVolumeLiquidoMl()?.let {
                            "${Remedio.formatarDecimal(it)} ml"
                        } ?: "${Remedio.formatarDecimal(remedio.dosagem)} mg"
                        Text("${remedio.nome} ($doseTxt)")
                    }
                )
            }
        }

        remedioAtual?.calcularVolumeLiquidoMl()?.let { volumeMl ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Dose líquida calculada: ${Remedio.formatarDecimal(volumeMl)} ml por tomada",
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Text("2. Tipo de Agendamento", fontWeight = FontWeight.Bold)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tiposAgendamento.forEach { opcao ->
                FilterChip(
                    selected = tipoBase == opcao,
                    onClick = { tipoBase = opcao },
                    label = { Text(opcao) }
                )
            }
        }

        val labelHorario = if (tipoBase == ControleLembrete.TIPO_INTERVALO_HORAS) {
            "Hora inicial (HH:mm)"
        } else {
            "Horário (HH:mm)"
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoSeletorHora(
                valor = horario,
                onValorAlterado = { horario = it },
                label = labelHorario,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = qtdDias,
                onValueChange = { qtdDias = it.filter(Char::isDigit) },
                label = { Text("Duração (dias)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        when (tipoBase) {
            ControleLembrete.TIPO_INTERVALO_HORAS -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = intervaloHorasTexto,
                        onValueChange = { novoValor ->
                            intervaloEditadoManualmente = true
                            intervaloHorasTexto = novoValor.filter(Char::isDigit).take(3)
                        },
                        label = { Text("Intervalo entre doses (horas)") },
                        placeholder = { Text("Ex: 8") },
                        supportingText = {
                            remedioAtual?.frequenciaHoras?.takeIf { it > 0 }?.let { freq ->
                                Text("Frequência cadastrada do remédio: a cada ${freq}h")
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        atalhosIntervalo.forEach { horas ->
                            FilterChip(
                                selected = intervaloHorasTexto == horas.toString(),
                                onClick = {
                                    intervaloEditadoManualmente = true
                                    intervaloHorasTexto = horas.toString()
                                },
                                label = { Text("${horas}h") }
                            )
                        }
                    }
                }
            }

            ControleLembrete.TIPO_DIAS_SEMANA -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dias da semana", fontWeight = FontWeight.Medium)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(
                                onClick = {
                                    diasSelecionados = setOf(
                                        DayOfWeek.MONDAY,
                                        DayOfWeek.TUESDAY,
                                        DayOfWeek.WEDNESDAY,
                                        DayOfWeek.THURSDAY,
                                        DayOfWeek.FRIDAY
                                    )
                                }
                            ) {
                                Text("Seg-Sex")
                            }
                            TextButton(
                                onClick = {
                                    diasSelecionados = ControleLembrete.ORDEM_DIAS_SEMANA.toSet()
                                }
                            ) {
                                Text("Todos")
                            }
                        }
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ControleLembrete.ORDEM_DIAS_SEMANA.forEach { dia ->
                            val marcado = dia in diasSelecionados
                            FilterChip(
                                selected = marcado,
                                onClick = {
                                    diasSelecionados = if (marcado) {
                                        diasSelecionados - dia
                                    } else {
                                        diasSelecionados + dia
                                    }
                                },
                                label = { Text(ControleLembrete.rotuloCurtoDia(dia)) }
                            )
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = mensagem,
            onValueChange = { mensagem = it },
            label = { Text("Observação / Mensagem (opcional)") },
            placeholder = { Text("Ex: Tomar após o café da manhã") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Lembrete ativo", fontWeight = FontWeight.Medium)
            Switch(checked = statusAtivo, onCheckedChange = { statusAtivo = it })
        }

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = {
                val dias = qtdDias.toIntOrNull() ?: 0
                val inicio = LocalDateTime.now()
                val fim = if (dias > 0) inicio.plusDays(dias.toLong()) else inicio
                val tipoFinal = when (tipoBase) {
                    ControleLembrete.TIPO_INTERVALO_HORAS -> {
                        ControleLembrete.formatarTipoIntervalo(intervaloHorasTexto.toIntOrNull() ?: 0)
                    }
                    ControleLembrete.TIPO_DIAS_SEMANA -> {
                        ControleLembrete.formatarTipoDiasSemana(diasSelecionados)
                    }
                    else -> ControleLembrete.TIPO_HORARIO_FIXO
                }

                val lembrete = Lembrete(
                    id = lembreteParaEditar?.id ?: 0,
                    remedioId = remedioSelecionadoId,
                    horario = horario.trim(),
                    mensagem = mensagem.trim().ifBlank {
                        "Hora de tomar ${remedioAtual?.nome ?: "seu medicamento"}"
                    },
                    status = statusAtivo,
                    dataInicio = inicio.toString(),
                    dataFim = fim.toString(),
                    qtdDias = dias,
                    tipo = tipoFinal
                )

                val alerta = remedioAtual?.let { verificarAlertaRemedio(it) }
                if (alerta != null && lembreteParaEditar == null) {
                    alertaConfirmacaoA3 = alerta
                    lembretePendenteConfirmacao = lembrete
                } else {
                    onSalvar(lembrete)
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text(if (lembreteParaEditar != null) "Salvar Alterações" else "Cadastrar Lembrete")
        }
    }
}

private suspend fun exibirMensagemLembrete(mensagem: String, snackbarHostState: SnackbarHostState) {
    snackbarHostState.showSnackbar(mensagem)
}

@Composable
private fun ExibirListaLembretes(
    lembretes: List<Lembrete>,
    remedios: List<Remedio>,
    selecionados: Set<Int>,
    onAlternarSelecao: (Int) -> Unit,
    onAlternarStatusNotificacao: (Int, Boolean) -> Unit,
    onSolicitarAlteracao: (Int) -> Unit,
    onIrParaDelecao: (Int) -> Unit
) {
    if (lembretes.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                "Nenhum lembrete encontrado.\nToque no botão + para programar um horário.",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(lembretes, key = { it.id }) { lembrete ->
                val remedio = remedios.find { it.id == lembrete.remedioId }
                val marcado = selecionados.contains(lembrete.id)

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = marcado,
                                    onCheckedChange = { onAlternarSelecao(lembrete.id) }
                                )
                                Column {
                                    Text(
                                        text = "${lembrete.horario} • ${remedio?.nome ?: "Medicamento"}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Modalidade: ${ControleLembrete.formatarResumoTipo(lembrete.tipo)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                            // P04: ícones no canto superior direito do card
                            Row {
                                IconButton(onClick = { onSolicitarAlteracao(lembrete.id) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Alterar Lembrete")
                                }
                                IconButton(onClick = { onIrParaDelecao(lembrete.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Apagar Lembrete")
                                }
                            }
                            Switch(
                                checked = lembrete.status,
                                onCheckedChange = { onAlternarStatusNotificacao(lembrete.id, it) }
                            )
                        }

                        Text("Duração: ${lembrete.periodoFormatado()}")
                        Text("Aviso: ${lembrete.mensagem}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
