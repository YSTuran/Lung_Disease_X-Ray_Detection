package yusufs.turan.lung_disease_detection.ui.prediction

import android.graphics.ImageDecoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import yusufs.turan.lung_disease_detection.ui.common.AppBackground
import yusufs.turan.lung_disease_detection.ui.common.AppCard
import yusufs.turan.lung_disease_detection.ui.common.AppStatusMessage
import yusufs.turan.lung_disease_detection.ui.common.ScreenTopBar

@Composable
fun PredictionScreen(
    onBack: () -> Unit,
    onOpenResultDetail: () -> Unit,
    modifier: Modifier = Modifier,
    predictionViewModel: PredictionViewModel = viewModel(factory = PredictionViewModel.Factory)
) {
    val state by predictionViewModel.uiState.collectAsState()
    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = predictionViewModel::onImageSelected
    )

    AppBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            ScreenTopBar(
                title = "Rontgen Analizi",
                onBack = onBack,
                enabled = !state.isUploading
            )

            InfoCard(
                title = "Goruntu yukle",
                description = "Tek bir rontgen goruntusu sec ve modeli calistir."
            )

            Spacer(modifier = Modifier.height(20.dp))

            SelectedImagePreview(state = state)

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        pickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !state.isUploading
                ) {
                    Text("Goruntu Sec")
                }

                Button(
                    onClick = predictionViewModel::predictSelectedImage,
                    modifier = Modifier.weight(1f),
                    enabled = state.selectedImageUri != null && !state.isUploading
                ) {
                    if (state.isUploading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Analiz Et")
                    }
                }
            }

            if (state.selectedImageUri != null || state.result != null) {
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = predictionViewModel::clearSelection,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isUploading
                ) {
                    Text("Secimi Temizle")
                }
            }

            val errorMessage = state.errorMessage
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))

                AppStatusMessage(
                    text = errorMessage,
                    isError = true
                )
            }

            if (state.isUploading) {
                Spacer(modifier = Modifier.height(12.dp))

                InfoCard(
                    title = "Analiz yapiliyor",
                    description = "Render servisi uykudaysa ilk istek biraz surebilir.",
                    emphasized = true
                )
            }

            val result = state.result
            if (result != null) {
                Spacer(modifier = Modifier.height(20.dp))
                PredictionResultSummaryCard(
                    result = result,
                    onOpenDetail = onOpenResultDetail
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun InfoCard(
    title: String,
    description: String,
    emphasized: Boolean = false
) {
    AppCard(
        containerColor = if (emphasized) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        }
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SelectedImagePreview(state: PredictionUiState) {
    val uri = state.selectedImageUri
    val context = LocalContext.current
    var imageBitmap by remember(uri) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }

    LaunchedEffect(uri) {
        imageBitmap = null

        if (uri != null) {
            imageBitmap = withContext(Dispatchers.IO) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }.asImageBitmap()
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.15f),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap!!,
                contentDescription = "Secilen rontgen goruntusu",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Henuz goruntu secilmedi",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "JPG, PNG, BMP veya WEBP formatinda tek bir rontgen sec.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
