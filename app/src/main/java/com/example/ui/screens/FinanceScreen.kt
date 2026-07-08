package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.BudgetLimit
import com.example.data.BudgetTransaction
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val transactions by viewModel.allTransactions.collectAsState()
    val budgetLimits by viewModel.budgetLimits.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()

    val locale = remember(selectedLanguage) {
        if (selectedLanguage == "TH") Locale("th", "TH") else Locale("en", "US")
    }

    val currencyFormat = remember(selectedLanguage) {
        NumberFormat.getCurrencyInstance(locale)
    }

    // Form inputs state
    var isIncome by remember { mutableStateOf(false) }
    val categoriesMap = if (isIncome) viewModel.incomePresets else viewModel.expensePresets
    val categories = categoriesMap.keys.toList()

    var selectedCategory by remember { mutableStateOf(categories.firstOrNull() ?: "") }
    var selectedDetail by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }

    // Dropdowns
    var categoryExpanded by remember { mutableStateOf(false) }
    var detailExpanded by remember { mutableStateOf(false) }

    var selectedTab by remember { mutableStateOf(0) }

    // Dialog state
    var showSetBudgetDialog by remember { mutableStateOf(false) }
    var budgetDialogCategory by remember { mutableStateOf("") }

    // Reset selectedCategory when isIncome changes
    LaunchedEffect(isIncome) {
        val availableCats = if (isIncome) viewModel.incomePresets.keys.toList() else viewModel.expensePresets.keys.toList()
        selectedCategory = availableCats.firstOrNull() ?: ""
        selectedDetail = ""
    }

    // Reset selectedDetail when selectedCategory changes
    LaunchedEffect(selectedCategory) {
        val details = categoriesMap[selectedCategory]
        selectedDetail = details?.firstOrNull() ?: ""
    }

    Scaffold(
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()
            // Stats Header
            FinanceStatsHeader(
                transactions = transactions,
                selectedLanguage = selectedLanguage,
                currencyFormat = currencyFormat,
                isDarkTheme = isDarkTheme,
                onLanguageToggle = { viewModel.toggleLanguage() },
                onThemeToggle = { viewModel.toggleTheme() }
            )

            // Screen Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(Trans.t("log_book", selectedLanguage), fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(20.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(Trans.t("reports_budgets", selectedLanguage), fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.PieChart, contentDescription = null, modifier = Modifier.size(20.dp)) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text(Trans.t("ai_coach", selectedLanguage), fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp)) }
                )
            }

            if (selectedTab == 0) {
                // LOG BOOK & TRANSACTION ENTRY
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    item {
                        // Quick Entry Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = Trans.t("quick_entry", selectedLanguage),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )

                                // Income / Expense Switcher Button Row
                                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                    SegmentedButton(
                                        selected = !isIncome,
                                        onClick = { isIncome = false },
                                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                                    ) {
                                        Text(Trans.t("expense", selectedLanguage), fontWeight = FontWeight.Bold)
                                    }
                                    SegmentedButton(
                                        selected = isIncome,
                                        onClick = { isIncome = true },
                                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                                    ) {
                                        Text(Trans.t("income", selectedLanguage), fontWeight = FontWeight.Bold)
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Category Select
                                    Box(modifier = Modifier.weight(1f)) {
                                        OutlinedTextField(
                                            value = Trans.cat(selectedCategory, selectedLanguage),
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text(Trans.t("category", selectedLanguage)) },
                                            trailingIcon = {
                                                IconButton(onClick = { categoryExpanded = true }) {
                                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth().clickable { categoryExpanded = true }
                                        )
                                        DropdownMenu(
                                            expanded = categoryExpanded,
                                            onDismissRequest = { categoryExpanded = false }
                                        ) {
                                            categories.forEach { cat ->
                                                DropdownMenuItem(
                                                    text = { Text(Trans.cat(cat, selectedLanguage)) },
                                                    onClick = {
                                                        selectedCategory = cat
                                                        categoryExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    // Detail Select
                                    Box(modifier = Modifier.weight(1f)) {
                                        OutlinedTextField(
                                            value = selectedDetail,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text(Trans.t("detail_preset", selectedLanguage)) },
                                            trailingIcon = {
                                                IconButton(onClick = { detailExpanded = true }) {
                                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth().clickable { detailExpanded = true }
                                        )
                                        DropdownMenu(
                                            expanded = detailExpanded,
                                            onDismissRequest = { detailExpanded = false }
                                        ) {
                                            categoriesMap[selectedCategory]?.forEach { det ->
                                                DropdownMenuItem(
                                                    text = { Text(det) },
                                                    onClick = {
                                                        selectedDetail = det
                                                        detailExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Amount text field
                                OutlinedTextField(
                                    value = amountText,
                                    onValueChange = { amountText = it },
                                    label = { Text(Trans.t("amount", selectedLanguage)) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    leadingIcon = { Text("฿", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                                    modifier = Modifier.fillMaxWidth().testTag("add_transaction_amount_input"),
                                    singleLine = true
                                )

                                // Optional notes field
                                OutlinedTextField(
                                    value = notesText,
                                    onValueChange = { notesText = it },
                                    label = { Text(Trans.t("notes", selectedLanguage)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

                                Button(
                                    onClick = {
                                        val amt = amountText.toDoubleOrNull()
                                        if (amt != null && amt > 0.0) {
                                            viewModel.addTransaction(
                                                title = selectedDetail.ifEmpty() { selectedCategory },
                                                amount = amt,
                                                isIncome = isIncome,
                                                category = selectedCategory,
                                                notes = notesText,
                                                dateMillis = System.currentTimeMillis()
                                            )
                                            // Reset inputs
                                            amountText = ""
                                            notesText = ""
                                        }
                                    },
                                    enabled = amountText.toDoubleOrNull() != null && (amountText.toDoubleOrNull() ?: 0.0) > 0.0,
                                    modifier = Modifier.fillMaxWidth().testTag("add_transaction_btn"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.AddCard, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(Trans.t("add_record", selectedLanguage), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = Trans.t("recent_transactions", selectedLanguage),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    if (transactions.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.ReceiptLong,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                            modifier = Modifier.size(48.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(Trans.t("no_transactions", selectedLanguage), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    } else {
                        items(transactions, key = { it.id }) { tx ->
                            TransactionItem(
                                transaction = tx,
                                selectedLanguage = selectedLanguage,
                                currencyFormat = currencyFormat,
                                onDelete = { viewModel.deleteTransaction(tx.id) }
                            )
                        }
                    }
                }
            } else if (selectedTab == 1) {
                // REPORTS & CATEGORY BUDGET LIMITS
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    item {
                        ReportChartCard(
                            transactions = transactions,
                            selectedLanguage = selectedLanguage,
                            currencyFormat = currencyFormat
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = Trans.t("category_budgets", selectedLanguage),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Button(
                                onClick = {
                                    budgetDialogCategory = viewModel.expensePresets.keys.firstOrNull() ?: ""
                                    showSetBudgetDialog = true
                                },
                                modifier = Modifier.testTag("add_budget_btn")
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(Trans.t("limit_set", selectedLanguage))
                            }
                        }
                    }

                    val expenseCategories = viewModel.expensePresets.keys.toList()
                    val budgetsList = expenseCategories.map { cat ->
                        val limit = budgetLimits.find { it.category == cat }?.limitAmount ?: 0.0
                        val spent = transactions
                            .filter { !it.isIncome && it.category == cat }
                            .sumOf { it.amount }
                        CategoryBudgetStatus(cat, limit, spent)
                    }.filter { it.limitAmount > 0.0 }

                    if (budgetsList.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.NotificationsNone,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = Trans.t("no_limits", selectedLanguage),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = Trans.t("set_limit_desc", selectedLanguage),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        items(budgetsList, key = { it.category }) { status ->
                            BudgetStatusItem(
                                status = status,
                                selectedLanguage = selectedLanguage,
                                currencyFormat = currencyFormat,
                                onDelete = { viewModel.deleteBudgetLimit(status.category) }
                            )
                        }
                    }
                }
            } else {
                // AI COACH VIEW
                Box(modifier = Modifier.weight(1f)) {
                    AnalysisAndCoachView(
                        transactions = transactions,
                        viewModel = viewModel,
                        selectedLanguage = selectedLanguage,
                        currencyFormat = currencyFormat
                    )
                }
            }
        }
    }

    if (showSetBudgetDialog) {
        SetBudgetLimitDialog(
            presetCategories = viewModel.expensePresets.keys.toList(),
            initialCategory = budgetDialogCategory,
            selectedLanguage = selectedLanguage,
            onDismiss = { showSetBudgetDialog = false },
            onSave = { cat, limit ->
                viewModel.setBudgetLimit(cat, limit)
                showSetBudgetDialog = false
            }
        )
    }
}

data class CategoryBudgetStatus(
    val category: String,
    val limitAmount: Double,
    val spentAmount: Double
)

@Composable
fun FinanceStatsHeader(
    transactions: List<BudgetTransaction>,
    selectedLanguage: String,
    currencyFormat: NumberFormat,
    isDarkTheme: Boolean,
    onLanguageToggle: () -> Unit,
    onThemeToggle: () -> Unit
) {
    val totalIncome = transactions.filter { it.isIncome }.sumOf { it.amount }
    val totalExpense = transactions.filter { !it.isIncome }.sumOf { it.amount }
    val balance = totalIncome - totalExpense

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Trans.t("net_balance", selectedLanguage),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Theme toggle button
                    IconButton(
                        onClick = onThemeToggle,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Text(if (isDarkTheme) "🌙" else "☀️", fontSize = 16.sp)
                    }

                    // Beautiful Language Switcher Widget
                    Button(
                        onClick = onLanguageToggle,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f),
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(
                            text = if (selectedLanguage == "TH") "🇹🇭 TH" else "🇬🇧 EN",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            Text(
                text = currencyFormat.format(balance),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = if (balance >= 0) MaterialTheme.colorScheme.onPrimaryContainer else Color(0xFFEF5350)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Income Mini section
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = Trans.t("income", selectedLanguage),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Text(
                        text = currencyFormat.format(totalIncome),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF4CAF50)
                    )
                }

                // Divider
                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .width(1.dp)
                        .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f))
                )

                // Expense Mini section
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TrendingDown,
                            contentDescription = null,
                            tint = Color(0xFFEF5350),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = Trans.t("expense", selectedLanguage),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Text(
                        text = currencyFormat.format(totalExpense),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFEF5350)
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionItem(
    transaction: BudgetTransaction,
    selectedLanguage: String,
    currencyFormat: NumberFormat,
    onDelete: () -> Unit
) {
    val dateFormat = remember(selectedLanguage) {
        val locale = if (selectedLanguage == "TH") Locale("th", "TH") else Locale("en", "US")
        SimpleDateFormat("MMM dd, yyyy", locale)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("transaction_item_${transaction.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (transaction.isIncome) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (transaction.isIncome) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                        contentDescription = null,
                        tint = if (transaction.isIncome) Color(0xFF2E7D32) else Color(0xFFC2185B),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = transaction.title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = Trans.cat(transaction.category, selectedLanguage),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = dateFormat.format(Date(transaction.dateMillis)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                    if (transaction.notes.isNotEmpty()) {
                        Text(
                            text = transaction.notes,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${if (transaction.isIncome) "+" else "-"}${currencyFormat.format(transaction.amount)}",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (transaction.isIncome) Color(0xFF2E7D32) else Color(0xFFC2185B)
                )

                Spacer(modifier = Modifier.width(4.dp))

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_tx_btn_${transaction.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
fun BudgetStatusItem(
    status: CategoryBudgetStatus,
    selectedLanguage: String,
    currencyFormat: NumberFormat,
    onDelete: () -> Unit
) {
    val progress = if (status.limitAmount > 0) (status.spentAmount / status.limitAmount).toFloat() else 0f
    val isOverBudget = status.spentAmount > status.limitAmount

    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "budget_progress"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = Trans.cat(status.category, selectedLanguage),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (isOverBudget) Trans.t("over_limit", selectedLanguage) else Trans.t("within_limit", selectedLanguage),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOverBudget) MaterialTheme.colorScheme.error else Color(0xFF2E7D32)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${currencyFormat.format(status.spentAmount)} / ${currencyFormat.format(status.limitAmount)}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onDelete) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                    }
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = if (isOverBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f)
            )
        }
    }
}

@Composable
fun ReportChartCard(
    transactions: List<BudgetTransaction>,
    selectedLanguage: String,
    currencyFormat: NumberFormat
) {
    val expenses = transactions.filter { !it.isIncome }
    val totalExpense = expenses.sumOf { it.amount }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = Trans.t("category_budgets", selectedLanguage),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            )

            if (totalExpense <= 0) {
                Box(
                    modifier = Modifier.height(140.dp).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No expense records to calculate charts.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                val colorsList = listOf(
                    Color(0xFFFF8A80), Color(0xFFFFD54F), Color(0xFF81C784),
                    Color(0xFF4FC3F7), Color(0xFFBA68C8), Color(0xFFFFB74D),
                    Color(0xFFA1887F), Color(0xFF90A4AE)
                )

                val categoryTotals = expenses
                    .groupBy { it.category }
                    .mapValues { (_, txs) -> txs.sumOf { it.amount } }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Modern Pie Donut Chart Canvas
                    Canvas(
                        modifier = Modifier
                            .size(120.dp)
                            .testTag("category_pie_canvas")
                    ) {
                        val strokeWidth = 18.dp.toPx()
                        var currentStartAngle = -90f

                        categoryTotals.values.forEachIndexed { index, amount ->
                            val sweepAngle = (amount / totalExpense * 360f).toFloat()
                            val color = colorsList[index % colorsList.size]

                            drawArc(
                                color = color,
                                startAngle = currentStartAngle,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                style = Stroke(width = strokeWidth),
                                size = Size(size.width, size.height)
                            )
                            currentStartAngle += sweepAngle
                        }
                    }

                    // Legends list
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        categoryTotals.keys.forEachIndexed { index, cat ->
                            val amt = categoryTotals[cat] ?: 0.0
                            val pct = (amt / totalExpense * 100).toInt()
                            val color = colorsList[index % colorsList.size]

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = Trans.cat(cat, selectedLanguage),
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "$pct% (${currencyFormat.format(amt)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetBudgetLimitDialog(
    presetCategories: List<String>,
    initialCategory: String,
    selectedLanguage: String,
    onDismiss: () -> Unit,
    onSave: (category: String, limit: Double) -> Unit
) {
    var selectedCat by remember { mutableStateOf(initialCategory) }
    var limitText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = Trans.t("set_budget_title", selectedLanguage),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                // Category select drop
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = Trans.cat(selectedCat, selectedLanguage),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(Trans.t("category", selectedLanguage)) },
                        trailingIcon = {
                            IconButton(onClick = { expanded = true }) {
                                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().clickable { expanded = true }
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        presetCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(Trans.cat(cat, selectedLanguage)) },
                                onClick = {
                                    selectedCat = cat
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = limitText,
                    onValueChange = { limitText = it },
                    label = { Text(Trans.t("limit_amount", selectedLanguage)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth().testTag("budget_limit_input_field"),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(Trans.t("cancel", selectedLanguage))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val limitVal = limitText.toDoubleOrNull()
                            if (limitVal != null && limitVal > 0) {
                                onSave(selectedCat, limitVal)
                            }
                        },
                        enabled = limitText.toDoubleOrNull() != null
                    ) {
                        Text(Trans.t("save_limit", selectedLanguage))
                    }
                }
            }
        }
    }
}

@Composable
fun AnalysisAndCoachView(
    transactions: List<BudgetTransaction>,
    viewModel: MainViewModel,
    selectedLanguage: String,
    currencyFormat: NumberFormat
) {
    var analysisPeriodIsYearly by remember { mutableStateOf(false) }

    // Targets percentages state
    var targetSavingsPct by remember { mutableStateOf(20f) }
    var targetInvestingPct by remember { mutableStateOf(10f) }
    var targetMortgagePct by remember { mutableStateOf(25f) }
    var targetBillsPct by remember { mutableStateOf(20f) }

    val periodDays = if (analysisPeriodIsYearly) 365 else 30
    val currentTime = System.currentTimeMillis()
    val periodStartMillis = currentTime - (periodDays.toLong() * 24 * 60 * 60 * 1000)

    val periodTransactions = transactions.filter { it.dateMillis >= periodStartMillis }

    // Aggregate values
    val totalIncome = periodTransactions.filter { it.isIncome }.sumOf { it.amount }
    val totalSavings = periodTransactions.filter { !it.isIncome && it.category == "Savings & Goals" }.sumOf { it.amount }
    val totalInvesting = periodTransactions.filter { !it.isIncome && it.category == "Investing" }.sumOf { it.amount }
    val totalMortgage = periodTransactions.filter { !it.isIncome && it.category == "Mortgage & Loans" }.sumOf { it.amount }
    val totalBills = periodTransactions.filter { !it.isIncome && it.category == "Bills & Utilities" }.sumOf { it.amount }
    val totalOtherExpense = periodTransactions.filter { !it.isIncome && it.category != "Savings & Goals" && it.category != "Investing" && it.category != "Mortgage & Loans" && it.category != "Bills & Utilities" }.sumOf { it.amount }

    val totalExpenses = totalSavings + totalInvesting + totalMortgage + totalBills + totalOtherExpense

    // Percentages computed against total income, fallback to total expenses
    val denominator = if (totalIncome > 0) totalIncome else (if (totalExpenses > 0) totalExpenses else 1.0)
    val actualSavingsPct = ((totalSavings / denominator) * 100).toFloat()
    val actualInvestingPct = ((totalInvesting / denominator) * 100).toFloat()
    val actualMortgagePct = ((totalMortgage / denominator) * 100).toFloat()
    val actualBillsPct = ((totalBills / denominator) * 100).toFloat()

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // AI Coach Pixar-Style Welcome Banner with Chef Remy Illustration!
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Interactive chef illustration
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.img_remy_chef_1783485701213),
                        contentDescription = "Chef Remy",
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = Trans.t("remy_title", selectedLanguage),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = Trans.t("remy_quote", selectedLanguage),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Timeframe Selector Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Trans.t("timeframe", selectedLanguage),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.width(220.dp)
                ) {
                    SegmentedButton(
                        selected = !analysisPeriodIsYearly,
                        onClick = { analysisPeriodIsYearly = false },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Text(if (selectedLanguage == "TH") "รายเดือน" else "Monthly", fontSize = 11.sp)
                    }
                    SegmentedButton(
                        selected = analysisPeriodIsYearly,
                        onClick = { analysisPeriodIsYearly = true },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) {
                        Text(if (selectedLanguage == "TH") "รายปี" else "Yearly", fontSize = 11.sp)
                    }
                }
            }
        }

        // Period Totals Overview Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (analysisPeriodIsYearly) Trans.t("yearly", selectedLanguage) else Trans.t("monthly", selectedLanguage),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(Trans.t("total_income", selectedLanguage), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(currencyFormat.format(totalIncome), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF22C55E))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Trans.t("total_expenses", selectedLanguage), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(currencyFormat.format(totalExpenses), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFFEF4444))
                        }
                    }

                    if (totalIncome == 0.0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = Trans.t("no_income_warning", selectedLanguage),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }

        // Sliders config card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = Trans.t("budget_recipe", selectedLanguage),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Savings Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(Trans.t("savings_goals", selectedLanguage), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text("${targetSavingsPct.toInt()}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = targetSavingsPct,
                            onValueChange = { targetSavingsPct = it },
                            valueRange = 0f..50f,
                            steps = 9
                        )
                    }

                    // Investing Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(Trans.t("investing", selectedLanguage), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text("${targetInvestingPct.toInt()}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = targetInvestingPct,
                            onValueChange = { targetInvestingPct = it },
                            valueRange = 0f..50f,
                            steps = 9
                        )
                    }

                    // Mortgage Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(Trans.t("mortgage_loans", selectedLanguage), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text("${targetMortgagePct.toInt()}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = targetMortgagePct,
                            onValueChange = { targetMortgagePct = it },
                            valueRange = 0f..50f,
                            steps = 9
                        )
                    }

                    // Bills Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(Trans.t("bills_utilities", selectedLanguage), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text("${targetBillsPct.toInt()}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = targetBillsPct,
                            onValueChange = { targetBillsPct = it },
                            valueRange = 0f..50f,
                            steps = 9
                        )
                    }
                }
            }
        }

        // Progress indicators
        item {
            AllocationProgressCard(
                title = Trans.t("savings_goals", selectedLanguage),
                actualAmount = totalSavings,
                actualPct = actualSavingsPct,
                targetPct = targetSavingsPct,
                color = PixarGreenPrimary,
                emoji = "🐷",
                selectedLanguage = selectedLanguage,
                currencyFormat = currencyFormat
            )
        }

        item {
            AllocationProgressCard(
                title = Trans.t("investing", selectedLanguage),
                actualAmount = totalInvesting,
                actualPct = actualInvestingPct,
                targetPct = targetInvestingPct,
                color = PixarSkyBlue,
                emoji = "🚀",
                selectedLanguage = selectedLanguage,
                currencyFormat = currencyFormat
            )
        }

        item {
            AllocationProgressCard(
                title = Trans.t("mortgage_loans", selectedLanguage),
                actualAmount = totalMortgage,
                actualPct = actualMortgagePct,
                targetPct = targetMortgagePct,
                color = PixarButtercupYellow,
                emoji = "🏠",
                isExpenseLimit = true,
                selectedLanguage = selectedLanguage,
                currencyFormat = currencyFormat
            )
        }

        item {
            AllocationProgressCard(
                title = Trans.t("bills_utilities", selectedLanguage),
                actualAmount = totalBills,
                actualPct = actualBillsPct,
                targetPct = targetBillsPct,
                color = PixarBubblePink,
                emoji = "⚡",
                isExpenseLimit = true,
                selectedLanguage = selectedLanguage,
                currencyFormat = currencyFormat
            )
        }

        // Pixar Coach Dynamic Dialog bubbles!
        item {
            Text(
                text = if (selectedLanguage == "TH") "คำแนะนำจากทีมงานแอนิเมชัน" else "Pixar Coach Smart Recommendations",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        // Woody Bubble
        item {
            val isMeetingSavings = actualSavingsPct >= targetSavingsPct
            val dialogueText = if (isMeetingSavings) {
                if (selectedLanguage == "TH") "ฮาร์ดี้! ยอดเยี่ยมมากคู่หู! คุณทำออมทรัพย์ได้ถึงเป้าหมายแล้ว ได้ตั้ง ${actualSavingsPct.toInt()}% ซึ่งเกินเป้าหมาย ${targetSavingsPct.toInt()}% นายอำเภอคนเก่งของเมืองเลยนะเนี่ย!"
                else "Yee-haw! You're meeting your savings target of ${targetSavingsPct.toInt()}%! You're the star sheriff of this financial town!"
            } else {
                if (selectedLanguage == "TH") "วู้ดดี้แจ้งข่าวร้ายหน่อยเพื่อน! กระปุกออมสินหมูของพวกเราออมเงินได้แค่ ${actualSavingsPct.toInt()}% เอง ยังไม่ถึงเป้าหมาย ${targetSavingsPct.toInt()}% เลย มาช่วยกันดันหน่อยให้สมกับเป็นของเล่นแสนเก่ง!"
                else "Our piggy bank has got a slight leak! You're currently saving ${actualSavingsPct.toInt()}% out of your ${targetSavingsPct.toInt()}% target. Let's make Andy proud and set aside a bit more!"
            }
            PixarDialogueBubble(
                characterName = if (selectedLanguage == "TH") "นายอำเภอ วู้ดดี้ (Woody)" else "Woody (Savings Sheriff)",
                characterEmoji = "🤠",
                dialogue = dialogueText,
                backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            )
        }

        // Buzz Lightyear Bubble
        item {
            val isMeetingInvesting = actualInvestingPct >= targetInvestingPct
            val dialogueText = if (isMeetingInvesting) {
                if (selectedLanguage == "TH") "สู่อวกาศอันไกลโพ้น! คุณลงทุนไปแล้วตั้ง ${actualInvestingPct.toInt()}% ของทั้งหมด ทะยานขึ้นสู่ยานอวกาศความมั่นคงทางการเงินแล้ว!"
                else "To infinity and beyond! Investing ${actualInvestingPct.toInt()}% of your assets is securing a fantastic warp-speed trajectory!"
            } else {
                if (selectedLanguage == "TH") "ผู้พิทักษ์จักรวาล! ตอนนี้อัตราลงทุนของพวกเราอยู่แค่ ${actualInvestingPct.toInt()}% ต่ำกว่าขีดเป้าหมาย ${targetInvestingPct.toInt()}% มาเพิ่มพาวเวอร์บอร์ดด่วนเพื่อเร่งความเร็วด่วน!"
                else "Ranger, we are falling behind the hyper-speed target of ${targetInvestingPct.toInt()}%! Boosting index or stock contributions by just $25/week will power up our thrusters!"
            }
            PixarDialogueBubble(
                characterName = if (selectedLanguage == "TH") "บัซ ไลท์เยียร์ (Buzz)" else "Buzz Lightyear (Investment Ranger)",
                characterEmoji = "👨‍🚀",
                dialogue = dialogueText,
                backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            )
        }

        // Lightning McQueen Bubble
        item {
            val isOverMortgage = actualMortgagePct > targetMortgagePct
            val dialogueText = if (isOverMortgage) {
                if (selectedLanguage == "TH") "เหยียบเบรกด่วน! ก๊าซหมดแล้วพวก! ยอดผ่อนบ้านและกู้ยืมสูงเกินไปตั้ง ${actualMortgagePct.toInt()}% ซึ่งเกินเกราะจำกัดที่ ${targetMortgagePct.toInt()}% ลองดริฟท์ลดค่าใช้จ่ายอื่นเพื่อเข้าโค้งให้ปลอดภัยนะ!"
                else "Ka-chow! Watch the drift there, kid! Your mortgage and loan repayments are taking up ${actualMortgagePct.toInt()}% of your income, exceeding your ${targetMortgagePct.toInt()}% safety bumper. Slow down and check for refinancing routes!"
            } else {
                if (selectedLanguage == "TH") "เค้าช้าว! ยอดผ่อนบ้านและหนี้สินเพียง ${actualMortgagePct.toInt()}% อยู่ต่ำกว่ากรอบควบคุม ${targetMortgagePct.toInt()}% รถแข่งคันนี้แล่นเข้าเส้นชัยอย่างรวดเร็วและปลอดภัยมาก!"
                else "Zoom! You're navigating the mortgage track flawlessly at ${actualMortgagePct.toInt()}% under your ${targetMortgagePct.toInt()}% ceiling. Keep that steering wheel steady!"
            }
            PixarDialogueBubble(
                characterName = if (selectedLanguage == "TH") "ไลท์นิ่ง แม็คควีน (McQueen)" else "Lightning McQueen (Debt Check)",
                characterEmoji = "⚡🚗",
                dialogue = dialogueText,
                backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            )
        }

        // Chef Remy Bubble
        item {
            val isOverBills = actualBillsPct > targetBillsPct
            val dialogueText = if (isOverBills) {
                if (selectedLanguage == "TH") "ซุปงบประมาณถ้วยนี้กำลังเดือดพล่านเกินไป! บิลค่าใช้จ่ายประจำของคุณปาไป ${actualBillsPct.toInt()}% เกินสัดส่วนที่ ${targetBillsPct.toInt()}% มาหั่นวัตถุดิบและยกเลิกบริการสตรีมมิ่งที่ไม่ได้ใช้กันเถอะ!"
                else "This budget soup is boiling over! Your subscription bills are at ${actualBillsPct.toInt()}% which is too spicy for our ${targetBillsPct.toInt()}% taste test. Let's slice out some unused streaming ingredients!"
            } else {
                if (selectedLanguage == "TH") "มหัศจรรย์! บิลและค่าสาธารณูปโภคของคุณเคี่ยวจนกลมกล่อมเพียง ${actualBillsPct.toInt()}% สมเป็นเชฟระดับห้าดาวคุมสูตรอาหารการเงินอย่างแท้จริง!"
                else "Magnifique! The bills ratio is simmered perfectly at ${actualBillsPct.toInt()}%. A truly seasoned financial chef!"
            }
            PixarDialogueBubble(
                characterName = if (selectedLanguage == "TH") "เชฟเรมี (Remy)" else "Remy (Subscription Chef)",
                characterEmoji = "🐭🧑‍🍳",
                dialogue = dialogueText,
                backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            )
        }

        // Demo Simulator Sandbox
        if (transactions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = PixarGreenPrimary.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = Trans.t("populate_demo", selectedLanguage),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = PixarGreenSecondary
                        )
                        Text(
                            text = if (selectedLanguage == "TH") "ยังไม่มีข้อมูลเลย แตะปุ่มด้านล่างเพื่อสุ่มธุรกรรมจำลองแบบครบรอบรายเดือน/รายปี ทันที! ทั้งเงินเดือน ค่ายานพาหนะ ค่าผ่อนบ้าน และการลงทุนจำลอง" else "No transactions logged yet. Click below to instantly populate typical savings, investments, mortgages, and bills to explore the interactive analysis graphs!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = {
                                if (selectedLanguage == "TH") {
                                    viewModel.addTransaction("เงินเดือนวิศวกรซอฟต์แวร์ประจำเดือน", 55000.0, true, "Salary", "รายได้หลัก")
                                    viewModel.addTransaction("ออมเงินเข้ากองทุนสะสมด่วน", 11000.0, false, "Savings & Goals", "เงินออมสำรอง")
                                    viewModel.addTransaction("ผ่อนบ้านเดี่ยวชานเมืองธนาคารไทย", 13500.0, false, "Mortgage & Loans", "งวดบ้าน")
                                    viewModel.addTransaction("ซื้อกองทุนรวมหุ้นต่างประเทศ ETF", 5500.0, false, "Investing", "ลงทุนระยะยาว")
                                    viewModel.addTransaction("บิลค่าไฟและอินเทอร์เน็ตความเร็วสูง", 3300.0, false, "Bills & Utilities", "สาธารณูปโภคประจำ")
                                    viewModel.addTransaction("ตุ๊กตาของเล่นแสนรัก Toy Story คอลเลกชัน", 1200.0, false, "Shopping", "ของเล่นเพื่อความเพลิดเพลิน")
                                } else {
                                    viewModel.addTransaction("Monthly Base Salary", 5500.0, true, "Salary", "Demo Base Income")
                                    viewModel.addTransaction("Emergency Fund Contribution", 1100.0, false, "Savings & Goals", "Rainy day budget")
                                    viewModel.addTransaction("Monthly House Mortgage", 1350.0, false, "Mortgage & Loans", "First-home mortgage")
                                    viewModel.addTransaction("Index Fund Purchase", 550.0, false, "Investing", "S&P 500 ETF allocation")
                                    viewModel.addTransaction("Electricity & Internet Bills", 330.0, false, "Bills & Utilities", "Utility combo pack")
                                    viewModel.addTransaction("Toy Story Collection", 120.0, false, "Shopping", "Fun collectibles")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PixarGreenPrimary)
                        ) {
                            Text(Trans.t("populate_demo", selectedLanguage), fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AllocationProgressCard(
    title: String,
    actualAmount: Double,
    actualPct: Float,
    targetPct: Float,
    color: Color,
    emoji: String,
    isExpenseLimit: Boolean = false,
    selectedLanguage: String,
    currencyFormat: NumberFormat
) {
    val progress = (actualPct / if (targetPct > 0) targetPct else 100f).coerceIn(0f, 1f)
    val isOverLimit = isExpenseLimit && actualPct > targetPct
    val isGoalAchieved = !isExpenseLimit && actualPct >= targetPct

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "allocation_progress"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emoji, fontSize = 16.sp)
                    }
                    Column {
                        Text(text = title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                        Text(
                            text = if (selectedLanguage == "TH") "จริง: ${actualPct.toInt()}% / เป้าหมาย: ${targetPct.toInt()}%" else "Actual: ${actualPct.toInt()}% vs Target: ${targetPct.toInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = currencyFormat.format(actualAmount), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = if (isExpenseLimit) {
                            if (isOverLimit) Trans.t("over_limit", selectedLanguage) else Trans.t("within_limit", selectedLanguage)
                        } else {
                            if (isGoalAchieved) Trans.t("goal_achieved", selectedLanguage) else Trans.t("keep_going", selectedLanguage)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOverLimit) Color(0xFFEF5350) else if (isGoalAchieved) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape),
                color = if (isOverLimit) Color(0xFFEF5350) else color,
                trackColor = color.copy(alpha = 0.1f)
            )
        }
    }
}

@Composable
fun PixarDialogueBubble(
    characterName: String,
    characterEmoji: String,
    dialogue: String,
    backgroundColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Text(characterEmoji, fontSize = 22.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = characterName,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = dialogue,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
