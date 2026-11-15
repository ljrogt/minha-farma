package com.farmacia.app.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.farmacia.app.control.ControleDose
import com.farmacia.app.control.ControleLembrete
import com.farmacia.app.control.ControleNotificacao
import com.farmacia.app.control.ControleRemedio
import com.farmacia.app.service.AvisoNotificacao
import com.farmacia.app.service.NotificacaoReceiver
import com.farmacia.app.service.ServicoNotificacao
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule

enum class AbaMenu(val titulo: String, val icone: ImageVector) {
    DOSES("Doses", Icons.Default.Schedule),
    REMEDIOS("Remédios", Icons.Default.Medication),
    LEMBRETES("Lembretes", Icons.Default.Notifications)
}

@Composable
fun TelaPrincipal(intentRecebido: Intent? = null) {
    val context = LocalContext.current
    var abaSelecionada by remember { mutableStateOf(AbaMenu.DOSES) }
    val servicoNotificacao = remember { ServicoNotificacao(context.applicationContext) }
    val controleRemedio = remember { ControleRemedio() }
    val controleDose = remember { ControleDose(servicoNotificacao) }
    val controleLembrete = remember { ControleLembrete(servicoNotificacao) }
    val controleNotificacao = remember { ControleNotificacao(context.applicationContext) }
    val scope = rememberCoroutineScope()

    // Solicita permissão de notificação no Android 13+ (inclui Android 16)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        // Passo 1 do SD11: verificarAlertasDiarios() ao abrir o app
        controleNotificacao.verificarAlertasDiarios(dispararNoSistema = false)
    }

    // Passo 7 do SD11: Trata o clique na notificação do Android
    LaunchedEffect(intentRecebido) {
        if (intentRecebido?.getBooleanExtra(NotificacaoReceiver.EXTRA_ACAO_CLIQUE, false) == true) {
            val tipo = intentRecebido.getStringExtra(NotificacaoReceiver.EXTRA_TIPO_EVENTO) ?: "DOSE"
            val idDose = intentRecebido.getIntExtra(NotificacaoReceiver.EXTRA_ID_DOSE, 0)
            val idRemedio = intentRecebido.getIntExtra(NotificacaoReceiver.EXTRA_ID_REMEDIO, 0)
            intentRecebido.removeExtra(NotificacaoReceiver.EXTRA_ACAO_CLIQUE)

            AvisoNotificacao.clicarNotificacao(controleNotificacao, tipo, idDose, idRemedio)
        }
    }

    // Passo 8 do SD11: encaminharParaAcao() -> abre a tela correspondente ao tipo de alerta
    LaunchedEffect(controleNotificacao.acaoEncaminhada) {
        val acao = controleNotificacao.acaoEncaminhada ?: return@LaunchedEffect
        controleNotificacao.consumirAcaoEncaminhada()

        when (acao.tipoEvento) {
            "ESTOQUE_BAIXO", "VALIDADE_PROXIMA" -> {
                abaSelecionada = AbaMenu.REMEDIOS
                if (acao.idRemedio > 0) {
                    controleRemedio.irParaAlteracao(acao.idRemedio)
                }
            }
            else -> {
                abaSelecionada = AbaMenu.DOSES
                controleDose.carregarDados()
            }
        }
    }

    val formularioAberto =
        (abaSelecionada == AbaMenu.REMEDIOS && controleRemedio.exibindoFormulario) ||
            (abaSelecionada == AbaMenu.LEMBRETES && controleLembrete.exibindoFormulario)

    Scaffold(
        bottomBar = {
            if (!formularioAberto) {
                NavigationBar {
                    AbaMenu.entries.forEach { aba ->
                        NavigationBarItem(
                            selected = abaSelecionada == aba,
                            onClick = { abaSelecionada = aba },
                            icon = { Icon(aba.icone, contentDescription = aba.titulo) },
                            label = { Text(aba.titulo) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            // UC11 - Fluxo Alternativo A3: Banner interno para avisos ativos mesmo se notificações estiverem desativadas
            val primeiroAviso = controleNotificacao.avisosInternos.firstOrNull()
            if (primeiroAviso != null && !formularioAberto) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = primeiroAviso.titulo,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = primeiroAviso.mensagem,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2
                            )
                        }
                        TextButton(
                            onClick = {
                                controleNotificacao.dispensarAvisoInterno(primeiroAviso.idNotificacao)
                                AvisoNotificacao.clicarNotificacao(
                                    controleNotificacao,
                                    primeiroAviso.tipoEvento,
                                    primeiroAviso.idDose,
                                    primeiroAviso.idRemedio
                                )
                            }
                        ) {
                            Text("Ver")
                        }
                        IconButton(
                            onClick = {
                                controleNotificacao.dispensarAvisoInterno(primeiroAviso.idNotificacao)
                            }
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Dispensar aviso")
                        }
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (abaSelecionada) {
                    AbaMenu.DOSES -> FronteiraDoses(
                        controle = controleDose,
                        onIrParaAtualizarEstoque = { remedioId ->
                            abaSelecionada = AbaMenu.REMEDIOS
                            scope.launch { controleRemedio.irParaAlteracao(remedioId) }
                        },
                        onTestarNotificacao = {
                            scope.launch { controleNotificacao.dispararNotificacaoTeste() }
                        }
                    )
                    AbaMenu.REMEDIOS -> FronteiraRemedios(controle = controleRemedio)
                    AbaMenu.LEMBRETES -> FronteiraLembretes(controle = controleLembrete)
                }
            }
        }
    }
}
