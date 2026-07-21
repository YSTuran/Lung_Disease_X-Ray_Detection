package yusufs.turan.lung_disease_detection.ui.prediction

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import yusufs.turan.lung_disease_detection.ui.common.AppBackground
import yusufs.turan.lung_disease_detection.ui.common.AppStatusMessage
import yusufs.turan.lung_disease_detection.ui.common.ScreenTopBar

@Composable
fun PredictionResultScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    predictionViewModel: PredictionViewModel = viewModel(factory = PredictionViewModel.Factory)
) {
    val state by predictionViewModel.uiState.collectAsState()
    val result = state.result

    AppBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            ScreenTopBar(
                title = "Sonuc Detayi",
                onBack = onBack
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (result == null) {
                AppStatusMessage(
                    text = "Gosterilecek analiz sonucu bulunamadi.",
                    isError = true
                )
            } else {
                PredictionResultContent(result = result)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
