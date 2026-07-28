package yusufs.turan.lung_disease_detection.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import yusufs.turan.lung_disease_detection.ui.auth.AuthScreen
import yusufs.turan.lung_disease_detection.ui.auth.AuthViewModel
import yusufs.turan.lung_disease_detection.ui.consent.ConsentScreen
import yusufs.turan.lung_disease_detection.ui.history.HistoryDetailScreen
import yusufs.turan.lung_disease_detection.ui.history.HistoryScreen
import yusufs.turan.lung_disease_detection.ui.home.HomeScreen
import yusufs.turan.lung_disease_detection.ui.prediction.PredictionResultScreen
import yusufs.turan.lung_disease_detection.ui.prediction.PredictionScreen
import yusufs.turan.lung_disease_detection.ui.prediction.PredictionViewModel
import yusufs.turan.lung_disease_detection.ui.profile.ProfileScreen
import yusufs.turan.lung_disease_detection.ui.settings.SettingsScreen

@Composable
fun AppRoot(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
) {
    val state by authViewModel.uiState.collectAsState()

    if (state.isLoggedIn && state.hasRequiredConsent) {
        AuthenticatedGraph(
            authViewModel = authViewModel,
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
            onForgotPassword = authViewModel::sendPasswordResetEmail,
            onResendVerificationEmail = authViewModel::resendVerificationEmail,
            modifier = modifier
        )
    }
}

@Composable
private fun AuthenticatedGraph(
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val state by authViewModel.uiState.collectAsState()
    val predictionViewModel: PredictionViewModel = viewModel(factory = PredictionViewModel.Factory)

    NavHost(
        navController = navController,
        startDestination = AppRoutes.HOME,
        modifier = modifier
    ) {
        composable(AppRoutes.HOME) {
            HomeScreen(
                state = state,
                onAnalyzeClick = { navController.navigate(AppRoutes.PREDICTION) },
                onHistoryClick = { navController.navigate(AppRoutes.HISTORY) },
                onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) },
                onSignOut = authViewModel::signOut
            )
        }

        composable(AppRoutes.PREDICTION) {
            PredictionScreen(
                onBack = { navController.popBackStack() },
                onOpenResultDetail = { navController.navigate(AppRoutes.PREDICTION_RESULT) },
                predictionViewModel = predictionViewModel
            )
        }

        composable(AppRoutes.PREDICTION_RESULT) {
            PredictionResultScreen(
                onBack = { navController.popBackStack() },
                predictionViewModel = predictionViewModel
            )
        }

        composable(AppRoutes.HISTORY) {
            HistoryScreen(
                onBack = { navController.popBackStack() },
                onOpenDetail = { predictionId ->
                    navController.navigate(AppRoutes.historyDetail(predictionId))
                }
            )
        }

        composable(
            route = AppRoutes.HISTORY_DETAIL_ROUTE,
            arguments = listOf(
                navArgument(AppRoutes.PREDICTION_ID_ARG) {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val predictionId = backStackEntry.arguments
                ?.getString(AppRoutes.PREDICTION_ID_ARG)
                .orEmpty()
            HistoryDetailScreen(
                predictionId = predictionId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.PROFILE) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onAccountDeleted = authViewModel::signOut
            )
        }

        composable(AppRoutes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onProfileClick = { navController.navigate(AppRoutes.PROFILE) },
                onSignOut = authViewModel::signOut
            )
        }
    }
}
