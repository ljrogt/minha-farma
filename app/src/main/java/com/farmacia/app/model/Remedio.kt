package com.farmacia.app.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.farmacia.app.data.FarmaciaDatabase
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.Locale

@Entity(tableName = "remedios")
data class Remedio(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nome: String,
    val lote: String,
    val dosagem: Double,
    val frequenciaHoras: Int,
    var qtdEstoque: Double,
    val estoqueMin: Double,
    val validade: Int, // Formato AAAAMMDD
    val diasAlertaValidade: Int = 30,
    val usoContinuo: Boolean = false,
    val ehLiquido: Boolean = false,
    val concentracaoMgMl: Double = 0.0
) {
    companion object {
        suspend fun gerenciar(id: Int): Remedio? {
            return FarmaciaDatabase.dao().buscarPorId(id)
        }

        fun parseDataValidade(validadeInt: Int): LocalDate? {
            return try {
                val str = validadeInt.toString()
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

        fun formatarDecimal(valor: Double): String {
            return if (valor % 1.0 == 0.0) {
                valor.toInt().toString()
            } else {
                String.format(Locale.US, "%.2f", valor).trimEnd('0').trimEnd('.')
            }
        }
    }

    suspend fun cadastrar(): Boolean {
        return FarmaciaDatabase.dao().inserir(this) > 0
    }

    suspend fun alterar(): Boolean {
        return FarmaciaDatabase.dao().atualizar(this) > 0
    }

    suspend fun deletar(): Boolean {
        return FarmaciaDatabase.dao().deletar(this) > 0
    }

    suspend fun reduzirEstoque(quantidadeDose: Double = 1.0): Boolean {
        if (qtdEstoque <= 0.0 || qtdEstoque < quantidadeDose) return false
        qtdEstoque -= quantidadeDose
        return alterar()
    }

    fun estoqueBaixo(): Boolean {
        return usoContinuo && qtdEstoque > 0.0 && qtdEstoque <= estoqueMin
    }

    fun estoqueZerado(): Boolean {
        return qtdEstoque <= 0.0
    }

    fun validadeProxima(dataAtual: LocalDateTime = LocalDateTime.now()): Boolean {
        val dataVal = parseDataValidade(validade) ?: return false
        val diasRestantes = ChronoUnit.DAYS.between(dataAtual.toLocalDate(), dataVal)
        return diasRestantes <= diasAlertaValidade
    }

    fun calcularVolumeLiquidoMl(): Double? {
        if (!ehLiquido || concentracaoMgMl <= 0.0) return null
        return dosagem / concentracaoMgMl
    }

    fun validadeFormatada(): String {
        val str = validade.toString().padStart(8, '0')
        return if (str.length == 8) {
            "${str.substring(6, 8)}/${str.substring(4, 6)}/${str.substring(0, 4)}"
        } else {
            validade.toString()
        }
    }
}
