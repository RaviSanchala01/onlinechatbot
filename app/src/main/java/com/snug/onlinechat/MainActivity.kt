package com.snug.onlinechat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot(vm: PhoneAuthViewModel = viewModel()) {
    val firebaseUser = vm.currentUser
    if (vm.uiState.signedIn && firebaseUser != null) {
        ChatApp(
            firebaseUser = firebaseUser,
            onSignOut = {
                ChatService.disconnect()
                vm.signOut()
            },
        )
    } else {
        PhoneSignInScreen(vm)
    }
}
