package yusufs.turan.lung_disease_detection.core.network

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

class AuthInterceptor(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val requestWithToken = chain.request().newBuilder()
            .header("Authorization", "Bearer ${getIdToken(forceRefresh = false)}")
            .build()

        val response = chain.proceed(requestWithToken)

        if (response.code != HTTP_UNAUTHORIZED) {
            return response
        }

        response.close()

        val requestWithFreshToken = chain.request().newBuilder()
            .header("Authorization", "Bearer ${getIdToken(forceRefresh = true)}")
            .build()

        return chain.proceed(requestWithFreshToken)
    }

    private fun getIdToken(forceRefresh: Boolean): String {
        val currentUser = firebaseAuth.currentUser
            ?: throw IOException("Firebase user session was not found.")

        val token = try {
            Tasks.await(currentUser.getIdToken(forceRefresh)).token
        } catch (exception: Exception) {
            throw IOException("Firebase ID token could not be retrieved.", exception)
        }

        if (token.isNullOrBlank()) {
            throw IOException("Firebase ID token is empty.")
        }

        return token
    }

    companion object {
        private const val HTTP_UNAUTHORIZED = 401
    }
}
