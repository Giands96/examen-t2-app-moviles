package cibertec.exament2axeldelsolar.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cibertec.exament2axeldelsolar.data.Gasto
import com.cibertec.exament2axeldelsolar.data.RepositorioCategorias

// Lista de categorías predefinida
val repositorioCategorias = listOf("Alimentación", "Transporte", "Ocio", "Vivienda", "Salud", "Otros")

@OptIn(ExperimentalMaterial3Api::class) // Necesario para ExposedDropdownMenuBox
@Composable
fun registrarGasto(
    onAdd: (Gasto) -> Unit,
    onDismiss: () -> Unit,
    gasto: Gasto? = null
) {

    val categoriasDisponibles = RepositorioCategorias.categorias.map{it.nombre}

    // ESTADOS DEL FORMULARIO
    var monto by remember { mutableStateOf(gasto?.monto?.toString() ?: "") }
    var categoriaSeleccionada by remember { mutableStateOf(gasto?.categoria ?: categoriasDisponibles.first()) }
    var descripcion by remember { mutableStateOf(gasto?.descripcion ?: "") }

    // ESTADO PARA EL DROPDOWN
    var isCategoriaExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (gasto == null) "Ingresar nuevo Gasto" else "Editar Gasto") },
        text = {
            Column {
                OutlinedTextField(
                    value = monto,
                    onValueChange = { monto = it },
                    label = { Text("Monto S/. ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripcion: ") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))

                // --- IMPLEMENTACIÓN DEL DROPDOWN MENU ---
                Box(modifier = Modifier.fillMaxWidth()) {
                    ExposedDropdownMenuBox(
                        expanded = isCategoriaExpanded,
                        onExpandedChange = { isCategoriaExpanded = it }
                    ) {
                        // Campo de texto que muestra la selección actual
                        OutlinedTextField(
                            value = categoriaSeleccionada,
                            onValueChange = {}, // No hacemos nada aquí, la selección es por el menú
                            readOnly = true, // El usuario no puede escribir, solo seleccionar
                            label = { Text("Categoría") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = isCategoriaExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor() // Ancla el menú al TextField
                                .fillMaxWidth()
                        )

                        // Menú con las opciones
                        ExposedDropdownMenu(
                            expanded = isCategoriaExpanded,
                            onDismissRequest = { isCategoriaExpanded = false }
                        ) {

                            categoriasDisponibles.forEach { categoria ->
                                DropdownMenuItem(
                                    text = { Text(categoria) },
                                    onClick = {
                                        categoriaSeleccionada = categoria
                                        isCategoriaExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amountValue = monto.toDoubleOrNull() ?: 0.0
                    // ✅ CORREGIDO: La descripción es opcional
                    if (amountValue > 0) {
                        onAdd(
                            Gasto(
                                id = gasto?.id ?: 0,
                                monto = amountValue,
                                // ✅ Usa la categoría como descripción si está vacío
                                descripcion = if (descripcion.isNotBlank()) descripcion else categoriaSeleccionada,
                                categoria = categoriaSeleccionada,
                                fecha = System.currentTimeMillis()
                            )
                        )
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}
