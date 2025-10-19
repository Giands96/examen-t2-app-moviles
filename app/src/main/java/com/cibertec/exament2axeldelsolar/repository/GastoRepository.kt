package com.cibertec.exament2axeldelsolar.repository

import com.cibertec.exament2axeldelsolar.dao.GastoDao
import com.cibertec.exament2axeldelsolar.data.Gasto
import kotlinx.coroutines.flow.Flow

class GastoRepository(private val dao: GastoDao){
    fun getAllGastos(): Flow<List<Gasto>> = dao.getAllGastos()

    fun getTotalGastos(): Flow<Double?> = dao.getTotalGastos()

    suspend fun insertGasto(gasto: Gasto) = dao.insertGasto(gasto)

    suspend fun deleteGasto(gasto: Gasto) = dao.deleteGasto(gasto)
}