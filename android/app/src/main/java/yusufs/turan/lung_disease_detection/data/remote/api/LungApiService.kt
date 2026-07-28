package yusufs.turan.lung_disease_detection.data.remote.api

import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import yusufs.turan.lung_disease_detection.data.remote.dto.AuthMeResponse
import yusufs.turan.lung_disease_detection.data.remote.dto.ConsentCreateRequest
import yusufs.turan.lung_disease_detection.data.remote.dto.ConsentResponse
import yusufs.turan.lung_disease_detection.data.remote.dto.DeleteAccountResponse
import yusufs.turan.lung_disease_detection.data.remote.dto.DeleteHistoryResponse
import yusufs.turan.lung_disease_detection.data.remote.dto.HealthResponse
import yusufs.turan.lung_disease_detection.data.remote.dto.MessageResponse
import yusufs.turan.lung_disease_detection.data.remote.dto.ModelInfoResponse
import yusufs.turan.lung_disease_detection.data.remote.dto.PredictionRecordResponse
import yusufs.turan.lung_disease_detection.data.remote.dto.ProfileResponse
import yusufs.turan.lung_disease_detection.data.remote.dto.ProfileUpdateRequest

interface LungApiService {

    @GET("/")
    suspend fun getRoot(): MessageResponse

    @GET("health")
    suspend fun getHealth(): HealthResponse

    @GET("auth/me")
    suspend fun getCurrentUser(): AuthMeResponse

    @Multipart
    @POST("predict")
    suspend fun predictXray(
        @Part file: MultipartBody.Part
    ): PredictionRecordResponse

    @GET("history")
    suspend fun getHistory(): List<PredictionRecordResponse>

    @GET("history/{predictionId}")
    suspend fun getHistoryDetail(
        @Path("predictionId") predictionId: String
    ): PredictionRecordResponse

    @DELETE("history/{predictionId}")
    suspend fun deleteHistory(
        @Path("predictionId") predictionId: String
    ): DeleteHistoryResponse

    @DELETE("history")
    suspend fun deleteAllHistory(): DeleteHistoryResponse

    @GET("profile")
    suspend fun getProfile(): ProfileResponse

    @PUT("profile")
    suspend fun updateProfile(
        @Body request: ProfileUpdateRequest
    ): ProfileResponse

    @DELETE("profile")
    suspend fun deleteAccount(): DeleteAccountResponse

    @GET("model-info")
    suspend fun getModelInfo(): ModelInfoResponse

    @GET("consents")
    suspend fun getConsents(): List<ConsentResponse>

    @POST("consents")
    suspend fun createConsent(
        @Body request: ConsentCreateRequest
    ): ConsentResponse
}
