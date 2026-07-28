package yusufs.turan.lung_disease_detection.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import yusufs.turan.lung_disease_detection.ui.common.AppBackground
import yusufs.turan.lung_disease_detection.ui.common.AppCard
import yusufs.turan.lung_disease_detection.ui.common.AppStatusMessage
import yusufs.turan.lung_disease_detection.ui.common.ScreenTopBar

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onAccountDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    profileViewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
) {
    val state by profileViewModel.uiState.collectAsState()
    val isBusy = state.isLoading || state.isSaving || state.isDeletingAccount
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.accountDeleted) {
        if (state.accountDeleted) {
            onAccountDeleted()
        }
    }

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
                title = "Profil",
                onBack = onBack,
                enabled = !isBusy
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (state.isLoading) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(12.dp))
                Text("Profil yukleniyor.")
            } else {
                ProfileInfoCard(
                    role = state.profile?.role ?: "-",
                    privacyMode = state.profile?.privacy_mode ?: "-",
                    updatedAt = state.profile?.updated_at ?: "-"
                )

                Spacer(modifier = Modifier.height(20.dp))

                ProfileFormCard(
                    displayName = state.displayName,
                    institution = state.institution,
                    title = state.title,
                    enabled = !isBusy,
                    onDisplayNameChange = profileViewModel::onDisplayNameChange,
                    onInstitutionChange = profileViewModel::onInstitutionChange,
                    onTitleChange = profileViewModel::onTitleChange
                )
            }

            val errorMessage = state.errorMessage
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                AppStatusMessage(
                    text = errorMessage,
                    isError = true
                )
            }

            val infoMessage = state.infoMessage
            if (infoMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                AppStatusMessage(text = infoMessage)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = profileViewModel::saveProfile,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isBusy && state.profile != null
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator()
                } else {
                    Text("Profili Kaydet")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = profileViewModel::loadProfile,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isBusy
            ) {
                Text("Yenile")
            }

            Spacer(modifier = Modifier.height(20.dp))

            DeleteAccountCard(
                isDeleting = state.isDeletingAccount,
                enabled = !isBusy,
                onDeleteClick = { showDeleteAccountDialog = true }
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!state.isDeletingAccount) {
                    showDeleteAccountDialog = false
                }
            },
            title = { Text("Hesap silinsin mi?") },
            text = {
                Text(
                    "Bu islem profilini, analiz gecmisini ve KVKK onay kayitlarini siler. Islem geri alinamaz."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        profileViewModel.deleteAccount()
                    },
                    enabled = !state.isDeletingAccount
                ) {
                    Text("Hesabi Sil")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteAccountDialog = false },
                    enabled = !state.isDeletingAccount
                ) {
                    Text("Vazgec")
                }
            }
        )
    }
}

@Composable
private fun ProfileFormCard(
    displayName: String,
    institution: String,
    title: String,
    enabled: Boolean,
    onDisplayNameChange: (String) -> Unit,
    onInstitutionChange: (String) -> Unit,
    onTitleChange: (String) -> Unit
) {
    AppCard {
        Text(
            text = "Profil Bilgileri",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = displayName,
            onValueChange = onDisplayNameChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Gorunen Ad") },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = institution,
            onValueChange = onInstitutionChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Kurum") },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Unvan") },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
        )
    }
}

@Composable
private fun ProfileInfoCard(
    role: String,
    privacyMode: String,
    updatedAt: String
) {
    AppCard(
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = "Hesap Bilgileri",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Rol: $role", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Gizlilik modu: $privacyMode", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Son guncelleme: $updatedAt", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DeleteAccountCard(
    isDeleting: Boolean,
    enabled: Boolean,
    onDeleteClick: () -> Unit
) {
    AppCard(
        containerColor = MaterialTheme.colorScheme.errorContainer
    ) {
        Text(
            text = "Hesap Silme",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Hesabini sildiginde profil, analiz gecmisi ve KVKK onay kayitlari temizlenir.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onDeleteClick,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled
        ) {
            if (isDeleting) {
                CircularProgressIndicator(
                    modifier = Modifier.height(18.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Hesabi Sil",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
