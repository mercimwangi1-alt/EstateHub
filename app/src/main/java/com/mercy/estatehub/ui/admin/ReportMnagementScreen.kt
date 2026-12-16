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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mercy.estatehub.data.model.Report

@Composable
fun ReportsManagementScreen(
    reports: List<Report>,
    onBack: () -> Unit,
    onUpdateReportStatus: (String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Reports Management",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Review reports submitted by marketplace users.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(onClick = onBack) {
            Text("Back")
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (reports.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "No reports available",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Reports submitted by users will appear here."
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = reports,
                    key = { it.reportId }
                ) { report ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = report.reason,
                                style = MaterialTheme.typography.titleLarge
                            )

                            Text("Report ID: ${report.reportId}")
                            Text("Reported item: ${report.reportedItemId}")
                            Text("Submitted by: ${report.reporterId}")
                            Text("Description: ${report.description}")

                            Text(
                                text = "Status: ${report.status}",
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            if (report.status == "OPEN") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            onUpdateReportStatus(
                                                report.reportId,
                                                "RESOLVED"
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Resolve")
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            onUpdateReportStatus(
                                                report.reportId,
                                                "DISMISSED"
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Dismiss")
                                    }
                                }
                            } else {
                                Text(
                                    text = "This report has been reviewed.",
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


