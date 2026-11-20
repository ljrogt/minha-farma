package com.farmacia.app.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.farmacia.app.data.FarmaciaDatabase
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Entity(
    tableName = "doses",
    foreignKeys = [
        ForeignKey(
            entity = Remedio::class,
            parentColumns = ["id"],
            childColumns = ["remedioId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("remedioId")]
)
data class Dose(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val remedioId: Int?,
    val remedioNomeSnapshot: String,
    var descricaoDoseSnapshot: String,
    var dataHoraPrevista: String,
    var dataHoraTomada: String? = null,
    var status: String = "PENDENTE", // PENDENTE, ADIADA, TOMADA
    var qtdAdiamentos: Int = 0
) {
    // Retorna o ID da dose inserida no Room
    suspend fun registrarComId(): Int {
        return FarmaciaDatabase.instance().doseDao().inserir(this).toInt()
    }

    suspend fun registrar(): Boolean {
        return registrarComId() > 0
    }

    suspend fun alterar(): Boolean {
        return FarmaciaDatabase.instance().doseDao().atualizar(this) > 0
    }

    suspend fun deletar(): Boolean {
        return FarmaciaDatabase.instance().doseDao().deletarPorId(this.id) > 0
    }

    // + atualizarDataHora(novaDataHora : DateTime) : void
    suspend fun atualizarDataHora(novaDataHora: LocalDateTime) {
        this.dataHoraPrevista = novaDataHora.toString()
        FarmaciaDatabase.instance().doseDao().atualizar(this)
    }

    // + alterarStatus(novoStatus : String) : void
    suspend fun alterarStatus(novoStatus: String) {
        this.status = novoStatus
        if (novoStatus == "TOMADA") {
            this.dataHoraTomada = LocalDateTime.now().toString()
        }
        FarmaciaDatabase.instance().doseDao().atualizar(this)
    }

    fun dataPrevistaInput(): String {
        return try {
            LocalDateTime.parse(dataHoraPrevista)
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        } catch (e: Exception) {
            ""
        }
    }

    fun horaPrevistaInput(): String {
        return try {
            LocalDateTime.parse(dataHoraPrevista)
                .format(DateTimeFormatter.ofPattern("HH:mm"))
        } catch (e: Exception) {
            ""
        }
    }

    fun dataHoraPrevistaFormatada(): String = formatarIso(dataHoraPrevista)

    fun dataHoraTomadaFormatada(): String? = dataHoraTomada?.let { formatarIso(it) }

    private fun formatarIso(iso: String): String {
        return try {
            val dt = LocalDateTime.parse(iso)
            dt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm"))
        } catch (e: Exception) {
            iso
        }
    }
}
