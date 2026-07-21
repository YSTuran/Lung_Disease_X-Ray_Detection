package yusufs.turan.lung_disease_detection.data.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

class FirebaseAuthManager(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser

    suspend fun signIn(email: String, password: String): FirebaseUser {
        val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
        return requireNotNull(result.user)
    }

    suspend fun register(email: String, password: String): FirebaseUser {
        val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        return requireNotNull(result.user)
    }

    suspend fun reloadCurrentUser(): FirebaseUser {
        val user = requireNotNull(firebaseAuth.currentUser)
        user.reload().await()
        return requireNotNull(firebaseAuth.currentUser)
    }

    suspend fun sendVerificationEmailToCurrentUser() {
        val user = requireNotNull(firebaseAuth.currentUser)
        user.sendEmailVerification().await()
    }

    suspend fun sendPasswordResetEmail(email: String) {
        firebaseAuth.sendPasswordResetEmail(email).await()
    }

    fun signOut() {
        firebaseAuth.signOut()
    }
}
