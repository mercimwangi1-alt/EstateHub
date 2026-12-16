package com.mercy.estatehub.ui.agent


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mercy.estatehub.data.model.Property

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyListingsScreen(
    properties: List<Property>,
    onBack: () -> Unit,
    onAddProperty: () -> Unit,
    onEditProperty: (String) -> Unit,
    onDeactivateProperty: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Listings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddProperty) {
                Text("+")
            }
        }
    ) { padding ->

        if (properties.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Home,
                        contentDescription = null,
                        modifier = Modifier.size(60.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "No properties listed yet",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text("Add your first property to get started.")

                    Spacer(Modifier.height(16.dp))

                    Button(onClick = onAddProperty) {
                        Text("Add Property")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        "${properties.size} properties submitted",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                items(properties, key = { it.propertyId }) { property ->

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                property.title,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(property.location)

                            Text(
                                "KSh ${"%,.0f".format(property.price)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Purpose: ${property.purpose}")

                                val statusColor = when (property.status.uppercase()) {
                                    "APPROVED" -> MaterialTheme.colorScheme.primary
                                    "REJECTED" -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.tertiary
                                }

                                Text(
                                    property.status,
                                    color = statusColor,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            Text(
                                if (property.active) "Active listing"
                                else "Deactivated listing",
                                style = MaterialTheme.typography.bodySmall
                            )

                            HorizontalDivider()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        onEditProperty(property.propertyId)
                                    }
                                ) {
                                    Text("Edit")
                                }

                                TextButton(
                                    onClick = {
                                        onDeactivateProperty(property.propertyId)
                                    }
                                ) {
                                    Text(
                                        if (property.active) "Deactivate"
                                        else "Activate"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
