package com.example.practica3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.practica3.ui.theme.Practica3Theme
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Practica3Theme {
                FinanceApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceApp(viewModel: FinanceViewModel = viewModel()) {
    val transactions by viewModel.allTransactions.collectAsStateWithLifecycle(initialValue = emptyList())
    
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var isIncome by remember { mutableStateOf(true) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mi Diario de Finanzas by PIGGO") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Formulario
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Cantidad") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Categoría") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("¿Es ingreso?")
                Checkbox(checked = isIncome, onCheckedChange = { isIncome = it })
            }

            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    viewModel.addTransaction(amt, description, isIncome, category)
                    amount = ""; description = ""; category = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Transacción")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = { viewModel.seedDatabase() }) {
                    Text("Cargar 5 Registros")
                }
                
                Button(onClick = {
                    // Cambiar al menos dos registros
                    if (transactions.size >= 2) {
                        val first = transactions[0].copy(description = "MODIFICADO: " + transactions[0].description)
                        val second = transactions[1].copy(amount = transactions[1].amount + 100.0)
                        viewModel.updateTransaction(first)
                        viewModel.updateTransaction(second)
                    }
                }) {
                    Text("Modificar 2 Registros")
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Text("Historial:", style = MaterialTheme.typography.titleLarge)
            
            LazyColumn {
                items(transactions) { transaction ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            val type = if (transaction.isIncome) "Ingreso" else "Gasto"
                            val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(transaction.date))
                            Text("Monto: ${transaction.amount} ($type)")
                            Text("Descripción: ${transaction.description}")
                            Text("Categoría: ${transaction.category}")
                            Text("Fecha: $date", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
