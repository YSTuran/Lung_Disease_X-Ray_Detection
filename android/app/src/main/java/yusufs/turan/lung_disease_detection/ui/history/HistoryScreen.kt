package yusufs.turan.lung_disease_detection.ui.history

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import yusufs.turan.lung_disease_detection.data.remote.dto.PredictionRecordResponse
import yusufs.turan.lung_disease_detection.ui.common.ScreenTopBar
import yusufs.turan.lung_disease_detection.ui.prediction.formatPredictionPercent

@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onOpenDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    historyViewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory)
) {
    val state by historyViewModel.uiState.collectAsState()

    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.Start
        ) {
            ScreenTopBar(
                title = "Analiz Gecmisi",
                onBack = onBack,
                enabled = state.deletingId == null
            )

            HistoryInfoCard()

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = historyViewModel::loadHistory,
                    modifier = Modifier.weight(1f),
                    enabled = !state.isLoading
                ) {
                    Text("Yenile")
                }

                OutlinedButton(
                    onClick = historyViewModel::deleteAllRecords,
                    modifier = Modifier.weight(1f),
                    enabled = state.records.isNotEmpty() && !state.isLoading
                ) {
                    Text("Tumunu Sil")
                }
            }

            val errorMessage = state.errorMessage
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            val infoMessage = state.infoMessage
            if (infoMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = infoMessage,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (state.isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Gecmis yukleniyor.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = state.records,
                        key = { it.id }
                    ) { record ->
                        HistoryRecordCard(
                            record = record,
                            isDeleting = state.deletingId == record.id,
                            onOpenDetail = { onOpenDetail(record.id) },
                            onDelete = { historyViewModel.deleteRecord(record.id) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HistoryInfoCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Kayitlar",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Rontgen goruntuleri saklanmaz; burada yalnizca tahmin sonuclari tutulur.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun HistoryRecordCard(
    record: PredictionRecordResponse,
    isDeleting: Boolean,
    onOpenDetail: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        onClick = onOpenDetail
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = record.prediction,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            HistoryLine("Guven", formatPredictionPercent(record.confidence))
            HistoryLine("Risk", record.risk_level ?: "-")
            HistoryLine("Model", "${record.model_name} ${record.model_version}")
            HistoryLine("Tarih", record.created_at)

            if (record.warning != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = record.warning,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Detaylari gormek icin karta dokun.",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isDeleting
            ) {
                if (isDeleting) {
                    Text("Siliniyor")
                } else {
                    Text("Kaydi Sil")
                }
            }
        }
    }
}

@Composable
private fun HistoryLine(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
