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
import yusufs.turan.lung_disease_detection.ui.history.HistoryScreen
import yusufs.turan.lung_disease_detection.ui.home.HomeScreen
import yusufs.turan.lung_disease_detection.ui.prediction.PredictionScreen
import yusufs.turan.lung_disease_detection.ui.profile.ProfileScreen

private enum class HomeDestination {
    HOME,
    PREDICTION,
    HISTORY,
    PROFILE
}

@Composable
fun AppRoot(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
) {
    val state by authViewModel.uiState.collectAsState()
    var currentDestinationName by rememberSaveable { mutableStateOf(HomeDestination.HOME.name) }
    val currentDestination = runCatching {
        HomeDestination.valueOf(currentDestinationName)
    }.getOrDefault(HomeDestination.HOME)

    LaunchedEffect(state.isLoggedIn, state.hasRequiredConsent) {
        if (!state.isLoggedIn || !state.hasRequiredConsent) {
            currentDestinationName = HomeDestination.HOME.name
        }
    }

    if (state.isLoggedIn && state.hasRequiredConsent) {
        when (currentDestination) {
            HomeDestination.PREDICTION -> PredictionScreen(
                onBack = { currentDestinationName = HomeDestination.HOME.name },
                modifier = modifier
            )

            HomeDestination.HISTORY -> HistoryScreen(
                onBack = { currentDestinationName = HomeDestination.HOME.name },
                modifier = modifier
            )

            HomeDestination.PROFILE -> ProfileScreen(
                onBack = { currentDestinationName = HomeDestination.HOME.name },
                modifier = modifier
            )

            HomeDestination.HOME -> HomeScreen(
                state = state,
                onAnalyzeClick = { currentDestinationName = HomeDestination.PREDICTION.name },
                onHistoryClick = { currentDestinationName = HomeDestination.HISTORY.name },
                onProfileClick = { currentDestinationName = HomeDestination.PROFILE.name },
                onSignOut = {
                    currentDestinationName = HomeDestination.HOME.name
                    authViewModel.signOut()
                },
                modifier = modifier
            )
        }
    } else if (state.isLoggedIn) {
        ConsentScreen(
            state = state,
            onAccept = authViewModel::acceptRequiredConsent,
            onSignOut = {
                currentDestinationName = HomeDestination.HOME.name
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
