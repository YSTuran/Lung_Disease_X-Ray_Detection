package yusufs.turan.lung_disease_detection.ui.prediction

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import yusufs.turan.lung_disease_detection.ui.common.TopNavigationButton

@Composable
fun PredictionResultScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    predictionViewModel: PredictionViewModel = viewModel(factory = PredictionViewModel.Factory)
) {
    val state by predictionViewModel.uiState.collectAsState()
    val result = state.result

    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            TopNavigationButton(
                text = "Analiz Ekranina Don",
                onClick = onBack
            )

            Text(
                text = "Sonuc Detayi",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (result == null) {
                Text(
                    text = "Gosterilecek analiz sonucu bulunamadi.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                PredictionResultContent(result = result)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
