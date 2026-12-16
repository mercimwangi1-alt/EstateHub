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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mercy.estatehub.data.model.User


@Composable
fun UserManagementScreen(
    users: List<User>,
    onBack: () -> Unit,
    onToggleUserStatus: (String, Boolean) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredUsers = users.filter {
        it.fullName.contains(searchQuery, ignoreCase = true) ||
                it.email.contains(searchQuery, ignoreCase = true) ||
                it.role.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "User Management",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "View and manage EstateHub accounts.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search users") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(onClick = onBack) {
            Text("Back")
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredUsers.isEmpty()) {
            Text(
                text = "No users found.",
                style = MaterialTheme.typography.titleMedium
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = filteredUsers,
                    key = { it.uid }
                ) { user ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = user.fullName,
                                style = MaterialTheme.typography.titleLarge
                            )

                            Text("Email: ${user.email}")
                            Text("Phone: ${user.phone}")
                            Text("Role: ${user.role}")

                            Text(
                                text = if (user.isActive) "Account: Active"
                                else "Account: Deactivated",
                                color = if (user.isActive)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.error
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (user.isActive) {
                                    OutlinedButton(
                                        onClick = {
                                            onToggleUserStatus(user.uid, false)
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Deactivate")
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            onToggleUserStatus(user.uid, true)
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Activate")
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
