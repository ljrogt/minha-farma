package com.farmacia.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.farmacia.app.control.ControleDose
import com.farmacia.app.model.Dose
import com.farmacia.app.model.Remedio
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FronteiraDoses(
    controle: ControleDose,
    onIrParaAtualizarEstoque: (Int) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var subAbaSelecionada by remember { mutableIntStateOf(0) }
    var exibirDialogoNovaDose by remember { mutableStateOf(false) }

    // Atributo da fronteira F - DOSE: dose selecionada para adiamento (abre F - OPÇÕES_ADIAR)
    var doseParaAdiar by remember { mutableStateOf<Dose?>(null) }

    LaunchedEffect(Unit) {
        controle.carregarDados()
    }

    // + exibirMensagem(mensagem : String) : void (Passo 5 do SD03)
    LaunchedEffect(controle.mensagemAtual) {
        controle.mensagemAtual?.let { msg ->
            exibirMensagemDose(msg, snackbarHostState)
            controle.consumirMensagem()
        }
    }

    // + confirmarDose() : void (Passo 1 e 2 do SD03)
    fun confirmarDose(idDose: Int) {
        scope.launch {
            controle.processarTomadaDose(idDose)
        }
    }

    // + solicitarAdiamento() : void (Passo 2 do SD04)
    fun solicitarAdiamento(dose: Dose) {
        doseParaAdiar = dose
    }

    // UC03 - Fluxo Alternativo A1 (RN04): Estoque nulo/insuficiente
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

    // <<boundary>> F - OPÇÕES_ADIAR (Passos 3, 4 e 5 do SD04)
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
                    IconButton(onClick = { scope.launch { controle.carregarDados() } }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Atualizar")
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
            TabRow(selectedTabIndex = subAbaSelecionada) {
                Tab(
                    selected = subAbaSelecionada == 0,
                    onClick = { subAbaSelecionada = 0 },
                    text = { Text("Pendentes (${controle.dosesPendentes.size})") }
                )
                Tab(
                    selected = subAbaSelecionada == 1,
                    onClick = { subAbaSelecionada = 1 },
                    text = { Text("Histórico (${controle.historicoDoses.size})") }
                )
            }

            if (subAbaSelecionada == 0) {
                ListaDosesPendentes(
                    doses = controle.dosesPendentes,
                    onConfirmarDose = { idDose -> confirmarDose(idDose) },
                    onSolicitarAdiamento = { dose -> solicitarAdiamento(dose) }
                )
            } else {
                ListaHistoricoDoses(doses = controle.historicoDoses)
            }
        }
    }
}

// <<boundary>> F - OPÇÕES_ADIAR
@Composable
private fun FronteiraOpcoesAdiar(
    dose: Dose,
    onDismiss: () -> Unit,
    onConfirmarAdiamento: (Int) -> Unit
) {
    // - opcoesTempo : List<int>
    val opcoesTempo = remember { listOf(5, 10, 15, 30, 60) }
    var tempoSelecionado by remember { mutableIntStateOf(15) }

    // + selecionarTempo(minutos : int) : void (Passo 3 do SD04)
    fun selecionarTempo(minutos: Int) {
        tempoSelecionado = minutos
    }

    // + confirmarAdiamento() : void (Passos 4 e 5 do SD04)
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

// + exibirMensagem(mensagem : String) : void
private suspend fun exibirMensagemDose(mensagem: String, snackbarHostState: SnackbarHostState) {
    snackbarHostState.showSnackbar(mensagem)
}

@Composable
private fun ListaDosesPendentes(
    doses: List<Dose>,
    onConfirmarDose: (Int) -> Unit,
    onSolicitarAdiamento: (Dose) -> Unit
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
                            Text(
                                text = dose.remedioNomeSnapshot,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            AssistChip(
                                onClick = {},
                                label = {
                                    Text(
                                        if (dose.status == "ADIADA") "ADIADA (${dose.qtdAdiamentos}/3)"
                                        else "PENDENTE"
                                    )
                                }
                            )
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
private fun ListaHistoricoDoses(doses: List<Dose>) {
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
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(dose.remedioNomeSnapshot, fontWeight = FontWeight.Bold)
                            Text(
                                text = dose.status,
                                fontWeight = FontWeight.SemiBold,
                                color = when (dose.status) {
                                    "TOMADA" -> MaterialTheme.colorScheme.primary
                                    "ADIADA" -> MaterialTheme.colorScheme.tertiary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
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
