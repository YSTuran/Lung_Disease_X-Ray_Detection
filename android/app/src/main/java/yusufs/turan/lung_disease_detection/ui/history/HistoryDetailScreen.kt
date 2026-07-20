package yusufs.turan.lung_disease_detection.ui.history

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import yusufs.turan.lung_disease_detection.ui.common.TopNavigationButton
import yusufs.turan.lung_disease_detection.ui.prediction.PredictionResultContent

@Composable
fun HistoryDetailScreen(
    predictionId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    historyDetailViewModel: HistoryDetailViewModel = viewModel(factory = HistoryDetailViewModel.Factory)
) {
    val state by historyDetailViewModel.uiState.collectAsState()

    LaunchedEffect(predictionId) {
        historyDetailViewModel.loadDetail(predictionId)
    }

    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            TopNavigationButton(
                text = "Gecmise Don",
                onClick = onBack
            )

            Text(
                text = "Gecmis Detayi",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                state.isLoading -> {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Kayit yukleniyor.")
                }

                state.errorMessage != null -> {
                    Text(
                        text = state.errorMessage ?: "Gecmis detayi alinamadi.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                state.record != null -> {
                    PredictionResultContent(result = state.record!!)
                }

                else -> {
                    Text(
                        text = "Kayit bulunamadi.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
