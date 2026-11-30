package com.farmacia.app.data

import androidx.room.*
import com.farmacia.app.model.Lembrete

@Dao
interface LembreteDao {
    @Query("SELECT * FROM lembretes ORDER BY horario ASC")
    suspend fun listarTodos(): List<Lembrete>

    @Query("SELECT * FROM lembretes WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): Lembrete?

    @Query("SELECT * FROM lembretes WHERE remedioId = :idRemedio ORDER BY horario ASC")
    suspend fun listarPorRemedio(idRemedio: Int): List<Lembrete>

    @Query("SELECT * FROM lembretes WHERE status = 1 ORDER BY horario ASC")
    suspend fun listarAtivos(): List<Lembrete>

    @Insert
    suspend fun inserir(lembrete: Lembrete): Long

    @Update
    suspend fun atualizar(lembrete: Lembrete): Int

    @Query("DELETE FROM lembretes WHERE id = :id")
    suspend fun deletarPorId(id: Int): Int

    @Query("UPDATE lembretes SET status = :status WHERE id = :id")
    suspend fun atualizarStatus(id: Int, status: Boolean): Int
}
