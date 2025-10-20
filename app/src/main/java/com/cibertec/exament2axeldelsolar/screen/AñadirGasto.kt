package cibertec.exament2axeldelsolar.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cibertec.exament2axeldelsolar.data.Gasto
import com.cibertec.exament2axeldelsolar.data.RepositorioCategorias
import com.cibertec.exament2axeldelsolar.viewmodel.GastoViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AñadirGastoScreen(viewModel: GastoViewModel, onGastoAdded: () -> Unit) {
    var monto by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf(RepositorioCategorias.categorias[0]) }
    var showDatePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val selectedDate = datePickerState.selectedDateMillis?.let { Date(it) } ?: Date()
    val formattedDate = dateFormat.format(selectedDate)

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xFFFFA726), // Tono naranja
                    contentColor = Color.Black
                )
            }
        },
        topBar = {
            TopAppBar(
                title = { Text("Registrar Nuevo Gasto") },
                navigationIcon = {
                    IconButton(onClick = onGastoAdded) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = monto,
                onValueChange = { monto = it },
                label = { Text("Monto") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
            ) {
                OutlinedTextField(
                    value = "${categoria.icono} ${categoria.nombre} (Límite: S/${categoria.limiteMensual})",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    RepositorioCategorias.categorias.forEach {
                        DropdownMenuItem(
                            text = { Text("${it.icono} ${it.nombre} - Límite: S/${it.limiteMensual}") },
                            onClick = {
                                categoria = it
                                expanded = false
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = formattedDate,
                onValueChange = {},
                label = { Text("Fecha") },
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true }
            )

            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        Button(onClick = { showDatePicker = false }) {
                            Text("Aceptar")
                        }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    val montoDouble = monto.toDoubleOrNull()
                    if (montoDouble != null && descripcion.isNotBlank()) {
                        scope.launch {
                            val calendar = Calendar.getInstance().apply {
                                timeInMillis = selectedDate.time
                            }
                            val anio = calendar.get(Calendar.YEAR)
                            val mes = calendar.get(Calendar.MONTH)

                            val totalGastado = viewModel.getTotalGastadoEnMes(categoria.nombre, anio, mes)
                            val nuevoTotal = totalGastado + montoDouble

                            if (nuevoTotal > categoria.limiteMensual) {
                                snackbarHostState.showSnackbar(
                                    message = "⚠️ Has excedido el límite de ${categoria.nombre}: S/${"%.2f".format(nuevoTotal)} de S/${categoria.limiteMensual}"
                                )
                            }

                            // 3. Crear y guardar el nuevo gasto
                            val nuevoGasto = Gasto(
                                monto = montoDouble,
                                descripcion = descripcion,
                                categoria = categoria.nombre,
                                fecha = selectedDate.time
                            )
                            viewModel.insert(nuevoGasto)
                            onGastoAdded()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Gasto")
            }
        }
    }
}