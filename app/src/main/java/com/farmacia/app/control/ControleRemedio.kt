package com.farmacia.app.control

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.farmacia.app.data.FarmaciaDatabase
import com.farmacia.app.model.Remedio
import java.time.LocalDate

class ControleRemedio {
    var listaRemedios by mutableStateOf<List<Remedio>>(emptyList())
        private set

    var exibindoFormulario by mutableStateOf(false)
        private set

    var mensagemAtual by mutableStateOf<String?>(null)
        private set

    var remedioEmEdicao by mutableStateOf<Remedio?>(null)
        private set

    suspend fun carregarRemedios(): List<Remedio> {
        val lista = FarmaciaDatabase.dao().listarTodos()
        listaRemedios = lista
        return lista
    }

    fun irParaCadastro() {
        remedioEmEdicao = null
        mensagemAtual = null
        exibindoFormulario = true
    }

    suspend fun irParaAlteracao(id: Int) {
        mensagemAtual = null
        val encontrado = buscarRemedio(id)
        if (encontrado != null) {
            remedioEmEdicao = encontrado
            exibindoFormulario = true
        } else {
            mensagemAtual = "Remédio não encontrado."
        }
    }

    suspend fun irParaDelecao(id: Int) {
        executarDelecao(id)
    }

    suspend fun executarDelecao(id: Int): Boolean {
        val remedio = buscarRemedio(id) ?: return false
        val removido = remedio.deletar()
        if (removido) {
            carregarRemedios()
            mensagemAtual = "Remédio '${remedio.nome}' e lembretes associados removidos."
        }
        return removido
    }

    fun notificarSucesso(mensagem: String = "Remédio cadastrado com sucesso!") {
        mensagemAtual = mensagem
    }

    suspend fun buscarRemedio(id: Int): Remedio? {
        return Remedio.gerenciar(id)
    }

    fun validarDados(remedio: Remedio): Boolean {
        return obterErroValidacao(remedio) == null
    }

    private fun obterErroValidacao(remedio: Remedio): String? {
        if (remedio.nome.isBlank()) return "Informe o nome do remédio (RN02)."
        if (remedio.lote.isBlank()) return "Informe o lote do medicamento (RF09/RN02)."
        if (remedio.dosagem <= 0.0) return "A dosagem deve ser um número positivo (RN07)."
        if (remedio.frequenciaHoras <= 0) return "Informe uma frequência em horas válida."
        if (remedio.qtdEstoque < 0.0 || remedio.estoqueMin < 0.0) {
            return "O estoque e o estoque mínimo não podem ser negativos (RN07)."
        }
        if (remedio.diasAlertaValidade <= 0) {
            return "Os dias de antecedência do alerta devem ser maiores que zero."
        }
        if (remedio.ehLiquido && remedio.concentracaoMgMl <= 0.0) {
            return "Informe a concentração (mg/ml) do medicamento líquido (RF11)."
        }
        val dataVal = Remedio.parseDataValidade(remedio.validade)
            ?: return "Data de validade inválida. Use o formato DD/MM/AAAA."
        if (dataVal.isBefore(LocalDate.now())) {
            return "Não é permitido salvar remédio com validade vencida (RN01)."
        }
        return null
    }

    suspend fun cadastrarRemedio(remedio: Remedio): Boolean {
        val erro = obterErroValidacao(remedio)
        if (erro != null) {
            mensagemAtual = erro
            return false
        }

        val duplicados = FarmaciaDatabase.dao().contarPorNome(remedio.nome, idIgnorar = 0)
        if (duplicados > 0) {
            mensagemAtual = "Já existe um remédio cadastrado com o nome '${remedio.nome}' (RN03)."
            return false
        }

        val salvo = remedio.cadastrar()
        return if (salvo) {
            notificarSucesso("Remédio '${remedio.nome}' cadastrado com sucesso!")
            carregarRemedios()
            exibindoFormulario = false
            true
        } else {
            mensagemAtual = "Erro ao gravar o remédio no banco local."
            false
        }
    }

    suspend fun alterarRemedio(remedio: Remedio): Boolean {
        val erro = obterErroValidacao(remedio)
        if (erro != null) {
            mensagemAtual = erro
            return false
        }

        val duplicados = FarmaciaDatabase.dao().contarPorNome(remedio.nome, idIgnorar = remedio.id)
        if (duplicados > 0) {
            mensagemAtual = "Já existe outro remédio cadastrado com o nome '${remedio.nome}' (RN03)."
            return false
        }

        val alterado = remedio.alterar()
        return if (alterado) {
            notificarSucesso("Remédio '${remedio.nome}' atualizado com sucesso!")
            carregarRemedios()
            remedioEmEdicao = null
            exibindoFormulario = false
            true
        } else {
            mensagemAtual = "Erro ao atualizar o remédio no banco local."
            false
        }
    }

    fun cancelarFormulario() {
        exibindoFormulario = false
        remedioEmEdicao = null
    }

    fun consumirMensagem() {
        mensagemAtual = null
    }
}
