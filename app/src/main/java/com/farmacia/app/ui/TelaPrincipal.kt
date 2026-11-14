package com.farmacia.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.farmacia.app.control.ControleDose
import com.farmacia.app.control.ControleRemedio
import com.farmacia.app.service.ServicoNotificacao
import kotlinx.coroutines.launch

enum class AbaMenu(val titulo: String, val icone: ImageVector) {
    DOSES("Doses", Icons.Default.CheckCircle),
    REMEDIOS("Remédios", Icons.Default.Favorite),
    LEMBRETES("Lembretes", Icons.Default.Notifications)
}

@Composable
fun TelaPrincipal() {
    val context = LocalContext.current
    var abaSelecionada by remember { mutableStateOf(AbaMenu.DOSES) }
    val controleRemedio = remember { ControleRemedio() }
    val controleDose = remember {
        ControleDose(ServicoNotificacao(context.applicationContext))
    }
    val scope = rememberCoroutineScope()

    val exibirBarraInferior = !(abaSelecionada == AbaMenu.REMEDIOS && controleRemedio.exibindoFormulario)

    Scaffold(
        bottomBar = {
            if (exibirBarraInferior) {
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
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (abaSelecionada) {
                AbaMenu.DOSES -> FronteiraDoses(
                    controle = controleDose,
                    onIrParaAtualizarEstoque = { remedioId ->
                        abaSelecionada = AbaMenu.REMEDIOS
                        scope.launch { controleRemedio.irParaAlteracao(remedioId) }
                    }
                )
                AbaMenu.REMEDIOS -> FronteiraRemedios(controle = controleRemedio)
                AbaMenu.LEMBRETES -> FronteiraLembretes()
            }
        }
    }
}
