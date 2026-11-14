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
    val descricaoDoseSnapshot: String,
    var dataHoraPrevista: String,
    var dataHoraTomada: String? = null,
    var status: String = "PENDENTE", // PENDENTE, ADIADA, TOMADA
    var qtdAdiamentos: Int = 0
) {
    suspend fun registrar(): Boolean {
        return FarmaciaDatabase.instance().doseDao().inserir(this) > 0
    }

    suspend fun atualizarDataHora(novaDataHora: LocalDateTime) {
        this.dataHoraPrevista = novaDataHora.toString()
        FarmaciaDatabase.instance().doseDao().atualizar(this)
    }

    suspend fun alterarStatus(novoStatus: String) {
        this.status = novoStatus
        if (novoStatus == "TOMADA") {
            this.dataHoraTomada = LocalDateTime.now().toString()
        }
        FarmaciaDatabase.instance().doseDao().atualizar(this)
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
