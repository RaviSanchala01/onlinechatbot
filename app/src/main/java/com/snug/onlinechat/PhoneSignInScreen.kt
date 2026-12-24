package com.snug.onlinechat

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PhoneSignInScreen(vm: PhoneAuthViewModel = viewModel()) {
    val state = vm.uiState
    val activity = LocalContext.current as Activity

    var phone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when {
            state.signedIn -> {
                Text("Signed in as ${vm.currentUser?.phoneNumber ?: "unknown number"}")
                Button(onClick = { vm.signOut() }, modifier = Modifier.padding(top = 16.dp)) {
                    Text("Sign out")
                }
            }

            state.codeSent -> {
                Text("Enter the 6-digit code we sent to $phone")
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.filter(Char::isDigit).take(6) },
                    label = { Text("Code") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                )
                Button(
                    onClick = { vm.verifyCode(code) },
                    enabled = code.length == 6 && !state.loading,
                    modifier = Modifier.padding(top = 16.dp),
                ) {
                    Text("Verify")
                }
            }

            else -> {
                Text("Sign in with your phone number")
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone number (with country code)") },
                    placeholder = { Text("+91XXXXXXXXXX") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                )
                Button(
                    onClick = { vm.sendCode(activity, phone) },
                    enabled = !state.loading,
                    modifier = Modifier.padding(top = 16.dp),
                ) {
                    Text("Send code")
                }
            }
        }

        if (state.loading) {
            CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp))
        }

        state.error?.let {
            Text(it, modifier = Modifier.padding(top = 16.dp))
        }
    }
}
