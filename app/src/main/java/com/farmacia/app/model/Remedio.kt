package com.farmacia.app.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.farmacia.app.data.FarmaciaDatabase
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Entity(tableName = "remedios")
data class Remedio(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nome: String,
    val dosagem: Int,
    val frequenciaHoras: Int,
    var qtdEstoque: Int,
    val estoqueMin: Int,
    val validade: Int // Formato AAAAMMDD (ex: 20261231)
) {
    companion object {
        // + gerenciar(id : int) : Remedio
        suspend fun gerenciar(id: Int): Remedio? {
            return FarmaciaDatabase.dao().buscarPorId(id)
        }
    }

    // + cadastrar() : boolean (Passo 7 do SD01)
    suspend fun cadastrar(): Boolean {
        val idGerado = FarmaciaDatabase.dao().inserir(this)
        return idGerado > 0
    }

    // + alterar() : boolean
    suspend fun alterar(): Boolean {
        val linhasAfetadas = FarmaciaDatabase.dao().atualizar(this)
        return linhasAfetadas > 0
    }

    // + deletar() : boolean
    suspend fun deletar(): Boolean {
        val linhasRemovidas = FarmaciaDatabase.dao().deletar(this)
        return linhasRemovidas > 0
    }

    // + reduzirEstoque() : void
    suspend fun reduzirEstoque() {
        if (qtdEstoque > 0) {
            qtdEstoque -= 1
            alterar()
        }
    }

    // + estoqueBaixo() : boolean
    fun estoqueBaixo(): Boolean {
        return qtdEstoque <= estoqueMin
    }

    // + validadeProxima(dataAtual : DateTime) : boolean
    fun validadeProxima(dataAtual: LocalDateTime = LocalDateTime.now()): Boolean {
        val dataValidade = parseValidade() ?: return false
        val diasRestantes = ChronoUnit.DAYS.between(dataAtual.toLocalDate(), dataValidade)
        return diasRestantes <= 30
    }

    fun validadeFormatada(): String {
        val str = validade.toString().padStart(8, '0')
        return if (str.length == 8) {
            "${str.substring(6, 8)}/${str.substring(4, 6)}/${str.substring(0, 4)}"
        } else {
            validade.toString()
        }
    }

    private fun parseValidade(): LocalDate? {
        return try {
            val str = validade.toString()
            if (str.length != 8) return null
            LocalDate.of(
                str.substring(0, 4).toInt(),
                str.substring(4, 6).toInt(),
                str.substring(6, 8).toInt()
            )
        } catch (e: Exception) {
            null
        }
    }
}
