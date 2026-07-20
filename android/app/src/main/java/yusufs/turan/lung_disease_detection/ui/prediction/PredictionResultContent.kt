package yusufs.turan.lung_disease_detection.ui.prediction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import yusufs.turan.lung_disease_detection.data.remote.dto.PredictionRecordResponse
import java.util.Locale

@Composable
fun PredictionResultContent(
    result: PredictionRecordResponse,
    modifier: Modifier = Modifier,
    showProbabilities: Boolean = true,
    showTechnicalDetails: Boolean = true
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Analiz Sonucu",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                DetailLine("Tahmin", result.prediction)
                DetailLine("Guven", formatPercent(result.confidence))
                DetailLine("Risk", result.risk_level ?: "-")

                val warning = result.warning
                if (warning != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = warning,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (showProbabilities) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Sinif Olasiliklari",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    result.probabilities
                        .toList()
                        .sortedByDescending { it.second }
                        .forEach { (label, value) ->
                            ProbabilityLine(label = label, value = value)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                }
            }
        }

        if (showTechnicalDetails) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Teknik Bilgiler",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    DetailLine("Model", "${result.model_name} ${result.model_version}")
                    DetailLine("Model dosyasi", result.model_file)
                    DetailLine("Girdi boyutu", "${result.input_size.width} x ${result.input_size.height}")
                    DetailLine("Islem suresi", "${result.inference_time_ms ?: "-"} ms")
                    DetailLine("Goruntu saklandi mi", if (result.image_stored) "Evet" else "Hayir")
                    DetailLine("Dosya uzantisi", result.file_extension ?: "-")
                    DetailLine("Tarih", result.created_at)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Gizlilik ve Tibbi Uyari",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = result.privacy_note,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Bu sonuc tibbi tani yerine gecmez. Kesin degerlendirme icin uzman hekime basvurulmalidir.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun PredictionResultSummaryCard(
    result: PredictionRecordResponse,
    onOpenDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        onClick = onOpenDetail
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Analiz Sonucu",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            DetailLine("Tahmin", result.prediction)
            DetailLine("Guven", formatPercent(result.confidence))
            DetailLine("Risk", result.risk_level ?: "-")

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Detaylari gormek icin dokun.",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ProbabilityLine(label: String, value: Double) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = formatPercent(value),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        LinearProgressIndicator(
            progress = { value.toFloat().coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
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

fun formatPredictionPercent(value: Double): String {
    return formatPercent(value)
}

private fun formatPercent(value: Double): String {
    return String.format(Locale.US, "%.1f%%", value * 100)
}
