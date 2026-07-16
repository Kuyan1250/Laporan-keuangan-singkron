package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel

data class FinancialSource(
    val name: String,
    val type: String, // "BANK" or "E-WALLET"
    val color: Color,
    val iconLetter: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectAccountScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSource by remember { mutableStateOf<FinancialSource?>(null) }
    var accountNumber by remember { mutableStateOf("") }
    var currentTab by remember { mutableStateOf(0) } // 0 = Bank, 1 = E-Wallet
    
    // Auth simulation steps
    var authStep by remember { mutableStateOf(0) } // 0 = Input, 1 = Consent/OTP, 2 = Success Loading
    var otpCode by remember { mutableStateOf("") }

    val isSyncing by viewModel.isSyncing.collectAsState()
    val syncSuccess by viewModel.syncSuccess.collectAsState()

    val sources = listOf(
        // Banks
        FinancialSource("BCA", "BANK", Color(0xFF0D47A1), "B"),
        FinancialSource("Mandiri", "BANK", Color(0xFFF9A825), "M"),
        FinancialSource("BRI", "BANK", Color(0xFF0277BD), "R"),
        FinancialSource("BNI", "BANK", Color(0xFFE65100), "N"),
        FinancialSource("CIMB", "BANK", Color(0xFFC62828), "C"),
        // E-wallets
        FinancialSource("GoPay", "E-WALLET", Color(0xFF00C853), "G"),
        FinancialSource("DANA", "E-WALLET", Color(0xFF0091EA), "D"),
        FinancialSource("OVO", "E-WALLET", Color(0xFF4A148C), "O"),
        FinancialSource("ShopeePay", "E-WALLET", Color(0xFFFF3D00), "S")
    )

    val filteredSources = if (currentTab == 0) {
        sources.filter { it.type == "BANK" }
    } else {
        sources.filter { it.type == "E-WALLET" }
    }

    LaunchedEffect(syncSuccess) {
        if (syncSuccess?.startsWith("✓") == true) {
            authStep = 2
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hubungkan Rekening", fontWeight = FontWeight.Bold, color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (selectedSource != null) {
                            selectedSource = null
                            authStep = 0
                            accountNumber = ""
                            otpCode = ""
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateDarkBg)
            )
        },
        containerColor = SlateDarkBg,
        modifier = modifier.windowInsetsPadding(WindowInsets.safeDrawing)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
        ) {
            if (selectedSource == null) {
                // STEP 1: Select Bank/E-Wallet Source
                Column {
                    Text(
                        text = "Pilih Bank atau E-Wallet yang ingin disinkronisasikan ke dalam aplikasi keuangan Anda.",
                        fontSize = 14.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 20.dp)
                    )

                    // Tab Selector
                    TabRow(
                        selectedTabIndex = currentTab,
                        containerColor = SlateSurface,
                        contentColor = EmeraldPrimary,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[currentTab]),
                                color = EmeraldPrimary
                            )
                        }
                    ) {
                        Tab(
                            selected = currentTab == 0,
                            onClick = { currentTab = 0 },
                            text = { Text("Bank", fontWeight = FontWeight.Bold) },
                            unselectedContentColor = TextSecondary,
                            selectedContentColor = EmeraldPrimary
                        )
                        Tab(
                            selected = currentTab == 1,
                            onClick = { currentTab = 1 },
                            text = { Text("E-Wallet", fontWeight = FontWeight.Bold) },
                            unselectedContentColor = TextSecondary,
                            selectedContentColor = EmeraldPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredSources) { source ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .testTag("source_card_${source.name.lowercase()}")
                                    .clickable { selectedSource = source },
                                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                                border = ButtonDefaults.outlinedButtonBorder,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(source.color),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = source.iconLetter,
                                            color = Color.White,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = source.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // STEP 2: Selected Source Configuration, Consent, and OTP
                val source = selectedSource!!
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    when (authStep) {
                        0 -> {
                            // INPUT ACC NUMBER
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(source.color),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(source.iconLetter, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Hubungkan ${source.name}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Masukkan nomor rekening atau nomor HP terdaftar Anda.",
                                fontSize = 14.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            OutlinedTextField(
                                value = accountNumber,
                                onValueChange = { accountNumber = it },
                                label = { Text(if (source.type == "BANK") "Nomor Rekening" else "Nomor HP / ID Akun") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (source.type == "BANK") Icons.Default.CreditCard else Icons.Default.Phone,
                                        contentDescription = null,
                                        tint = TextSecondary
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EmeraldPrimary,
                                    unfocusedBorderColor = SlateBorder,
                                    focusedLabelColor = EmeraldPrimary,
                                    unfocusedLabelColor = TextSecondary,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("acc_number_input")
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    if (accountNumber.isNotBlank()) {
                                        authStep = 1 // Proceed to Consent or OTP screen
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = TextInverse),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("proceed_connect_btn"),
                                enabled = accountNumber.isNotBlank()
                            ) {
                                Text("Lanjutkan", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        1 -> {
                            // CONSENT FOR BANK / OTP FOR E-WALLET
                            if (isSyncing) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = EmeraldPrimary, modifier = Modifier.size(56.dp))
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Sedang mengautentikasi dan mensinkronisasi data dari ${source.name}...",
                                        color = TextPrimary,
                                        fontSize = 15.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                if (source.type == "BANK") {
                                    // Simulated Bank OAuth Consent Agreement
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                                        shape = RoundedCornerShape(20.dp),
                                        border = ButtonDefaults.outlinedButtonBorder
                                    ) {
                                        Column(modifier = Modifier.padding(24.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(28.dp))
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text("Izin Akses FinSync AI", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                            }
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Text(
                                                text = "Aplikasi Laporan Keuangan meminta izin untuk mengakses:\n" +
                                                        "• Informasi Saldo ${source.name}\n" +
                                                        "• Riwayat Mutasi Rekening 30 Hari Terakhir\n\n" +
                                                        "Akses ini dilakukan melalui API resmi Open Banking, token Anda dienkripsi penuh secara lokal.",
                                                fontSize = 14.sp,
                                                color = TextSecondary,
                                                lineHeight = 20.sp
                                            )
                                            Spacer(modifier = Modifier.height(24.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = { authStep = 0 },
                                                    modifier = Modifier.weight(1f),
                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Text("Tolak")
                                                }
                                                Button(
                                                    onClick = {
                                                        viewModel.connectAccount(source.name, accountNumber) {
                                                            // On complete success
                                                        }
                                                    },
                                                    modifier = Modifier.weight(1f).testTag("allow_consent_btn"),
                                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = TextInverse),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Text("Setujui & Hubungkan")
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    // Simulated E-Wallet OTP input
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape)
                                                .background(Color(0x1F00E676)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Sms, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(28.dp))
                                        }
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text("Verifikasi OTP", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text(
                                            text = "Kode OTP telah dikirim melalui SMS ke nomor HP terdaftar Anda. Masukkan kode tersebut di bawah.",
                                            fontSize = 13.sp,
                                            color = TextSecondary,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))

                                        OutlinedTextField(
                                            value = otpCode,
                                            onValueChange = { if (it.length <= 4) otpCode = it },
                                            label = { Text("Kode OTP (4 Digit)") },
                                            placeholder = { Text("1234") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = EmeraldPrimary,
                                                unfocusedBorderColor = SlateBorder,
                                                focusedLabelColor = EmeraldPrimary,
                                                unfocusedLabelColor = TextSecondary,
                                                focusedTextColor = TextPrimary,
                                                unfocusedTextColor = TextPrimary
                                            ),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .width(180.dp)
                                                .testTag("otp_input")
                                        )

                                        Spacer(modifier = Modifier.height(24.dp))

                                        Button(
                                            onClick = {
                                                if (otpCode.length == 4) {
                                                    viewModel.connectAccount(source.name, accountNumber) {
                                                        // Complete
                                                    }
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = TextInverse),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(56.dp)
                                                .testTag("submit_otp_btn"),
                                            enabled = otpCode.length == 4
                                        ) {
                                            Text("Verifikasi & Berikan Izin", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            // SUCCESS SCREEN (Langkah 5)
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x1F00E676)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(56.dp))
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Koneksi Berhasil!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text(
                                text = syncSuccess ?: "✓ Rekening Anda berhasil ditambahkan dan disinkronisasikan ke dalam aplikasi.",
                                fontSize = 14.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(32.dp))

                            Button(
                                onClick = {
                                    viewModel.clearErrors()
                                    onBack() // go back to dashboard where the accounts are updated!
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = TextInverse),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("back_to_dashboard_btn")
                            ) {
                                Text("Kembali ke Dashboard", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
