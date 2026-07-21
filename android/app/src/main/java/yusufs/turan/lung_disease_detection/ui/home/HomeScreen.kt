package yusufs.turan.lung_disease_detection.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import yusufs.turan.lung_disease_detection.ui.auth.AuthUiState
import yusufs.turan.lung_disease_detection.ui.common.AppBackground
import yusufs.turan.lung_disease_detection.ui.common.AppCard
import yusufs.turan.lung_disease_detection.ui.common.AppStatusMessage

@Composable
fun HomeScreen(
    state: AuthUiState,
    onAnalyzeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "Lung X-Ray",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Rontgen analizi, gecmis kayitlar ve hesap ayarlari",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            UserSummaryCard(state = state)

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                AppStatusMessage(
                    text = state.errorMessage,
                    isError = true
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            MenuCard(
                title = "Rontgen Analizi",
                description = "Tek bir goruntu secip model sonucunu incele.",
                actionText = "Analize basla",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                onClick = onAnalyzeClick,
                modifier = Modifier.height(144.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            MenuCard(
                title = "Analiz Gecmisi",
                description = "Onceki sonuclari gor, detaylari ac ve kayitlari yonet.",
                actionText = "Gecmisi ac",
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                onClick = onHistoryClick,
                modifier = Modifier.height(128.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            MenuCard(
                title = "Ayarlar",
                description = "Profil, KVKK onaylari ve gizlilik tercihleri.",
                actionText = "Ayarlara git",
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                onClick = onSettingsClick,
                modifier = Modifier.height(128.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cikis Yap")
            }
        }
    }
}

@Composable
private fun UserSummaryCard(state: AuthUiState) {
    AppCard(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Text(
            text = state.backendUser?.email ?: "Oturum bilgisi yok",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Rol: ${state.backendUser?.role ?: "-"}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MenuCard(
    title: String,
    description: String,
    actionText: String,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                text = actionText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
