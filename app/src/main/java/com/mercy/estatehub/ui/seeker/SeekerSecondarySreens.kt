package com.mercy.estatehub.ui.seeker



import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mercy.estatehub.data.model.Appointment
import com.mercy.estatehub.data.model.Enquiry
import com.mercy.estatehub.data.model.Property

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyDetailsScreen(
    property: Property?,
    onBack: () -> Unit,
    onFavourite: (String) -> Unit,
    onContactAgent: (String) -> Unit,
    onRequestViewing: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Property Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (property == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Property not found.")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth().height(190.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = null,
                            modifier = Modifier.size(70.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(property.title, style = MaterialTheme.typography.headlineSmall)
                Text(property.location, style = MaterialTheme.typography.bodyLarge)

                Spacer(Modifier.height(8.dp))

                Text(
                    "KSh ${"%,.0f".format(property.price)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(12.dp))

                Text("Property information", style = MaterialTheme.typography.titleMedium)
                Text("Purpose: ${property.purpose}")
                Text("Category: ${property.category}")
                Text("Bedrooms: ${property.bedrooms}")
                Text("Bathrooms: ${property.bathrooms}")

                Spacer(Modifier.height(12.dp))

                Text("Description", style = MaterialTheme.typography.titleMedium)
                Text(property.description)

                Spacer(Modifier.height(12.dp))

                if (property.amenities.isNotEmpty()) {
                    Text("Amenities", style = MaterialTheme.typography.titleMedium)
                    Text(property.amenities.joinToString(" • "))
                }

                Spacer(Modifier.weight(1f))

                Button(
                    onClick = { onFavourite(property.propertyId) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Add to favourites")
                }

                OutlinedButton(
                    onClick = { onContactAgent(property.propertyId) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Contact agent")
                }

                OutlinedButton(
                    onClick = { onRequestViewing(property.propertyId) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Request property viewing")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouritesScreen(
    properties: List<Property>,
    onBack: () -> Unit,
    onPropertyClick: (String) -> Unit,
    onRemoveFavourite: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Favourites") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (properties.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("You haven't saved any properties yet.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(properties, key = { it.propertyId }) { property ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                property.title,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.clickable {
                                    onPropertyClick(property.propertyId)
                                }
                            )
                            Text(property.location)
                            Text("KSh ${"%,.0f".format(property.price)}")

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        onRemoveFavourite(property.propertyId)
                                    }
                                ) {
                                    Text("Remove")
                                }
                                TextButton(
                                    onClick = {
                                        onPropertyClick(property.propertyId)
                                    }
                                ) {
                                    Text("View property")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyEnquiriesScreen(
    enquiries: List<Enquiry>,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Enquiries") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (enquiries.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("You haven't sent any enquiries yet.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(enquiries, key = { it.enquiryId }) { enquiry ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "Property: ${enquiry.propertyId}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(enquiry.message)
                            Spacer(Modifier.height(8.dp))
                            Text("Status: ${enquiry.status}")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewingAppointmentsScreen(
    appointments: List<Appointment>,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Viewing Appointments") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (appointments.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("You have no viewing appointments yet.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(appointments, key = { it.appointmentId }) { appointment ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "Property: ${appointment.propertyId}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("Date: ${appointment.requestedDate}")
                            Text("Time: ${appointment.requestedTime}")
                            Spacer(Modifier.height(8.dp))
                            Text("Status: ${appointment.status}")
                        }
                    }
                }
            }
        }
    }
}
