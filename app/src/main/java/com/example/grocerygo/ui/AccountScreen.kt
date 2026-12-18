package com.example.grocerygo.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.grocerygo.R
import com.example.grocerygo.data.LocalAccount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AccountGate(account: LocalAccount, model: GroceryViewModel) {
    var access by remember { mutableStateOf(account.signedIn || account.guest) }
    var showAccount by remember { mutableStateOf(false) }
    if (access && !showAccount) {
        GroceryApp(model, onAccount = { showAccount = true })
    } else {
        val existing = account.name
        var name by remember { mutableStateOf(existing.orEmpty()) }
        var password by remember { mutableStateOf("") }
        var error by remember { mutableStateOf("") }
        var busy by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().systemBarsPadding().imePadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Image(painterResource(R.drawable.ic_grocery), null, Modifier.size(80.dp))
                Text("GroceryGo", fontFamily = FontFamily.Serif, style = MaterialTheme.typography.headlineLarge)
                if (account.signedIn && showAccount) {
                    Text("Signed in as ${account.name}", style = MaterialTheme.typography.titleLarge)
                    Text("Your shopping list and purchase history are saved on this device.")
                    Button(onClick = { if (account.signOut()) { access = false; showAccount = false } },
                        Modifier.fillMaxWidth()) { Text("Sign out") }
                } else {
                    Text(if (existing == null) "Create your account" else "Welcome back",
                        style = MaterialTheme.typography.headlineSmall)
                    Text("Your profile and shopping data stay on this device.")
                    OutlinedTextField(name, { name = it; error = "" },
                        label = { Text("Username") }, singleLine = true, enabled = !busy,
                        modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(password, { password = it; error = "" },
                        label = { Text("Password") }, singleLine = true, enabled = !busy,
                        visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                    if (existing == null) Text("Use at least six characters.", style = MaterialTheme.typography.bodySmall)
                    if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
                    Button(onClick = {
                        busy = true
                        scope.launch {
                            val ok = withContext(Dispatchers.IO) {
                                if (existing == null) account.create(name, password) else account.signIn(name, password)
                            }
                            busy = false
                            if (ok) { password = ""; access = true; showAccount = false }
                            else error = if (existing == null) "Enter a username and at least six password characters."
                                else "The username or password is incorrect."
                        }
                    }, enabled = !busy && name.isNotBlank() && password.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
                        Text(if (existing == null) "Create account" else "Sign in")
                    }
                    if (existing == null && !access) {
                        OutlinedButton(onClick = { if (account.continueAsGuest()) access = true },
                            Modifier.fillMaxWidth(), enabled = !busy) { Text("Continue as guest") }
                    }
                }
                if (access) TextButton(onClick = { showAccount = false }, enabled = !busy) { Text("Back to groceries") }
            }
        }
    }
}
