package com.cibertec.exament2axeldelsolar.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gastos_table")
data class Gasto (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val monto: Double,
    val descripcion: String?,
    val fecha: Long,
    val categoria: String
)