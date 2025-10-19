package com.cibertec.exament2axeldelsolar.dao

import android.content.Context
import androidx.room.*
import com.cibertec.exament2axeldelsolar.data.Gasto

// ! Clase abstracta para representar la base de datos de la aplicación
@Database(entities = [Gasto::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gastoDao(): GastoDao


}