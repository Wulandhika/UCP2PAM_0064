package com.example.ternakku.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.R
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.utils.getHewanImage
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.utils.rememberScrollStep
import com.example.ternakku.utils.scrollBertahap
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// ==========================================
// WARNA MODERN FARM
// ==========================================

private val AddCream = Color(0xFFFAF0DD)
private val AddWhite = Color(0xFFFFFBF4)
private val AddForest = Color(0xFF244B25)
private val AddDarkGreen = Color(0xFF17391F)
private val AddLeaf = Color(0xFF8EAB44)
private val AddLightGreen = Color(0xFFE2EDAE)
private val AddBrown = Color(0xFF925527)
private val AddDarkBrown = Color(0xFF744018)
private val AddGold = Color(0xFFF2D69D)
private val AddMuted = Color(0xFF777064)
private val AddBorder = Color(0xFFCDBBA7)
private val AddRed = Color(0xFFC13A32)

// ==========================================
// HALAMAN TAMBAH HEWAN
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahHewanScreen(
    hewanViewModel: HewanViewModel,
    onKembali: () -> Unit,
    onSimpanSuccess: () -> Unit
) {

    val uiState by hewanViewModel.uiState
        .collectAsStateWithLifecycle()

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val scrollStep = rememberScrollStep()
    val focusManager = LocalFocusManager.current

    var nama by rememberSaveable {
        mutableStateOf("")
    }

    var jenis by rememberSaveable {
        mutableStateOf("")
    }

    var jenisLainnya by rememberSaveable {
        mutableStateOf("")
    }

    var harga by rememberSaveable {
        mutableStateOf("")
    }

    var tanggalLahir by rememberSaveable {
        mutableStateOf("")
    }

    var status by rememberSaveable {
        mutableStateOf("tersedia")
    }

    var dropdownExpanded by remember {
        mutableStateOf(false)
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    var showBackDialog by remember {
        mutableStateOf(false)
    }

    var localError by rememberSaveable {
        mutableStateOf("")
    }

    var sudahSubmit by rememberSaveable {
        mutableStateOf(false)
    }

    val daftarJenis = listOf(
        "Sapi",
        "Kambing",
        "Domba",
        "Ayam",
        "Bebek",
        "Kerbau",
        "Kalkun",
        "Kelinci",
        "Kuda",
        "Angsa",
        "Lainnya"
    )

    val jenisFinal = if (jenis == "Lainnya") {
        jenisLainnya.trim()
    } else {
        jenis
    }

    val sedangMenyimpan =
        uiState.isLoading || sudahSubmit

    val adaPerubahan =
        nama.isNotBlank() ||
                jenis.isNotBlank() ||
                harga.isNotBlank() ||
                tanggalLahir.isNotBlank() ||
                status != "tersedia"

    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {

            override fun isSelectableDate(
                utcTimeMillis: Long
            ): Boolean {
                return utcTimeMillis <=
                        System.currentTimeMillis()
            }

            override fun isSelectableYear(
                year: Int
            ): Boolean {
                return year <=
                        java.util.Calendar.getInstance()
                            .get(java.util.Calendar.YEAR)
            }
        }
    )

    // ======================================
    // FUNGSI KEMBALI
    // ======================================

    fun kembali() {

        if (sedangMenyimpan) return

        focusManager.clearFocus()

        if (adaPerubahan) {

            showBackDialog = true

        } else {

            hewanViewModel.resetMessage()
            onKembali()
        }
    }

    // ======================================
    // MEMBERSIHKAN ERROR
    // ======================================

    fun bersihkanError() {

        localError = ""

        if (uiState.error.isNotBlank()) {
            hewanViewModel.resetMessage()
        }
    }

    // ======================================
    // FUNGSI SIMPAN DATA
    // ======================================

    fun simpanData() {

        if (sedangMenyimpan) return

        focusManager.clearFocus()

        val hargaInt = harga.toIntOrNull()

        localError = when {

            nama.isBlank() ->
                "Nama hewan wajib diisi."

            jenisFinal.isBlank() ->
                "Jenis hewan wajib diisi."

            hargaInt == null ->
                "Harga tidak valid atau terlalu besar."

            hargaInt <= 0 ->
                "Harga harus lebih dari 0."

            tanggalLahir.isBlank() ->
                "Tanggal lahir wajib diisi."

            else -> ""
        }

        if (
            localError.isBlank() &&
            hargaInt != null
        ) {

            hewanViewModel.resetMessage()

            sudahSubmit = true

            val request = HewanRequest(
                nama = nama.trim(),
                jenis = jenisFinal,
                tanggal_lahir = tanggalLahir,
                harga = hargaInt,
                status = status
            )

            hewanViewModel.createHewan(request)
        }
    }

    BackHandler {
        kembali()
    }

    LaunchedEffect(Unit) {

        if (!sudahSubmit) {
            hewanViewModel.resetMessage()
        }
    }

    // ======================================
    // CEK HASIL PENYIMPANAN
    // ======================================

    LaunchedEffect(
        uiState.isSuccess,
        uiState.isLoading,
        uiState.error,
        sudahSubmit
    ) {

        if (
            sudahSubmit &&
            uiState.isSuccess &&
            !uiState.isLoading
        ) {

            sudahSubmit = false

            hewanViewModel.resetMessage()

            onSimpanSuccess()
        }

        if (
            sudahSubmit &&
            !uiState.isLoading &&
            uiState.error.isNotBlank()
        ) {

            sudahSubmit = false
        }
    }

    // ======================================
    // SCAFFOLD UTAMA
    // ======================================

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),

        containerColor = AddCream,

        // ==================================
        // TOMBOL TETAP DI BAWAH
        // ==================================

        bottomBar = {

            Surface(
                color = AddWhite,
                shadowElevation = 8.dp,

                shape = RoundedCornerShape(
                    topStart = 22.dp,
                    topEnd = 22.dp
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(
                            horizontal = 16.dp,
                            vertical = 10.dp
                        )
                ) {

                    // TOMBOL BANTU SCROLL

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.SpaceBetween,

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        TextButton(
                            onClick = {

                                focusManager.clearFocus()

                                scope.launch {

                                    scrollState.scrollBertahap(-scrollStep)
                                }
                            }
                        ) {

                            Text(
                                text = "↑ Atas",
                                color = AddBrown,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        TextButton(
                            onClick = {

                                focusManager.clearFocus()

                                scope.launch {

                                    scrollState.scrollBertahap(scrollStep)
                                }
                            }
                        ) {

                            Text(
                                text = "↓ Bawah",
                                color = AddBrown,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // PESAN ERROR

                    val errorMessage =
                        localError.ifBlank {
                            uiState.error
                        }

                    if (errorMessage.isNotBlank()) {

                        Surface(
                            modifier = Modifier.fillMaxWidth(),

                            color = AddRed.copy(
                                alpha = 0.08f
                            ),

                            shape = RoundedCornerShape(12.dp)
                        ) {

                            Text(
                                text = errorMessage,
                                color = AddRed,
                                fontSize = 12.sp,

                                modifier = Modifier.padding(10.dp)
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )
                    }

                    // TOMBOL SIMPAN

                    Button(
                        onClick = {
                            simpanData()
                        },

                        enabled = !sedangMenyimpan,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(53.dp),

                        shape = RoundedCornerShape(17.dp),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = AddBrown,
                            contentColor = AddWhite
                        )
                    ) {

                        if (sedangMenyimpan) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(23.dp),
                                color = AddWhite,
                                strokeWidth = 2.dp
                            )

                            Spacer(
                                modifier = Modifier.width(10.dp)
                            )

                            Text("Menyimpan...")

                        } else {

                            TambahSaveIcon()

                            Spacer(
                                modifier = Modifier.width(10.dp)
                            )

                            Text(
                                text = "Simpan Data Hewan",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    // TOMBOL KEMBALI

                    OutlinedButton(
                        onClick = {
                            kembali()
                        },

                        enabled = !sedangMenyimpan,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),

                        shape = RoundedCornerShape(17.dp),

                        border =
                            androidx.compose.foundation.BorderStroke(
                                1.dp,
                                AddBrown
                            ),

                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                contentColor = AddBrown
                            )
                    ) {

                        Text(
                            text = "← Kembali",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

    ) { innerPadding ->

        // ==================================
        // AREA FORM YANG DAPAT DI-SCROLL
        // ==================================

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(AddCream)
                .verticalScroll(
                    state = scrollState,
                    enabled = true
                )
        ) {

            // HEADER LOGO

            TambahFarmHeader()

            // BANNER JUDUL

            TambahTitleBanner(
                onBack = {
                    kembali()
                }
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // ==================================
            // FORM UTAMA
            // ==================================

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),

                shape = RoundedCornerShape(25.dp),

                colors = CardDefaults.cardColors(
                    containerColor = AddWhite
                ),

                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {

                    // ==========================
                    // NAMA HEWAN
                    // ==========================

                    TambahFieldSection(
                        title = "Nama Hewan",
                        symbol = "◇"
                    ) {

                        OutlinedTextField(
                            value = nama,

                            onValueChange = {

                                nama = it
                                bersihkanError()
                            },

                            placeholder = {

                                Text(
                                    text = "Contoh: Sapi Limousin",
                                    fontSize = 13.sp
                                )
                            },

                            enabled = !sedangMenyimpan,

                            singleLine = true,

                            modifier = Modifier.fillMaxWidth(),

                            shape = RoundedCornerShape(14.dp),

                            colors = tambahTextFieldColors()
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    // ==========================
                    // JENIS HEWAN
                    // ==========================

                    TambahFieldSection(
                        title = "Jenis Hewan",
                        symbol = "▧"
                    ) {

                        ExposedDropdownMenuBox(
                            expanded = dropdownExpanded,

                            onExpandedChange = {

                                if (!sedangMenyimpan) {

                                    focusManager.clearFocus()

                                    dropdownExpanded =
                                        !dropdownExpanded
                                }
                            }
                        ) {

                            OutlinedTextField(
                                value = jenis,

                                onValueChange = {},

                                readOnly = true,

                                enabled = !sedangMenyimpan,

                                placeholder = {

                                    Text(
                                        text = "Pilih jenis hewan",
                                        fontSize = 13.sp
                                    )
                                },

                                trailingIcon = {

                                    ExposedDropdownMenuDefaults
                                        .TrailingIcon(
                                            expanded =
                                                dropdownExpanded
                                        )
                                },

                                modifier = Modifier
                                    .menuAnchor(
                                        ExposedDropdownMenuAnchorType
                                            .PrimaryNotEditable
                                    )
                                    .fillMaxWidth(),

                                shape = RoundedCornerShape(14.dp),

                                colors = tambahTextFieldColors()
                            )

                            ExposedDropdownMenu(
                                expanded = dropdownExpanded,

                                onDismissRequest = {
                                    dropdownExpanded = false
                                },

                                containerColor = AddWhite
                            ) {

                                daftarJenis.forEach { pilihan ->

                                    DropdownMenuItem(
                                        text = {

                                            Text(
                                                text = pilihan,
                                                color = AddForest
                                            )
                                        },

                                        onClick = {

                                            jenis = pilihan

                                            if (
                                                pilihan != "Lainnya"
                                            ) {

                                                jenisLainnya = ""
                                            }

                                            dropdownExpanded = false

                                            bersihkanError()
                                        }
                                    )
                                }
                            }
                        }

                        // INPUT JENIS LAINNYA

                        if (jenis == "Lainnya") {

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            OutlinedTextField(
                                value = jenisLainnya,

                                onValueChange = {

                                    jenisLainnya = it
                                    bersihkanError()
                                },

                                placeholder = {

                                    Text(
                                        text = "Masukkan jenis hewan",
                                        fontSize = 13.sp
                                    )
                                },

                                enabled = !sedangMenyimpan,

                                singleLine = true,

                                modifier = Modifier.fillMaxWidth(),

                                shape = RoundedCornerShape(14.dp),

                                colors = tambahTextFieldColors()
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    // ==========================
                    // PREVIEW GAMBAR
                    // ==========================

                    TambahImagePreview(
                        jenis = jenisFinal
                    )

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    // ==========================
                    // HARGA
                    // ==========================

                    TambahFieldSection(
                        title = "Harga",
                        symbol = "Rp"
                    ) {

                        OutlinedTextField(
                            value = harga,

                            onValueChange = {

                                harga = it.filter { karakter ->
                                    karakter in '0'..'9'
                                }.take(10)

                                bersihkanError()
                            },

                            prefix = {

                                Text(
                                    text = "Rp ",
                                    color = AddBrown,
                                    fontWeight = FontWeight.Bold
                                )
                            },

                            placeholder = {

                                Text(
                                    text = "Contoh: 25000000",
                                    fontSize = 13.sp
                                )
                            },

                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),

                            enabled = !sedangMenyimpan,

                            singleLine = true,

                            modifier = Modifier.fillMaxWidth(),

                            shape = RoundedCornerShape(14.dp),

                            colors = tambahTextFieldColors()
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    // ==========================
                    // TANGGAL LAHIR
                    // ==========================

                    TambahFieldSection(
                        title = "Tanggal Lahir",
                        symbol = "▦"
                    ) {

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clip(
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable(
                                    enabled = !sedangMenyimpan
                                ) {

                                    focusManager.clearFocus()

                                    showDatePicker = true
                                },

                            color = AddWhite,

                            shape = RoundedCornerShape(14.dp),

                            border =
                                androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    AddBorder
                                )
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(15.dp),

                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Text(
                                    text = tanggalLahir.ifBlank {
                                        "Pilih tanggal lahir"
                                    },

                                    color = if (
                                        tanggalLahir.isBlank()
                                    ) {
                                        AddMuted
                                    } else {
                                        AddDarkGreen
                                    },

                                    fontSize = 14.sp,

                                    modifier = Modifier.weight(1f)
                                )

                                TambahCalendarIcon()
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    // ==========================
                    // STATUS HEWAN
                    // ==========================

                    TambahFieldSection(
                        title = "Status",
                        symbol = "◈"
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            TambahStatusOption(
                                label = "Tersedia",

                                selected = status == "tersedia",

                                enabled = !sedangMenyimpan,

                                onClick = {

                                    status = "tersedia"
                                    bersihkanError()
                                },

                                modifier = Modifier.weight(1f)
                            )

                            TambahStatusOption(
                                label = "Terjual",

                                selected = status == "terjual",

                                enabled = !sedangMenyimpan,

                                onClick = {

                                    status = "terjual"
                                    bersihkanError()
                                },

                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "* Semua kolom wajib diisi.",
                        color = AddMuted,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // FOOTER

            TambahFarmFooter()
        }
    }

    // ==========================================
    // DIALOG KALENDER
    // ==========================================

    if (showDatePicker) {

        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },

            confirmButton = {

                TextButton(
                    enabled =
                        datePickerState.selectedDateMillis != null,

                    onClick = {

                        datePickerState.selectedDateMillis
                            ?.let { millis ->

                                val formatter =
                                    SimpleDateFormat(
                                        "yyyy-MM-dd",
                                        Locale.US
                                    )

                                formatter.timeZone =
                                    TimeZone.getTimeZone("UTC")

                                tanggalLahir =
                                    formatter.format(
                                        Date(millis)
                                    )
                            }

                        bersihkanError()

                        showDatePicker = false
                    }
                ) {

                    Text(
                        text = "Pilih",
                        color = AddForest,
                        fontWeight = FontWeight.Bold
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {

                    Text(
                        text = "Batal",
                        color = AddBrown
                    )
                }
            }
        ) {

            DatePicker(
                state = datePickerState,

                colors = DatePickerDefaults.colors(
                    containerColor = AddCream,

                    selectedDayContainerColor =
                        AddForest,

                    selectedDayContentColor =
                        AddWhite,

                    todayContentColor =
                        AddForest,

                    todayDateBorderColor =
                        AddForest,

                    selectedYearContainerColor =
                        AddForest
                )
            )
        }
    }

    // ==========================================
    // KONFIRMASI KEMBALI
    // ==========================================

    if (showBackDialog) {

        AlertDialog(
            onDismissRequest = {
                showBackDialog = false
            },

            containerColor = AddCream,

            title = {

                Text(
                    text = "Batalkan Penambahan?",
                    color = AddForest,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(
                    text = "Data yang sudah kamu isi belum disimpan. Yakin ingin kembali?",
                    color = AddMuted
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        showBackDialog = false

                        hewanViewModel.resetMessage()

                        onKembali()
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = AddBrown
                    )
                ) {

                    Text("Ya, Kembali")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showBackDialog = false
                    }
                ) {

                    Text(
                        text = "Lanjut Mengisi",
                        color = AddForest
                    )
                }
            }
        )
    }
}

// ==========================================
// HEADER LOGO DAN DEKORASI
// ==========================================

@Composable
private fun TambahFarmHeader() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .background(AddCream)
    ) {

        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {

            val w = size.width
            val h = size.height

            val wave1 = Path().apply {

                moveTo(0f, h * 0.65f)

                cubicTo(
                    w * 0.20f, h * 0.35f,
                    w * 0.38f, h,
                    w * 0.58f, h * 0.76f
                )

                cubicTo(
                    w * 0.78f, h * 0.48f,
                    w * 0.90f, h * 0.48f,
                    w, h * 0.65f
                )

                lineTo(w, h)
                lineTo(0f, h)

                close()
            }

            drawPath(
                path = wave1,
                color = AddGold.copy(alpha = 0.40f)
            )

            val wave2 = Path().apply {

                moveTo(0f, h * 0.81f)

                cubicTo(
                    w * 0.22f, h * 0.61f,
                    w * 0.42f, h,
                    w * 0.62f, h * 0.88f
                )

                cubicTo(
                    w * 0.82f, h * 0.59f,
                    w * 0.91f, h * 0.72f,
                    w, h * 0.75f
                )

                lineTo(w, h)
                lineTo(0f, h)

                close()
            }

            drawPath(
                path = wave2,
                color = AddGold.copy(alpha = 0.65f)
            )
        }

        TambahLeaves(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(95.dp),

            mirrored = false
        )

        TambahLeaves(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(95.dp),

            mirrored = true
        )

        Image(
            painter = painterResource(
                R.drawable.ternak_logo
            ),

            contentDescription = "Logo TernakKU",

            contentScale = ContentScale.Fit,

            modifier = Modifier
                .align(Alignment.TopCenter)
                .width(170.dp)
                .height(106.dp)
        )
    }
}

// ==========================================
// BANNER JUDUL COKLAT
// ==========================================

@Composable
private fun TambahTitleBanner(
    onBack: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .height(64.dp)
            .clip(
                RoundedCornerShape(20.dp)
            )
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        AddBrown,
                        AddDarkBrown
                    )
                )
            )
    ) {

        Canvas(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(95.dp)
                .height(60.dp)
        ) {

            val w = size.width
            val h = size.height

            val barn = Path().apply {

                moveTo(w * 0.30f, h)

                lineTo(w * 0.30f, h * 0.43f)

                lineTo(w * 0.65f, h * 0.08f)

                lineTo(w, h * 0.43f)

                lineTo(w, h)

                close()
            }

            drawPath(
                path = barn,
                color = AddGold.copy(alpha = 0.50f)
            )

            val door = Path().apply {

                moveTo(w * 0.50f, h)

                lineTo(w * 0.50f, h * 0.55f)

                lineTo(w * 0.80f, h * 0.55f)

                lineTo(w * 0.80f, h)

                close()
            }

            drawPath(
                path = door,
                color = AddDarkBrown
            )

            drawLine(
                color = AddGold,

                start = Offset(
                    w * 0.50f,
                    h * 0.55f
                ),

                end = Offset(
                    w * 0.80f,
                    h
                ),

                strokeWidth = 2.dp.toPx()
            )

            drawLine(
                color = AddGold,

                start = Offset(
                    w * 0.80f,
                    h * 0.55f
                ),

                end = Offset(
                    w * 0.50f,
                    h
                ),

                strokeWidth = 2.dp.toPx()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onBack
            ) {

                Text(
                    text = "←",
                    color = AddWhite,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.width(5.dp)
            )

            Text(
                text = "Tambah Hewan",
                color = AddWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ==========================================
// BAGIAN INPUT FORM
// ==========================================

@Composable
private fun TambahFieldSection(
    title: String,
    symbol: String,
    content: @Composable () -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        verticalAlignment = Alignment.Top
    ) {

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    AddGold.copy(alpha = 0.50f)
                ),

            contentAlignment = Alignment.Center
        ) {

            Text(
                text = symbol,
                color = AddBrown,

                fontSize = if (symbol == "Rp") {
                    15.sp
                } else {
                    22.sp
                },

                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier = Modifier.width(10.dp)
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = title,
                    color = AddDarkGreen,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = " *",
                    color = AddRed,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.height(7.dp)
            )

            content()
        }
    }
}

// ==========================================
// PREVIEW GAMBAR HEWAN
// ==========================================

@Composable
private fun TambahImagePreview(
    jenis: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(20.dp)
            )
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFF8EBD1),
                        Color(0xFFF5E4C4)
                    )
                )
            )
            .padding(9.dp),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Image(
            painter = painterResource(
                getHewanImage(jenis)
            ),

            contentDescription =
                "Ilustrasi hewan $jenis",

            contentScale = ContentScale.Crop,

            modifier = Modifier
                .weight(1f)
                .height(105.dp)
                .clip(
                    RoundedCornerShape(16.dp)
                )
                .border(
                    3.dp,
                    AddWhite,
                    RoundedCornerShape(16.dp)
                )
        )

        Spacer(
            modifier = Modifier.width(12.dp)
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = "Gambar Hewan",
                color = AddForest,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(7.dp)
            )

            Text(
                text = if (jenis.isBlank()) {

                    "Pilih jenis hewan untuk menampilkan gambar."

                } else {

                    "Gambar ditampilkan otomatis sesuai jenis hewan yang dipilih."
                },

                color = AddMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}

// ==========================================
// PILIHAN STATUS
// ==========================================

@Composable
private fun TambahStatusOption(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Row(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(
                RoundedCornerShape(14.dp)
            )
            .background(
                if (selected) {
                    AddLightGreen
                } else {
                    AddWhite
                }
            )
            .border(
                width = 1.dp,

                color = if (selected) {
                    AddForest
                } else {
                    AddBorder
                },

                shape = RoundedCornerShape(14.dp)
            )
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 7.dp),

        horizontalArrangement =
            Arrangement.Center,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(21.dp)
                .clip(CircleShape)
                .background(
                    if (selected) {
                        AddForest
                    } else {
                        Color.Transparent
                    }
                )
                .border(
                    1.5.dp,

                    if (selected) {
                        AddForest
                    } else {
                        AddBrown
                    },

                    CircleShape
                ),

            contentAlignment = Alignment.Center
        ) {

            if (selected) {

                Text(
                    text = "✓",
                    color = AddWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(
            modifier = Modifier.width(6.dp)
        )

        Text(
            text = label,

            color = if (selected) {
                AddForest
            } else {
                AddBrown
            },

            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

// ==========================================
// WARNA INPUT
// ==========================================

@Composable
private fun tambahTextFieldColors() =
    OutlinedTextFieldDefaults.colors(

        focusedBorderColor = AddForest,

        unfocusedBorderColor = AddBorder,

        focusedContainerColor = AddWhite,

        unfocusedContainerColor = AddWhite,

        focusedTextColor = AddDarkGreen,

        unfocusedTextColor = AddDarkGreen,

        focusedPlaceholderColor = AddMuted,

        unfocusedPlaceholderColor = AddMuted,

        cursorColor = AddForest,

        focusedTrailingIconColor = AddBrown,

        unfocusedTrailingIconColor = AddBrown
    )

// ==========================================
// IKON KALENDER
// ==========================================

@Composable
private fun TambahCalendarIcon() {

    Canvas(
        modifier = Modifier.size(24.dp)
    ) {

        val w = size.width
        val h = size.height

        val stroke = 1.8.dp.toPx()

        drawRoundRect(
            color = AddBrown,

            topLeft = Offset(
                w * 0.08f,
                h * 0.20f
            ),

            size = Size(
                w * 0.84f,
                h * 0.74f
            ),

            cornerRadius = CornerRadius(
                3.dp.toPx()
            ),

            style = Stroke(stroke)
        )

        drawLine(
            color = AddBrown,

            start = Offset(
                w * 0.08f,
                h * 0.42f
            ),

            end = Offset(
                w * 0.92f,
                h * 0.42f
            ),

            strokeWidth = stroke
        )

        listOf(
            0.28f,
            0.72f
        ).forEach { x ->

            drawLine(
                color = AddBrown,

                start = Offset(
                    w * x,
                    h * 0.06f
                ),

                end = Offset(
                    w * x,
                    h * 0.30f
                ),

                strokeWidth = stroke
            )
        }
    }
}

// ==========================================
// IKON SIMPAN
// ==========================================

@Composable
private fun TambahSaveIcon() {

    Canvas(
        modifier = Modifier.size(24.dp)
    ) {

        val w = size.width
        val h = size.height

        val stroke = 2.dp.toPx()

        val path = Path().apply {

            moveTo(w * 0.10f, h * 0.08f)

            lineTo(w * 0.72f, h * 0.08f)

            lineTo(w * 0.92f, h * 0.28f)

            lineTo(w * 0.92f, h * 0.92f)

            lineTo(w * 0.10f, h * 0.92f)

            close()
        }

        drawPath(
            path = path,
            color = AddWhite,
            style = Stroke(stroke)
        )

        drawRect(
            color = AddWhite,

            topLeft = Offset(
                w * 0.28f,
                h * 0.08f
            ),

            size = Size(
                w * 0.40f,
                h * 0.28f
            ),

            style = Stroke(stroke)
        )

        drawRect(
            color = AddWhite,

            topLeft = Offset(
                w * 0.28f,
                h * 0.58f
            ),

            size = Size(
                w * 0.46f,
                h * 0.34f
            ),

            style = Stroke(stroke)
        )
    }
}

// ==========================================
// DEKORASI DAUN
// ==========================================

@Composable
private fun TambahLeaves(
    modifier: Modifier = Modifier,
    mirrored: Boolean
) {

    Canvas(
        modifier = modifier
    ) {

        val w = size.width
        val h = size.height

        fun x(value: Float): Float {

            return if (mirrored) {
                w * (1f - value)
            } else {
                w * value
            }
        }

        val corner = Path().apply {

            moveTo(x(0f), 0f)

            lineTo(x(0.90f), 0f)

            quadraticTo(
                x(0.65f), h * 0.35f,
                x(0.36f), h * 0.40f
            )

            quadraticTo(
                x(0.18f), h * 0.72f,
                x(0f), h * 0.62f
            )

            close()
        }

        drawPath(
            path = corner,
            color = AddForest.copy(alpha = 0.90f)
        )

        val leaf1 = Path().apply {

            moveTo(x(0.40f), h * 0.25f)

            quadraticTo(
                x(0.43f), h * 0.02f,
                x(0.95f), h * 0.05f
            )

            quadraticTo(
                x(0.88f), h * 0.36f,
                x(0.40f), h * 0.25f
            )

            close()
        }

        drawPath(
            path = leaf1,
            color = AddLeaf
        )

        val leaf2 = Path().apply {

            moveTo(x(0.28f), h * 0.37f)

            quadraticTo(
                x(0.65f), h * 0.25f,
                x(0.72f), h * 0.66f
            )

            quadraticTo(
                x(0.35f), h * 0.68f,
                x(0.28f), h * 0.37f
            )

            close()
        }

        drawPath(
            path = leaf2,
            color = AddLeaf.copy(alpha = 0.85f)
        )

        val leaf3 = Path().apply {

            moveTo(x(0.12f), h * 0.55f)

            quadraticTo(
                x(0.40f), h * 0.52f,
                x(0.40f), h * 0.96f
            )

            quadraticTo(
                x(0.05f), h * 0.84f,
                x(0.12f), h * 0.55f
            )

            close()
        }

        drawPath(
            path = leaf3,
            color = AddLeaf.copy(alpha = 0.70f)
        )
    }
}

// ==========================================
// FOOTER PETERNAKAN
// ==========================================

@Composable
private fun TambahFarmFooter() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {

        Image(
            painter = painterResource(
                R.drawable.dashboard_footer
            ),

            contentDescription = null,

            contentScale = ContentScale.Crop,

            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(50.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            AddCream,

                            AddCream.copy(
                                alpha = 0.5f
                            ),

                            Color.Transparent
                        )
                    )
                )
        )
    }
}