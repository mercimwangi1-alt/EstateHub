package com.mercy.estatehub.ui.agent



import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentDashboardScreen(
    agentName: String,
    totalListings: Int,
    pendingListings: Int,
    totalEnquiries: Int,
    pendingAppointments: Int,
    onAddProperty: () -> Unit,
    onMyListings: () -> Unit,
    onManageEnquiries: () -> Unit,
    onManageAppointments: () -> Unit,
    onProfile: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EstateHub Agent") },
                actions = {
                    IconButton(onClick = onProfile) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Profile"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddProperty) {
                Icon(Icons.Default.Add, contentDescription = "Add property")
            }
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
                    text = "Welcome, $agentName!",
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = "Manage your properties and clients.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            item {
                Text(
                    "Dashboard Overview",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AgentStatCard(
                            title = "My Listings",
                            value = totalListings.toString(),
                            icon = {
                                Icon(Icons.Default.Home, contentDescription = null)
                            },
                            modifier = Modifier.weight(1f)
                        )

                        AgentStatCard(
                            title = "Pending Listings",
                            value = pendingListings.toString(),
                            icon = {
                                Icon(Icons.Default.Apartment, contentDescription = null)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AgentStatCard(
                            title = "Enquiries",
                            value = totalEnquiries.toString(),
                            icon = {
                                Icon(Icons.Default.Email, contentDescription = null)
                            },
                            modifier = Modifier.weight(1f)
                        )

                        AgentStatCard(
                            title = "Appointments",
                            value = pendingAppointments.toString(),
                            icon = {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Text(
                    "Property Management",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            item {
                AgentActionCard(
                    title = "Add New Property",
                    description = "Create and publish a property listing.",
                    onClick = onAddProperty
                )
            }

            item {
                AgentActionCard(
                    title = "My Listings",
                    description = "View, edit and manage your properties.",
                    onClick = onMyListings
                )
            }

            item {
                Text(
                    "Client Management",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            item {
                AgentActionCard(
                    title = "Manage Enquiries",
                    description = "Respond to interested property seekers.",
                    onClick = onManageEnquiries
                )
            }

            item {
                AgentActionCard(
                    title = "Manage Appointments",
                    description = "Review property viewing requests.",
                    onClick = onManageAppointments
                )
            }
        }
    }
}

@Composable
fun AgentStatCard(
    title: String,
    value: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            icon()

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun AgentActionCard(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
