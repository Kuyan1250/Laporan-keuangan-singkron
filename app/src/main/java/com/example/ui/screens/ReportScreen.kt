package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transactions by viewModel.transactions.collectAsState()
    val savingsTarget by viewModel.savingsTarget.collectAsState()

    var targetInput by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(savingsTarget) {
        targetInput = savingsTarget.toInt().toString()
    }

    // Calculations
    val totalIncome = transactions.filter { it.jenis == "INCOME" }.sumOf { it.nominal }
    val totalExpense = transactions.filter { it.jenis == "EXPENSE" }.sumOf { it.nominal }
    val currentSavings = totalIncome - totalExpense

    // Expense per Category Calculations
    val expenseTransactions = transactions.filter { it.jenis == "EXPENSE" }
    val expensesByCategory = expenseTransactions
        .groupBy { it.kategori }
        .mapValues { entry -> entry.value.sumOf { it.nominal } }

    val totalExpensesSum = expensesByCategory.values.sum()

    val predefinedColors = listOf(
        Color(0xFFFF9100), // Orange
        Color(0xFF00B0FF), // Blue
        Color(0xFFFF2A6D), // Red
        Color(0xFF00E5FF), // Cyan
        Color(0xFF8B6200), // Amber/Gold
        Color(0xFF00875A), // Green
        Color(0xFF7B1FA2), // Purple
        Color(0xFFE65100), // Deep Orange
        Color(0xFF00796B), // Teal
        Color(0xFF303F9F)  // Indigo
    )

    fun getCategoryColor(category: String): Color {
        val staticColors = mapOf(
            "Belanja" to Color(0xFFFF9100),
            "Makanan" to Color(0xFF00B0FF),
            "Tagihan" to Color(0xFFFF2A6D),
            "Transfer" to Color(0xFF00E5FF),
            "Lainnya" to Color(0xFF9EAEA6)
        )
        return staticColors[category] ?: run {
            val hash = category.hashCode()
            val index = kotlin.math.abs(hash) % predefinedColors.size
            predefinedColors[index]
        }
    }

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
        maximumFractionDigits = 0
    }

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Laporan & Analisis", fontWeight = FontWeight.Bold, color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateDarkBg)
            )
        },
        containerColor = SlateDarkBg,
        modifier = modifier.windowInsetsPadding(WindowInsets.safeDrawing)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Summary Banner (Langkah 8)
            Card(
                modifier = Modifier.fillMaxWidth().testTag("summary_report_card"),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(20.dp),
                border = ButtonDefaults.outlinedButtonBorder
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("RINGKASAN SISA SALDO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                    Text(
                        text = currencyFormat.format(currentSavings),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = if (currentSavings >= 0) MoneyIncome else MoneyExpense,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = Color(0x1A00875A)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(16.dp).clip(CircleShape).background(Color(0x2600875A)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = MoneyIncome, modifier = Modifier.size(10.dp))
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pemasukan", fontSize = 11.sp, color = TextSecondary)
                                }
                                Text(currencyFormat.format(totalIncome), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MoneyIncome, modifier = Modifier.padding(top = 4.dp))
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = Color(0x1ABA1A1A)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(16.dp).clip(CircleShape).background(Color(0x26BA1A1A)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = MoneyExpense, modifier = Modifier.size(10.dp))
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pengeluaran", fontSize = 11.sp, color = TextSecondary)
                                }
                                Text(currencyFormat.format(totalExpense), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MoneyExpense, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }
            }

            // Savings Progress Block (Langkah 10)
            Card(
                modifier = Modifier.fillMaxWidth().testTag("savings_target_card"),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(20.dp),
                border = ButtonDefaults.outlinedButtonBorder
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Flag, contentDescription = null, tint = GoldSavings, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Target Menabung Bulanan", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Editable Target Input Row
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = {
                            if (it.isEmpty() || it.all { char -> char.isDigit() }) {
                                targetInput = it
                            }
                        },
                        label = { Text("Ubah Target Menabung (IDR)") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = GoldSavings) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            val parsed = targetInput.toDoubleOrNull() ?: 0.0
                            viewModel.updateSavingsTarget(parsed)
                            focusManager.clearFocus()
                        }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldSavings,
                            unfocusedBorderColor = SlateBorder,
                            focusedLabelColor = GoldSavings,
                            unfocusedLabelColor = TextSecondary,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("savings_target_input")
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Progress Bar Calculation
                    val targetDouble = savingsTarget.coerceAtLeast(1.0)
                    val progressRatio = (currentSavings.coerceAtLeast(0.0) / targetDouble).toFloat().coerceIn(0f, 1f)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Progres: ${(progressRatio * 100).toInt()}%", fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                        Text(
                            text = "${currencyFormat.format(currentSavings.coerceAtLeast(0.0))} / ${currencyFormat.format(savingsTarget)}",
                            fontSize = 13.sp,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = GoldSavings,
                        trackColor = SlateBorder
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (currentSavings >= savingsTarget) {
                            "🎉 Luar biasa! Target menabung bulanan Anda telah tercapai."
                        } else {
                            "Semangat! Anda butuh ${currencyFormat.format(savingsTarget - currentSavings)} lagi untuk mencapai target."
                        },
                        fontSize = 12.sp,
                        color = if (currentSavings >= savingsTarget) EmeraldPrimary else GoldSavings,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }

            // Spending per Category Donut Chart (Langkah 10)
            Card(
                modifier = Modifier.fillMaxWidth().testTag("category_chart_card"),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(20.dp),
                border = ButtonDefaults.outlinedButtonBorder
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Grafik Pengeluaran per Kategori",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    if (expenseTransactions.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Belum ada transaksi pengeluaran untuk dianalisis.",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Donut Canvas
                            Canvas(
                                modifier = Modifier
                                    .size(140.dp)
                                    .testTag("donut_chart_canvas")
                            ) {
                                var startAngle = -90f
                                expensesByCategory.forEach { (cat, amount) ->
                                    val angle = (amount / totalExpensesSum * 360f).toFloat()
                                    val color = getCategoryColor(cat)
                                    
                                    drawArc(
                                        color = color,
                                        startAngle = startAngle,
                                        sweepAngle = angle,
                                        useCenter = false,
                                        size = Size(size.width, size.height),
                                        style = Stroke(width = 30f, cap = StrokeCap.Round)
                                    )
                                    startAngle += angle
                                }
                            }

                            // Legends Side Panel
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                expensesByCategory.forEach { (category, amount) ->
                                    val color = getCategoryColor(category)
                                    val percentage = (amount / totalExpensesSum * 100).toInt()

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                        )
                                        Column {
                                            Text(category, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                            Text("$percentage% (${currencyFormat.format(amount)})", fontSize = 10.sp, color = TextSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Income vs Expense Comparison Bar Chart (Langkah 10)
            Card(
                modifier = Modifier.fillMaxWidth().testTag("bar_chart_card"),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(20.dp),
                border = ButtonDefaults.outlinedButtonBorder
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Perbandingan Pemasukan vs Pengeluaran",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    if (totalIncome == 0.0 && totalExpense == 0.0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Tidak ada riwayat mutasi keuangan.", color = TextSecondary, fontSize = 13.sp)
                        }
                    } else {
                        // Drawing vertical comparison bars
                        val maxVal = maxOf(totalIncome, totalExpense).coerceAtLeast(1.0)
                        val incomeHeightRatio = (totalIncome / maxVal).toFloat()
                        val expenseHeightRatio = (totalExpense / maxVal).toFloat()

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            // Income Bar
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Text(
                                    text = currencyFormat.format(totalIncome),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MoneyIncome,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(36.dp)
                                        .fillMaxHeight(incomeHeightRatio.coerceIn(0.05f, 1f))
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(MoneyIncome)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Pemasukan", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            }

                            // Expense Bar
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Text(
                                    text = currencyFormat.format(totalExpense),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MoneyExpense,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(36.dp)
                                        .fillMaxHeight(expenseHeightRatio.coerceIn(0.05f, 1f))
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(MoneyExpense)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Pengeluaran", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
