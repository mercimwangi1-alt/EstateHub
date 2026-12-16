package com.mercy.estatehub.ui.seeker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mercy.estatehub.data.model.Property
import com.mercy.estatehub.ui.components.PropertyCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    properties: List<Property>,
    onBack: () -> Unit,
    onPropertyClick: (String) -> Unit,
    onFilters: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf("ALL") }

    val filteredProperties = properties.filter { property ->
        val matchesQuery =
            property.title.contains(query, ignoreCase = true) ||
                    property.location.contains(query, ignoreCase = true)

        val matchesPurpose =
            purpose == "ALL" || property.purpose == purpose

        matchesQuery && matchesPurpose
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Explore Properties") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                },
                actions = {
                    IconButton(onClick = onFilters) {
                        Icon(Icons.Default.Search, "Filters")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Search by location or title")
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, null)
                },
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL", "RENT", "SALE").forEach { option ->
                    FilterChip(
                        selected = purpose == option,
                        onClick = { purpose = option },
                        label = {
                            Text(
                                when (option) {
                                    "ALL" -> "All"
                                    "RENT" -> "Rent"
                                    else -> "Buy"
                                }
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text("${filteredProperties.size} properties found")

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(filteredProperties) { property ->
                    PropertyCard(property) {
                        onPropertyClick(property.propertyId)
                    }
                }
            }
        }
    }
}