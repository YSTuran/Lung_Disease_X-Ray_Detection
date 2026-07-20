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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import yusufs.turan.lung_disease_detection.ui.auth.AuthUiState

@Composable
fun HomeScreen(
    state: AuthUiState,
    onAnalyzeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "Lung X-Ray",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Rontgen analizi ve gecmis kayitlari",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            UserSummaryCard(state = state)

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = state.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            MenuCard(
                title = "Rontgen Analizi",
                description = "Galeriden tek bir rontgen sec, modeli calistir ve sonucu detayli incele.",
                actionText = "Analize basla",
                containerColor = Color(0xFF0F766E),
                contentColor = Color.White,
                onClick = onAnalyzeClick,
                modifier = Modifier.height(156.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            MenuCard(
                title = "Analiz Gecmisi",
                description = "Onceki tahmin sonuclarini listele, detaylari gor ve kayitlari yonet.",
                actionText = "Gecmisi ac",
                containerColor = Color(0xFF2563EB),
                contentColor = Color.White,
                onClick = onHistoryClick,
                modifier = Modifier.height(128.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            MenuCard(
                title = "Ayarlar",
                description = "Profil bilgileri, KVKK onaylari, gizlilik notu ve cikis islemleri.",
                actionText = "Ayarlara git",
                containerColor = Color(0xFFB45309),
                contentColor = Color.White,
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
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
}

@Composable
private fun MenuCard(
    title: String,
    description: String,
    actionText: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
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
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
