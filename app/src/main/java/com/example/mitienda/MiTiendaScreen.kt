package com.example.mitienda

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

private const val TAG = "MiTienda"

data class Producto(
    val id: Int,
    val nombre: String,
    val comprado: Boolean = false
)

@Composable
fun MiTiendaScreen() {
    val productos = remember { mutableStateListOf<Producto>() }
    var siguienteId by remember { mutableIntStateOf(0) }
    var nombre by rememberSaveable { mutableStateOf("") }

    val pendientes = productos.count { !it.comprado }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.screen_margin))
        ) {
            Text(
                text = pluralStringResource(R.plurals.pending_products, pendientes, pendientes),
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text(stringResource(R.string.product_label)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = {
                    val limpio = nombre.trim()
                    if (limpio.isNotEmpty()) {
                        productos.add(Producto(siguienteId++, limpio))
                        Log.d(TAG, "Producto añadido: $limpio")
                    }
                    nombre = ""
                }) {
                    Text(stringResource(R.string.add_button))
                }
            }

            Spacer(Modifier.height(8.dp))

            if (productos.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.empty_list_message))
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(productos, key = { it.id }) { producto ->
                        ProductoCard(
                            producto = producto,
                            onToggle = {
                                val i = productos.indexOfFirst { it.id == producto.id }
                                if (i >= 0) productos[i] = producto.copy(comprado = !producto.comprado)
                            },
                            onDelete = {
                                productos.remove(producto)
                                Log.d(TAG, "Producto eliminado: ${producto.nombre}")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductoCard(producto: Producto, onToggle: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 80.dp)
                .padding(12.dp)
        ) {
            Text(
                text = producto.nombre,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(end = 56.dp)
            )
            Icon(
                imageVector = if (producto.comprado) Icons.Filled.CheckCircle
                else Icons.Outlined.CheckCircle,
                contentDescription = stringResource(
                    if (producto.comprado) R.string.icon_bought else R.string.icon_pending
                ),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.TopEnd)
            )
            IconButton(
                onClick = onDelete,
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.icon_delete)
                )
            }
        }
    }
}