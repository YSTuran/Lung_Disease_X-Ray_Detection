package yusufs.turan.lung_disease_detection.data.remote.api

import retrofit2.http.GET
import yusufs.turan.lung_disease_detection.data.remote.dto.AuthMeResponse

interface LungApiService {

    @GET("auth/me")
    suspend fun getCurrentUser(): AuthMeResponse
}
