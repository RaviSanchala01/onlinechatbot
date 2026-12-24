package com.snug.onlinechat

import android.app.Activity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

data class PhoneAuthUiState(
    val loading: Boolean = false,
    val codeSent: Boolean = false,
    val signedIn: Boolean = false,
    val error: String? = null,
)

class PhoneAuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    var uiState by mutableStateOf(PhoneAuthUiState(signedIn = auth.currentUser != null))
        private set

    private var verificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    private val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        // Some phones read the SMS automatically and finish sign-in here.
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            signIn(credential)
        }

        override fun onVerificationFailed(e: FirebaseException) {
            uiState = uiState.copy(loading = false, error = e.localizedMessage ?: "Verification failed")
        }

        override fun onCodeSent(
            id: String,
            token: PhoneAuthProvider.ForceResendingToken,
        ) {
            verificationId = id
            resendToken = token
            uiState = uiState.copy(loading = false, codeSent = true, error = null)
        }
    }

    fun sendCode(activity: Activity, rawPhone: String) {
        val phone = rawPhone.trim().replace(" ", "")
        if (!phone.startsWith("+") || phone.length < 8) {
            uiState = uiState.copy(error = "Enter the number with country code, for example +91XXXXXXXXXX")
            return
        }
        uiState = uiState.copy(loading = true, error = null)

        val builder = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
        resendToken?.let { builder.setForceResendingToken(it) }

        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }

    fun verifyCode(code: String) {
        val id = verificationId
        if (id == null) {
            uiState = uiState.copy(error = "Request a code first")
            return
        }
        signIn(PhoneAuthProvider.getCredential(id, code.trim()))
    }

    private fun signIn(credential: PhoneAuthCredential) {
        uiState = uiState.copy(loading = true, error = null)
        auth.signInWithCredential(credential)
            .addOnSuccessListener {
                uiState = PhoneAuthUiState(signedIn = true)
            }
            .addOnFailureListener { e ->
                uiState = uiState.copy(loading = false, error = e.localizedMessage ?: "Sign-in failed")
            }
    }

    fun signOut() {
        auth.signOut()
        verificationId = null
        resendToken = null
        uiState = PhoneAuthUiState()
    }
}
