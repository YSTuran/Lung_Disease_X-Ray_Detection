package yusufs.turan.lung_disease_detection.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import yusufs.turan.lung_disease_detection.ui.auth.AuthScreen
import yusufs.turan.lung_disease_detection.ui.auth.AuthViewModel
import yusufs.turan.lung_disease_detection.ui.consent.ConsentScreen
import yusufs.turan.lung_disease_detection.ui.home.HomeScreen
import yusufs.turan.lung_disease_detection.ui.prediction.PredictionScreen

@Composable
fun AppRoot(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
) {
    val state by authViewModel.uiState.collectAsState()
    var showPrediction by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.isLoggedIn, state.hasRequiredConsent) {
        if (!state.isLoggedIn || !state.hasRequiredConsent) {
            showPrediction = false
        }
    }

    if (state.isLoggedIn && state.hasRequiredConsent && showPrediction) {
        PredictionScreen(
            onBack = { showPrediction = false },
            modifier = modifier
        )
    } else if (state.isLoggedIn && state.hasRequiredConsent) {
        HomeScreen(
            state = state,
            onAnalyzeClick = { showPrediction = true },
            onSignOut = {
                showPrediction = false
                authViewModel.signOut()
            },
            modifier = modifier
        )
    } else if (state.isLoggedIn) {
        ConsentScreen(
            state = state,
            onAccept = authViewModel::acceptRequiredConsent,
            onSignOut = {
                showPrediction = false
                authViewModel.signOut()
            },
            modifier = modifier
        )
    } else {
        AuthScreen(
            state = state,
            onEmailChange = authViewModel::onEmailChange,
            onPasswordChange = authViewModel::onPasswordChange,
            onConfirmPasswordChange = authViewModel::onConfirmPasswordChange,
            onSubmit = authViewModel::submit,
            onToggleMode = authViewModel::toggleMode,
            modifier = modifier
        )
    }
}
