package com.mpholo.project.grocery.android.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

/** The signed-out flow: login + signup + forgot password. */
@Composable
fun AuthFlow() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "login") {
        composable("login") {
            LoginScreen(
                onSignup = { nav.navigate("signup") },
                onForgot = { nav.navigate("forgot") }
            )
        }
        composable("signup") {
            SignupScreen(onDone = { nav.popBackStack() }, onBack = { nav.popBackStack() })
        }
        composable("forgot") {
            ForgotPasswordScreen(onDone = { nav.popBackStack() }, onBack = { nav.popBackStack() })
        }
    }
}

@Composable
private fun AuthScaffold(
    title: String,
    vm: AuthViewModel,
    content: @Composable (Modifier) -> Unit
) {
    val state by vm.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.error) { state.error?.let { snackbar.showSnackbar(it); vm.consumeError() } }
    LaunchedEffect(state.info) { state.info?.let { snackbar.showSnackbar(it); vm.consumeInfo() } }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Grocery",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            content(Modifier.fillMaxWidth())
            if (state.loading) {
                CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

@Composable
fun LoginScreen(onSignup: () -> Unit, onForgot: () -> Unit, vm: AuthViewModel = viewModel()) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val state by vm.state.collectAsState()
    AuthScaffold("Sign in", vm) { m ->
        OutlinedTextField(username, { username = it }, label = { Text("Username") },
            singleLine = true, modifier = m)
        OutlinedTextField(password, { password = it }, label = { Text("Password") },
            singleLine = true, visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = m)
        Button(onClick = { vm.login(username, password) }, enabled = !state.loading, modifier = m) {
            Text("Sign in")
        }
        TextButton(onClick = onForgot, modifier = m) { Text("Forgot password / username?") }
        TextButton(onClick = onSignup, modifier = m) { Text("New here? Create an account") }
    }
}

@Composable
fun SignupScreen(onDone: () -> Unit, onBack: () -> Unit, vm: AuthViewModel = viewModel()) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    val state by vm.state.collectAsState()
    AuthScaffold("Create account", vm) { m ->
        Text(
            "Sign up and an admin will approve your account; you'll then get an email " +
                "to set your username and password.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(firstName, { firstName = it }, label = { Text("First name") }, singleLine = true, modifier = m)
        OutlinedTextField(lastName, { lastName = it }, label = { Text("Last name") }, singleLine = true, modifier = m)
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = m)
        OutlinedTextField(phone, { phone = it }, label = { Text("Phone (optional)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = m)
        Button(
            onClick = { vm.signup(firstName, lastName, email, phone, onDone) },
            enabled = !state.loading, modifier = m
        ) { Text("Sign up") }
        TextButton(onClick = onBack, modifier = m) { Text("Back to sign in") }
    }
}

@Composable
fun ForgotPasswordScreen(onDone: () -> Unit, onBack: () -> Unit, vm: AuthViewModel = viewModel()) {
    var identifier by remember { mutableStateOf("") }
    val state by vm.state.collectAsState()
    AuthScaffold("Reset password", vm) { m ->
        Text(
            "Enter your username or email and we'll send a reset link.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(identifier, { identifier = it }, label = { Text("Username or email") },
            singleLine = true, modifier = m)
        Button(onClick = { vm.forgotPassword(identifier, onDone) }, enabled = !state.loading, modifier = m) {
            Text("Send reset link")
        }
        TextButton(onClick = onBack, modifier = m) { Text("Back to sign in") }
    }
}
