package com.snug.onlinechat

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseUser
import io.getstream.chat.android.compose.ui.channels.ChannelsScreen
import io.getstream.chat.android.compose.ui.messages.ChannelScreen
import io.getstream.chat.android.compose.ui.theme.ChatTheme
import io.getstream.chat.android.compose.viewmodel.messages.ChannelViewModelFactory

/** The signed-in part of the app: display name, connect to Stream, chat list, one-to-one chat. */
@Composable
fun ChatApp(firebaseUser: FirebaseUser, onSignOut: () -> Unit) {
    val context = LocalContext.current
    val userId = firebaseUser.phoneNumber.orEmpty().removePrefix("+").filter(Char::isDigit)
    val prefs = remember { context.getSharedPreferences("profile", Context.MODE_PRIVATE) }

    var name by remember { mutableStateOf(prefs.getString("name_$userId", null)) }
    var connected by remember { mutableStateOf(ChatService.isConnected) }
    var connectError by remember { mutableStateOf<String?>(null) }
    var openCid by remember { mutableStateOf<String?>(null) }
    var showNewChat by remember { mutableStateOf(false) }

    LaunchedEffect(context) { ChatService.init(context) }

    val savedName = name
    if (savedName == null) {
        DisplayNameScreen { entered ->
            prefs.edit().putString("name_$userId", entered).apply()
            name = entered
        }
        return
    }

    LaunchedEffect(savedName) {
        if (!ChatService.isConnected) {
            ChatService.connect(userId, savedName) { ok, err ->
                connected = ok
                connectError = err
            }
        }
    }

    if (!connected) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (connectError == null) {
                CircularProgressIndicator()
                Text("Connecting…", modifier = Modifier.padding(top = 16.dp))
            } else {
                Text("Could not connect: $connectError")
            }
        }
        return
    }

    val cid = openCid
    ChatTheme {
        if (cid != null) {
            ChannelScreen(
                viewModelFactory = ChannelViewModelFactory(context = context, channelId = cid),
                onBackPressed = { openCid = null },
            )
        } else {
            Scaffold(
                floatingActionButton = {
                    ExtendedFloatingActionButton(onClick = { showNewChat = true }) {
                        Text("New chat")
                    }
                },
            ) { padding ->
                Column(modifier = Modifier.padding(padding).fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Chats",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onSignOut) { Text("Sign out") }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        ChannelsScreen(
                            isShowingHeader = false,
                            onChannelClick = { channel -> openCid = channel.cid },
                        )
                    }
                }
            }
        }
    }

    if (showNewChat) {
        NewChatDialog(
            onDismiss = { showNewChat = false },
            onStart = { number ->
                showNewChat = false
                ChatService.startChat(number) { newCid, err ->
                    if (newCid != null) openCid = newCid else connectError = err
                }
            },
        )
    }
}

@Composable
private fun DisplayNameScreen(onSave: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("What should people call you?")
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Display name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        )
        Button(
            onClick = { onSave(text.trim()) },
            enabled = text.trim().isNotEmpty(),
            modifier = Modifier.padding(top = 16.dp),
        ) {
            Text("Continue")
        }
    }
}

@Composable
private fun NewChatDialog(onDismiss: () -> Unit, onStart: (String) -> Unit) {
    var number by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Start a chat") },
        text = {
            OutlinedTextField(
                value = number,
                onValueChange = { number = it },
                label = { Text("Phone number (with country code)") },
                placeholder = { Text("+91XXXXXXXXXX") },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onStart(number.filter(Char::isDigit)) },
                enabled = number.filter(Char::isDigit).length >= 8,
            ) { Text("Start") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
