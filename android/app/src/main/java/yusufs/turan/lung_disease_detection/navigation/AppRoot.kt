package yusufs.turan.lung_disease_detection.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import yusufs.turan.lung_disease_detection.ui.auth.AuthScreen
import yusufs.turan.lung_disease_detection.ui.auth.AuthViewModel
import yusufs.turan.lung_disease_detection.ui.consent.ConsentScreen
import yusufs.turan.lung_disease_detection.ui.home.HomeScreen

@Composable
fun AppRoot(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
) {
    val state by authViewModel.uiState.collectAsState()

    if (state.isLoggedIn && state.hasRequiredConsent) {
        HomeScreen(
            state = state,
            onSignOut = authViewModel::signOut,
            modifier = modifier
        )
    } else if (state.isLoggedIn) {
        ConsentScreen(
            state = state,
            onAccept = authViewModel::acceptRequiredConsent,
            onSignOut = authViewModel::signOut,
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
