package com.farmacia.app.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.farmacia.app.data.FarmaciaDatabase
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Entity(
    tableName = "lembretes",
    foreignKeys = [
        ForeignKey(
            entity = Remedio::class,
            parentColumns = ["id"],
            childColumns = ["remedioId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("remedioId")]
)
data class Lembrete(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val remedioId: Int,
    val horario: String,       // Formato HH:mm (ex: "08:00")
    val mensagem: String,
    var status: Boolean = true,
    val dataInicio: String,    // ISO DateTime
    val dataFim: String,       // ISO DateTime
    val qtdDias: Int,
    val tipo: String           // "Horário Fixo", "Intervalo em Horas", "Dias da Semana"
) {
    companion object {
        // + consultar(idLembrete : int) : Lembrete
        suspend fun consultar(idLembrete: Int): Lembrete? {
            return FarmaciaDatabase.instance().lembreteDao().buscarPorId(idLembrete)
        }

        // + consultarPorRemedio(idRemedio : int) : List<Lembrete>
        suspend fun consultarPorRemedio(idRemedio: Int): List<Lembrete> {
            return FarmaciaDatabase.instance().lembreteDao().listarPorRemedio(idRemedio)
        }
    }

    // Retorna o ID gerado pelo Room para agendar o alarme corretamente
    suspend fun cadastrarComId(lembrete: Lembrete = this): Int {
        return FarmaciaDatabase.instance().lembreteDao().inserir(lembrete).toInt()
    }

    // + cadastrar(lembrete : Lembrete) : boolean (Passo 5 do SD07)
    suspend fun cadastrar(lembrete: Lembrete = this): Boolean {
        return cadastrarComId(lembrete) > 0
    }

    // + alterar(lembrete : Lembrete) : boolean
    suspend fun alterar(lembrete: Lembrete = this): Boolean {
        return FarmaciaDatabase.instance().lembreteDao().atualizar(lembrete) > 0
    }

    // + apagar(id : int) : boolean
    suspend fun apagar(id: Int = this.id): Boolean {
        return FarmaciaDatabase.instance().lembreteDao().deletarPorId(id) > 0
    }

    // + alterarStatus(status : boolean) : boolean
    suspend fun alterarStatus(novoStatus: Boolean): Boolean {
        this.status = novoStatus
        return FarmaciaDatabase.instance().lembreteDao().atualizarStatus(this.id, novoStatus) > 0
    }

    fun periodoFormatado(): String {
        return try {
            val inicio = LocalDateTime.parse(dataInicio).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            val fim = LocalDateTime.parse(dataFim).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            "$inicio até $fim ($qtdDias dias)"
        } catch (e: Exception) {
            "$qtdDias dias"
        }
    }
}
