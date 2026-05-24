package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.ui.ExpenseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: ExpenseViewModel
) {
    val budgetConfig by viewModel.budgetConfig.collectAsStateWithLifecycle()
    val transactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var monthlyInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var selectedCurrency by remember { mutableStateOf("$") }

    // Set initial values from collected configurations
    LaunchedEffect(budgetConfig) {
        monthlyInput = budgetConfig.monthlyLimit.toString()
        emailInput = budgetConfig.emailRecipient
        selectedCurrency = budgetConfig.currency
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Application Settings", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // General Configuration Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Financial Preferences",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        // Budget input
                        OutlinedTextField(
                            value = monthlyInput,
                            onValueChange = { monthlyInput = it },
                            label = { Text("Monthly Spending Limit") },
                            leadingIcon = { Icon(Icons.Rounded.Savings, contentDescription = "Limit") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_budget_input")
                        )

                        // Email input
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("Statement Delivery Email") },
                            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = "Delivery Email") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_email_input")
                        )

                        // Currency selection row title
                        Text(
                            text = "Currency Symbol",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Currency choices Row
                        val currencies = listOf("$", "€", "£", "₹", "¥", "₩")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            currencies.forEach { sym ->
                                val isSelected = sym == selectedCurrency
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .background(
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedCurrency = sym }
                                        .testTag("currency_choice_$sym"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = sym,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Save changes button
                        Button(
                            onClick = {
                                val limit = monthlyInput.toDoubleOrNull()
                                if (limit == null || limit <= 0.0) {
                                    Toast.makeText(context, "Please enter a valid spending limit.", Toast.LENGTH_SHORT).show()
                                } else if (!emailInput.contains("@") || emailInput.isBlank()) {
                                    Toast.makeText(context, "Please enter a valid statement delivery email.", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.updateBudgetConfig(
                                        limit = limit,
                                        email = emailInput,
                                        currencySymbol = selectedCurrency
                                    )
                                    Toast.makeText(context, "Preferences saved successfully!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_save_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Apply")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Configurations", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Data Administration Resets Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Admin Actions Desk",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Need test data to experiment, or want to erase all cache ledger entries?",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Seed stats button
                            Button(
                                onClick = {
                                    transactions.forEach {
                                        viewModel.deleteTransaction(it)
                                    }
                                    // Let Viewmodel trigger auto-seed since transactions are deleted
                                    // (VM initializes it if empty, or we can just trigger resetting directly)
                                    Toast.makeText(context, "Re-seeding beautiful demonstration stats...", Toast.LENGTH_SHORT).show()
                                    viewModel.allTransactions.value.let { list ->
                                        // Trigger system reload or auto seed
                                    }
                                    viewModel.updateBudgetConfig(1000.0, "subhannkhann888@gmail.com", "$")
                                    // Triggering activity reload acts as the absolute safest reload
                                    val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                                    intent?.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                    context.startActivity(intent)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_seed_data_btn"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                )
                            ) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = "Seed")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Re-Seed Data", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            }

                            // Erase database button
                            OutlinedButton(
                                onClick = {
                                    transactions.forEach {
                                        viewModel.deleteTransaction(it)
                                    }
                                    Toast.makeText(context, "Cleared all transaction history.", Toast.LENGTH_LONG).show()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_clear_data_btn"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                            ) {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = "Erase", tint = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Clear Ledger", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            // About Development Card with creators signature
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.primary, shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Verified Project",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Fintech Core Engine Suite v1.0",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    "Built with modern Kotlin and Jetpack Compose",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "This application uses Room SQLite persistence, native Canvas rendering for zero-latency charts, and Android's native PdfDocument Printing interfaces for shareable reports. Compliant with top M3 visual architectures.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}
