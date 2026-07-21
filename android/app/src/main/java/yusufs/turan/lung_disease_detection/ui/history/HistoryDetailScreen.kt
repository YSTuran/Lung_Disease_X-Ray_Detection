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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import yusufs.turan.lung_disease_detection.ui.common.AppBackground
import yusufs.turan.lung_disease_detection.ui.common.AppCard
import yusufs.turan.lung_disease_detection.ui.common.AppStatusMessage
import yusufs.turan.lung_disease_detection.ui.common.ScreenTopBar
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

    AppBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            ScreenTopBar(
                title = "Gecmis Detayi",
                onBack = onBack
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                state.isLoading -> {
                    AppCard {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Kayit yukleniyor.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                state.errorMessage != null -> {
                    AppStatusMessage(
                        text = state.errorMessage ?: "Gecmis detayi alinamadi.",
                        isError = true
                    )
                }

                state.record != null -> {
                    PredictionResultContent(result = state.record!!)
                }

                else -> {
                    AppStatusMessage(
                        text = "Kayit bulunamadi.",
                        isError = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
