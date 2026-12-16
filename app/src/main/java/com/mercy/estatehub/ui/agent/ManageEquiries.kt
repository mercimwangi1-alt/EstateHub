package com.mercy.estatehub.ui.agent



import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mercy.estatehub.data.model.Enquiry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageEnquiriesScreen(
    enquiries: List<Enquiry>,
    onBack: () -> Unit,
    onUpdateStatus: (String, String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Enquiries") },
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
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "No enquiries yet",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("Enquiries from interested property seekers will appear here.")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        "${enquiries.size} enquiries received",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                items(enquiries, key = { it.enquiryId }) { enquiry ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Property ID: ${enquiry.propertyId}",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text("Seeker ID: ${enquiry.seekerId}")
                            Text("Message: ${enquiry.message}")

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Status: ${enquiry.status}")

                                if (enquiry.status == "PENDING") {
                                    Text(
                                        "Awaiting response",
                                        color = MaterialTheme.colorScheme.tertiary,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }

                            HorizontalDivider()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                if (enquiry.status != "RESPONDED") {
                                    TextButton(
                                        onClick = {
                                            onUpdateStatus(
                                                enquiry.enquiryId,
                                                "RESPONDED"
                                            )
                                        }
                                    ) {
                                        Text("Mark Responded")
                                    }
                                }

                                if (enquiry.status != "CLOSED") {
                                    TextButton(
                                        onClick = {
                                            onUpdateStatus(
                                                enquiry.enquiryId,
                                                "CLOSED"
                                            )
                                        }
                                    ) {
                                        Text("Close")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
