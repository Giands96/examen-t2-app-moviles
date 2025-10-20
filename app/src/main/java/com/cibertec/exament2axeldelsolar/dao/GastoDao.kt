package com.cibertec.exament2axeldelsolar.dao
import androidx.room.*
import com.cibertec.exament2axeldelsolar.data.Gasto
import kotlinx.coroutines.flow.Flow

@Dao
interface GastoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGasto(gasto: Gasto)

    @Delete
    suspend fun deleteGasto(gasto: Gasto)

    @Query("SELECT * FROM gastos_table ORDER BY fecha DESC")
    fun getAllGastos(): Flow<List<Gasto>>

    @Query("SELECT SUM(monto) FROM gastos_table")
    fun getTotalGastos(): Flow<Double?>

    @Query("SELECT SUM(monto) FROM gastos_table WHERE categoria = :categoria AND strftime('%Y', fecha / 1000, 'unixepoch') = :anio AND strftime('%m', fecha / 1000, 'unixepoch') = :mes")
    suspend fun getTotalGastado(categoria: String, anio: String, mes: String): Double?

}