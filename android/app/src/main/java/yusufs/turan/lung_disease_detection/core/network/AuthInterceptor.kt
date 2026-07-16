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
        val currentUser = firebaseAuth.currentUser
            ?: throw IOException("Firebase user session was not found.")

        val token = try {
            Tasks.await(currentUser.getIdToken(true)).token
        } catch (exception: Exception) {
            throw IOException("Firebase ID token could not be retrieved.", exception)
        }

        val requestBuilder = chain.request().newBuilder()

        if (token.isNullOrBlank()) {
            throw IOException("Firebase ID token is empty.")
        }

        requestBuilder.header("Authorization", "Bearer $token")

        return chain.proceed(requestBuilder.build())
    }
}
