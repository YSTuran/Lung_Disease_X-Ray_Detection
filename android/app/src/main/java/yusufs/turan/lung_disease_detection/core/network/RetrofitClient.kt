package yusufs.turan.lung_disease_detection.core.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import yusufs.turan.lung_disease_detection.BuildConfig
import yusufs.turan.lung_disease_detection.core.config.AppConfig
import yusufs.turan.lung_disease_detection.data.remote.api.LungApiService
import java.util.concurrent.TimeUnit

object RetrofitClient {

    val publicApi: LungApiService by lazy {
        createApi(createPublicOkHttpClient())
    }

    val api: LungApiService by lazy {
        createApi(createAuthenticatedOkHttpClient())
    }

    private fun createPublicOkHttpClient(): OkHttpClient {
        return baseOkHttpBuilder()
            .addInterceptor(createLoggingInterceptor())
            .build()
    }

    private fun createAuthenticatedOkHttpClient(): OkHttpClient {
        return baseOkHttpBuilder()
            .addInterceptor(AuthInterceptor())
            .addInterceptor(createLoggingInterceptor())
            .build()
    }

    private fun baseOkHttpBuilder(): OkHttpClient.Builder {
        return OkHttpClient.Builder()
            .connectTimeout(180, TimeUnit.SECONDS)
            .readTimeout(180, TimeUnit.SECONDS)
            .writeTimeout(180, TimeUnit.SECONDS)
            .callTimeout(180, TimeUnit.SECONDS)
    }

    private fun createLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    private fun createApi(client: OkHttpClient): LungApiService {
        return Retrofit.Builder()
            .baseUrl(AppConfig.BACKEND_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(LungApiService::class.java)
    }
}
