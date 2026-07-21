package yusufs.turan.lung_disease_detection.navigation

import android.net.Uri

object AppRoutes {
    const val HOME = "home"
    const val PREDICTION = "prediction"
    const val PREDICTION_RESULT = "prediction/result"
    const val HISTORY = "history"
    const val HISTORY_DETAIL = "history/detail"
    const val PREDICTION_ID_ARG = "predictionId"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"

    const val HISTORY_DETAIL_ROUTE = "$HISTORY_DETAIL/{$PREDICTION_ID_ARG}"

    fun historyDetail(predictionId: String): String {
        return "$HISTORY_DETAIL/${Uri.encode(predictionId)}"
    }
}
