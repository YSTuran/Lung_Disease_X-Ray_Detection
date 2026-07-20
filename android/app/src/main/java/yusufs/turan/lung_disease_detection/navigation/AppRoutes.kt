package yusufs.turan.lung_disease_detection.navigation

object AppRoutes {
    const val AUTH = "auth"
    const val CONSENT = "consent"
    const val HOME = "home"
    const val PREDICTION = "prediction"
    const val PREDICTION_RESULT = "prediction/result"
    const val HISTORY = "history"
    const val HISTORY_DETAIL = "history/detail"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"

    const val HISTORY_DETAIL_ROUTE = "$HISTORY_DETAIL/{predictionId}"

    fun historyDetail(predictionId: String): String {
        return "$HISTORY_DETAIL/$predictionId"
    }
}
