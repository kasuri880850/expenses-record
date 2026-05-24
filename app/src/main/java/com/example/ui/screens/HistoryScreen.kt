package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.ui.CategoryHelper
import com.example.ui.ExpenseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    navController: NavController,
    viewModel: ExpenseViewModel
) {
    val filteredTransactions by viewModel.filteredTransactions.collectAsStateWithLifecycle()
    val budgetConfig by viewModel.budgetConfig.collectAsStateWithLifecycle()

    val searchStr by viewModel.searchTitle.collectAsStateWithLifecycle()
    val filterCat by viewModel.filterCategory.collectAsStateWithLifecycle()
    val filterPeriod by viewModel.filterTimePeriod.collectAsStateWithLifecycle()
    val minAmtStr by viewModel.filterMinAmount.collectAsStateWithLifecycle()
    val maxAmtStr by viewModel.filterMaxAmount.collectAsStateWithLifecycle()

    var showAdvancedFilters by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transaction Ledger", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(
                        onClick = { showAdvancedFilters = !showAdvancedFilters },
                        modifier = Modifier.testTag("toggle_filters_btn")
                    ) {
                        Icon(
                            imageVector = if (showAdvancedFilters) Icons.Rounded.FilterListOff else Icons.Rounded.FilterList,
                            contentDescription = "Search Filter Toggle",
                            tint = if (showAdvancedFilters) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (searchStr.isNotEmpty() || filterCat != "All" || filterPeriod != "All" || minAmtStr.isNotEmpty() || maxAmtStr.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.resetFilters() },
                            modifier = Modifier.testTag("reset_filters_btn")
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = "Clear All Filters", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Text Field always visible
            PaddingValues(horizontal = 16.dp).let {
                Box(modifier = Modifier.padding(it)) {
                    OutlinedTextField(
                        value = searchStr,
                        onValueChange = { viewModel.searchTitle.value = it },
                        placeholder = { Text("Search title, store, memo...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_ledger_input")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Expandable Drawer for Advanced Filters
            AnimatedVisibility(visible = showAdvancedFilters) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Date filters chips list
                        Text("Statement Period", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Today", "This Week", "This Month").forEach { period ->
                                FilterChip(
                                    selected = filterPeriod == period,
                                    onClick = { viewModel.filterTimePeriod.value = period },
                                    label = { Text(period) },
                                    modifier = Modifier.testTag("period_chip_$period")
                                )
                            }
                        }

                        // Category Dropdown / List selection
                        Text("Category filter", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val allCategoriesForFilter = listOf("All") + CategoryHelper.allCategories.map { it.name }.distinct()
                            allCategoriesForFilter.forEach { cat ->
                                FilterChip(
                                    selected = filterCat == cat,
                                    onClick = { viewModel.filterCategory.value = cat },
                                    label = { Text(cat) },
                                    modifier = Modifier.testTag("cat_chip_$cat")
                                )
                            }
                        }

                        // Minimum/Maximum Amount limits
                        Text("Amount Thresholds (${budgetConfig.currency})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = minAmtStr,
                                onValueChange = { viewModel.filterMinAmount.value = it },
                                label = { Text("Min Amount") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ledger_filter_min"),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = maxAmtStr,
                                onValueChange = { viewModel.filterMaxAmount.value = it },
                                label = { Text("Max Amount") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ledger_filter_max"),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main filtered list
            if (filteredTransactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = "Not Found",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No transactions found matching filters.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredTransactions) { item ->
                        TransactionRow(
                            transaction = item,
                            currency = budgetConfig.currency,
                            onClick = {
                                navController.navigate("edit_expense/${item.id}")
                            }
                        )
                    }
                    
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }
}
