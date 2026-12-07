package com.example.ternakku.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.R
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.utils.getHewanImage
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.utils.rememberScrollStep
import com.example.ternakku.utils.scrollBertahap
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ==========================================
// WARNA MODERN FARM PREMIUM
// ==========================================

private val DetailCream = Color(0xFFFAF3E4)
private val DetailWhite = Color(0xFFFFFCF5)
private val DetailForest = Color(0xFF244B25)
private val DetailDark = Color(0xFF16391F)
private val DetailGreen = Color(0xFF54792E)
private val DetailLeaf = Color(0xFF96B63F)
private val DetailSage = Color(0xFFDFE9A6)
private val DetailBrown = Color(0xFF925527)
private val DetailGold = Color(0xFFF3DEB7)
private val DetailMuted = Color(0xFF746D60)
private val DetailBorder = Color(0xFFD9D0BC)
private val DetailRed = Color(0xFFB42318)
private val DetailPink = Color(0xFFFADBD4)

// ==========================================
// HALAMAN DETAIL HEWAN
// ==========================================

@Composable
fun DetailHewanScreen(
    hewanId: Int,
    hewanViewModel: HewanViewModel,
    onKembali: () -> Unit,
    onHapusSuccess: () -> Unit,
    onEditHewan: ((Int) -> Unit)? = null
) {

    val uiState by hewanViewModel.uiState
        .collectAsStateWithLifecycle()

    // ======================================
    // PENGATURAN SCROLL BERTAHAP
    // ======================================

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val scrollStep = rememberScrollStep()

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    var sedangMenghapus by remember {
        mutableStateOf(false)
    }

    var sudahMemuat by remember(hewanId) {
        mutableStateOf(false)
    }

    var dataTerakhir by remember(hewanId) {
        mutableStateOf<Hewan?>(null)
    }

    val hewan = uiState.filteredHewan.find {
        it.id == hewanId
    }

    val dataHewan = if (sedangMenghapus) {
        hewan ?: dataTerakhir
    } else {
        hewan
    }

    val sibuk =
        uiState.isLoading || sedangMenghapus

    // ======================================
    // MEMUAT DATA HEWAN
    // ======================================

    fun muatData() {

        hewanViewModel.resetMessage()

        hewanViewModel.searchHewan("")

        hewanViewModel.filterByStatus("semua")

        hewanViewModel.getAllHewan()

        sudahMemuat = true
    }

    LaunchedEffect(hewanId) {

        muatData()
    }

    LaunchedEffect(hewan) {

        if (hewan != null) {

            dataTerakhir = hewan
        }
    }

    // ======================================
    // CEK HASIL HAPUS DATA
    // ======================================

    LaunchedEffect(
        uiState.isSuccess,
        uiState.isLoading,
        uiState.error,
        sedangMenghapus
    ) {

        if (
            sedangMenghapus &&
            !uiState.isLoading &&
            uiState.isSuccess &&
            uiState.error.isBlank()
        ) {

            sedangMenghapus = false

            hewanViewModel.resetMessage()

            onHapusSuccess()

        } else if (
            sedangMenghapus &&
            !uiState.isLoading &&
            uiState.error.isNotBlank()
        ) {

            sedangMenghapus = false
        }
    }

    // ======================================
    // FUNGSI KEMBALI
    // ======================================

    fun kembali() {

        if (!sedangMenghapus) {

            onKembali()
        }
    }

    BackHandler {

        kembali()
    }

    // ======================================
    // SCROLL KE ATAS SECARA BERTAHAP
    // ======================================

    fun scrollKeAtas() {
        scope.launch {
            scrollState.scrollBertahap(-scrollStep)
        }
    }

    // ======================================
    // SCROLL KE BAWAH SECARA BERTAHAP
    // ======================================

    fun scrollKeBawah() {
        scope.launch {
            scrollState.scrollBertahap(scrollStep)
        }
    }

    // ======================================
    // SCAFFOLD UTAMA
    // ======================================

    Scaffold(
        modifier = Modifier.fillMaxSize(),

        containerColor = DetailCream,

        // ==================================
        // BAGIAN BAWAH TETAP
        // ==================================

        bottomBar = {

            Surface(
                color = DetailWhite,

                shadowElevation = 8.dp,

                shape = RoundedCornerShape(
                    topStart = 24.dp,
                    topEnd = 24.dp
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(
                            horizontal = 14.dp,
                            vertical = 8.dp
                        )
                ) {

                    // TOMBOL BANTU SCROLL

                    DetailScrollControls(
                        canScrollUp =
                            scrollState.canScrollBackward,

                        canScrollDown =
                            scrollState.canScrollForward,

                        onScrollUp = {

                            scrollKeAtas()
                        },

                        onScrollDown = {

                            scrollKeBawah()
                        }
                    )

                    // PESAN ERROR

                    if (uiState.error.isNotBlank()) {

                        Surface(
                            color = DetailPink,

                            shape =
                                RoundedCornerShape(12.dp),

                            modifier =
                                Modifier.fillMaxWidth()
                        ) {

                            Text(
                                text = uiState.error,

                                color = DetailRed,

                                fontSize = 12.sp,

                                modifier =
                                    Modifier.padding(10.dp)
                            )
                        }

                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )
                    }

                    // TOMBOL EDIT DAN HAPUS

                    if (dataHewan != null) {

                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            // TOMBOL EDIT HEWAN

                            Button(
                                onClick = {

                                    onEditHewan?.invoke(
                                        hewanId
                                    )
                                },

                                enabled =
                                    !sibuk &&
                                            onEditHewan != null,

                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),

                                shape =
                                    RoundedCornerShape(15.dp),

                                colors =
                                    ButtonDefaults.buttonColors(

                                        containerColor =
                                            DetailBrown,

                                        contentColor =
                                            DetailWhite,

                                        disabledContainerColor =
                                            Color(0xFFECE8E0),

                                        disabledContentColor =
                                            DetailMuted
                                    )
                            ) {

                                DetailFarmIcon(
                                    type = "edit",

                                    color = if (
                                        onEditHewan != null &&
                                        !sibuk
                                    ) {

                                        DetailWhite

                                    } else {

                                        DetailMuted
                                    },

                                    modifier =
                                        Modifier.size(20.dp)
                                )

                                Spacer(
                                    modifier =
                                        Modifier.width(7.dp)
                                )

                                Text(
                                    text = "Edit Hewan",

                                    fontSize = 13.sp,

                                    fontWeight =
                                        FontWeight.Bold
                                )
                            }

                            // TOMBOL HAPUS HEWAN

                            Button(
                                onClick = {

                                    showDeleteDialog = true
                                },

                                enabled = !sibuk,

                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),

                                shape =
                                    RoundedCornerShape(15.dp),

                                colors =
                                    ButtonDefaults.buttonColors(

                                        containerColor =
                                            DetailPink,

                                        contentColor =
                                            DetailRed
                                    )
                            ) {

                                if (sedangMenghapus) {

                                    CircularProgressIndicator(
                                        modifier =
                                            Modifier.size(20.dp),

                                        color = DetailRed,

                                        strokeWidth = 2.dp
                                    )

                                } else {

                                    DetailFarmIcon(
                                        type = "delete",

                                        color = DetailRed,

                                        modifier =
                                            Modifier.size(20.dp)
                                    )
                                }

                                Spacer(
                                    modifier =
                                        Modifier.width(7.dp)
                                )

                                Text(
                                    text = if (
                                        sedangMenghapus
                                    ) {

                                        "Menghapus..."

                                    } else {

                                        "Hapus Hewan"
                                    },

                                    fontSize = 13.sp,

                                    fontWeight =
                                        FontWeight.Bold
                                )
                            }
                        }

                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )
                    }

                    // TOMBOL KEMBALI

                    OutlinedButton(
                        onClick = {

                            kembali()
                        },

                        enabled = !sedangMenghapus,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),

                        shape =
                            RoundedCornerShape(15.dp),

                        border =
                            androidx.compose.foundation
                                .BorderStroke(
                                    1.dp,
                                    DetailForest
                                ),

                        colors =
                            ButtonDefaults
                                .outlinedButtonColors(

                                    contentColor =
                                        DetailForest
                                )
                    ) {

                        DetailFarmIcon(
                            type = "back",

                            color = DetailForest,

                            modifier =
                                Modifier.size(20.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.width(8.dp)
                        )

                        Text(
                            text = "Kembali",

                            fontSize = 15.sp,

                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

    ) { innerPadding ->

        // ==================================
        // KONTEN YANG DAPAT DI-SCROLL
        // ==================================

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .background(DetailCream)
                .verticalScroll(
                    state = scrollState,
                    enabled = true
                )
        ) {

            // HEADER LOGO

            DetailFarmHeader()

            // BANNER JUDUL

            DetailTitleBanner(
                onBack = {

                    kembali()
                },

                enabled = !sedangMenghapus
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // ==================================
            // KONDISI LOADING
            // ==================================

            if (
                dataHewan == null &&
                (
                        uiState.isLoading ||
                                !sudahMemuat
                        )
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator(
                            color = DetailForest
                        )

                        Spacer(
                            modifier =
                                Modifier.height(15.dp)
                        )

                        Text(
                            text = "Memuat detail hewan...",

                            color = DetailMuted,

                            fontSize = 13.sp
                        )
                    }
                }

            } else if (dataHewan != null) {

                // ==============================
                // FOTO DAN HARGA HEWAN
                // ==============================

                DetailAnimalCard(
                    hewan = dataHewan
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                // ==============================
                // INFORMASI LENGKAP HEWAN
                // ==============================

                DetailInformationCard(
                    hewan = dataHewan
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                // ==============================
                // INFORMASI PENCATATAN
                // ==============================

                DetailRecordCard(
                    hewan = dataHewan
                )

            } else {

                // ==============================
                // DATA TIDAK DITEMUKAN
                // ==============================

                DetailEmptyState(
                    hasError =
                        uiState.error.isNotBlank(),

                    onRefresh = {

                        muatData()
                    }
                )
            }

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            // FOOTER

            DetailFarmFooter()

            Spacer(
                modifier = Modifier.height(12.dp)
            )
        }
    }

    // ==========================================
    // DIALOG KONFIRMASI HAPUS
    // ==========================================

    if (
        showDeleteDialog &&
        dataHewan != null
    ) {

        AlertDialog(
            onDismissRequest = {

                showDeleteDialog = false
            },

            containerColor = DetailCream,

            icon = {

                Box(
                    modifier = Modifier
                        .size(65.dp)
                        .clip(CircleShape)
                        .background(DetailPink),

                    contentAlignment =
                        Alignment.Center
                ) {

                    DetailFarmIcon(
                        type = "delete",

                        color = DetailRed,

                        modifier =
                            Modifier.size(32.dp)
                    )
                }
            },

            title = {

                Text(
                    text = "Hapus Data Hewan?",

                    color = DetailRed,

                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(
                    text =
                        "Apakah kamu yakin ingin menghapus ${dataHewan.nama}? Data yang dihapus tidak dapat dikembalikan.",

                    color = DetailMuted,

                    lineHeight = 21.sp
                )
            },

            confirmButton = {

                Button(
                    enabled = !sibuk,

                    onClick = {

                        showDeleteDialog = false

                        dataTerakhir = dataHewan

                        hewanViewModel.resetMessage()

                        sedangMenghapus = true

                        hewanViewModel.deleteHewan(
                            hewanId
                        )
                    },

                    shape =
                        RoundedCornerShape(14.dp),

                    colors =
                        ButtonDefaults.buttonColors(

                            containerColor =
                                DetailRed
                        )
                ) {

                    Text(
                        text = "Ya, Hapus",

                        fontWeight = FontWeight.Bold
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {

                        showDeleteDialog = false
                    }
                ) {

                    Text(
                        text = "Batal",

                        color = DetailForest
                    )
                }
            }
        )
    }
}

// ==========================================
// HEADER LOGO MODERN FARM
// ==========================================

@Composable
private fun DetailFarmHeader() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(125.dp)
            .background(DetailCream)
    ) {

        // GELOMBANG KREM DAN EMAS

        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {

            val w = size.width
            val h = size.height

            val wave1 = Path().apply {

                moveTo(0f, h * 0.65f)

                cubicTo(
                    w * 0.20f, h * 0.40f,
                    w * 0.35f, h,
                    w * 0.55f, h * 0.78f
                )

                cubicTo(
                    w * 0.75f, h * 0.45f,
                    w * 0.90f, h * 0.50f,
                    w, h * 0.63f
                )

                lineTo(w, h)
                lineTo(0f, h)

                close()
            }

            drawPath(
                path = wave1,

                color = DetailGold.copy(
                    alpha = 0.50f
                )
            )

            val wave2 = Path().apply {

                moveTo(0f, h * 0.83f)

                cubicTo(
                    w * 0.22f, h * 0.57f,
                    w * 0.42f, h,
                    w * 0.62f, h * 0.85f
                )

                cubicTo(
                    w * 0.82f, h * 0.62f,
                    w * 0.92f, h * 0.70f,
                    w, h * 0.80f
                )

                lineTo(w, h)
                lineTo(0f, h)

                close()
            }

            drawPath(
                path = wave2,

                color = DetailGold.copy(
                    alpha = 0.85f
                )
            )
        }

        // DAUN KIRI

        DetailLeaves(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(100.dp),

            color = DetailForest
        )

        // DAUN KANAN

        DetailLeaves(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(100.dp),

            color = DetailGreen,

            mirrored = true
        )

        // LOGO TERNAKKU

        Image(
            painter = painterResource(
                R.drawable.ternak_logo
            ),

            contentDescription = "Logo TernakKU",

            contentScale = ContentScale.Fit,

            modifier = Modifier
                .align(Alignment.TopCenter)
                .width(180.dp)
                .height(115.dp)
        )
    }
}

// ==========================================
// BANNER JUDUL DETAIL
// ==========================================

@Composable
private fun DetailTitleBanner(
    onBack: () -> Unit,
    enabled: Boolean
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .height(68.dp)
            .clip(
                RoundedCornerShape(20.dp)
            )
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        DetailGreen,
                        DetailForest
                    )
                )
            )
    ) {

        DetailLeaves(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(90.dp),

            color = DetailLeaf.copy(
                alpha = 0.65f
            ),

            mirrored = true
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 9.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onBack,

                enabled = enabled
            ) {

                DetailFarmIcon(
                    type = "back",

                    color = DetailWhite,

                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(
                modifier = Modifier.width(5.dp)
            )

            Text(
                text = "Detail Hewan",

                color = DetailWhite,

                fontSize = 25.sp,

                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ==========================================
// FOTO DAN HARGA HEWAN
// ==========================================

@Composable
private fun DetailAnimalCard(
    hewan: Hewan
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            containerColor = DetailWhite
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(10.dp)
        ) {

            // FOTO HEWAN

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(205.dp)
                    .clip(
                        RoundedCornerShape(20.dp)
                    )
            ) {

                Image(
                    painter = painterResource(
                        getHewanImage(hewan.jenis)
                    ),

                    contentDescription =
                        "Ilustrasi ${hewan.jenis}",

                    contentScale = ContentScale.Crop,

                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),

                    color = DetailWhite.copy(
                        alpha = 0.95f
                    ),

                    shape = RoundedCornerShape(15.dp)
                ) {

                    Text(
                        text = hewan.jenis,

                        color = DetailForest,

                        fontWeight = FontWeight.Bold,

                        fontSize = 12.sp,

                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        )
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            // NAMA DAN STATUS HEWAN

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = hewan.nama,

                    color = DetailDark,

                    fontSize = 23.sp,

                    fontWeight = FontWeight.Bold,

                    modifier = Modifier.weight(1f)
                )

                DetailStatusBadge(
                    status = hewan.status
                )
            }

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "ID Hewan: #${
                    hewan.id.toString().padStart(3, '0')
                }",

                color = DetailMuted,

                fontSize = 12.sp,

                modifier =
                    Modifier.padding(horizontal = 4.dp)
            )

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            // KARTU HARGA HEWAN

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(18.dp)
                    )
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                DetailGold,

                                Color(0xFFF9EBCF)
                            )
                        )
                    )
            ) {

                DetailLeaves(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(75.dp),

                    color = DetailBrown.copy(
                        alpha = 0.15f
                    ),

                    mirrored = true
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(45.dp)
                            .clip(CircleShape)
                            .background(
                                DetailWhite.copy(
                                    alpha = 0.65f
                                )
                            ),

                        contentAlignment =
                            Alignment.Center
                    ) {

                        Text(
                            text = "Rp",

                            color = DetailBrown,

                            fontSize = 20.sp,

                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(
                        modifier =
                            Modifier.width(12.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Harga Hewan",

                            color = DetailBrown,

                            fontSize = 12.sp
                        )

                        Spacer(
                            modifier =
                                Modifier.height(3.dp)
                        )

                        Text(
                            text = formatDetailRupiah(
                                hewan.harga
                            ),

                            color = DetailBrown,

                            fontSize = 24.sp,

                            fontWeight =
                                FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// STATUS HEWAN
// ==========================================

@Composable
private fun DetailStatusBadge(
    status: String
) {

    val tersedia = status.equals(
        "tersedia",
        ignoreCase = true
    )

    Surface(
        color = if (tersedia) {

            DetailSage

        } else {

            DetailGold
        },

        shape = RoundedCornerShape(20.dp)
    ) {

        Row(
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 7.dp
            ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            DetailFarmIcon(
                type = if (tersedia) {
                    "check"
                } else {
                    "cart"
                },

                color = if (tersedia) {
                    DetailForest
                } else {
                    DetailBrown
                },

                modifier = Modifier.size(15.dp)
            )

            Spacer(
                modifier = Modifier.width(5.dp)
            )

            Text(
                text = status.replaceFirstChar {

                    it.uppercase()
                },

                color = if (tersedia) {

                    DetailForest

                } else {

                    DetailBrown
                },

                fontSize = 11.sp,

                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ==========================================
// KARTU INFORMASI HEWAN
// ==========================================

@Composable
private fun DetailInformationCard(
    hewan: Hewan
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            containerColor = DetailWhite
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            DetailSectionTitle(
                title = "Informasi Hewan",

                iconType = "clipboard"
            )

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            DetailInfoRow(
                title = "Nama Hewan",

                value = hewan.nama,

                iconType = "tag"
            )

            DetailInfoDivider()

            DetailInfoRow(
                title = "Jenis Hewan",

                value = hewan.jenis,

                iconType = "animal"
            )

            DetailInfoDivider()

            DetailInfoRow(
                title = "Tanggal Lahir",

                value = formatDetailTanggal(
                    hewan.tanggal_lahir
                ),

                iconType = "calendar"
            )

            DetailInfoDivider()

            DetailInfoRow(
                title = "Umur Hewan",

                value = hitungUmurHewan(
                    hewan.tanggal_lahir
                ),

                iconType = "clock"
            )

            DetailInfoDivider()

            DetailInfoRow(
                title = "Status Hewan",

                value = hewan.status.replaceFirstChar {

                    it.uppercase()
                },

                iconType = "check",

                valueColor = if (
                    hewan.status.equals(
                        "tersedia",
                        ignoreCase = true
                    )
                ) {

                    DetailGreen

                } else {

                    DetailBrown
                }
            )
        }
    }
}

// ==========================================
// INFORMASI PENCATATAN
// ==========================================

@Composable
private fun DetailRecordCard(
    hewan: Hewan
) {

    if (
        hewan.createdAt.isNullOrBlank() &&
        hewan.updatedAt.isNullOrBlank()
    ) {

        return
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),

        shape = RoundedCornerShape(22.dp),

        colors = CardDefaults.cardColors(
            containerColor = DetailWhite
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            DetailSectionTitle(
                title = "Informasi Pencatatan",

                iconType = "clock"
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            DetailInfoRow(
                title = "Tanggal Ditambahkan",

                value = formatDetailTanggal(
                    hewan.createdAt
                ),

                iconType = "calendar"
            )

            DetailInfoDivider()

            DetailInfoRow(
                title = "Terakhir Diperbarui",

                value = formatDetailTanggal(
                    hewan.updatedAt
                ),

                iconType = "refresh"
            )
        }
    }
}

// ==========================================
// JUDUL BAGIAN INFORMASI
// ==========================================

@Composable
private fun DetailSectionTitle(
    title: String,
    iconType: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(
                    RoundedCornerShape(12.dp)
                )
                .background(DetailSage),

            contentAlignment =
                Alignment.Center
        ) {

            DetailFarmIcon(
                type = iconType,

                color = DetailForest,

                modifier = Modifier.size(23.dp)
            )
        }

        Spacer(
            modifier = Modifier.width(10.dp)
        )

        Text(
            text = title,

            fontSize = 19.sp,

            fontWeight = FontWeight.Bold,

            color = DetailForest,

            modifier = Modifier.weight(1f)
        )

        DetailLeaves(
            modifier = Modifier.size(29.dp),

            color = DetailGreen
        )
    }
}

// ==========================================
// BARIS INFORMASI HEWAN
// ==========================================

@Composable
private fun DetailInfoRow(
    title: String,
    value: String,
    iconType: String,
    valueColor: Color = DetailDark
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(45.dp)
                .clip(
                    RoundedCornerShape(13.dp)
                )
                .background(
                    DetailGold.copy(
                        alpha = 0.70f
                    )
                ),

            contentAlignment =
                Alignment.Center
        ) {

            DetailFarmIcon(
                type = iconType,

                color = DetailBrown,

                modifier = Modifier.size(23.dp)
            )
        }

        Spacer(
            modifier = Modifier.width(13.dp)
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,

                color = DetailMuted,

                fontSize = 12.sp
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text = value,

                color = valueColor,

                fontWeight = FontWeight.SemiBold,

                fontSize = 16.sp
            )
        }
    }
}

// ==========================================
// GARIS PEMISAH INFORMASI
// ==========================================

@Composable
private fun DetailInfoDivider() {

    HorizontalDivider(
        color = DetailBorder.copy(
            alpha = 0.65f
        ),

        modifier = Modifier.padding(
            vertical = 5.dp
        )
    )
}

// ==========================================
// TOMBOL BANTU SCROLL BERTAHAP
// ==========================================

@Composable
private fun DetailScrollControls(
    canScrollUp: Boolean,
    canScrollDown: Boolean,
    onScrollUp: () -> Unit,
    onScrollDown: () -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        // TOMBOL SCROLL ATAS

        TextButton(
            onClick = onScrollUp,

            enabled = canScrollUp,

            colors =
                ButtonDefaults.textButtonColors(

                    contentColor = DetailForest,

                    disabledContentColor =
                        DetailMuted.copy(
                            alpha = 0.60f
                        )
                )
        ) {

            Text(
                text = "↑ Atas",

                fontSize = 12.sp,

                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "Geser halaman",

            color = DetailMuted,

            fontSize = 10.sp
        )

        // TOMBOL SCROLL BAWAH

        TextButton(
            onClick = onScrollDown,

            enabled = canScrollDown,

            colors =
                ButtonDefaults.textButtonColors(

                    contentColor = DetailBrown,

                    disabledContentColor =
                        DetailMuted.copy(
                            alpha = 0.60f
                        )
                )
        ) {

            Text(
                text = "Bawah ↓",

                fontSize = 12.sp,

                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ==========================================
// DATA HEWAN TIDAK DITEMUKAN
// ==========================================

@Composable
private fun DetailEmptyState(
    hasError: Boolean,
    onRefresh: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(28.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Image(
            painter = painterResource(
                R.drawable.hewan_default
            ),

            contentDescription = null,

            contentScale = ContentScale.Crop,

            modifier = Modifier
                .width(180.dp)
                .height(130.dp)
                .clip(
                    RoundedCornerShape(20.dp)
                )
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(
            text = if (hasError) {

                "Gagal Memuat Data"

            } else {

                "Data Hewan Tidak Ditemukan"
            },

            color = DetailForest,

            fontSize = 19.sp,

            fontWeight = FontWeight.Bold,

            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = if (hasError) {

                "Periksa koneksi dan coba muat ulang data."

            } else {

                "Data hewan mungkin sudah tidak tersedia."
            },

            color = DetailMuted,

            fontSize = 13.sp,

            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Button(
            onClick = onRefresh,

            shape =
                RoundedCornerShape(15.dp),

            colors =
                ButtonDefaults.buttonColors(

                    containerColor =
                        DetailForest
                )
        ) {

            Text(
                text = "Muat Ulang"
            )
        }
    }
}

// ==========================================
// FOOTER PETERNAKAN
// ==========================================

@Composable
private fun DetailFarmFooter() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(135.dp)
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
                .height(55.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DetailCream,

                            DetailCream.copy(
                                alpha = 0.55f
                            ),

                            Color.Transparent
                        )
                    )
                )
        )
    }
}

// ==========================================
// DEKORASI DAUN
// ==========================================

@Composable
private fun DetailLeaves(
    modifier: Modifier = Modifier,
    color: Color,
    mirrored: Boolean = false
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

        val stem = Path().apply {

            moveTo(x(0.06f), h * 0.05f)

            quadraticTo(
                x(0.27f), h * 0.50f,
                x(0.90f), h * 0.88f
            )
        }

        drawPath(
            path = stem,

            color = color,

            style = Stroke(
                2.dp.toPx()
            )
        )

        val leaf1 = Path().apply {

            moveTo(x(0.18f), h * 0.30f)

            quadraticTo(
                x(0.05f), h * 0.03f,
                x(0.52f), h * 0.04f
            )

            quadraticTo(
                x(0.45f), h * 0.31f,
                x(0.18f), h * 0.30f
            )

            close()
        }

        val leaf2 = Path().apply {

            moveTo(x(0.40f), h * 0.52f)

            quadraticTo(
                x(0.14f), h * 0.66f,
                x(0.03f), h * 0.38f
            )

            quadraticTo(
                x(0.24f), h * 0.30f,
                x(0.40f), h * 0.52f
            )

            close()
        }

        val leaf3 = Path().apply {

            moveTo(x(0.45f), h * 0.54f)

            quadraticTo(
                x(0.40f), h * 0.18f,
                x(0.89f), h * 0.18f
            )

            quadraticTo(
                x(0.88f), h * 0.52f,
                x(0.45f), h * 0.54f
            )

            close()
        }

        val leaf4 = Path().apply {

            moveTo(x(0.72f), h * 0.76f)

            quadraticTo(
                x(0.43f), h * 0.98f,
                x(0.18f), h * 0.73f
            )

            quadraticTo(
                x(0.46f), h * 0.57f,
                x(0.72f), h * 0.76f
            )

            close()
        }

        drawPath(
            path = leaf1,
            color = color
        )

        drawPath(
            path = leaf2,
            color = color.copy(alpha = 0.65f)
        )

        drawPath(
            path = leaf3,
            color = color.copy(alpha = 0.80f)
        )

        drawPath(
            path = leaf4,
            color = color.copy(alpha = 0.55f)
        )
    }
}

// ==========================================
// IKON CUSTOM MODERN FARM
// ==========================================

@Composable
private fun DetailFarmIcon(
    type: String,
    color: Color,
    modifier: Modifier = Modifier.size(24.dp)
) {

    Canvas(
        modifier = modifier
    ) {

        val w = size.width
        val h = size.height

        val stroke = 1.8.dp.toPx()

        fun point(
            x: Float,
            y: Float
        ): Offset {

            return Offset(
                w * x,
                h * y
            )
        }

        fun line(
            x1: Float,
            y1: Float,
            x2: Float,
            y2: Float
        ) {

            drawLine(
                color = color,

                start = point(x1, y1),

                end = point(x2, y2),

                strokeWidth = stroke
            )
        }

        when (type) {

            // PANAH KEMBALI

            "back" -> {

                line(
                    0.15f, 0.50f,
                    0.90f, 0.50f
                )

                line(
                    0.15f, 0.50f,
                    0.48f, 0.16f
                )

                line(
                    0.15f, 0.50f,
                    0.48f, 0.84f
                )
            }

            // IKON EDIT

            "edit" -> {

                val path = Path().apply {

                    moveTo(w * 0.10f, h * 0.90f)

                    lineTo(w * 0.17f, h * 0.60f)

                    lineTo(w * 0.72f, h * 0.05f)

                    lineTo(w * 0.95f, h * 0.28f)

                    lineTo(w * 0.40f, h * 0.83f)

                    close()
                }

                drawPath(
                    path = path,

                    color = color,

                    style = Stroke(stroke)
                )

                line(
                    0.59f, 0.18f,
                    0.82f, 0.41f
                )
            }

            // IKON HAPUS

            "delete" -> {

                line(
                    0.10f, 0.20f,
                    0.90f, 0.20f
                )

                line(
                    0.35f, 0.20f,
                    0.35f, 0.05f
                )

                line(
                    0.35f, 0.05f,
                    0.65f, 0.05f
                )

                line(
                    0.65f, 0.05f,
                    0.65f, 0.20f
                )

                val path = Path().apply {

                    moveTo(w * 0.20f, h * 0.20f)

                    lineTo(w * 0.28f, h * 0.92f)

                    lineTo(w * 0.72f, h * 0.92f)

                    lineTo(w * 0.80f, h * 0.20f)
                }

                drawPath(
                    path = path,

                    color = color,

                    style = Stroke(stroke)
                )

                line(
                    0.40f, 0.35f,
                    0.40f, 0.76f
                )

                line(
                    0.60f, 0.35f,
                    0.60f, 0.76f
                )
            }

            // IKON KALENDER

            "calendar" -> {

                drawRoundRect(
                    color = color,

                    topLeft = point(
                        0.08f,
                        0.20f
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

                line(
                    0.08f, 0.43f,
                    0.92f, 0.43f
                )

                line(
                    0.28f, 0.04f,
                    0.28f, 0.31f
                )

                line(
                    0.72f, 0.04f,
                    0.72f, 0.31f
                )
            }

            // IKON JAM

            "clock" -> {

                drawCircle(
                    color = color,

                    radius = w * 0.43f,

                    center = point(
                        0.50f,
                        0.50f
                    ),

                    style = Stroke(stroke)
                )

                line(
                    0.50f, 0.20f,
                    0.50f, 0.50f
                )

                line(
                    0.50f, 0.50f,
                    0.72f, 0.65f
                )
            }

            // IKON CEKLIS

            "check" -> {

                drawCircle(
                    color = color,

                    radius = w * 0.43f,

                    center = point(
                        0.50f,
                        0.50f
                    ),

                    style = Stroke(stroke)
                )

                line(
                    0.25f, 0.50f,
                    0.43f, 0.68f
                )

                line(
                    0.43f, 0.68f,
                    0.77f, 0.33f
                )
            }

            // IKON TAG

            "tag" -> {

                val path = Path().apply {

                    moveTo(w * 0.08f, h * 0.48f)

                    lineTo(w * 0.50f, h * 0.06f)

                    lineTo(w * 0.92f, h * 0.06f)

                    lineTo(w * 0.92f, h * 0.48f)

                    lineTo(w * 0.50f, h * 0.90f)

                    close()
                }

                drawPath(
                    path = path,

                    color = color,

                    style = Stroke(stroke)
                )

                drawCircle(
                    color = color,

                    radius = w * 0.07f,

                    center = point(
                        0.72f,
                        0.26f
                    )
                )
            }

            // IKON CLIPBOARD

            "clipboard" -> {

                drawRoundRect(
                    color = color,

                    topLeft = point(
                        0.17f,
                        0.15f
                    ),

                    size = Size(
                        w * 0.66f,
                        h * 0.77f
                    ),

                    cornerRadius = CornerRadius(
                        3.dp.toPx()
                    ),

                    style = Stroke(stroke)
                )

                drawRoundRect(
                    color = color,

                    topLeft = point(
                        0.34f,
                        0.03f
                    ),

                    size = Size(
                        w * 0.32f,
                        h * 0.22f
                    ),

                    cornerRadius = CornerRadius(
                        2.dp.toPx()
                    ),

                    style = Stroke(stroke)
                )

                listOf(
                    0.42f,
                    0.60f,
                    0.77f
                ).forEach { y ->

                    line(
                        0.32f, y,
                        0.68f, y
                    )
                }
            }

            // IKON REFRESH

            "refresh" -> {

                drawArc(
                    color = color,

                    startAngle = 30f,

                    sweepAngle = 290f,

                    useCenter = false,

                    topLeft = point(
                        0.12f,
                        0.12f
                    ),

                    size = Size(
                        w * 0.76f,
                        h * 0.76f
                    ),

                    style = Stroke(stroke)
                )

                line(
                    0.63f, 0.08f,
                    0.91f, 0.08f
                )

                line(
                    0.91f, 0.08f,
                    0.91f, 0.35f
                )
            }

            // IKON KERANJANG

            "cart" -> {

                val path = Path().apply {

                    moveTo(w * 0.04f, h * 0.10f)

                    lineTo(w * 0.18f, h * 0.10f)

                    lineTo(w * 0.32f, h * 0.68f)

                    lineTo(w * 0.82f, h * 0.68f)

                    lineTo(w * 0.94f, h * 0.27f)

                    lineTo(w * 0.23f, h * 0.27f)
                }

                drawPath(
                    path = path,

                    color = color,

                    style = Stroke(stroke)
                )

                drawCircle(
                    color = color,

                    radius = w * 0.065f,

                    center = point(
                        0.39f,
                        0.87f
                    )
                )

                drawCircle(
                    color = color,

                    radius = w * 0.065f,

                    center = point(
                        0.77f,
                        0.87f
                    )
                )
            }

            // IKON HEWAN

            "animal" -> {

                val head = Path().apply {

                    moveTo(w * 0.27f, h * 0.27f)

                    quadraticTo(
                        w * 0.50f, h * 0.10f,
                        w * 0.73f, h * 0.27f
                    )

                    lineTo(w * 0.73f, h * 0.65f)

                    quadraticTo(
                        w * 0.68f, h * 0.94f,
                        w * 0.50f, h * 0.94f
                    )

                    quadraticTo(
                        w * 0.32f, h * 0.94f,
                        w * 0.27f, h * 0.65f
                    )

                    close()
                }

                drawPath(
                    path = head,

                    color = color,

                    style = Stroke(stroke)
                )

                val horns = Path().apply {

                    moveTo(w * 0.27f, h * 0.28f)

                    quadraticTo(
                        w * 0.01f, h * 0.25f,
                        w * 0.13f, h * 0.02f
                    )

                    moveTo(w * 0.73f, h * 0.28f)

                    quadraticTo(
                        w * 0.99f, h * 0.25f,
                        w * 0.87f, h * 0.02f
                    )
                }

                drawPath(
                    path = horns,

                    color = color,

                    style = Stroke(stroke)
                )

                drawCircle(
                    color = color,

                    radius = w * 0.035f,

                    center = point(
                        0.40f,
                        0.48f
                    )
                )

                drawCircle(
                    color = color,

                    radius = w * 0.035f,

                    center = point(
                        0.60f,
                        0.48f
                    )
                )

                line(
                    0.38f, 0.74f,
                    0.62f, 0.74f
                )
            }
        }
    }
}

// ==========================================
// FORMAT HARGA RUPIAH
// ==========================================

private fun formatDetailRupiah(
    harga: Number
): String {

    val formatter =
        NumberFormat.getNumberInstance(
            Locale.forLanguageTag("id-ID")
        )

    return "Rp ${formatter.format(harga)}"
}

// ==========================================
// FORMAT TANGGAL INDONESIA
// ==========================================

private fun formatDetailTanggal(
    tanggal: String?
): String {

    if (tanggal.isNullOrBlank()) {

        return "Belum diisi"
    }

    return try {

        val input = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {

            isLenient = false
        }

        val output = SimpleDateFormat(
            "dd MMMM yyyy",

            Locale.forLanguageTag("id-ID")
        )

        val hasil = input.parse(
            tanggal.take(10)
        )

        if (hasil != null) {

            output.format(hasil)

        } else {

            tanggal
        }

    } catch (_: Exception) {

        tanggal
    }
}

// ==========================================
// HITUNG UMUR HEWAN OTOMATIS
// ==========================================

private fun hitungUmurHewan(
    tanggalLahir: String?
): String {

    if (tanggalLahir.isNullOrBlank()) {

        return "Belum diketahui"
    }

    return try {

        val formatter = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {

            isLenient = false
        }

        val tanggal = formatter.parse(
            tanggalLahir.take(10)
        ) ?: return "Belum diketahui"

        val lahir = Calendar.getInstance()

        lahir.time = tanggal

        val sekarang = Calendar.getInstance()

        if (lahir.after(sekarang)) {

            return "Tanggal tidak valid"
        }

        var tahun =
            sekarang.get(Calendar.YEAR) -
                    lahir.get(Calendar.YEAR)

        var bulan =
            sekarang.get(Calendar.MONTH) -
                    lahir.get(Calendar.MONTH)

        if (
            sekarang.get(Calendar.DAY_OF_MONTH) <
            lahir.get(Calendar.DAY_OF_MONTH)
        ) {

            bulan--
        }

        if (bulan < 0) {

            tahun--

            bulan += 12
        }

        when {

            tahun > 0 && bulan > 0 -> {

                "$tahun tahun $bulan bulan"
            }

            tahun > 0 -> {

                "$tahun tahun"
            }

            bulan > 0 -> {

                "$bulan bulan"
            }

            else -> {

                "Kurang dari 1 bulan"
            }
        }

    } catch (_: Exception) {

        "Belum diketahui"
    }
}