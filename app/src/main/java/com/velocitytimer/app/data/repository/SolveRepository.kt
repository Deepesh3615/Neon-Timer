package com.velocitytimer.app.data.repository

import com.velocitytimer.app.data.db.SolveDao
import com.velocitytimer.app.data.model.Solve
import kotlinx.coroutines.flow.Flow

class SolveRepository(private val dao: SolveDao) {

    /** Reactive stream — collect in ViewModels to keep UI in sync. */
    fun getAllSolvesFlow(): Flow<List<Solve>> = dao.getAllSolvesFlow()

    suspend fun getAllSolves(): List<Solve> = dao.getAllSolves()

    suspend fun addSolve(solve: Solve) = dao.insert(solve)

    suspend fun deleteSolve(solve: Solve) = dao.delete(solve)

    suspend fun clearAll() = dao.clearAll()
}
