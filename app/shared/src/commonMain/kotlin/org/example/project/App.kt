package org.example.project

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun App() {
    var tasks by remember { mutableStateOf(DemoPickTasks.tasks) }
    MaterialTheme {
        Row(Modifier.fillMaxSize().background(Color(0xFFF5F6F8))) {
            Column(Modifier.width(220.dp).fillMaxHeight().background(Color(0xFF17263D)).padding(24.dp)) {
                Text("STAPLES", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text("VISION  /  WAREHOUSE", color = Color(0xFFB9C6D8), style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(42.dp))
                Text("OPERATIONS", color = Color(0xFF94A6BF), style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(18.dp))
                Text("▣  Picking", color = Color.White, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                Text("□  Receiving", color = Color(0xFFB9C6D8))
                Spacer(Modifier.height(12.dp))
                Text("□  Inventory", color = Color(0xFFB9C6D8))
            }
            Column(Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 28.dp)) {
                Text("Good morning, Alex", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF17263D))
                Text("Here’s what needs your attention today.", color = Color(0xFF667085))
                Spacer(Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard("OPEN PICKS", tasks.count { it.status == "Ready" }.toString(), Modifier.weight(1f))
                    SummaryCard("COMPLETED", tasks.count { it.status == "Picked" }.toString(), Modifier.weight(1f))
                    SummaryCard("WAREHOUSE", "Reno · DC 04", Modifier.weight(1f))
                }
                Spacer(Modifier.height(24.dp))
                Text("Pick queue", style = MaterialTheme.typography.titleLarge, color = Color(0xFF17263D))
                Text("Work through assigned items and confirm each pick.", color = Color(0xFF667085))
                Spacer(Modifier.height(12.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(tasks, key = { it.id }) { task ->
                        Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(task.id + "  ·  " + task.order, style = MaterialTheme.typography.labelLarge, color = Color(0xFF667085))
                                    Spacer(Modifier.height(4.dp))
                                    Text(task.item, style = MaterialTheme.typography.titleMedium, color = Color(0xFF17263D))
                                    Text("Location ${task.location}     Qty ${task.quantity}", color = Color(0xFF667085))
                                }
                                if (task.status == "Ready") Button(onClick = {
                                    tasks = tasks.map { if (it.id == task.id) it.copy(status = "Picked") else it }
                                }) { Text("Confirm pick") } else Text("✓ Picked", color = Color(0xFF18865B))
                            }
                        }
                    }
                }
            }
        }
    }
}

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
