package com.nexusai.app.presentation.health

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nexusai.app.domain.model.HealthStatus

@Composable
fun HealthScreen(
    viewModel: HealthViewModel = viewModel(
        factory = HealthViewModel.Factory
    )
) {

    val uiState by viewModel.uiState
        .collectAsStateWithLifecycle()

    Scaffold { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement =
                Arrangement.spacedBy(24.dp)
        ) {

            Text(
                text = "NexusAI",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Enterprise Intelligence Platform",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            Text(
                text = "System Status",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            when (val state = uiState) {

                HealthUiState.Loading -> {
                    LoadingContent()
                }

                is HealthUiState.Success -> {
                    SuccessContent(state.health)
                }

                is HealthUiState.Error -> {
                    ErrorContent(state.message)
                }
            }

            Button(
                onClick = viewModel::refreshHealth,
                enabled = uiState != HealthUiState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {

                Text(
                    if (uiState is HealthUiState.Error) {
                        "Retry Connection"
                    } else {
                        "Refresh Status"
                    }
                )
            }

            Text(
                text = "NexusAI • Development Environment",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun LoadingContent() {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            CircularProgressIndicator()

            Text("Connecting to backend...")
        }
    }
}

@Composable
private fun SuccessContent(
    health: HealthStatus
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {

        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Backend Connected",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF16A34A),
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "NexusAI backend is responding successfully."
            )

            HorizontalDivider()

            StatusRow(
                "Application",
                health.application
            )

            StatusRow(
                "Status",
                health.status
            )

            StatusRow(
                "Version",
                health.version
            )

            StatusRow(
                "Timestamp",
                health.timestamp
            )
        }
    }
}

@Composable
private fun ErrorContent(
    message: String
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.errorContainer
        )
    ) {

        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Connection Failed",
                style = MaterialTheme.typography.titleLarge,
                color =
                    MaterialTheme.colorScheme.onErrorContainer,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = message,
                color =
                    MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

@Composable
private fun StatusRow(
    label: String,
    value: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = label,
            modifier = Modifier.weight(0.4f),
            color =
                MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            modifier = Modifier.weight(0.6f),
            textAlign = TextAlign.End,
            fontWeight = FontWeight.Medium
        )
    }
}