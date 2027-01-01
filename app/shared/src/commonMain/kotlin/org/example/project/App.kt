package org.example.project

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun App() {
    val api = remember { WarehouseApi() }
    val scope = rememberCoroutineScope()
    var tasks by remember { mutableStateOf<List<PickTask>>(emptyList()) }
    var receivings by remember { mutableStateOf<List<ReceiveTask>>(emptyList()) }
    var inventory by remember { mutableStateOf<List<InventoryItem>>(emptyList()) }
    var showingReceiving by remember { mutableStateOf(false) }
    var showingInventory by remember { mutableStateOf(false) }
    val platformGreeting = remember { getPlatform().greeting }
    var loading by remember { mutableStateOf(true) }
    var busyTaskIds by remember { mutableStateOf(emptySet<String>()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(api) {
        try {
            tasks = api.getPicks()
            receivings = api.getReceivings()
            inventory = api.getInventory()
            errorMessage = null
        } catch (error: Throwable) {
            if (error is CancellationException) throw error
            errorMessage = "Could not load picks. Is the Ktor server running? ${error.message.orEmpty()}"
        } finally {
            loading = false
        }
    }
    MaterialTheme {
        Row(Modifier.fillMaxSize().background(Color(0xFFF5F6F8))) {
            Column(Modifier.width(220.dp).fillMaxHeight().background(Color(0xFF17263D)).padding(24.dp)) {
                Text("OTTO Cap", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text("VISION  /  WAREHOUSE", color = Color(0xFFB9C6D8), style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(42.dp))
                Text("OPERATIONS", color = Color(0xFF94A6BF), style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(18.dp))
                TextButton(onClick = { showingReceiving = false; showingInventory = false }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("▣  Picking", modifier = Modifier.fillMaxWidth(), color = if (!showingReceiving) Color.White else Color(0xFFB9C6D8))
                }
                TextButton(onClick = { showingReceiving = true; showingInventory = false }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("□  Receiving", modifier = Modifier.fillMaxWidth(), color = if (showingReceiving) Color.White else Color(0xFFB9C6D8))
                }
                Spacer(Modifier.height(12.dp))
                TextButton(onClick = { showingReceiving = false; showingInventory = true }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("▤  Inventory", modifier = Modifier.fillMaxWidth(), color = if (showingInventory) Color.White else Color(0xFFB9C6D8))
                }
            }
            Column(Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 28.dp)) {
                Text("Good morning, Alex", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF17263D))
                Text("Here’s what needs your attention today.", color = Color(0xFF667085))
                Spacer(Modifier.height(8.dp))
                Text(platformGreeting, style = MaterialTheme.typography.labelLarge, color = Color(0xFF18865B))
                Spacer(Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard(if (showingInventory) "ITEMS TRACKED" else if (showingReceiving) "EXPECTED" else "OPEN PICKS", if (showingInventory) inventory.size.toString() else if (showingReceiving) receivings.count { it.status == "Expected" }.toString() else tasks.count { it.status == "Ready" }.toString(), Modifier.weight(1f))
                    SummaryCard(if (showingInventory) "LOW STOCK" else "COMPLETED", if (showingInventory) inventory.count { it.onHand <= it.reorderPoint }.toString() else if (showingReceiving) receivings.count { it.status == "Received" }.toString() else tasks.count { it.status == "Picked" }.toString(), Modifier.weight(1f))
                    SummaryCard("WAREHOUSE", "Reno · DC 04", Modifier.weight(1f))
                }
                Spacer(Modifier.height(24.dp))
                Text(if (showingInventory) "Inventory" else if (showingReceiving) "Receiving queue" else "Pick queue", style = MaterialTheme.typography.titleLarge, color = Color(0xFF17263D))
                Text(if (showingInventory) "On-hand stock by SKU and warehouse location." else if (showingReceiving) "Live queue from the Ktor API · confirm a receipt to save it to SQLite." else "Live queue from the Ktor API · confirm a pick to save it to SQLite.", color = Color(0xFF667085))
                errorMessage?.let { message ->
                    Spacer(Modifier.height(8.dp))
                    Text(message, color = Color(0xFFB42318))
                    TextButton(onClick = {
                        scope.launch {
                            loading = true
                            try {
                                tasks = api.getPicks()
                                receivings = api.getReceivings()
                                inventory = api.getInventory()
                                errorMessage = null
                            } catch (error: Throwable) {
                                if (error is CancellationException) throw error
                                errorMessage = "Could not load picks. ${error.message.orEmpty()}"
                            } finally {
                                loading = false
                            }
                        }
                    }) { Text("Retry") }
                }
                Spacer(Modifier.height(12.dp))
                val visibleTasks = when {
                    showingInventory -> inventory.map { WarehouseTaskRow(it.id, it.sku, it.item, it.location, it.onHand, if (it.onHand <= it.reorderPoint) "Low stock" else "In stock", receiving = false, inventory = true, reorderPoint = it.reorderPoint) }
                    showingReceiving -> receivings.map { WarehouseTaskRow(it.id, it.shipment, it.item, it.location, it.quantity, it.status, true) }
                    else -> tasks.map { WarehouseTaskRow(it.id, it.order, it.item, it.location, it.quantity, it.status, false) }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (loading && visibleTasks.isEmpty()) {
                        item { Text(if (showingInventory) "Loading inventory…" else if (showingReceiving) "Loading receiving tasks…" else "Loading picks…", color = Color(0xFF667085)) }
                    }
                    if (!loading && visibleTasks.isEmpty() && errorMessage == null) {
                        item { Text(if (showingInventory) "No inventory found." else if (showingReceiving) "No receiving tasks found." else "No pick tasks found.", color = Color(0xFF667085)) }
                    }
                    items(visibleTasks, key = { it.id }) { task ->
                        Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(task.id + "  ·  " + task.reference, style = MaterialTheme.typography.labelLarge, color = Color(0xFF667085))
                                    Spacer(Modifier.height(4.dp))
                                    Text(task.item, style = MaterialTheme.typography.titleMedium, color = Color(0xFF17263D))
                                    Text(if (task.inventory) "Location ${task.location}     On hand ${task.quantity}     Reorder at ${task.reorderPoint}" else "Location ${task.location}     Qty ${task.quantity}", color = Color(0xFF667085))
                                }
                                val ready = if (task.receiving) task.status == "Expected" else task.status == "Ready"
                                if (task.inventory) Text(task.status, color = if (task.status == "Low stock") Color(0xFFB42318) else Color(0xFF18865B))
                                else if (ready) Button(
                                    enabled = task.id !in busyTaskIds,
                                    onClick = {
                                        busyTaskIds = busyTaskIds + task.id
                                        errorMessage = null
                                        scope.launch {
                                            try {
                                                if (!task.receiving) {
                                                    val updatedTask = api.completePick(task.id, "Alex")
                                                    tasks = tasks.map { if (it.id == updatedTask.id) updatedTask else it }
                                                } else {
                                                    val updatedTask = api.completeReceiving(task.id, "Alex")
                                                    receivings = receivings.map { if (it.id == updatedTask.id) updatedTask else it }
                                                }
                                                inventory = api.getInventory()
                                            } catch (error: Throwable) {
                                                if (error is CancellationException) throw error
                                                errorMessage = "Could not save ${if (task.receiving) "receipt" else "pick"} ${task.id}. ${error.message.orEmpty()}"
                                            } finally {
                                                busyTaskIds = busyTaskIds - task.id
                                            }
                                        }
                                    },
                                ) { Text(if (task.id in busyTaskIds) "Saving…" else if (task.receiving) "Confirm receipt" else "Confirm pick") }
                                else Text(if (task.receiving) "✓ Received" else "✓ Picked", color = Color(0xFF18865B))
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class WarehouseTaskRow(val id: String, val reference: String, val item: String, val location: String, val quantity: Int, val status: String, val receiving: Boolean, val inventory: Boolean = false, val reorderPoint: Int = 0)

@Composable
private fun SummaryCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF667085))
            Spacer(Modifier.height(5.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = Color(0xFF17263D))
        }
    }
}
