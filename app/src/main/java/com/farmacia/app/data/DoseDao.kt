package com.farmacia.app.data

import androidx.room.*
import com.farmacia.app.model.Dose

@Dao
interface DoseDao {
    @Query("SELECT * FROM doses ORDER BY dataHoraPrevista DESC")
    suspend fun listarTodas(): List<Dose>

    @Query("SELECT * FROM doses WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): Dose?

    @Query("SELECT COUNT(*) FROM doses WHERE remedioId = :remedioId AND (status = 'PENDENTE' OR status = 'ADIADA')")
    suspend fun contarPendentesPorRemedio(remedioId: Int): Int

    @Query("SELECT * FROM doses WHERE remedioId = :remedioId AND (status = 'PENDENTE' OR status = 'ADIADA') ORDER BY dataHoraPrevista ASC")
    suspend fun listarPendentesPorRemedio(remedioId: Int): List<Dose>

    @Query("SELECT * FROM doses WHERE status IN ('PENDENTE', 'ADIADA') ORDER BY dataHoraPrevista ASC")
    suspend fun listarPendentesEAdiada(): List<Dose>

    @Insert
    suspend fun inserir(dose: Dose): Long

    @Update
    suspend fun atualizar(dose: Dose): Int

    @Query("DELETE FROM doses WHERE id = :id")
    suspend fun deletarPorId(id: Int): Int
}
