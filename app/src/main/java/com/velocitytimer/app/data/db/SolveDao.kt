package com.velocitytimer.app.data.db

import androidx.room.*
import com.velocitytimer.app.data.model.Solve
import kotlinx.coroutines.flow.Flow

@Dao
interface SolveDao {

    /** Live stream of every solve, newest-first — drives all stat recalculation. */
    @Query("SELECT * FROM solves ORDER BY createdAt ASC")
    fun getAllSolvesFlow(): Flow<List<Solve>>

    @Query("SELECT * FROM solves ORDER BY createdAt ASC")
    suspend fun getAllSolves(): List<Solve>

    @Query("SELECT * FROM solves ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecentSolves(limit: Int = 50): List<Solve>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(solve: Solve)

    @Delete
    suspend fun delete(solve: Solve)

    @Query("DELETE FROM solves")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM solves")
    suspend fun count(): Int
}
