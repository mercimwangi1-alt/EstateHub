package com.mercy.estatehub.ui.agent




import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mercy.estatehub.data.model.Appointment


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageAppointmentsScreen(
    appointments: List<Appointment>,
    onBack: () -> Unit,
    onUpdateStatus: (String, String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Appointments") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        if (appointments.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "No viewing requests yet",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        "Property viewing requests will appear here."
                    )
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
                        "${appointments.size} viewing requests",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                items(
                    appointments,
                    key = { it.appointmentId }
                ) { appointment ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Property ID: ${appointment.propertyId}",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text("Seeker ID: ${appointment.seekerId}")
                            Text("Requested date: ${appointment.requestedDate}")
                            Text("Requested time: ${appointment.requestedTime}")

                            val statusColor = when (
                                appointment.status.uppercase()
                            ) {
                                "APPROVED", "COMPLETED" ->
                                    MaterialTheme.colorScheme.primary

                                "REJECTED" ->
                                    MaterialTheme.colorScheme.error

                                else ->
                                    MaterialTheme.colorScheme.tertiary
                            }

                            Text(
                                "Status: ${appointment.status}",
                                color = statusColor,
                                style = MaterialTheme.typography.titleSmall
                            )

                            HorizontalDivider()

                            when (appointment.status.uppercase()) {
                                "PENDING" -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(
                                            onClick = {
                                                onUpdateStatus(
                                                    appointment.appointmentId,
                                                    "REJECTED"
                                                )
                                            }
                                        ) {
                                            Text("Reject")
                                        }

                                        Button(
                                            onClick = {
                                                onUpdateStatus(
                                                    appointment.appointmentId,
                                                    "APPROVED"
                                                )
                                            }
                                        ) {
                                            Text("Accept")
                                        }
                                    }
                                }

                                "APPROVED" -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Button(
                                            onClick = {
                                                onUpdateStatus(
                                                    appointment.appointmentId,
                                                    "COMPLETED"
                                                )
                                            }
                                        ) {
                                            Text("Mark Completed")
                                        }
                                    }
                                }

                                else -> {
                                    Text(
                                        "No further action available.",
                                        style = MaterialTheme.typography.bodySmall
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
