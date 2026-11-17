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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.farmacia.app.control.ControleRemedio
import com.farmacia.app.model.Remedio
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FronteiraRemedios(controle: ControleRemedio) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var novoRemedio by remember { mutableStateOf<Remedio?>(null) }
    var remedioParaDeletar by remember { mutableStateOf<Remedio?>(null) }

    LaunchedEffect(Unit) {
        controle.carregarRemedios()
    }

    LaunchedEffect(controle.mensagemAtual) {
        controle.mensagemAtual?.let { mensagem ->
            snackbarHostState.showSnackbar(mensagem)
            controle.consumirMensagem()
        }
    }

    fun solicitarCadastro(remedioPreenchido: Remedio) {
        novoRemedio = remedioPreenchido
        scope.launch {
            novoRemedio?.let { controle.cadastrarRemedio(it) }
        }
    }

    fun solicitarAlteracao(remedioEditado: Remedio) {
        scope.launch {
            controle.alterarRemedio(remedioEditado)
        }
    }

    remedioParaDeletar?.let { remedio ->
        AlertDialog(
            onDismissRequest = { remedioParaDeletar = null },
            title = { Text("Excluir Remédio") },
            text = {
                Text("Deseja realmente excluir '${remedio.nome}'? Os lembretes associados a este medicamento também serão apagados.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val idExcluir = remedio.id
                        remedioParaDeletar = null
                        scope.launch { controle.irParaDelecao(idExcluir) }
                    }
                ) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { remedioParaDeletar = null }) {
                    Text("Cancelar")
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
                            !controle.exibindoFormulario -> "Meus Remédios"
                            controle.remedioEmEdicao != null -> "Alterar Remédio"
                            else -> "Cadastrar Remédio"
                        }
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
                FloatingActionButton(onClick = { controle.irParaCadastro() }) {
                    Icon(Icons.Default.Add, contentDescription = "Novo Remédio")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (controle.exibindoFormulario) {
                ExibirFormularioRemedio(
                    remedioParaEditar = controle.remedioEmEdicao,
                    onSolicitarSalvar = { remedio ->
                        if (controle.remedioEmEdicao != null) {
                            solicitarAlteracao(remedio)
                        } else {
                            solicitarCadastro(remedio)
                        }
                    }
                )
            } else {
                ListaRemedios(
                    remedios = controle.listaRemedios,
                    onAlterar = { id ->
                        scope.launch { controle.irParaAlteracao(id) }
                    },
                    onSolicitarDelecao = { remedio ->
                        remedioParaDeletar = remedio
                    }
                )
            }
        }
    }
}

@Composable
private fun ExibirFormularioRemedio(
    remedioParaEditar: Remedio?,
    onSolicitarSalvar: (Remedio) -> Unit
) {
    var nome by remember(remedioParaEditar) { mutableStateOf(remedioParaEditar?.nome ?: "") }
    var lote by remember(remedioParaEditar) { mutableStateOf(remedioParaEditar?.lote ?: "") }
    var dosagem by remember(remedioParaEditar) {
        mutableStateOf(remedioParaEditar?.let { Remedio.formatarDecimal(it.dosagem) } ?: "")
    }
    var frequenciaHoras by remember(remedioParaEditar) {
        mutableStateOf(remedioParaEditar?.frequenciaHoras?.toString() ?: "")
    }
    var qtdEstoque by remember(remedioParaEditar) {
        mutableStateOf(remedioParaEditar?.let { Remedio.formatarDecimal(it.qtdEstoque) } ?: "")
    }
    var estoqueMin by remember(remedioParaEditar) {
        mutableStateOf(remedioParaEditar?.let { Remedio.formatarDecimal(it.estoqueMin) } ?: "")
    }
    var validadeTexto by remember(remedioParaEditar) {
        mutableStateOf(remedioParaEditar?.validadeFormatada()?.filter(Char::isDigit) ?: "")
    }
    var diasAlertaValidade by remember(remedioParaEditar) {
        mutableStateOf((remedioParaEditar?.diasAlertaValidade ?: 30).toString())
    }
    var usoContinuo by remember(remedioParaEditar) {
        mutableStateOf(remedioParaEditar?.usoContinuo ?: false)
    }
    var ehLiquido by remember(remedioParaEditar) {
        mutableStateOf(remedioParaEditar?.ehLiquido ?: false)
    }
    var concentracaoMgMl by remember(remedioParaEditar) {
        mutableStateOf(
            if (remedioParaEditar != null && remedioParaEditar.concentracaoMgMl > 0.0) {
                Remedio.formatarDecimal(remedioParaEditar.concentracaoMgMl)
            } else ""
        )
    }

    val doseCalculadaMl = remember(dosagem, concentracaoMgMl, ehLiquido) {
        val d = parseDecimalPositivo(dosagem)
        val c = parseDecimalPositivo(concentracaoMgMl)
        if (ehLiquido && d > 0.0 && c > 0.0) Remedio.formatarDecimal(d / c) else null
    }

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

        OutlinedTextField(
            value = lote,
            onValueChange = { lote = it },
            label = { Text("Lote (ex: L2026A)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = dosagem,
                onValueChange = { dosagem = filtrarDecimal(it) },
                label = { Text("Dosagem (mg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = frequenciaHoras,
                onValueChange = { frequenciaHoras = it.filter(Char::isDigit) },
                label = { Text("Frequência (h)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = qtdEstoque,
                onValueChange = { qtdEstoque = filtrarDecimal(it) },
                label = { Text(if (ehLiquido) "Estoque (ml)" else "Qtd. Estoque") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = estoqueMin,
                onValueChange = { estoqueMin = filtrarDecimal(it) },
                label = { Text("Estoque Mínimo") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = validadeTexto,
                onValueChange = { novoValor ->
                    validadeTexto = novoValor.filter(Char::isDigit).take(8)
                },
                label = { Text("Validade (DD/MM/AAAA)") },
                placeholder = { Text("DD/MM/AAAA") },
                visualTransformation = DateVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1.4f),
                singleLine = true
            )
            OutlinedTextField(
                value = diasAlertaValidade,
                onValueChange = { diasAlertaValidade = it.filter(Char::isDigit) },
                label = { Text("Alerta (dias)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Medicamento de uso contínuo", fontWeight = FontWeight.Medium)
                Text(
                    "Ativa alerta de recompra ao atingir estoque mínimo",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Switch(checked = usoContinuo, onCheckedChange = { usoContinuo = it })
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Medicamento líquido (gotas/xarope)", fontWeight = FontWeight.Medium)
                Text(
                    "Calcula automaticamente o volume em ml por dose",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Switch(checked = ehLiquido, onCheckedChange = { ehLiquido = it })
        }

        if (ehLiquido) {
            OutlinedTextField(
                value = concentracaoMgMl,
                onValueChange = { concentracaoMgMl = filtrarDecimal(it) },
                label = { Text("Concentração (mg/ml)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            if (doseCalculadaMl != null) {
                Text(
                    text = "Volume calculado por dose: $doseCalculadaMl ml",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                val remedio = Remedio(
                    id = remedioParaEditar?.id ?: 0,
                    nome = nome.trim(),
                    lote = lote.trim(),
                    dosagem = parseDecimalPositivo(dosagem),
                    frequenciaHoras = frequenciaHoras.toIntOrNull() ?: 0,
                    qtdEstoque = if (qtdEstoque.isBlank()) -1.0 else parseDecimalPositivo(qtdEstoque),
                    estoqueMin = if (estoqueMin.isBlank()) -1.0 else parseDecimalPositivo(estoqueMin),
                    validade = converterDataParaInt(validadeTexto),
                    diasAlertaValidade = diasAlertaValidade.toIntOrNull() ?: 0,
                    usoContinuo = usoContinuo,
                    ehLiquido = ehLiquido,
                    concentracaoMgMl = if (ehLiquido) parseDecimalPositivo(concentracaoMgMl) else 0.0
                )
                onSolicitarSalvar(remedio)
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text(if (remedioParaEditar != null) "Salvar Alterações" else "Cadastrar Remédio")
        }
    }
}

@Composable
private fun ListaRemedios(
    remedios: List<Remedio>,
    onAlterar: (Int) -> Unit,
    onSolicitarDelecao: (Remedio) -> Unit
) {
    if (remedios.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                "Nenhum remédio cadastrado.\nToque no botão + para adicionar.",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(remedios, key = { it.id }) { remedio ->
                val alertaEstoqueBaixo = remedio.estoqueBaixo()
                val alertaEstoqueZero = remedio.estoqueZerado()
                val alertaValidade = remedio.validadeProxima()
                val volumeMl = remedio.calcularVolumeLiquidoMl()

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${remedio.nome} (${Remedio.formatarDecimal(remedio.dosagem)}mg)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Lote: ${remedio.lote} • ${if (remedio.usoContinuo) "Uso contínuo" else "Uso temporário"}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Row {
                                IconButton(onClick = { onAlterar(remedio.id) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Alterar")
                                }
                                IconButton(onClick = { onSolicitarDelecao(remedio) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Deletar")
                                }
                            }
                        }

                        if (volumeMl != null) {
                            Text(
                                text = "Dose líquida: ${Remedio.formatarDecimal(volumeMl)} ml (${Remedio.formatarDecimal(remedio.concentracaoMgMl)} mg/ml)",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        val unidade = if (remedio.ehLiquido) "ml" else "un."
                        Text("Frequência: a cada ${remedio.frequenciaHoras}h")
                        Text(
                            "Estoque: ${Remedio.formatarDecimal(remedio.qtdEstoque)} $unidade " +
                                "(Mín: ${Remedio.formatarDecimal(remedio.estoqueMin)} $unidade)"
                        )
                        Text("Validade: ${remedio.validadeFormatada()} (alerta ${remedio.diasAlertaValidade}d antes)")

                        if (alertaEstoqueZero || alertaEstoqueBaixo || alertaValidade) {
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
                                    if (alertaEstoqueZero) add("Estoque zerado")
                                    else if (alertaEstoqueBaixo) add("Estoque baixo (recomprar)")
                                    if (alertaValidade) add("Validade próxima")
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

private fun filtrarDecimal(texto: String): String {
    return texto.filter { it.isDigit() || it == '.' || it == ',' }
}

private fun parseDecimalPositivo(texto: String): Double {
    return texto.trim().replace(',', '.').toDoubleOrNull() ?: -1.0
}

private class DateVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = if (text.text.length >= 8) text.text.substring(0..7) else text.text
        var out = ""
        for (i in trimmed.indices) {
            out += trimmed[i]
            if (i == 1 || i == 3) {
                out += "/"
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 1) return minOf(offset, out.length)
                if (offset <= 3) return minOf(offset + 1, out.length)
                if (offset <= 8) return minOf(offset + 2, out.length)
                return out.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 2) return minOf(offset, trimmed.length)
                if (offset <= 5) return minOf(maxOf(0, offset - 1), trimmed.length)
                if (offset <= 10) return minOf(maxOf(0, offset - 2), trimmed.length)
                return trimmed.length
            }
        }

        return TransformedText(AnnotatedString(out), offsetMapping)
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
