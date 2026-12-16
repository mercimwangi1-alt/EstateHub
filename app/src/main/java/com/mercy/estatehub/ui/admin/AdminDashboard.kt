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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AdminDashboardScreen(
    totalProperties: Int,
    pendingProperties: Int,
    approvedProperties: Int,
    rejectedProperties: Int,
    onListingApprovals: () -> Unit,
    onUserManagement: () -> Unit,
    onReports: () -> Unit,
    onNotifications: () -> Unit,
    onLogout: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "EstateHub Admin",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Manage listings and monitor marketplace activity.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        item {
            Text(
                text = "Marketplace overview",
                style = MaterialTheme.typography.titleLarge
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminStatCard(
                    title = "All listings",
                    value = totalProperties.toString(),
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    title = "Pending",
                    value = pendingProperties.toString(),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminStatCard(
                    title = "Approved",
                    value = approvedProperties.toString(),
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    title = "Rejected",
                    value = rejectedProperties.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = "Administration",
                style = MaterialTheme.typography.titleLarge
            )

            AdminActionCard(
                title = "Listing approvals",
                description = "Review submitted properties and approve or reject them.",
                buttonText = "Review listings",
                onClick = onListingApprovals
            )

            AdminActionCard(
                title = "User management",
                description = "View and manage seeker and agent accounts.",
                buttonText = "Manage users",
                onClick = onUserManagement
            )

            AdminActionCard(
                title = "Reports management",
                description = "Review reports about properties or users.",
                buttonText = "View reports",
                onClick = onReports
            )

            AdminActionCard(
                title = "Notifications",
                description = "View marketplace notifications.",
                buttonText = "Open notifications",
                onClick = onNotifications
            )
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Log out")
            }
        }
    }
}

@Composable
private fun AdminStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}

@Composable
private fun AdminActionCard(
    title: String,
    description: String,
    buttonText: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(buttonText)
            }
        }
    }
}