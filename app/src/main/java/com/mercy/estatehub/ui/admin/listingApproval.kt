package com.mercy.estatehub.ui.admin


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mercy.estatehub.data.model.Property

@Composable
fun ListingApprovalsScreen(
    properties: List<Property>,
    onBack: () -> Unit,
    onApprove: (String) -> Unit,
    onReject: (String, String) -> Unit
) {
    var propertyToReject by remember { mutableStateOf<Property?>(null) }
    var rejectionReason by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Listing Approvals",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Review properties submitted by agents and owners.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(onClick = onBack) {
            Text("Back")
        }

        Spacer(modifier = Modifier.height(12.dp))

        val pendingProperties = properties.filter {
            it.status == "PENDING"
        }

        if (pendingProperties.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "No pending listings",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "New property submissions will appear here.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = pendingProperties,
                    key = { it.propertyId }
                ) { property ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                text = property.title,
                                style = MaterialTheme.typography.titleLarge
                            )

                            Text("Location: ${property.location}")
                            Text("Category: ${property.category}")
                            Text("Purpose: ${property.purpose}")
                            Text("Price: KSh ${property.price}")
                            Text("Bedrooms: ${property.bedrooms}")
                            Text("Bathrooms: ${property.bathrooms}")

                            Text(
                                text = "Status: ${property.status}",
                                color = MaterialTheme.colorScheme.primary
                            )

                            Text(
                                text = property.description,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onApprove(property.propertyId)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Approve")
                                }

                                OutlinedButton(
                                    onClick = {
                                        propertyToReject = property
                                        rejectionReason = ""
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Reject")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    propertyToReject?.let { property ->
        AlertDialog(
            onDismissRequest = {
                propertyToReject = null
                rejectionReason = ""
            },
            title = {
                Text("Reject listing")
            },
            text = {
                Column {
                    Text("Enter a reason for rejecting ${property.title}.")
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = rejectionReason,
                        onValueChange = { rejectionReason = it },
                        label = { Text("Rejection reason") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = rejectionReason.isNotBlank(),
                    onClick = {
                        onReject(
                            property.propertyId,
                            rejectionReason.trim()
                        )
                        propertyToReject = null
                        rejectionReason = ""
                    }
                ) {
                    Text("Confirm rejection")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        propertyToReject = null
                        rejectionReason = ""
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}