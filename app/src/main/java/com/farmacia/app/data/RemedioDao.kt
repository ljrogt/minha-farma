package com.farmacia.app.data

import androidx.room.*
import com.farmacia.app.model.Remedio

@Dao
interface RemedioDao {
    @Query("SELECT * FROM remedios ORDER BY id DESC")
    suspend fun listarTodos(): List<Remedio>

    @Query("SELECT * FROM remedios WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): Remedio?

    @Query("SELECT COUNT(*) FROM remedios WHERE LOWER(TRIM(nome)) = LOWER(TRIM(:nome)) AND id != :idIgnorar")
    suspend fun contarPorNome(nome: String, idIgnorar: Int = 0): Int

    @Insert
    suspend fun inserir(remedio: Remedio): Long

    @Update
    suspend fun atualizar(remedio: Remedio): Int

    @Delete
    suspend fun deletar(remedio: Remedio): Int
}
