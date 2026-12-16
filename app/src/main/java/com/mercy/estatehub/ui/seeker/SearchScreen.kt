package com.mercy.estatehub.ui.seeker



import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onApplyFilters: (
        String,
        String,
        String,
        Double,
        Int
    ) -> Unit
) {
    var location by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf("RENT") }
    var category by remember { mutableStateOf("APARTMENT") }
    var budget by remember { mutableStateOf("") }
    var bedrooms by remember { mutableIntStateOf(1) }

    val categories = listOf(
        "APARTMENT",
        "HOUSE",
        "BEDSITTER",
        "STUDIO",
        "LAND",
        "COMMERCIAL",
        "TOWNHOUSE"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {

        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null)
            }
            Text(
                "Search filters",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Location") },
            placeholder = { Text("e.g. Nairobi, Juja, Thika") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Purpose")

        Row {
            listOf("RENT", "SALE").forEach {
                FilterChip(
                    selected = purpose == it,
                    onClick = { purpose = it },
                    label = { Text(if (it == "RENT") "Rent" else "Buy") }
                )
                Spacer(Modifier.width(8.dp))
            }
        }

        Text("Property type")

        var expanded by remember { mutableStateOf(false) }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                label = { Text("Category") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                categories.forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = {
                            category = it
                            expanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = budget,
            onValueChange = { budget = it },
            label = { Text("Maximum budget (KSh)") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Minimum bedrooms: $bedrooms")

        Slider(
            value = bedrooms.toFloat(),
            onValueChange = { bedrooms = it.toInt() },
            valueRange = 0f..6f,
            steps = 5
        )

        Button(
            onClick = {
                onApplyFilters(
                    location,
                    purpose,
                    category,
                    budget.toDoubleOrNull() ?: 0.0,
                    bedrooms
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Apply filters")
        }
    }
}