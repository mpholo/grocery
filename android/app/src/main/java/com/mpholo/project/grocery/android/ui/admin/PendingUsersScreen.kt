package com.mpholo.project.grocery.android.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpholo.project.grocery.android.data.AppGraph
import com.mpholo.project.grocery.android.data.AuthRepository
import com.mpholo.project.grocery.android.data.model.PendingUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PendingState(
    val loading: Boolean = true,
    val users: List<PendingUser> = emptyList(),
    val message: String? = null,
    val busyIds: Set<Long> = emptySet()
)

class PendingUsersViewModel(
    private val repo: AuthRepository = AppGraph.authRepository
) : ViewModel() {
    private val _state = MutableStateFlow(PendingState())
    val state: StateFlow<PendingState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            try {
                _state.update { it.copy(loading = false, users = repo.pending()) }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, message = e.message ?: "Failed to load") }
            }
        }
    }

    fun approve(user: PendingUser) = act(user.userId, approve = true, label = user.email ?: "user")
    fun reject(user: PendingUser) = act(user.userId, approve = false, label = user.email ?: "user")

    private fun act(id: Long, approve: Boolean, label: String) {
        _state.update { it.copy(busyIds = it.busyIds + id) }
        viewModelScope.launch {
            try {
                if (approve) repo.approve(id) else repo.reject(id)
                _state.update { s ->
                    s.copy(
                        users = s.users.filterNot { it.userId == id },
                        busyIds = s.busyIds - id,
                        message = if (approve) "Approved $label — setup link emailed" else "Rejected $label"
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(busyIds = it.busyIds - id, message = e.message ?: "Action failed") }
            }
        }
    }

    fun consumeMessage() = _state.update { it.copy(message = null) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PendingUsersScreen(onBack: () -> Unit, viewModel: PendingUsersViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.message) { state.message?.let { snackbar.showSnackbar(it); viewModel.consumeMessage() } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pending users", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        if (!state.loading && state.users.isEmpty()) {
            Text(
                "No pending signups.",
                modifier = Modifier.padding(padding).padding(24.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.users, key = { it.userId }) { user ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp)) {
                            Text(
                                listOfNotNull(user.firstName, user.lastName).joinToString(" ").ifBlank { "(no name)" },
                                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold
                            )
                            Text(user.email ?: "", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(Modifier.fillMaxWidth().padding(top = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                val busy = user.userId in state.busyIds
                                Button(onClick = { viewModel.approve(user) }, enabled = !busy) { Text("Approve") }
                                OutlinedButton(
                                    onClick = { viewModel.reject(user) }, enabled = !busy,
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error)
                                ) { Text("Reject") }
                            }
                        }
                    }
                }
            }
        }
    }
}
