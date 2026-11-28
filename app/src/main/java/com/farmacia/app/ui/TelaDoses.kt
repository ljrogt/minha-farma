package com.farmacia.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.farmacia.app.control.ControleDose
import com.farmacia.app.model.Dose
import com.farmacia.app.model.Remedio
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FronteiraDoses(
    controle: ControleDose,
    onIrParaAtualizarEstoque: (Int) -> Unit,
    onTestarNotificacao: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var subAbaSelecionada by remember { mutableIntStateOf(0) }
    var exibirDialogoNovaDose by remember { mutableStateOf(false) }
    var doseParaAdiar by remember { mutableStateOf<Dose?>(null) }
    var doseParaEditar by remember { mutableStateOf<Dose?>(null) }
    var doseParaExcluir by remember { mutableStateOf<Dose?>(null) }

    LaunchedEffect(Unit) {
        controle.carregarDados()
    }

    LaunchedEffect(controle.mensagemAtual) {
        controle.mensagemAtual?.let { msg ->
            exibirMensagemDose(msg, snackbarHostState)
            controle.consumirMensagem()
        }
    }

    fun confirmarDose(idDose: Int) {
        scope.launch {
            controle.processarTomadaDose(idDose)
        }
    }

    fun solicitarAdiamento(dose: Dose) {
        doseParaAdiar = dose
    }

    // Diálogo: Estoque insuficiente (RN04)
    controle.remedioSemEstoqueId?.let { remedioId ->
        AlertDialog(
            onDismissRequest = { controle.fecharDialogoSemEstoque() },
            title = { Text("Estoque Insuficiente (RN04)") },
            text = {
                Text(
                    "O estoque de '${controle.remedioSemEstoqueNome}' está zerado ou insuficiente para esta dose. " +
                        "Deseja atualizar o estoque agora?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        controle.fecharDialogoSemEstoque()
                        onIrParaAtualizarEstoque(remedioId)
                    }
                ) {
                    Text("Atualizar Estoque")
                }
            },
            dismissButton = {
                TextButton(onClick = { controle.fecharDialogoSemEstoque() }) {
                    Text("Fechar")
                }
            }
        )
    }

    // Diálogo: F - OPÇÕES_ADIAR (SD04)
    doseParaAdiar?.let { dose ->
        FronteiraOpcoesAdiar(
            dose = dose,
            onDismiss = { doseParaAdiar = null },
            onConfirmarAdiamento = { minutosSelecionados ->
                val idDose = dose.id
                doseParaAdiar = null
                scope.launch {
                    controle.adiarDose(idDose, minutosSelecionados)
                }
            }
        )
    }

    // Diálogo: Modificar Dose
    doseParaEditar?.let { dose ->
        DialogoEditarDose(
            dose = dose,
            onDismiss = { doseParaEditar = null },
            onSalvar = { novaData, novaHora, novaDesc, novoStatus ->
                val idDose = dose.id
                doseParaEditar = null
                scope.launch {
                    controle.alterarDose(idDose, novaData, novaHora, novaDesc, novoStatus)
                }
            }
        )
    }

    // Diálogo: Confirmar Exclusão da Dose
    doseParaExcluir?.let { dose ->
        AlertDialog(
            onDismissRequest = { doseParaExcluir = null },
            title = { Text("Excluir Dose") },
            text = {
                Text(
                    "Deseja realmente excluir esta dose de '${dose.remedioNomeSnapshot}' " +
                        "(${dose.dataHoraPrevistaFormatada()})?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val idExcluir = dose.id
                        doseParaExcluir = null
                        scope.launch { controle.excluirDose(idExcluir) }
                    }
                ) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { doseParaExcluir = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (exibirDialogoNovaDose) {
        DialogoAgendarDose(
            remedios = controle.remediosDisponiveis,
            onDismiss = { exibirDialogoNovaDose = false },
            onConfirmar = { remedio ->
                exibirDialogoNovaDose = false
                scope.launch { controle.agendarDoseParaRemedio(remedio, minutosAPartirDeAgora = 0) }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Controle de Doses") },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(
                            Icons.Default.NotificationsActive,
                            contentDescription = "Alarmes ativos",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Alarmes ativos",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (subAbaSelecionada == 0) {
                FloatingActionButton(onClick = { exibirDialogoNovaDose = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Agendar Dose")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // P01: filtrar histórico para exibir apenas doses processadas
            val dosesHistorico = controle.historicoDoses.filter { it.status != "PENDENTE" }

            TabRow(selectedTabIndex = subAbaSelecionada) {
                Tab(
                    selected = subAbaSelecionada == 0,
                    onClick = { subAbaSelecionada = 0 },
                    text = { Text("Pendentes (${controle.dosesPendentes.size})") }
                )
                Tab(
                    selected = subAbaSelecionada == 1,
                    onClick = { subAbaSelecionada = 1 },
                    text = { Text("Histórico (${dosesHistorico.size})") }
                )
            }

            if (subAbaSelecionada == 0) {
                ListaDosesPendentes(
                    doses = controle.dosesPendentes,
                    onConfirmarDose = { idDose -> confirmarDose(idDose) },
                    onSolicitarAdiamento = { dose -> solicitarAdiamento(dose) },
                    onEditar = { dose -> doseParaEditar = dose },
                    onExcluir = { dose -> doseParaExcluir = dose }
                )
            } else {
                ListaHistoricoDoses(
                    doses = dosesHistorico,
                    onEditar = { dose -> doseParaEditar = dose },
                    onExcluir = { dose -> doseParaExcluir = dose }
                )
            }
        }
    }
}

@Composable
private fun DialogoEditarDose(
    dose: Dose,
    onDismiss: () -> Unit,
    onSalvar: (String, String, String, String) -> Unit
) {
    var dataDigitos by remember(dose) {
        mutableStateOf(dose.dataPrevistaInput().filter(Char::isDigit))
    }
    var horaTexto by remember(dose) { mutableStateOf(dose.horaPrevistaInput()) }
    var descricao by remember(dose) { mutableStateOf(dose.descricaoDoseSnapshot) }
    var statusSelecionado by remember(dose) { mutableStateOf(dose.status) }

    val statusOpcoes = listOf("PENDENTE", "ADIADA", "TOMADA")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modificar Dose (${dose.remedioNomeSnapshot})") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    label = { Text("Quantidade / Descrição") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CampoSeletorData(
                        valorDigitos = dataDigitos,
                        onValorAlterado = { dataDigitos = it },
                        label = "Data (DD/MM/AAAA)",
                        modifier = Modifier.weight(1.3f)
                    )
                    CampoSeletorHora(
                        valor = horaTexto,
                        onValorAlterado = { horaTexto = it },
                        label = "Hora (HH:mm)",
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Status da Dose:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    statusOpcoes.forEach { opcao ->
                        FilterChip(
                            selected = statusSelecionado == opcao,
                            onClick = { statusSelecionado = opcao },
                            label = { Text(opcao) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val dataParaSalvar = if (dataDigitos.length == 8) {
                        "${dataDigitos.substring(0, 2)}/${dataDigitos.substring(2, 4)}/${dataDigitos.substring(4, 8)}"
                    } else {
                        dataDigitos
                    }
                    onSalvar(dataParaSalvar, horaTexto, descricao, statusSelecionado)
                }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun FronteiraOpcoesAdiar(
    dose: Dose,
    onDismiss: () -> Unit,
    onConfirmarAdiamento: (Int) -> Unit
) {
    val opcoesTempo = remember { listOf(5, 10, 15, 30, 60) }
    var tempoSelecionado by remember { mutableIntStateOf(15) }

    fun selecionarTempo(minutos: Int) {
        tempoSelecionado = minutos
    }

    fun confirmarAdiamento() {
        onConfirmarAdiamento(tempoSelecionado)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adiar Dose (${dose.remedioNomeSnapshot})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Selecione por quanto tempo deseja adiar (${dose.qtdAdiamentos}/3 adiamentos usados):",
                    style = MaterialTheme.typography.bodyMedium
                )
                opcoesTempo.forEach { minutos ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = tempoSelecionado == minutos,
                            onClick = { selecionarTempo(minutos) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (minutos == 60) "1 hora (60 min)" else "$minutos minutos",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { confirmarAdiamento() }) {
                Text("Confirmar Adiamento")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

private suspend fun exibirMensagemDose(mensagem: String, snackbarHostState: SnackbarHostState) {
    snackbarHostState.showSnackbar(mensagem)
}

@Composable
private fun ListaDosesPendentes(
    doses: List<Dose>,
    onConfirmarDose: (Int) -> Unit,
    onSolicitarAdiamento: (Dose) -> Unit,
    onEditar: (Dose) -> Unit,
    onExcluir: (Dose) -> Unit
) {
    if (doses.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                "Nenhuma dose pendente no momento.\nToque no botão + para gerar uma dose de um remédio cadastrado.",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(doses, key = { it.id }) { dose ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = dose.remedioNomeSnapshot,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (dose.status == "ADIADA") "ADIADA (${dose.qtdAdiamentos}/3)"
                                    else "PENDENTE",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row {
                                IconButton(onClick = { onEditar(dose) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Modificar Dose")
                                }
                                IconButton(onClick = { onExcluir(dose) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Excluir Dose")
                                }
                            }
                        }

                        Text("Quantidade a tomar: ${dose.descricaoDoseSnapshot}")
                        Text("Horário previsto: ${dose.dataHoraPrevistaFormatada()}")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { onConfirmarDose(dose.id) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tomar")
                            }

                            OutlinedButton(
                                onClick = { onSolicitarAdiamento(dose) },
                                enabled = dose.qtdAdiamentos < 3,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    if (dose.qtdAdiamentos >= 3) "Limite (3/3)"
                                    else "Adiar (${dose.qtdAdiamentos}/3)"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ListaHistoricoDoses(
    doses: List<Dose>,
    onEditar: (Dose) -> Unit,
    onExcluir: (Dose) -> Unit
) {
    if (doses.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                "O histórico de doses ainda está vazio.",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(doses, key = { it.id }) { dose ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(dose.remedioNomeSnapshot, fontWeight = FontWeight.Bold)
                                Text(
                                    text = when (dose.status) {
                                        "TOMADA" -> "TOMADA em ${dose.dataHoraTomadaFormatada() ?: "—"}"
                                        "ADIADA" -> "ADIADA (${dose.qtdAdiamentos}/3)"
                                        else -> dose.status
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = when (dose.status) {
                                        "TOMADA" -> MaterialTheme.colorScheme.primary
                                        "ADIADA" -> MaterialTheme.colorScheme.tertiary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            Row {
                                IconButton(onClick = { onEditar(dose) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Modificar Dose")
                                }
                                IconButton(onClick = { onExcluir(dose) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Excluir Dose")
                                }
                            }
                        }
                        Text("Dose: ${dose.descricaoDoseSnapshot}", style = MaterialTheme.typography.bodySmall)
                        Text("Prevista: ${dose.dataHoraPrevistaFormatada()}", style = MaterialTheme.typography.bodySmall)
                        dose.dataHoraTomadaFormatada()?.let { tomadaEm ->
                            Text("Tomada em: $tomadaEm", style = MaterialTheme.typography.bodySmall)
                        }
                        if (dose.qtdAdiamentos > 0) {
                            Text("Adiamentos registrados: ${dose.qtdAdiamentos}/3", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogoAgendarDose(
    remedios: List<Remedio>,
    onDismiss: () -> Unit,
    onConfirmar: (Remedio) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gerar Dose Pendente") },
        text = {
            if (remedios.isEmpty()) {
                Text("Cadastre um remédio na aba 'Remédios' antes de agendar uma dose.")
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(remedios, key = { it.id }) { remedio ->
                        OutlinedButton(
                            onClick = { onConfirmar(remedio) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${remedio.nome} (${Remedio.formatarDecimal(remedio.dosagem)}mg)")
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
