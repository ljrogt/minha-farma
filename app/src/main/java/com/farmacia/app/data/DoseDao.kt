package com.farmacia.app.data

import androidx.room.*
import com.farmacia.app.model.Dose

@Dao
interface DoseDao {
    @Query("SELECT * FROM doses ORDER BY dataHoraPrevista DESC")
    suspend fun listarTodas(): List<Dose>

    @Query("SELECT * FROM doses WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): Dose?

    @Insert
    suspend fun inserir(dose: Dose): Long

    @Update
    suspend fun atualizar(dose: Dose): Int
}
