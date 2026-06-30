package com.goldrate.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.goldrate.domain.engine.GoldRateEngine
import com.goldrate.domain.model.GoldRateSnapshot
import com.goldrate.presentation.viewmodel.GoldRateViewModel
import com.goldrate.util.FormatUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val dateFmt = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatesDashboardScreen(viewModel: GoldRateViewModel = hiltViewModel()) {
    val rates by viewModel.rates.collectAsState()
    var showSaveDialog by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Gold & Silver Rates") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showSaveDialog = true }) {
                Icon(Icons.Default.BookmarkAdd, "Save snapshot")
            }
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Per gram (₹)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            RateCard("24K Gold", rates.gold24kPerGram)
            RateCard("22K Gold", rates.gold22kPerGram)
            RateCard("18K Gold", rates.gold18kPerGram)
            RateCard("Silver", rates.silverPerGram)
            Text(
                "Update rates in Settings. 1 tola = ${GoldRateEngine.TOLA_GRAMS}g",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save rate snapshot") },
            text = {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.saveSnapshot(note.ifBlank { null })
                    note = ""
                    showSaveDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun RateCard(label: String, rate: Double) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text(
                FormatUtils.currency(rate),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoldCalculatorScreen(viewModel: GoldRateViewModel = hiltViewModel()) {
    val calc by viewModel.calculator.collectAsState()
    val price by viewModel.priceResult.collectAsState()
    val compare by viewModel.compareResult.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Price Calculator") }) }) { padding ->
        LazyColumn(
            Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !calc.isSilver,
                        onClick = { viewModel.updateCalculator { it.copy(isSilver = false) } },
                        label = { Text("Gold") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = calc.isSilver,
                        onClick = { viewModel.updateCalculator { it.copy(isSilver = true) } },
                        label = { Text("Silver") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                OutlinedTextField(
                    value = calc.weight,
                    onValueChange = { viewModel.updateCalculator { s -> s.copy(weight = it) } },
                    label = { Text("Weight") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoldRateEngine.WeightUnit.entries.forEach { unit ->
                        FilterChip(
                            selected = calc.unit == unit,
                            onClick = { viewModel.updateCalculator { it.copy(unit = unit) } },
                            label = { Text(unit.label) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            if (!calc.isSilver) {
                item {
                    Text("Purity", style = MaterialTheme.typography.labelLarge)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GoldRateEngine.GoldPurity.entries.forEach { purity ->
                            FilterChip(
                                selected = calc.purity == purity,
                                onClick = { viewModel.updateCalculator { it.copy(purity = purity) } },
                                label = { Text(purity.label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            item {
                price?.let { result ->
                    Card(
                        Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Total Price", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            ResultRow("Weight", "${FormatUtils.number(result.weightGrams)} g")
                            ResultRow("Rate/gram", FormatUtils.currency(result.ratePerGram))
                            ResultRow("Total", FormatUtils.currency(result.totalPrice))
                        }
                    }
                }
            }
            if (!calc.isSilver) {
                item {
                    compare?.let { c ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("24K vs 22K Compare", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                ResultRow("24K price", FormatUtils.currency(c.price24k))
                                ResultRow("22K price", FormatUtils.currency(c.price22k))
                                ResultRow("Difference", FormatUtils.currency(c.difference))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceHistoryScreen(viewModel: GoldRateViewModel = hiltViewModel()) {
    val history by viewModel.history.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Price History") }) }) { padding ->
        if (history.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No saved snapshots yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                Modifier.padding(padding).padding(16.dp).fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(history, key = { it.id }) { entry ->
                    HistoryCard(entry, onDelete = { viewModel.deleteSnapshot(entry.id) })
                }
            }
        }
    }
}

@Composable
private fun HistoryCard(entry: GoldRateSnapshot, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(dateFmt.format(Date(entry.savedAt)), fontWeight = FontWeight.SemiBold)
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
            entry.note?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            Text("24K: ${FormatUtils.currency(entry.gold24kPerGram)}/g")
            Text("22K: ${FormatUtils.currency(entry.gold22kPerGram)}/g")
            Text("18K: ${FormatUtils.currency(entry.gold18kPerGram)}/g")
            Text("Silver: ${FormatUtils.currency(entry.silverPerGram)}/g")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoldRateSettingsScreen(viewModel: GoldRateViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Rate Settings") }) }) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Edit rates per gram (₹)", style = MaterialTheme.typography.titleSmall)
            OutlinedTextField(
                value = settings.gold24k,
                onValueChange = { viewModel.updateSettings { s -> s.copy(gold24k = it) } },
                label = { Text("24K Gold") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = settings.gold22k,
                onValueChange = { viewModel.updateSettings { s -> s.copy(gold22k = it) } },
                label = { Text("22K Gold") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = settings.gold18k,
                onValueChange = { viewModel.updateSettings { s -> s.copy(gold18k = it) } },
                label = { Text("18K Gold") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = settings.silver,
                onValueChange = { viewModel.updateSettings { s -> s.copy(silver = it) } },
                label = { Text("Silver") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            settings.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (settings.saved) {
                Text("Rates saved", color = MaterialTheme.colorScheme.primary)
            }
            Button(onClick = { viewModel.saveRates() }, modifier = Modifier.fillMaxWidth()) {
                Text("Save Rates")
            }
        }
    }
}
