package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel
import com.example.data.model.Transaction
import com.example.data.model.Account
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transactions by viewModel.transactions.collectAsState()
    val accounts by viewModel.accounts.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterCategory by remember { mutableStateOf("Semua") }

    // Dialog States
    var showAddDialog by remember { mutableStateOf(false) }
    var showCategoryEditorDialog by remember { mutableStateOf<Transaction?>(null) }

    // Manual Transaction Form States
    var addDesc by remember { mutableStateOf("") }
    var addAmount by remember { mutableStateOf("") }
    var addIsIncome by remember { mutableStateOf(false) }
    var addSelectedAccountId by remember { mutableStateOf<Int?>(null) }
    var addSelectedCategory by remember { mutableStateOf("Lainnya") }

    val formCategories = remember(transactions) {
        (listOf("Makanan", "Belanja", "Tagihan", "Transfer", "Lainnya") + transactions.map { it.kategori }).distinct().filter { it.isNotBlank() }
    }
    val categoriesList = remember(formCategories) {
        listOf("Semua") + formCategories
    }

    // Custom category states
    var addIsCustomCategory by remember { mutableStateOf(false) }
    var addCustomCategoryText by remember { mutableStateOf("") }

    var editIsCustomCategory by remember { mutableStateOf(false) }
    var editCustomCategoryText by remember { mutableStateOf("") }

    // Filtered transaction items
    val filteredTransactions = transactions.filter { tx ->
        val matchesSearch = tx.deskripsi.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedFilterCategory == "Semua" || tx.kategori == selectedFilterCategory
        matchesSearch && matchesCategory
    }

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
        maximumFractionDigits = 0
    }
    val dateFormatter = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("in", "ID"))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mutasi & Transaksi", fontWeight = FontWeight.Bold, color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateDarkBg)
            )
        },
        floatingActionButton = {
            if (accounts.isNotEmpty()) {
                FloatingActionButton(
                    onClick = {
                        addSelectedAccountId = accounts.firstOrNull()?.id
                        addIsCustomCategory = false
                        addCustomCategoryText = ""
                        showAddDialog = true
                    },
                    containerColor = EmeraldPrimary,
                    contentColor = TextInverse,
                    modifier = Modifier.testTag("add_transaction_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Manual")
                }
            }
        },
        containerColor = SlateDarkBg,
        modifier = modifier.windowInsetsPadding(WindowInsets.safeDrawing)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari transaksi...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = SlateBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedPlaceholderColor = TextSecondary,
                    unfocusedPlaceholderColor = TextSecondary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_search")
            )

            // Category Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categoriesList) { cat ->
                    val isSelected = selectedFilterCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilterCategory = cat },
                        label = { Text(cat, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = TextInverse,
                            containerColor = SlateSurface,
                            labelColor = TextSecondary
                        ),
                        border = null,
                        modifier = Modifier.testTag("filter_chip_$cat")
                    )
                }
            }

            // Transactions List
            if (filteredTransactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tidak ada transaksi ditemukan.",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredTransactions) { tx ->
                        val isIncome = tx.jenis == "INCOME"
                        val matchingAccount = accounts.find { it.id == tx.accountId }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("transaction_item_${tx.id}")
                                .clickable { showCategoryEditorDialog = tx },
                            colors = CardDefaults.cardColors(containerColor = SlateSurface),
                            border = ButtonDefaults.outlinedButtonBorder,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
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
                                                if (isIncome) Color(0x2600875A) else Color(0x26BA1A1A)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isIncome) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                                            contentDescription = null,
                                            tint = if (isIncome) MoneyIncome else MoneyExpense,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Text(
                                            text = tx.deskripsi,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(top = 2.dp)
                                        ) {
                                            SuggestionChip(
                                                onClick = { showCategoryEditorDialog = tx },
                                                label = {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(tx.kategori, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                        Spacer(modifier = Modifier.width(2.dp))
                                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(8.dp))
                                                    }
                                                },
                                                colors = SuggestionChipDefaults.suggestionChipColors(
                                                    containerColor = SlateBorder,
                                                    labelColor = EmeraldSecondary
                                                ),
                                                border = null,
                                                modifier = Modifier.height(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = matchingAccount?.bank ?: "Saku",
                                                fontSize = 10.sp,
                                                color = TextSecondary,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }

                                        Text(
                                            text = dateFormatter.format(Date(tx.tanggal)),
                                            fontSize = 11.sp,
                                            color = TextSecondary,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "${if (isIncome) "+" else "-"}${currencyFormat.format(tx.nominal)}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    color = if (isIncome) MoneyIncome else MoneyExpense
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // DIALOG 1: ADD MANUAL TRANSACTION
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Tambah Transaksi", fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Type Toggle (Pemasukan vs Pengeluaran)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { addIsIncome = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!addIsIncome) MoneyExpense else SlateBorder,
                                contentColor = if (!addIsIncome) Color.White else TextSecondary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Pengeluaran", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { addIsIncome = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (addIsIncome) MoneyIncome else SlateBorder,
                                contentColor = if (addIsIncome) TextInverse else TextSecondary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Pemasukan", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Account Dropdown Selector
                    Column {
                        Text("Sumber Rekening", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(accounts) { acc ->
                                val isSelected = addSelectedAccountId == acc.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { addSelectedAccountId = acc.id },
                                    label = { Text(acc.bank, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = TextInverse,
                                        containerColor = SlateSurface,
                                        labelColor = TextSecondary
                                    )
                                )
                            }
                        }
                    }

                    // Description Input
                    OutlinedTextField(
                        value = addDesc,
                        onValueChange = { addDesc = it },
                        label = { Text("Deskripsi (misal: Tokopedia)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = SlateBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("add_tx_desc_input")
                    )

                    // Amount Input
                    OutlinedTextField(
                        value = addAmount,
                        onValueChange = { addAmount = it },
                        label = { Text("Nominal (IDR)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = SlateBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("add_tx_amount_input")
                    )

                    // Category Select
                    Column {
                        Text("Pilih Kategori", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(formCategories) { cat ->
                                val isSelected = !addIsCustomCategory && addSelectedCategory == cat
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { 
                                        addSelectedCategory = cat 
                                        addIsCustomCategory = false
                                    },
                                    label = { Text(cat, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = TextInverse,
                                        containerColor = SlateSurface,
                                        labelColor = TextSecondary
                                    )
                                )
                            }
                            item {
                                FilterChip(
                                    selected = addIsCustomCategory,
                                    onClick = { addIsCustomCategory = true },
                                    label = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Kategori Baru", fontSize = 11.sp)
                                        }
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = TextInverse,
                                        containerColor = SlateSurface,
                                        labelColor = TextSecondary
                                    )
                                )
                            }
                        }
                    }

                    if (addIsCustomCategory) {
                        OutlinedTextField(
                            value = addCustomCategoryText,
                            onValueChange = { addCustomCategoryText = it },
                            label = { Text("Nama Kategori Baru") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldPrimary,
                                unfocusedBorderColor = SlateBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("add_custom_category_input")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amountVal = addAmount.toDoubleOrNull() ?: 0.0
                        val accId = addSelectedAccountId
                        val finalCategory = if (addIsCustomCategory && addCustomCategoryText.isNotBlank()) {
                            addCustomCategoryText.trim()
                        } else {
                            addSelectedCategory
                        }
                        if (addDesc.isNotBlank() && amountVal > 0.0 && accId != null) {
                            viewModel.addManualTransaction(
                                accountId = accId,
                                description = addDesc.trim(),
                                amount = amountVal,
                                isIncome = addIsIncome,
                                categoryOverride = finalCategory
                            )
                            showAddDialog = false
                            // Reset state
                            addDesc = ""
                            addAmount = ""
                            addIsCustomCategory = false
                            addCustomCategoryText = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = TextInverse),
                    shape = RoundedCornerShape(12.dp),
                    enabled = addDesc.isNotBlank() && 
                            (addAmount.toDoubleOrNull() ?: 0.0) > 0.0 && 
                            addSelectedAccountId != null &&
                            (!addIsCustomCategory || addCustomCategoryText.isNotBlank())
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Batal", color = TextSecondary)
                }
            },
            containerColor = SlateSurface
        )
    }

    // DIALOG 2: EDIT TRANSACTION CATEGORY (Langkah 9)
    if (showCategoryEditorDialog != null) {
        val tx = showCategoryEditorDialog!!
        AlertDialog(
            onDismissRequest = { showCategoryEditorDialog = null },
            title = { Text("Ubah Kategori", fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Sesuaikan kategori untuk transaksi '${tx.deskripsi}'.",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    formCategories.forEach { cat ->
                        val isSelected = !editIsCustomCategory && tx.kategori == cat
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) SlateBorder else Color.Transparent)
                                .clickable {
                                    editIsCustomCategory = false
                                    viewModel.updateTransactionCategory(tx, cat)
                                    showCategoryEditorDialog = null
                                }
                                .padding(14.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(selectedColor = EmeraldPrimary)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(cat, fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Custom category option
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (editIsCustomCategory) SlateBorder else Color.Transparent)
                            .clickable {
                                editIsCustomCategory = true
                            }
                            .padding(14.dp)
                    ) {
                        RadioButton(
                            selected = editIsCustomCategory,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = EmeraldPrimary)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldPrimary)
                            Text("Kategori Baru...", fontSize = 14.sp, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (editIsCustomCategory) {
                        OutlinedTextField(
                            value = editCustomCategoryText,
                            onValueChange = { editCustomCategoryText = it },
                            label = { Text("Nama Kategori Baru") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldPrimary,
                                unfocusedBorderColor = SlateBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("edit_custom_category_input")
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editIsCustomCategory && editCustomCategoryText.isNotBlank()) {
                            viewModel.updateTransactionCategory(tx, editCustomCategoryText.trim())
                        }
                        showCategoryEditorDialog = null
                    },
                    enabled = !editIsCustomCategory || editCustomCategoryText.isNotBlank()
                ) {
                    Text("Selesai", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCategoryEditorDialog = null }) {
                    Text("Batal", color = TextSecondary)
                }
            },
            containerColor = SlateSurface
        )
    }
}
