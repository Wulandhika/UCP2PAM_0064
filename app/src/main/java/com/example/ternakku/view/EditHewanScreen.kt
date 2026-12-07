package com.example.ternakku.view

import android.app.DatePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import com.example.ternakku.utils.rememberScrollStep
import com.example.ternakku.utils.scrollBertahap
import com.example.ternakku.viewmodel.HewanViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// MODERN FARM PREMIUM COLORS

private val EditCream = Color(0xFFFAF3E4)
private val EditGreen = Color(0xFF244B25)
private val EditLeaf = Color(0xFF54792E)
private val EditBrown = Color(0xFF925527)
private val EditGold = Color(0xFFF3DEB7)
private val EditWhite = Color(0xFFFFFCF5)
private val EditSage = Color(0xFFDFE9A6)
private val EditBorder = Color(0xFFD8C7A5)
private val EditRed = Color(0xFFB3261E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHewanScreen(
    hewanId: Int,
    hewanViewModel: HewanViewModel,
    onKembali: () -> Unit,
    onEditSuccess: () -> Unit
) {

    val uiState by hewanViewModel.uiState
        .collectAsStateWithLifecycle()

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val scrollStep = rememberScrollStep()

    var nama by rememberSaveable(hewanId) {
        mutableStateOf("")
    }

    var jenis by rememberSaveable(hewanId) {
        mutableStateOf("")
    }

    var tanggalLahir by rememberSaveable(hewanId) {
        mutableStateOf("")
    }

    var harga by rememberSaveable(hewanId) {
        mutableStateOf("")
    }

    var status by rememberSaveable(hewanId) {
        mutableStateOf("tersedia")
    }

    var localError by rememberSaveable(hewanId) {
        mutableStateOf("")
    }

    var dataTerisi by rememberSaveable(hewanId) {
        mutableStateOf(false)
    }

    var sedangMenyimpan by rememberSaveable(hewanId) {
        mutableStateOf(false)
    }

    var showCancelDialog by remember {
        mutableStateOf(false)
    }

    var showSuccessDialog by remember {
        mutableStateOf(false)
    }

    var successMessage by remember {
        mutableStateOf("")
    }

    var jenisExpanded by remember {
        mutableStateOf(false)
    }

    var statusExpanded by remember {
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
        "Angsa"
    )

    val daftarStatus = listOf(
        "tersedia",
        "terjual"
    )

    // AMBIL DATA LAMA

    LaunchedEffect(hewanId) {

        hewanViewModel.resetMessage()
        hewanViewModel.clearSelectedHewan()
        hewanViewModel.getHewanById(hewanId)
    }

    LaunchedEffect(uiState.selectedHewan) {

        val hewan = uiState.selectedHewan

        if (
            hewan != null &&
            hewan.id == hewanId &&
            !dataTerisi
        ) {

            nama = hewan.nama
            jenis = hewan.jenis

            tanggalLahir = hewan.tanggal_lahir
                ?.take(10)
                .orEmpty()

            harga = hewan.harga.toString()

            status = hewan.status.lowercase(
                Locale.ROOT
            )

            dataTerisi = true
        }
    }

    // MENANGANI HASIL UPDATE

    LaunchedEffect(
        uiState.isSuccess,
        uiState.isLoading,
        uiState.error
    ) {

        if (
            sedangMenyimpan &&
            !uiState.isLoading
        ) {

            if (uiState.isSuccess) {

                successMessage =
                    uiState.message.ifBlank {
                        "Data hewan berhasil diperbarui."
                    }

                sedangMenyimpan = false
                showSuccessDialog = true

                hewanViewModel.resetMessage()

            } else if (uiState.error.isNotBlank()) {

                sedangMenyimpan = false
            }
        }
    }

    fun adaPerubahan(): Boolean {

        val hewan = uiState.selectedHewan
            ?: return false

        return nama.trim() != hewan.nama ||
                jenis != hewan.jenis ||
                tanggalLahir !=
                hewan.tanggal_lahir
                    ?.take(10)
                    .orEmpty() ||
                harga.toIntOrNull() != hewan.harga ||
                status != hewan.status.lowercase(
            Locale.ROOT
        )
    }

    fun kembali() {

        if (sedangMenyimpan || showSuccessDialog) {
            return
        }

        focusManager.clearFocus()

        if (adaPerubahan()) {

            showCancelDialog = true

        } else {

            onKembali()
        }
    }

    fun simpanPerubahan() {

        focusManager.clearFocus()

        if (
            !dataTerisi ||
            sedangMenyimpan ||
            uiState.isLoading
        ) return

        val hargaAngka = harga.toIntOrNull()

        localError = when {

            nama.isBlank() ->
                "Nama hewan wajib diisi."

            jenis.isBlank() ->
                "Jenis hewan wajib dipilih."

            hargaAngka == null ||
                    hargaAngka <= 0 ->
                "Masukkan harga yang valid."

            status !in daftarStatus ->
                "Status hewan tidak valid."

            else -> ""
        }

        if (localError.isNotBlank()) return

        sedangMenyimpan = true

        hewanViewModel.updateHewan(
            id = hewanId,

            request = HewanRequest(
                nama = nama.trim(),
                jenis = jenis,

                tanggal_lahir =
                    tanggalLahir.ifBlank {
                        null
                    },

                harga = hargaAngka ?: return,
                status = status
            )
        )
    }

    BackHandler {

        kembali()
    }

    Scaffold(

        containerColor = EditCream,

        modifier = Modifier
            .fillMaxSize()
            .imePadding(),

        bottomBar = {

            Surface(

                color = EditCream,
                shadowElevation = 8.dp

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

                    // TOMBOL SCROLL

                    Row(

                        modifier =
                            Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.SpaceBetween,

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        TextButton(

                            enabled =
                                scrollState.canScrollBackward,

                            onClick = {

                                focusManager.clearFocus()

                                scope.launch {

                                    scrollState
                                        .scrollBertahap(
                                            -scrollStep
                                        )
                                }
                            }

                        ) {

                            Text(
                                text = "\u2191 Atas",
                                color = EditBrown
                            )
                        }

                        Text(
                            text = "Geser halaman",
                            color = EditLeaf,
                            fontSize = 11.sp
                        )

                        TextButton(

                            enabled =
                                scrollState.canScrollForward,

                            onClick = {

                                focusManager.clearFocus()

                                scope.launch {

                                    scrollState
                                        .scrollBertahap(
                                            scrollStep
                                        )
                                }
                            }

                        ) {

                            Text(
                                text = "Bawah \u2193",
                                color = EditBrown
                            )
                        }
                    }

                    val errorMessage =
                        localError.ifBlank {
                            uiState.error
                        }

                    if (errorMessage.isNotBlank()) {

                        Surface(

                            modifier =
                                Modifier.fillMaxWidth(),

                            color =
                                EditRed.copy(alpha = 0.08f),

                            shape =
                                RoundedCornerShape(12.dp)

                        ) {

                            Text(
                                text = errorMessage,
                                color = EditRed,
                                fontSize = 12.sp,

                                modifier =
                                    Modifier.padding(12.dp)
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )
                    }

                    // TOMBOL SIMPAN

                    Button(

                        onClick = {
                            simpanPerubahan()
                        },

                        enabled =
                            dataTerisi &&
                                    !sedangMenyimpan &&
                                    !uiState.isLoading &&
                                    !showSuccessDialog,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(53.dp),

                        shape = RoundedCornerShape(17.dp),

                        colors =
                            ButtonDefaults.buttonColors(

                                containerColor = EditBrown,
                                contentColor = EditWhite
                            )

                    ) {

                        if (sedangMenyimpan) {

                            CircularProgressIndicator(

                                modifier =
                                    Modifier.size(22.dp),

                                color = EditWhite,

                                strokeWidth = 2.dp
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(10.dp)
                            )

                            Text("Menyimpan...")

                        } else {

                            Text(

                                text =
                                    "Simpan Perubahan",

                                fontSize = 16.sp,

                                fontWeight =
                                    FontWeight.Bold
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    OutlinedButton(

                        onClick = {
                            kembali()
                        },

                        enabled =
                            !sedangMenyimpan &&
                                    !showSuccessDialog,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),

                        shape = RoundedCornerShape(17.dp),

                        border =
                            androidx.compose.foundation
                                .BorderStroke(
                                    1.dp,
                                    EditBrown
                                ),

                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                contentColor = EditBrown
                            )

                    ) {

                        Text(
                            text = "\u2190 Kembali",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

    ) { innerPadding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .background(EditCream)
                .verticalScroll(scrollState)

        ) {

            EditFarmHeader()

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {

                if (!dataTerisi) {

                    if (uiState.isLoading) {

                        Box(

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),

                            contentAlignment =
                                Alignment.Center

                        ) {

                            CircularProgressIndicator(
                                color = EditGreen
                            )
                        }

                    } else {

                        Card(

                            modifier =
                                Modifier.fillMaxWidth(),

                            colors =
                                CardDefaults.cardColors(
                                    containerColor =
                                        EditWhite
                                )

                        ) {

                            Column(

                                modifier =
                                    Modifier.padding(20.dp),

                                horizontalAlignment =
                                    Alignment.CenterHorizontally
                            ) {

                                Text(
                                    text =
                                        uiState.error.ifBlank {
                                            "Data hewan belum tersedia."
                                        },
                                    color = EditRed
                                )

                                TextButton(

                                    onClick = {

                                        hewanViewModel
                                            .getHewanById(
                                                hewanId
                                            )
                                    }

                                ) {

                                    Text("Coba Lagi")
                                }
                            }
                        }
                    }

                } else {

                    // PREVIEW HEWAN

                    Card(

                        modifier =
                            Modifier.fillMaxWidth(),

                        shape =
                            RoundedCornerShape(22.dp),

                        colors =
                            CardDefaults.cardColors(
                                containerColor = EditWhite
                            ),

                        elevation =
                            CardDefaults.cardElevation(
                                defaultElevation = 3.dp
                            )

                    ) {

                        Image(

                            painter = painterResource(
                                id = getHewanImage(jenis)
                            ),

                            contentDescription = nama,

                            contentScale = ContentScale.Crop,

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(175.dp)
                        )

                        Column(

                            modifier =
                                Modifier.padding(16.dp)

                        ) {

                            Text(

                                text =
                                    nama.ifBlank {
                                        "Nama Hewan"
                                    },

                                color = EditGreen,

                                fontSize = 21.sp,

                                fontWeight = FontWeight.Bold
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(6.dp)
                            )

                            Surface(

                                color = if (
                                    status == "tersedia"
                                ) {
                                    EditSage
                                } else {
                                    EditGold
                                },

                                shape =
                                    RoundedCornerShape(20.dp)

                            ) {

                                Text(

                                    text = if (
                                        status == "tersedia"
                                    ) {
                                        "Tersedia"
                                    } else {
                                        "Terjual"
                                    },

                                    color = EditGreen,

                                    fontSize = 12.sp,

                                    modifier =
                                        Modifier.padding(
                                            horizontal = 14.dp,
                                            vertical = 6.dp
                                        )
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    Text(
                        text = "Informasi Hewan",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = EditGreen
                    )

                    Text(
                        text =
                            "Perbarui informasi ternak Anda.",
                        fontSize = 12.sp,
                        color = EditLeaf
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    // FORM NAMA

                    EditFieldLabel("Nama Hewan")

                    OutlinedTextField(

                        value = nama,

                        onValueChange = {

                            nama = it
                            localError = ""
                        },

                        enabled = !sedangMenyimpan,

                        placeholder = {
                            Text("Masukkan nama hewan")
                        },

                        singleLine = true,

                        modifier =
                            Modifier.fillMaxWidth(),

                        shape =
                            RoundedCornerShape(15.dp),

                        colors = editFieldColors()
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    // DROPDOWN JENIS

                    EditFieldLabel("Jenis Hewan")

                    ExposedDropdownMenuBox(

                        expanded = jenisExpanded,

                        onExpandedChange = {

                            if (!sedangMenyimpan) {

                                focusManager.clearFocus()

                                jenisExpanded =
                                    !jenisExpanded
                            }
                        }

                    ) {

                        OutlinedTextField(

                            value = jenis,

                            onValueChange = {},

                            readOnly = true,

                            enabled = !sedangMenyimpan,

                            trailingIcon = {

                                ExposedDropdownMenuDefaults
                                    .TrailingIcon(
                                        expanded =
                                            jenisExpanded
                                    )
                            },

                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),

                            shape =
                                RoundedCornerShape(15.dp),

                            colors = editFieldColors()
                        )

                        ExposedDropdownMenu(

                            expanded = jenisExpanded,

                            onDismissRequest = {

                                jenisExpanded = false
                            }

                        ) {

                            daftarJenis.forEach { item ->

                                DropdownMenuItem(

                                    text = {
                                        Text(item)
                                    },

                                    onClick = {

                                        jenis = item
                                        jenisExpanded = false
                                        localError = ""
                                    }
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    // TANGGAL LAHIR

                    EditFieldLabel("Tanggal Lahir")

                    OutlinedButton(

                        onClick = {

                            focusManager.clearFocus()

                            val calendar =
                                Calendar.getInstance()

                            try {

                                val formatter =
                                    SimpleDateFormat(
                                        "yyyy-MM-dd",
                                        Locale.ROOT
                                    )

                                formatter.isLenient = false

                                formatter.parse(tanggalLahir)
                                    ?.let {

                                        calendar.time = it
                                    }

                            } catch (_: Exception) {

                                // Gunakan tanggal saat ini
                            }

                            val datePicker =
                                DatePickerDialog(

                                    context,

                                    { _, year, month, day ->

                                        tanggalLahir =
                                            String.format(
                                                Locale.ROOT,
                                                "%04d-%02d-%02d",
                                                year,
                                                month + 1,
                                                day
                                            )

                                        localError = ""
                                    },

                                    calendar.get(
                                        Calendar.YEAR
                                    ),

                                    calendar.get(
                                        Calendar.MONTH
                                    ),

                                    calendar.get(
                                        Calendar.DAY_OF_MONTH
                                    )
                                )

                            datePicker.datePicker.maxDate =
                                System.currentTimeMillis()

                            datePicker.show()
                        },

                        enabled = !sedangMenyimpan,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),

                        shape =
                            RoundedCornerShape(15.dp),

                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                containerColor = EditWhite,
                                contentColor = EditGreen
                            )

                    ) {

                        Row(

                            modifier =
                                Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.SpaceBetween,

                            verticalAlignment =
                                Alignment.CenterVertically

                        ) {

                            Text(
                                text =
                                    formatEditTanggal(
                                        tanggalLahir
                                    )
                            )

                            Text(
                                text = "Pilih",
                                color = EditBrown,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (tanggalLahir.isNotBlank()) {

                        TextButton(

                            enabled = !sedangMenyimpan,

                            onClick = {
                                tanggalLahir = ""
                            }

                        ) {

                            Text(
                                text = "Kosongkan tanggal",
                                color = EditBrown,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    // HARGA

                    EditFieldLabel("Harga Hewan")

                    OutlinedTextField(

                        value = harga,

                        onValueChange = {

                            harga = it.filter { karakter ->
                                karakter.isDigit()
                            }.take(10)

                            localError = ""
                        },

                        enabled = !sedangMenyimpan,

                        prefix = {

                            Text(
                                text = "Rp ",
                                color = EditBrown
                            )
                        },

                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType =
                                    KeyboardType.Number
                            ),

                        singleLine = true,

                        modifier =
                            Modifier.fillMaxWidth(),

                        shape =
                            RoundedCornerShape(15.dp),

                        colors = editFieldColors()
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    // STATUS HEWAN

                    EditFieldLabel("Status Hewan")

                    ExposedDropdownMenuBox(

                        expanded = statusExpanded,

                        onExpandedChange = {

                            if (!sedangMenyimpan) {

                                focusManager.clearFocus()

                                statusExpanded =
                                    !statusExpanded
                            }
                        }

                    ) {

                        OutlinedTextField(

                            value = if (
                                status == "tersedia"
                            ) {
                                "Tersedia"
                            } else if (
                                status == "terjual"
                            ) {
                                "Terjual"
                            } else {
                                status
                            },

                            onValueChange = {},

                            readOnly = true,

                            enabled = !sedangMenyimpan,

                            trailingIcon = {

                                ExposedDropdownMenuDefaults
                                    .TrailingIcon(
                                        expanded =
                                            statusExpanded
                                    )
                            },

                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),

                            shape =
                                RoundedCornerShape(15.dp),

                            colors = editFieldColors()
                        )

                        ExposedDropdownMenu(

                            expanded = statusExpanded,

                            onDismissRequest = {
                                statusExpanded = false
                            }

                        ) {

                            daftarStatus.forEach { item ->

                                DropdownMenuItem(

                                    text = {

                                        Text(
                                            item.replaceFirstChar {
                                                it.uppercase()
                                            }
                                        )
                                    },

                                    onClick = {

                                        status = item
                                        statusExpanded = false
                                        localError = ""
                                    }
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(24.dp)
                    )

                    // INFORMASI

                    Surface(

                        modifier =
                            Modifier.fillMaxWidth(),

                        color = EditSage.copy(
                            alpha = 0.45f
                        ),

                        shape =
                            RoundedCornerShape(16.dp)

                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(

                                text = "Catatan",

                                color = EditGreen,

                                fontWeight =
                                    FontWeight.Bold
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(5.dp)
                            )

                            Text(

                                text =
                                    "Pastikan informasi hewan sudah benar sebelum menyimpan perubahan.",

                                fontSize = 12.sp,

                                color = EditGreen
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )
                }
            }

            EditFarmFooter()
        }
    }

    // KONFIRMASI BATAL

    if (showCancelDialog) {

        AlertDialog(

            onDismissRequest = {
                showCancelDialog = false
            },

            containerColor = EditWhite,

            title = {

                Text(
                    text = "Batalkan Perubahan?",
                    color = EditGreen,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(
                    "Perubahan yang belum disimpan akan hilang."
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        showCancelDialog = false
                        onKembali()
                    }

                ) {

                    Text(
                        text = "Ya, Batalkan",
                        color = EditRed
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        showCancelDialog = false
                    }

                ) {

                    Text(
                        text = "Lanjut Edit",
                        color = EditGreen
                    )
                }
            }
        )
    }

    // DIALOG BERHASIL

    if (showSuccessDialog) {

        AlertDialog(

            onDismissRequest = {},

            containerColor = EditWhite,

            title = {

                Text(
                    text = "Berhasil!",
                    color = EditGreen,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(successMessage)
            },

            confirmButton = {

                Button(

                    onClick = {

                        showSuccessDialog = false
                        onEditSuccess()
                    },

                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = EditGreen
                        )

                ) {

                    Text("Selesai")
                }
            }
        )
    }
}

// LABEL FORM

@Composable
private fun EditFieldLabel(
    text: String
) {

    Text(

        text = text,

        color = EditGreen,

        fontSize = 14.sp,

        fontWeight = FontWeight.Bold,

        modifier = Modifier.padding(
            bottom = 7.dp
        )
    )
}

// WARNA INPUT

@Composable
private fun editFieldColors(): TextFieldColors {

    return OutlinedTextFieldDefaults.colors(

        focusedBorderColor = EditLeaf,

        unfocusedBorderColor = EditBorder,

        focusedContainerColor = EditWhite,

        unfocusedContainerColor = EditWhite,

        focusedTextColor = EditGreen,

        unfocusedTextColor = EditGreen,

        cursorColor = EditBrown
    )
}

// HEADER

@Composable
private fun EditFarmHeader() {

    Column(

        modifier = Modifier
            .fillMaxWidth()
            .background(EditCream),

        horizontalAlignment =
            Alignment.CenterHorizontally

    ) {

        Image(

            painter = painterResource(
                id = R.drawable.ternak_logo
            ),

            contentDescription = "Logo TernakKU",

            contentScale = ContentScale.Fit,

            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .padding(12.dp)
        )

        Card(

            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),

            shape =
                RoundedCornerShape(22.dp),

            colors =
                CardDefaults.cardColors(
                    containerColor = EditGreen
                )

        ) {

            Column(

                modifier =
                    Modifier.fillMaxWidth()

            ) {

                Image(

                    painter = painterResource(
                        id = R.drawable.farm_banner
                    ),

                    contentDescription =
                        "Ilustrasi peternakan",

                    contentScale =
                        ContentScale.Crop,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp)
                )

                Column(

                    modifier =
                        Modifier.padding(18.dp)

                ) {

                    Text(

                        text = "Edit Hewan",

                        fontSize = 26.sp,

                        fontWeight =
                            FontWeight.Bold,

                        color = EditWhite
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(

                        text =
                            "Perbarui informasi ternak Anda",

                        color = EditSage,

                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

// FOOTER

@Composable
private fun EditFarmFooter() {

    Column(

        modifier = Modifier
            .fillMaxWidth()
            .background(EditCream),

        horizontalAlignment =
            Alignment.CenterHorizontally

    ) {

        Image(

            painter = painterResource(
                id = R.drawable.farm_footer
            ),

            contentDescription =
                "Ilustrasi peternakan",

            contentScale = ContentScale.Crop,

            modifier = Modifier
                .fillMaxWidth()
                .height(95.dp)
        )

        Text(

            text = "TernakKU",

            color = EditGreen,

            fontSize = 15.sp,

            fontWeight = FontWeight.Bold,

            modifier =
                Modifier.padding(top = 10.dp)
        )

        Text(

            text = "Kelola ternak dengan mudah",

            color = EditLeaf,

            fontSize = 11.sp
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )
    }
}

// FORMAT TANGGAL INDONESIA

private fun formatEditTanggal(
    tanggal: String
): String {

    if (tanggal.isBlank()) {

        return "Pilih tanggal lahir"
    }

    return try {

        val inputFormat =
            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.ROOT
            )

        val outputFormat =
            SimpleDateFormat(
                "dd MMMM yyyy",
                Locale("id", "ID")
            )

        val date = inputFormat.parse(
            tanggal.take(10)
        )

        if (date != null) {

            outputFormat.format(date)

        } else {

            tanggal
        }

    } catch (_: Exception) {

        tanggal
    }
}