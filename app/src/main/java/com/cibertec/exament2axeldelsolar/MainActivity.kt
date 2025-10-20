package com.cibertec.exament2axeldelsolar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cibertec.exament2axeldelsolar.screen.AñadirGastoScreen
import com.cibertec.exament2axeldelsolar.dao.DatabaseProvider
import com.cibertec.exament2axeldelsolar.data.Gasto
import com.cibertec.exament2axeldelsolar.data.RepositorioCategorias
import com.cibertec.exament2axeldelsolar.repository.GastoRepository
import com.cibertec.exament2axeldelsolar.ui.theme.Exament2axeldelsolarTheme
import com.cibertec.exament2axeldelsolar.viewmodel.GastoViewModel
import kotlinx.coroutines.launch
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
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "main") {
                    composable("main") {
                        MainScreen(viewModel, onAddClick = { navController.navigate("add") })
                    }
                    composable("add") {
                        AñadirGastoScreen(viewModel, onGastoAdded = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: GastoViewModel, onAddClick: () -> Unit) {
    val gastos by viewModel.gastos.collectAsStateWithLifecycle(initialValue = emptyList())
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showBottomSheet by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var gastoToDelete by remember { mutableStateOf<Gasto?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Gastos") },
                actions = {
                    IconButton(onClick = onAddClick) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Añadir Gasto"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = {
                    showBottomSheet = false
                    gastoToDelete = null
                }
            ) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    ListItem(
                        headlineContent = { Text("🗑️ Eliminar") },
                        modifier = Modifier.clickable {
                            showBottomSheet = false
                            showDeleteConfirmDialog = true
                        }
                    )
                    ListItem(
                        headlineContent = { Text("✕ Cancelar") },
                        modifier = Modifier.clickable {
                            showBottomSheet = false
                            gastoToDelete = null
                        }
                    )
                }
            }
        }

        if (showDeleteConfirmDialog) {
            val gasto = gastoToDelete
            if (gasto != null) {
                AlertDialog(
                    onDismissRequest = {
                        showDeleteConfirmDialog = false
                        gastoToDelete = null
                    },
                    title = { Text("Confirmar Eliminación") },
                    text = { Text("¿Eliminar este gasto de S/ ${gasto.monto}?") },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.delete(gasto)
                                showDeleteConfirmDialog = false
                                gastoToDelete = null
                                scope.launch {
                                    snackbarHostState.showSnackbar("🗑️ Gasto eliminado")
                                }
                            }
                        ) {
                            Text("Eliminar")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(onClick = {
                            showDeleteConfirmDialog = false
                            gastoToDelete = null
                        }) {
                            Text("Cancelar")
                        }
                    }
                )
            }
        }

        Column(modifier = Modifier.padding(padding)) {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(gastos, key = { it.id }) { gasto ->
                    GastoItem(gasto = gasto, onClick = {
                        gastoToDelete = it
                        showBottomSheet = true
                    })
                }
            }

            // Total General
            val totalGastos = gastos.sumOf { it.monto }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total: -S/${String.format("%.2f", totalGastos)}",
                    color = Color.Red,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }
    }
}

@Composable
fun GastoItem(gasto: Gasto, onClick: (Gasto) -> Unit) {
    val categoria = RepositorioCategorias.getCategoriaPorNombre(gasto.categoria)
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val fecha = sdf.format(Date(gasto.fecha))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick(gasto) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(categoria?.icono ?: "❓", fontSize = 24.sp)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                gasto.descripcion?.let { Text(it, fontWeight = FontWeight.Bold) }
                Text(fecha, fontSize = 12.sp, color = Color.Gray)
            }
            Text(
                text = "S/ ${String.format("%.2f", gasto.monto)}",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
