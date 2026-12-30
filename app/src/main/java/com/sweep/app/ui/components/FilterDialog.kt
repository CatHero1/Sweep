package com.sweep.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sweep.app.data.DateFilter
import com.sweep.app.data.SizeFilter
import com.sweep.app.data.SortOrder

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterDialog(
    sortOrder: SortOrder,
    dateFilter: DateFilter,
    sizeFilter: SizeFilter,
    onSort: (SortOrder) -> Unit,
    onDate: (DateFilter) -> Unit,
    onSize: (SizeFilter) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
        title = { Text("Sort & filter") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Section("Order")
                ChipRow {
                    SortOrder.entries.forEach { o ->
                        FilterChip(selected = sortOrder == o, onClick = { onSort(o) }, label = { Text(o.label) })
                    }
                }
                Spacer(Modifier.height(12.dp))

                Section("Date added")
                ChipRow {
                    DateFilter.entries.forEach { d ->
                        FilterChip(selected = dateFilter == d, onClick = { onDate(d) }, label = { Text(d.label) })
                    }
                }
                Spacer(Modifier.height(12.dp))

                Section("Size on device")
                ChipRow {
                    SizeFilter.entries.forEach { s ->
                        FilterChip(selected = sizeFilter == s, onClick = { onSize(s) }, label = { Text(s.label) })
                    }
                }
            }
        }
    )
}

@Composable
private fun Section(title: String) {
    Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(6.dp))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) { content() }
}
