package com.cibertec.exament2axeldelsolar.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cibertec.exament2axeldelsolar.dao.GastoDao
import com.cibertec.exament2axeldelsolar.data.Gasto
import com.cibertec.exament2axeldelsolar.repository.GastoRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch


class GastoViewModel (private val repository: GastoRepository): ViewModel() {
    val gastos: StateFlow<List<Gasto>> = repository.getAllGastos().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    suspend fun getTotalGastadoEnMes(categoria: String, anio: Int, mes: Int): Double {
        return repository.getTotalGastado(categoria, anio, mes)
    }

    fun insert(gasto:Gasto) {
        viewModelScope.launch{
            repository.insertGasto(gasto)
        }
    }

    fun delete(gasto:Gasto) {
        viewModelScope.launch{
            repository.deleteGasto(gasto)
        }
    }

    class GastoViewModelFact(private val repository: GastoRepository): ViewModelProvider.Factory{
        override fun <T:ViewModel> create(modelClass: Class<T>):T {
            if (modelClass.isAssignableFrom(GastoViewModel::class.java)){
                @Suppress("UNCHECKED_CAST")
                return GastoViewModel(repository) as T
            }
            throw IllegalArgumentException("ViewModel Unknown")
        }
    }

}