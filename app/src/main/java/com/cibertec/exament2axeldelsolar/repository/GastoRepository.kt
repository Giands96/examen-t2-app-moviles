package com.cibertec.exament2axeldelsolar.repository

import com.cibertec.exament2axeldelsolar.dao.GastoDao
import com.cibertec.exament2axeldelsolar.data.Gasto
import kotlinx.coroutines.flow.Flow

class GastoRepository(private val dao: GastoDao){
    fun getAllGastos(): Flow<List<Gasto>> = dao.getAllGastos()

    fun getTotalGastos(): Flow<Double?> = dao.getTotalGastos()

    suspend fun insertGasto(gasto: Gasto) = dao.insertGasto(gasto)

    suspend fun deleteGasto(gasto: Gasto) = dao.deleteGasto(gasto)

    suspend fun getTotalGastado(categoria: String, anio: Int, mes: Int): Double {
        // El mes de Calendar (0-11) se convierte a formato SQL (01-12)
        val anioStr = anio.toString()
        val mesStr = (mes + 1).toString().padStart(2, '0') // Asegura dos dígitos, ej: "09"

        // Llama al DAO y devuelve 0.0 si el resultado es nulo (no hay gastos)
        return dao.getTotalGastado(categoria, anioStr, mesStr) ?: 0.0
    }
}