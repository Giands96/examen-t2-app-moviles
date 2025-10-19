package com.cibertec.exament2axeldelsolar.data

import androidx.compose.ui.graphics.Color

data class Categoria (
    val nombre:String,
    var icono: String,
    val limiteMensual: Double,
    val color: Color
)

object RepositorioCategorias {
    val categorias = listOf(
        Categoria("Alimentacion","🍽️", 800.00,Color(0xFFF44336)),
        Categoria("Transporte","🚌", 300.00,Color(0xFFE91E63)),
        Categoria("Entrenamiento","🎞️", 500.00, Color(0xFF0529DD)),
        Categoria("Vivienda","🏠",1000.00, Color(0xFF009688)),
        Categoria("Salud", "💊", 200.00, Color(0xFF4CAF50)),
        Categoria("Café/Bebidas", "☕", 150.00, Color(0xFF795548)), // Café
        Categoria("Compras", "🛒",500.00, Color(0xFFFF9800)), // Naranja
        Categoria("Otros", "📦",300.00, Color(0xFF9E9E9E))
    )

    fun getCategoriaPorNombre(nombre: String): Categoria?{
        return categorias.find {it.nombre == nombre}
    }

}