package com.farmacia.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.farmacia.app.control.ControleRemedio
import com.farmacia.app.model.Remedio
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FronteiraCadastrarRemedio(controle: ControleRemedio = remember { ControleRemedio() }) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // - novoRemedio : Remedio (Atributo da Fronteira F - CADASTRAR_REMÉDIO)
    var novoRemedio by remember { mutableStateOf<Remedio?>(null) }

    // Carrega os remédios salvos no SQLite ao abrir o app
    LaunchedEffect(Unit) {
        controle.carregarRemedios()
    }

    // + exibirMensagem(mensagem : String) : void (Passos 9 e 10 do SD01)
    LaunchedEffect(controle.mensagemAtual) {
        controle.mensagemAtual?.let { mensagem ->
            exibirMensagem(mensagem, snackbarHostState)
            controle.consumirMensagem()
        }
    }

    // + solicitar cadastro() : void (Passos 4 e 5 do SD01)
    fun solicitarCadastro(remedioPreenchido: Remedio) {
        novoRemedio = remedioPreenchido
        scope.launch {
            novoRemedio?.let { controle.cadastrarRemedio(it) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (controle.exibindoFormulario) "Cadastrar Remédio"
                        else "Minha Farmácia"
                    )
                },
                navigationIcon = {
                    if (controle.exibindoFormulario) {
                        IconButton(onClick = { controle.cancelarFormulario() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (!controle.exibindoFormulario) {
                // Passo 1 do SD01: Usuário solicita abrir tela de cadastro() -> Passo 2: irParaCadastro()
                FloatingActionButton(onClick = { controle.irParaCadastro() }) {
                    Icon(Icons.Default.Add, contentDescription = "Novo Remédio")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (controle.exibindoFormulario) {
                // + exibirFormulario() : void (Passo 3 do SD01)
                ExibirFormulario(
                    onSolicitarCadastro = { remedio -> solicitarCadastro(remedio) }
                )
            } else {
                ListaRemedios(
                    remedios = controle.listaRemedios,
                    onDeletar = { id ->
                        scope.launch { controle.irParaDelecao(id) }
                    }
                )
            }
        }
    }
}

// + exibirFormulario() : void
@Composable
fun ExibirFormulario(onSolicitarCadastro: (Remedio) -> Unit) {
    var nome by remember { mutableStateOf("") }
    var dosagem by remember { mutableStateOf("") }
    var frequenciaHoras by remember { mutableStateOf("") }
    var qtdEstoque by remember { mutableStateOf("") }
    var estoqueMin by remember { mutableStateOf("") }
    var validadeTexto by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it },
            label = { Text("Nome do Remédio (ex: Dipirona)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = dosagem,
                onValueChange = { dosagem = it.filter(Char::isDigit) },
                label = { Text("Dosagem (mg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = frequenciaHoras,
                onValueChange = { frequenciaHoras = it.filter(Char::isDigit) },
                label = { Text("Frequência (horas)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = qtdEstoque,
                onValueChange = { qtdEstoque = it.filter(Char::isDigit) },
                label = { Text("Qtd. Estoque") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = estoqueMin,
                onValueChange = { estoqueMin = it.filter(Char::isDigit) },
                label = { Text("Estoque Mínimo") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        OutlinedTextField(
            value = validadeTexto,
            onValueChange = { if (it.length <= 10) validadeTexto = it },
            label = { Text("Validade (DD/MM/AAAA)") },
            placeholder = { Text("31/12/2026") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                val remedio = Remedio(
                    nome = nome.trim(),
                    dosagem = dosagem.toIntOrNull() ?: 0,
                    frequenciaHoras = frequenciaHoras.toIntOrNull() ?: 0,
                    qtdEstoque = qtdEstoque.toIntOrNull() ?: -1,
                    estoqueMin = estoqueMin.toIntOrNull() ?: -1,
                    validade = converterDataParaInt(validadeTexto)
                )
                onSolicitarCadastro(remedio)
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Cadastrar Remédio")
        }
    }
}

// + exibirMensagem(mensagem : String) : void
suspend fun exibirMensagem(mensagem: String, snackbarHostState: SnackbarHostState) {
    snackbarHostState.showSnackbar(mensagem)
}

@Composable
private fun ListaRemedios(
    remedios: List<Remedio>,
    onDeletar: (Int) -> Unit
) {
    if (remedios.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                "Nenhum remédio cadastrado.\nToque no botão + para iniciar.",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(remedios, key = { it.id }) { remedio ->
                val alertaEstoque = remedio.estoqueBaixo()
                val alertaValidade = remedio.validadeProxima()

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${remedio.nome} (${remedio.dosagem}mg)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { onDeletar(remedio.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Deletar")
                            }
                        }

                        Text("Frequência: a cada ${remedio.frequenciaHoras}h")
                        Text("Estoque: ${remedio.qtdEstoque} un. (Mín: ${remedio.estoqueMin})")
                        Text("Validade: ${remedio.validadeFormatada()}")

                        if (alertaEstoque || alertaValidade) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = "Alerta",
                                    tint = MaterialTheme.colorScheme.error
                                )
                                val aviso = buildList {
                                    if (alertaEstoque) add("Estoque baixo")
                                    if (alertaValidade) add("Validade próxima/vencida")
                                }.joinToString(" • ")
                                Text(aviso, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun converterDataParaInt(dataTexto: String): Int {
    val digitos = dataTexto.filter(Char::isDigit)
    if (digitos.length != 8) return 0
    val dia = digitos.substring(0, 2)
    val mes = digitos.substring(2, 4)
    val ano = digitos.substring(4, 8)
    return "$ano$mes$dia".toIntOrNull() ?: 0
}
