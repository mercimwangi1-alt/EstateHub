package com.mercy.estatehub.ui.seeker


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import com.mercy.estatehub.data.model.Property
import com.mercy.estatehub.ui.components.PropertyCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    properties: List<Property>,
    onSearch: () -> Unit,
    onExplore: () -> Unit,
    onPropertyClick: (String) -> Unit,
    onFavourites: () -> Unit,
    onProfile: () -> Unit
) {
    var selectedPurpose by remember { mutableStateOf("RENT") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("EstateHub", fontWeight = FontWeight.Bold)
                        Text(
                            "Find your next home",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onFavourites) {
                        Icon(Icons.Default.FavoriteBorder, "Favourites")
                    }
                    IconButton(onClick = onProfile) {
                        Icon(Icons.Default.Person, "Profile")
                    }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                Text(
                    "Find a place you'll love.",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search location or property") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, null)
                    },
                    trailingIcon = {
                        IconButton(onClick = onSearch) {
                            Icon(Icons.Default.Tune, "Filters")
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    readOnly = true
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("RENT", "BUY").forEach { purpose ->
                        FilterChip(
                            selected = selectedPurpose == purpose,
                            onClick = { selectedPurpose = purpose },
                            label = {
                                Text(
                                    if (purpose == "RENT")
                                        "For Rent" else "For Sale"
                                )
                            }
                        )
                    }
                }
            }

            item {
                Text(
                    "Property categories",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf(
                        "Apartment",
                        "House",
                        "Bedsitter",
                        "Land"
                    ).forEach { category ->
                        AssistChip(
                            onClick = onExplore,
                            label = { Text(category) }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Featured properties",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    TextButton(onClick = onExplore) {
                        Text("See all")
                    }
                }
            }

            if (properties.isEmpty()) {
                item {
                    Text("No properties available yet.")
                }
            } else {
                items(properties) { property ->
                    if (property.purpose == selectedPurpose) {
                        PropertyCard(property) {
                            onPropertyClick(property.propertyId)
                        }
                    }
                }
            }
        }
    }
}