package com.uniduka.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Loyalty
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uniduka.app.data.api.models.Customer
import com.uniduka.app.ui.theme.Primary
import com.uniduka.app.ui.theme.Secondary
import com.uniduka.app.ui.viewmodel.LoyaltyUiState
import com.uniduka.app.ui.viewmodel.LoyaltyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoyaltyScreen(
    onBack: (() -> Unit)? = null,
    viewModel: LoyaltyViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val actionMessage by viewModel.actionMessage.collectAsState()
    val actionLoading by viewModel.actionLoading.collectAsState()
    val customerResults by viewModel.customerSearchResults.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    var showAwardDialog by remember { mutableStateOf(false) }
    var showRedeemDialog by remember { mutableStateOf(false) }

    LaunchedEffect(actionMessage) {
        if (actionMessage != null) {
            snackbarHostState.showSnackbar(actionMessage!!)
            viewModel.clearActionMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Loyalty Program") },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.load() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (val state = uiState) {
                is LoyaltyUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Primary)
                    }
                }

                is LoyaltyUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                            Text(state.message, color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = { viewModel.load() }, colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
                                Text("Retry")
                            }
                        }
                    }
                }

                is LoyaltyUiState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Stats cards
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            LoyaltyStatCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Filled.Group,
                                value = state.stats.enrolled.toString(),
                                label = "Enrolled",
                                color = Primary
                            )
                            LoyaltyStatCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Filled.Star,
                                value = formatPoints(state.stats.totalPoints),
                                label = "Total Points",
                                color = Secondary
                            )
                            LoyaltyStatCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Filled.CardGiftcard,
                                value = state.stats.redemptions.toString(),
                                label = "Redemptions",
                                color = Color(0xFF6366f1)
                            )
                        }

                        // Program config card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Loyalty, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text("Program Configuration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                ConfigRow(label = "Points per TZS spent", value = "${state.program.pointsPerUnit}")
                                Spacer(modifier = Modifier.height(8.dp))
                                ConfigRow(label = "Redemption rate", value = "1 pt = TZS ${state.program.redemptionRate}")
                                Spacer(modifier = Modifier.height(8.dp))
                                ConfigRow(label = "Min. redemption", value = "${state.program.minimumRedemption} pts")
                                Spacer(modifier = Modifier.height(8.dp))
                                val statusColor = if (state.program.isActive) Secondary else MaterialTheme.colorScheme.error
                                val statusText = if (state.program.isActive) "Active" else "Inactive"
                                ConfigRow(label = "Status", value = statusText, valueColor = statusColor)
                            }
                        }

                        // Award/Redeem actions
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("Manage Points", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Button(
                                        onClick = { showAwardDialog = true },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = Secondary),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text("Award Points")
                                    }
                                    Button(
                                        onClick = { showRedeemDialog = true },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text("Redeem")
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    if (showAwardDialog) {
        PointsActionDialog(
            title = "Award Points",
            confirmLabel = "Award",
            confirmColor = Secondary,
            customerResults = customerResults,
            onSearch = { viewModel.searchCustomers(it) },
            onConfirm = { customerId, points, note ->
                viewModel.awardPoints(customerId, points, note)
                showAwardDialog = false
            },
            onDismiss = { showAwardDialog = false },
            actionLoading = actionLoading,
            showNote = true
        )
    }

    if (showRedeemDialog) {
        PointsActionDialog(
            title = "Redeem Points",
            confirmLabel = "Redeem",
            confirmColor = Primary,
            customerResults = customerResults,
            onSearch = { viewModel.searchCustomers(it) },
            onConfirm = { customerId, points, _ ->
                viewModel.redeemPoints(customerId, points)
                showRedeemDialog = false
            },
            onDismiss = { showRedeemDialog = false },
            actionLoading = actionLoading,
            showNote = false
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PointsActionDialog(
    title: String,
    confirmLabel: String,
    confirmColor: Color,
    customerResults: List<Customer>,
    onSearch: (String) -> Unit,
    onConfirm: (String, Int, String?) -> Unit,
    onDismiss: () -> Unit,
    actionLoading: Boolean,
    showNote: Boolean
) {
    var customerQuery by remember { mutableStateOf("") }
    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var pointsText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ExposedDropdownMenuBox(
                    expanded = expanded && customerResults.isNotEmpty(),
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = if (selectedCustomer != null) selectedCustomer!!.name else customerQuery,
                        onValueChange = {
                            customerQuery = it
                            selectedCustomer = null
                            onSearch(it)
                            expanded = true
                        },
                        label = { Text("Search Customer") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryEditable),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Primary, cursorColor = Primary)
                    )
                    ExposedDropdownMenu(
                        expanded = expanded && customerResults.isNotEmpty(),
                        onDismissRequest = { expanded = false }
                    ) {
                        customerResults.forEach { c ->
                            DropdownMenuItem(
                                text = { Text("${c.name} (${c.phone ?: "no phone"})") },
                                onClick = {
                                    selectedCustomer = c
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = pointsText,
                    onValueChange = { pointsText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Points") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Primary, cursorColor = Primary)
                )
                if (showNote) {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Primary, cursorColor = Primary)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val c = selectedCustomer ?: return@Button
                    val pts = pointsText.toIntOrNull() ?: return@Button
                    onConfirm(c.id, pts, note.ifBlank { null })
                },
                colors = ButtonDefaults.buttonColors(containerColor = confirmColor),
                enabled = selectedCustomer != null && pointsText.isNotBlank() && !actionLoading
            ) {
                if (actionLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text(confirmLabel)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun LoyaltyStatCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    value: String,
    label: String,
    color: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ConfigRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = valueColor)
    }
}

private fun formatPoints(value: Long): String {
    return when {
        value >= 1_000_000 -> "${value / 1_000_000}M"
        value >= 1_000 -> "${value / 1_000}K"
        else -> value.toString()
    }
}
