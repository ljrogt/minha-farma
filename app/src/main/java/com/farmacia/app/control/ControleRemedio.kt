package com.farmacia.app.control

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.farmacia.app.data.FarmaciaDatabase
import com.farmacia.app.model.Remedio

class ControleRemedio {
    // Estados observados pela Fronteira (F - CADASTRAR_REMÉDIO)
    var listaRemedios by mutableStateOf<List<Remedio>>(emptyList())
        private set

    var exibindoFormulario by mutableStateOf(false)
        private set

    var mensagemAtual by mutableStateOf<String?>(null)
        private set

    var remedioEmEdicao by mutableStateOf<Remedio?>(null)
        private set

    // + carregarRemedios() : List<Remedio>
    suspend fun carregarRemedios(): List<Remedio> {
        val lista = FarmaciaDatabase.dao().listarTodos()
        listaRemedios = lista
        return lista
    }

    // + irParaCadastro() : void (Passo 2 e 3 do SD01)
    fun irParaCadastro() {
        remedioEmEdicao = null
        mensagemAtual = null
        exibindoFormulario = true
    }

    // + irParaAlteracao(id : int) : void
    suspend fun irParaAlteracao(id: Int) {
        remedioEmEdicao = buscarRemedio(id)
        if (remedioEmEdicao != null) {
            exibindoFormulario = true
        }
    }

    // + irParaDelecao(id : int) : void
    suspend fun irParaDelecao(id: Int) {
        executarDelecao(id)
    }

    // + executarDelecao(id : int) : boolean
    suspend fun executarDelecao(id: Int): Boolean {
        val remedio = buscarRemedio(id) ?: return false
        val removido = remedio.deletar()
        if (removido) {
            carregarRemedios()
            mensagemAtual = "Remédio '${remedio.nome}' removido."
        }
        return removido
    }

    // + notificarSucesso() : void (Passo 8 do SD01)
    fun notificarSucesso() {
        mensagemAtual = "Remédio cadastrado com sucesso!"
    }

    // + buscarRemedio(id : int) : Remedio
    suspend fun buscarRemedio(id: Int): Remedio? {
        return Remedio.gerenciar(id)
    }

    // + validarDados(remedio : Remedio) : boolean (Passo 6 do SD01)
    fun validarDados(remedio: Remedio): Boolean {
        if (remedio.nome.isBlank()) return false
        if (remedio.dosagem <= 0) return false
        if (remedio.frequenciaHoras <= 0) return false
        if (remedio.qtdEstoque < 0) return false
        if (remedio.estoqueMin < 0) return false
        if (remedio.validade.toString().length != 8) return false
        return true
    }

    // + cadastrarRemedio(remedio : Remedio) : boolean (Passos 5 a 10 do SD01)
    suspend fun cadastrarRemedio(remedio: Remedio): Boolean {
        // Passo 6: validarDados(remedio)
        if (!validarDados(remedio)) {
            // Bloco alt [False] -> Passo 10: exibirMensagem(mensagem)
            mensagemAtual = "Dados inválidos: preencha nome, valores numéricos e validade (DD/MM/AAAA)."
            return false
        }

        // Passo 7: cadastrar() na Entidade E - REMÉDIO
        val salvo = remedio.cadastrar()

        return if (salvo) {
            // Bloco alt [True] -> Passo 8: notificarSucesso() e Passo 9: exibirMensagem(mensagem)
            notificarSucesso()
            carregarRemedios()
            exibindoFormulario = false
            true
        } else {
            // Bloco alt [False] -> Passo 10: exibirMensagem(mensagem)
            mensagemAtual = "Erro ao gravar o remédio no banco local."
            false
        }
    }

    // + alterarRemedio(remedio : Remedio) : boolean
    suspend fun alterarRemedio(remedio: Remedio): Boolean {
        if (!validarDados(remedio)) {
            mensagemAtual = "Dados inválidos para alteração."
            return false
        }
        val alterado = remedio.alterar()
        if (alterado) {
            carregarRemedios()
            exibindoFormulario = false
            mensagemAtual = "Remédio atualizado com sucesso!"
        }
        return alterado
    }

    fun cancelarFormulario() {
        exibindoFormulario = false
        remedioEmEdicao = null
    }

    fun consumirMensagem() {
        mensagemAtual = null
    }
}
