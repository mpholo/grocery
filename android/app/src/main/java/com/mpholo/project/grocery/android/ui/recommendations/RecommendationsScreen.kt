package com.mpholo.project.grocery.android.ui.recommendations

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpholo.project.grocery.android.data.AppGraph
import com.mpholo.project.grocery.android.data.GroceryRepository
import com.mpholo.project.grocery.android.data.model.Recommendation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecState(
    val loading: Boolean = true,
    val receiving: Boolean = true,
    val items: List<Recommendation> = emptyList(),
    val message: String? = null
)

class RecommendationsViewModel(
    private val repo: GroceryRepository = AppGraph.repository
) : ViewModel() {
    private val _state = MutableStateFlow(RecState())
    val state: StateFlow<RecState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            try {
                val receiving = repo.receiveRecommendations()
                val items = if (receiving) repo.recommendations() else emptyList()
                _state.update { it.copy(loading = false, receiving = receiving, items = items) }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, message = e.message ?: "Failed to load") }
            }
        }
    }

    fun setReceiving(receive: Boolean) {
        viewModelScope.launch {
            try {
                repo.setReceiveRecommendations(receive)
                load()
            } catch (e: Exception) {
                _state.update { it.copy(message = e.message ?: "Couldn't update preference") }
            }
        }
    }

    fun share(name: String, price: Double, store: String, note: String) {
        viewModelScope.launch {
            try {
                repo.shareRecommendation(name, price, store, note)
                _state.update { it.copy(message = "Shared with everyone") }
                load()
            } catch (e: Exception) {
                _state.update { it.copy(message = e.message ?: "Share failed") }
            }
        }
    }

    fun addToProducts(rec: Recommendation) {
        viewModelScope.launch {
            try {
                repo.addRecommendationToProducts(rec.id)
                _state.update { it.copy(message = "Added \"${rec.productName}\" to your products") }
            } catch (e: Exception) {
                _state.update { it.copy(message = e.message ?: "Couldn't add") }
            }
        }
    }

    fun consumeMessage() = _state.update { it.copy(message = null) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecommendationsScreen(onBack: () -> Unit, viewModel: RecommendationsViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var showShare by remember { mutableStateOf(false) }
    LaunchedEffect(state.message) { state.message?.let { snackbar.showSnackbar(it); viewModel.consumeMessage() } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recommendations", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showShare = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Share a deal") }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Opt-in / out control.
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Receive recommendations", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = state.receiving, onCheckedChange = { viewModel.setReceiving(it) })
            }

            if (!state.receiving) {
                Text(
                    "You've opted out. Turn the switch on to see shared deals from other users.",
                    modifier = Modifier.padding(24.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (!state.loading && state.items.isEmpty()) {
                Text(
                    "No recommendations yet. Share a deal to get things going!",
                    modifier = Modifier.padding(24.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.items, key = { it.id }) { rec ->
                        RecommendationCard(rec, onAdd = { viewModel.addToProducts(rec) })
                    }
                }
            }
        }
    }

    if (showShare) {
        ShareDealDialog(
            onDismiss = { showShare = false },
            onConfirm = { name, price, store, note ->
                viewModel.share(name, price, store, note)
                showShare = false
            }
        )
    }
}

@Composable
private fun RecommendationCard(rec: Recommendation, onAdd: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(rec.productName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                ) {
                    Text("R %.2f".format(rec.price), fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }
            if (!rec.store.isNullOrBlank()) {
                Text("at ${rec.store}", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (!rec.note.isNullOrBlank()) {
                Text(rec.note, style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp))
            }
            Text(
                "shared by ${rec.sharedBy ?: "someone"}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
            OutlinedButton(onClick = onAdd, modifier = Modifier.padding(top = 8.dp)) {
                Text("Add to my products")
            }
        }
    }
}

@Composable
private fun ShareDealDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, price: Double, store: String, note: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var store by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val price = priceText.toDoubleOrNull()
    val valid = name.trim().isNotEmpty() && store.trim().isNotEmpty() && price != null && price >= 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share a deal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Product") }, singleLine = true)
                OutlinedTextField(priceText, { priceText = it }, label = { Text("Price") }, singleLine = true,
                    isError = priceText.isNotEmpty() && price == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(store, { store = it }, label = { Text("Store") }, singleLine = true)
                OutlinedTextField(note, { note = it }, label = { Text("Note (optional)") })
            }
        },
        confirmButton = {
            TextButton(onClick = { if (valid) onConfirm(name, price!!, store, note) }, enabled = valid) {
                Text("Share")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
