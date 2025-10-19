package com.cibertec.exament2axeldelsolar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cibertec.exament2axeldelsolar.screen.registrarGasto
import com.cibertec.exament2axeldelsolar.dao.DatabaseProvider
import com.cibertec.exament2axeldelsolar.data.Gasto
import com.cibertec.exament2axeldelsolar.data.RepositorioCategorias
import com.cibertec.exament2axeldelsolar.repository.GastoRepository
import com.cibertec.exament2axeldelsolar.ui.theme.Exament2axeldelsolarTheme
import com.cibertec.exament2axeldelsolar.viewmodel.GastoViewModel
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = DatabaseProvider.getDatabase(applicationContext)
        val repositorio = GastoRepository(db.gastoDao())
        val factory = GastoViewModel.GastoViewModelFact(repositorio)
        val viewModel = ViewModelProvider(this, factory)[GastoViewModel::class.java]

        setContent {
            Exament2axeldelsolarTheme(dynamicColor = false) {
                MainScreen(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: GastoViewModel ) {
    var showDialog by remember { mutableStateOf(false) }
    val gastos by viewModel.gastos.collectAsStateWithLifecycle()

    Scaffold(

        topBar = { TopAppBar(title = { Text("Mis Finanzas - Examen T2 Axel Del Solar") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Añadir Gasto")
            }
        }
    ) { padding ->
        if (showDialog) {
            registrarGasto(
                onAdd = { gasto ->
                    viewModel.insert(gasto)
                    showDialog = false
                },
                onDismiss = { showDialog = false }
            )
        }

        LazyColumn(modifier = Modifier.padding(padding)) {
            items(gastos) { gasto ->
                GastoItem(gasto = gasto, onDelete = { viewModel.delete(it) })

            }
        }
    }
}

@Composable
fun GastoItem(gasto: Gasto, onDelete: (Gasto) -> Unit) {
    val categoria = RepositorioCategorias.getCategoriaPorNombre(gasto.categoria)
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val fecha = sdf.format(Date(gasto.fecha))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(categoria?.icono ?: "❓", fontSize = 24.sp)
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(gasto.descripcion ?: "", fontWeight = FontWeight.Bold)
            Text(fecha, fontSize = 12.sp, color = Color.Gray)
        }
        Text(
            text = "S/ ${gasto.monto}",
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        IconButton(onClick = { onDelete(gasto) }) {
            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
        }
    }
}
