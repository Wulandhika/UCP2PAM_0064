package com.example.ternakku.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.R
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.utils.getHewanImage
import com.example.ternakku.viewmodel.HewanViewModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

// ==========================================
// WARNA MODERN FARM
// ==========================================

private val DataCream = Color(0xFFFAF3E4)
private val DataWhite = Color(0xFFFFFCF5)
private val DataForest = Color(0xFF244B25)
private val DataDark = Color(0xFF16391F)
private val DataGreen = Color(0xFF54792E)
private val DataLeaf = Color(0xFF96B63F)
private val DataSage = Color(0xFFDFE9A6)
private val DataBrown = Color(0xFF925527)
private val DataGold = Color(0xFFF3DEB7)
private val DataMuted = Color(0xFF746D60)
private val DataBorder = Color(0xFFD9D0BC)
private val DataRed = Color(0xFFB42318)
private val DataPink = Color(0xFFFADBD4)

// ==========================================
// HALAMAN DATA HEWAN
// ==========================================

@Composable
fun DataHewanScreen(
    username: String,
    hewanViewModel: HewanViewModel,
    onBeranda: () -> Unit,
    onTambahHewan: () -> Unit,
    onLogout: () -> Unit,
    onEditHewan: ((Int) -> Unit)? = null,
    onDetailHewan: ((Int) -> Unit)? = null,
    onProfileClick: (() -> Unit)? = null
) {

    val uiState by hewanViewModel.uiState
        .collectAsStateWithLifecycle()

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    var filterJenis by rememberSaveable {
        mutableStateOf("Semua Jenis")
    }

    var urutan by rememberSaveable {
        mutableStateOf("Terbaru")
    }

    var showMenu by remember {
        mutableStateOf(false)
    }

    var showProfile by remember {
        mutableStateOf(false)
    }

    var showLogout by remember {
        mutableStateOf(false)
    }

    var detailHewan by remember {
        mutableStateOf<Hewan?>(null)
    }

    var hapusHewan by remember {
        mutableStateOf<Hewan?>(null)
    }

    val daftarJenis = listOf(
        "Semua Jenis",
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

    val jenisUtama = daftarJenis.filter {
        it != "Semua Jenis" &&
                it != "Lainnya"
    }

    // ======================================
    // FILTER JENIS HEWAN
    // ======================================

    val hasilFilter = uiState.filteredHewan.filter { hewan ->

        when (filterJenis) {

            "Semua Jenis" -> true

            "Lainnya" -> {
                jenisUtama.none {
                    hewan.jenis.contains(
                        it,
                        ignoreCase = true
                    )
                } && !hewan.jenis.contains(
                    "itik",
                    ignoreCase = true
                )
            }

            "Bebek" -> {
                hewan.jenis.contains(
                    "bebek",
                    ignoreCase = true
                ) || hewan.jenis.contains(
                    "itik",
                    ignoreCase = true
                )
            }

            else -> {
                hewan.jenis.contains(
                    filterJenis,
                    ignoreCase = true
                )
            }
        }
    }

    // ======================================
    // SORTING DATA
    // ======================================

    val daftarHewan = when (urutan) {

        "Terlama" ->
            hasilFilter.sortedBy { it.id }

        "Harga Terendah" ->
            hasilFilter.sortedBy { it.harga }

        "Harga Tertinggi" ->
            hasilFilter.sortedByDescending { it.harga }

        "Nama A-Z" ->
            hasilFilter.sortedBy {
                it.nama.lowercase()
            }

        else ->
            hasilFilter.sortedByDescending { it.id }
    }

    // ======================================
    // FUNGSI SCROLL KE ATAS
    // ======================================

    fun scrollKeAtas() {

        focusManager.clearFocus()

        scope.launch {

            if (listState.layoutInfo.totalItemsCount > 0) {

                listState.animateScrollToItem(0)
            }
        }
    }

    // ======================================
    // FUNGSI SCROLL KE BAWAH
    // ======================================

    fun scrollKeBawah() {

        focusManager.clearFocus()

        scope.launch {

            val lastIndex =
                listState.layoutInfo.totalItemsCount - 1

            if (lastIndex >= 0) {

                listState.animateScrollToItem(lastIndex)
            }
        }
    }

    // ======================================
    // FUNGSI NAVIGASI
    // ======================================

    fun bukaProfil() {

        focusManager.clearFocus()

        if (onProfileClick != null) {

            onProfileClick()

        } else {

            showProfile = true
        }
    }

    fun bukaBeranda() {

        focusManager.clearFocus()
        onBeranda()
    }

    fun bukaTambah() {

        focusManager.clearFocus()
        onTambahHewan()
    }

    fun resetFilter() {

        focusManager.clearFocus()

        filterJenis = "Semua Jenis"
        urutan = "Terbaru"

        hewanViewModel.searchHewan("")
        hewanViewModel.filterByStatus("semua")
    }

    // ======================================
    // MEMUAT DATA DARI API
    // ======================================

    LaunchedEffect(Unit) {

        hewanViewModel.searchHewan("")
        hewanViewModel.filterByStatus("semua")
        hewanViewModel.getAllHewan()
    }

    LaunchedEffect(uiState.message) {

        if (uiState.message.isNotBlank()) {

            snackbarHostState.showSnackbar(
                uiState.message
            )

            hewanViewModel.resetMessage()
        }
    }

    // ======================================
    // SCAFFOLD UTAMA
    // ======================================

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),

        containerColor = DataCream,

        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },

        // ==================================
        // BAGIAN BAWAH TETAP
        // ==================================

        bottomBar = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DataCream)
            ) {

                // TOMBOL BANTU SCROLL

                DataScrollControls(
                    canScrollUp =
                        listState.canScrollBackward,

                    canScrollDown =
                        listState.canScrollForward,

                    onScrollUp = {
                        scrollKeAtas()
                    },

                    onScrollDown = {
                        scrollKeBawah()
                    }
                )

                // BOTTOM NAVIGATION

                DataBottomNavigation(
                    onBeranda = {
                        bukaBeranda()
                    },

                    onTambah = {
                        bukaTambah()
                    },

                    onProfil = {
                        bukaProfil()
                    },

                    onDataHewan = {
                        scrollKeAtas()
                    }
                )
            }
        }

    ) { innerPadding ->

        // ==================================
        // AREA SCROLL DATA HEWAN
        // ==================================

        LazyColumn(
            state = listState,

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),

            userScrollEnabled = true,

            contentPadding = PaddingValues(
                bottom = 16.dp
            )
        ) {

            // ==================================
            // HEADER
            // ==================================

            item {

                DataFarmHeader(
                    onMenu = {

                        focusManager.clearFocus()
                        showMenu = true
                    },

                    onProfile = {
                        bukaProfil()
                    }
                )
            }

            // ==================================
            // PENCARIAN
            // ==================================

            item {

                OutlinedTextField(
                    value = uiState.searchQuery,

                    onValueChange = {

                        hewanViewModel.searchHewan(it)
                    },

                    placeholder = {

                        Text(
                            text = "Cari nama atau jenis hewan...",
                            color = DataMuted,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    },

                    leadingIcon = {

                        DataFarmIcon(
                            type = "search",
                            color = DataForest
                        )
                    },

                    trailingIcon = {

                        if (
                            uiState.searchQuery.isNotBlank()
                        ) {

                            IconButton(
                                onClick = {

                                    hewanViewModel.searchHewan("")

                                    focusManager.clearFocus()
                                }
                            ) {

                                Text(
                                    text = "×",
                                    fontSize = 25.sp,
                                    color = DataBrown
                                )
                            }
                        }
                    },

                    singleLine = true,

                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),

                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                        }
                    ),

                    shape = RoundedCornerShape(24.dp),

                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DataForest,
                        unfocusedBorderColor = DataBorder,
                        focusedContainerColor = DataWhite,
                        unfocusedContainerColor = DataWhite,
                        focusedTextColor = DataDark,
                        unfocusedTextColor = DataDark,
                        cursorColor = DataForest
                    ),

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 14.dp,
                            vertical = 12.dp
                        )
                )
            }

            // ==================================
            // FILTER JENIS DAN STATUS
            // ==================================

            item {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),

                    horizontalArrangement =
                        Arrangement.spacedBy(7.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(DataGold),

                        contentAlignment = Alignment.Center
                    ) {

                        DataFarmIcon(
                            type = "filter",
                            color = DataForest
                        )
                    }

                    // FILTER JENIS

                    DataDropdown(
                        selected = filterJenis,

                        options = daftarJenis,

                        onSelected = {

                            focusManager.clearFocus()

                            filterJenis = it
                        },

                        modifier = Modifier.weight(1f)
                    )

                    // FILTER STATUS

                    DataDropdown(
                        selected = when (
                            uiState.filterStatus
                        ) {

                            "tersedia" -> "Tersedia"

                            "terjual" -> "Terjual"

                            else -> "Semua Status"
                        },

                        options = listOf(
                            "Semua Status",
                            "Tersedia",
                            "Terjual"
                        ),

                        onSelected = {

                            focusManager.clearFocus()

                            val status = when (it) {

                                "Tersedia" -> "tersedia"

                                "Terjual" -> "terjual"

                                else -> "semua"
                            }

                            hewanViewModel.filterByStatus(
                                status
                            )
                        },

                        modifier = Modifier.weight(1f)
                    )

                    // TOMBOL REFRESH

                    Surface(
                        modifier = Modifier.size(42.dp),

                        shape = RoundedCornerShape(13.dp),

                        color = DataForest
                    ) {

                        IconButton(
                            enabled = !uiState.isLoading,

                            onClick = {

                                resetFilter()

                                hewanViewModel.getAllHewan()
                            }
                        ) {

                            DataFarmIcon(
                                type = "refresh",
                                color = DataWhite
                            )
                        }
                    }
                }
            }

            // ==================================
            // TOTAL DATA DAN SORTING
            // ==================================

            item {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 15.dp,
                            vertical = 15.dp
                        ),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    DataLeaves(
                        modifier = Modifier.size(24.dp),
                        color = DataGreen
                    )

                    Spacer(
                        modifier = Modifier.width(7.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Total Data Hewan",
                            color = DataForest,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "${daftarHewan.size} ekor ditemukan",
                            color = DataBrown,
                            fontSize = 12.sp
                        )
                    }

                    DataDropdown(
                        selected = urutan,

                        options = listOf(
                            "Terbaru",
                            "Terlama",
                            "Harga Terendah",
                            "Harga Tertinggi",
                            "Nama A-Z"
                        ),

                        onSelected = {

                            focusManager.clearFocus()

                            urutan = it
                        },

                        modifier = Modifier.width(132.dp),

                        backgroundColor = DataGold
                    )
                }
            }

            // ==================================
            // LOADING
            // ==================================

            if (uiState.isLoading) {

                item {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),

                        contentAlignment =
                            Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = DataForest
                        )
                    }
                }
            }

            // ==================================
            // PESAN ERROR
            // ==================================

            if (uiState.error.isNotBlank()) {

                item {

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),

                        shape = RoundedCornerShape(18.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = DataPink
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {

                            Text(
                                text = uiState.error,
                                color = DataRed,
                                fontSize = 13.sp
                            )

                            TextButton(
                                enabled = !uiState.isLoading,

                                onClick = {

                                    focusManager.clearFocus()

                                    hewanViewModel.getAllHewan()
                                }
                            ) {

                                Text(
                                    text = "Coba Lagi",
                                    color = DataForest
                                )
                            }
                        }
                    }
                }
            }

            // ==================================
            // DAFTAR DATA HEWAN
            // ==================================

            items(
                items = daftarHewan,
                key = { it.id }

            ) { hewan ->

                DataHewanCard(
                    hewan = hewan,

                    enabled = !uiState.isLoading,

                    onDetail = {

                        focusManager.clearFocus()

                        if (onDetailHewan != null) {

                            onDetailHewan(hewan.id)

                        } else {

                            detailHewan = hewan
                        }
                    },

                    onEdit = onEditHewan?.let { edit ->

                        {

                            focusManager.clearFocus()

                            edit(hewan.id)
                        }
                    },

                    onDelete = {

                        focusManager.clearFocus()

                        hapusHewan = hewan
                    }
                )
            }

            // ==================================
            // DATA KOSONG
            // ==================================

            if (
                !uiState.isLoading &&
                uiState.error.isBlank() &&
                daftarHewan.isEmpty()
            ) {

                item {

                    DataEmptyState(
                        sedangMencari =
                            uiState.searchQuery.isNotBlank() ||
                                    uiState.filterStatus != "semua" ||
                                    filterJenis != "Semua Jenis",

                        onTambah = {
                            bukaTambah()
                        },

                        onReset = {
                            resetFilter()
                        }
                    )
                }
            }

            // ==================================
            // FOOTER
            // ==================================

            item {

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                if (
                    daftarHewan.isNotEmpty() &&
                    !uiState.isLoading &&
                    uiState.error.isBlank()
                ) {

                    Text(
                        text = "Semua data telah ditampilkan",
                        color = DataMuted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    )
                }

                DataFarmFooter()

                Spacer(
                    modifier = Modifier.height(8.dp)
                )
            }
        }
    }

    // ==========================================
    // DIALOG MENU
    // ==========================================

    if (showMenu) {

        AlertDialog(
            onDismissRequest = {
                showMenu = false
            },

            containerColor = DataCream,

            title = {

                Text(
                    text = "Menu TernakKU",
                    color = DataForest,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column {

                    TextButton(
                        onClick = {

                            showMenu = false

                            bukaBeranda()
                        }
                    ) {

                        Text(
                            text = "Beranda",
                            color = DataForest
                        )
                    }

                    TextButton(
                        onClick = {

                            showMenu = false

                            bukaTambah()
                        }
                    ) {

                        Text(
                            text = "Tambah Hewan",
                            color = DataForest
                        )
                    }

                    TextButton(
                        onClick = {

                            showMenu = false

                            bukaProfil()
                        }
                    ) {

                        Text(
                            text = "Profil Saya",
                            color = DataForest
                        )
                    }

                    TextButton(
                        onClick = {

                            showMenu = false

                            showLogout = true
                        }
                    ) {

                        Text(
                            text = "Keluar Akun",
                            color = DataRed
                        )
                    }
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showMenu = false
                    }
                ) {

                    Text(
                        text = "Tutup",
                        color = DataBrown
                    )
                }
            }
        )
    }

    // ==========================================
    // DIALOG PROFIL SEMENTARA
    // ==========================================

    if (showProfile) {

        AlertDialog(
            onDismissRequest = {
                showProfile = false
            },

            containerColor = DataCream,

            title = {

                Text(
                    text = "Profil Saya",
                    color = DataForest,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Image(
                        painter = painterResource(
                            R.drawable.avatar_default
                        ),

                        contentDescription = "Foto profil",

                        contentScale = ContentScale.Crop,

                        modifier = Modifier
                            .size(85.dp)
                            .clip(CircleShape)
                            .border(
                                3.dp,
                                DataGreen,
                                CircleShape
                            )
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = username,
                        fontSize = 20.sp,
                        color = DataForest,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Pengguna TernakKU",
                        color = DataMuted,
                        fontSize = 12.sp
                    )
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        showProfile = false

                        showLogout = true
                    }
                ) {

                    Text(
                        text = "Keluar Akun",
                        color = DataRed
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showProfile = false
                    }
                ) {

                    Text(
                        text = "Tutup",
                        color = DataForest
                    )
                }
            }
        )
    }

    // ==========================================
    // DIALOG DETAIL HEWAN
    // ==========================================

    detailHewan?.let { hewan ->

        AlertDialog(
            onDismissRequest = {
                detailHewan = null
            },

            containerColor = DataCream,

            title = {

                Text(
                    text = hewan.nama,
                    color = DataForest,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column {

                    Image(
                        painter = painterResource(
                            getHewanImage(hewan.jenis)
                        ),

                        contentDescription =
                            "Ilustrasi ${hewan.jenis}",

                        contentScale = ContentScale.Crop,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(165.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        text = "ID Hewan: ${hewan.id}",
                        color = DataMuted,
                        fontSize = 12.sp
                    )

                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )

                    Text(
                        text = "Jenis: ${hewan.jenis}",
                        color = DataDark
                    )

                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )

                    Text(
                        text = "Lahir: ${
                            formatDataTanggal(
                                hewan.tanggal_lahir
                            )
                        }",

                        color = DataDark
                    )

                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )

                    Text(
                        text = formatDataRupiah(
                            hewan.harga
                        ),

                        fontSize = 21.sp,
                        color = DataBrown,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )

                    DataStatusBadge(
                        status = hewan.status
                    )
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        detailHewan = null
                    }
                ) {

                    Text(
                        text = "Tutup",
                        color = DataForest
                    )
                }
            }
        )
    }

    // ==========================================
    // KONFIRMASI HAPUS HEWAN
    // ==========================================

    hapusHewan?.let { hewan ->

        AlertDialog(
            onDismissRequest = {
                hapusHewan = null
            },

            containerColor = DataCream,

            title = {

                Text(
                    text = "Hapus Data Hewan?",
                    color = DataRed,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(
                    text = "Apakah kamu yakin ingin menghapus ${hewan.nama}? Data yang dihapus tidak dapat dikembalikan.",

                    color = DataMuted
                )
            },

            confirmButton = {

                Button(
                    enabled = !uiState.isLoading,

                    onClick = {

                        hewanViewModel.deleteHewan(
                            hewan.id
                        )

                        hapusHewan = null
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = DataRed
                    )
                ) {

                    Text("Ya, Hapus")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        hapusHewan = null
                    }
                ) {

                    Text(
                        text = "Batal",
                        color = DataForest
                    )
                }
            }
        )
    }

    // ==========================================
    // KONFIRMASI LOGOUT
    // ==========================================

    if (showLogout) {

        AlertDialog(
            onDismissRequest = {
                showLogout = false
            },

            containerColor = DataCream,

            title = {

                Text(
                    text = "Keluar Akun?",
                    color = DataForest,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(
                    text = "Apakah kamu yakin ingin keluar dari akun TernakKU?",

                    color = DataMuted
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        showLogout = false

                        focusManager.clearFocus()

                        onLogout()
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = DataBrown
                    )
                ) {

                    Text("Keluar")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showLogout = false
                    }
                ) {

                    Text(
                        text = "Batal",
                        color = DataForest
                    )
                }
            }
        )
    }
}

// ==========================================
// TOMBOL BANTU SCROLL
// ==========================================

@Composable
private fun DataScrollControls(
    canScrollUp: Boolean,
    canScrollDown: Boolean,
    onScrollUp: () -> Unit,
    onScrollDown: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DataCream)
            .padding(
                horizontal = 14.dp,
                vertical = 4.dp
            ),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        // TOMBOL ATAS

        Surface(
            color = if (canScrollUp) {

                DataSage

            } else {

                DataCream
            },

            shape = RoundedCornerShape(18.dp),

            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .clickable(
                    enabled = canScrollUp,
                    onClick = onScrollUp
                )
        ) {

            Row(
                modifier = Modifier.padding(
                    horizontal = 13.dp,
                    vertical = 8.dp
                ),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "↑",
                    color = DataForest,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                Spacer(
                    modifier = Modifier.width(5.dp)
                )

                Text(
                    text = "Atas",

                    color = if (canScrollUp) {
                        DataForest
                    } else {
                        DataMuted
                    },

                    fontSize = 11.sp
                )
            }
        }

        Text(
            text = "Geser halaman",
            color = DataMuted,
            fontSize = 10.sp
        )

        // TOMBOL BAWAH

        Surface(
            color = if (canScrollDown) {

                DataSage

            } else {

                DataCream
            },

            shape = RoundedCornerShape(18.dp),

            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .clickable(
                    enabled = canScrollDown,
                    onClick = onScrollDown
                )
        ) {

            Row(
                modifier = Modifier.padding(
                    horizontal = 13.dp,
                    vertical = 8.dp
                ),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Bawah",

                    color = if (canScrollDown) {
                        DataForest
                    } else {
                        DataMuted
                    },

                    fontSize = 11.sp
                )

                Spacer(
                    modifier = Modifier.width(5.dp)
                )

                Text(
                    text = "↓",
                    color = DataForest,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            }
        }
    }
}

// ==========================================
// HEADER DATA HEWAN
// ==========================================

@Composable
private fun DataFarmHeader(
    onMenu: () -> Unit,
    onProfile: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DataCream)
    ) {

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
                    .height(100.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                DataCream,
                                DataCream.copy(alpha = 0.85f),
                                Color.Transparent
                            )
                        )
                    )
            )

            DataLeaves(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(80.dp),

                color = DataForest
            )

            DataLeaves(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(80.dp),

                color = DataGreen,

                mirrored = true
            )

            // LOGO

            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .width(175.dp)
                    .height(110.dp),

                shape = RoundedCornerShape(
                    bottomStart = 45.dp,
                    bottomEnd = 45.dp
                ),

                color = DataCream
            ) {

                Image(
                    painter = painterResource(
                        R.drawable.ternak_logo
                    ),

                    contentDescription = "Logo TernakKU",

                    contentScale = ContentScale.Fit,

                    modifier = Modifier.padding(7.dp)
                )
            }

            // TOMBOL MENU

            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .size(44.dp),

                color = DataWhite,

                shape = CircleShape,

                shadowElevation = 3.dp
            ) {

                IconButton(
                    onClick = onMenu
                ) {

                    DataFarmIcon(
                        type = "menu",
                        color = DataBrown
                    )
                }
            }

            // TOMBOL PROFIL

            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(44.dp),

                color = DataWhite,

                shape = CircleShape,

                shadowElevation = 3.dp
            ) {

                IconButton(
                    onClick = onProfile
                ) {

                    DataFarmIcon(
                        type = "profile",
                        color = DataBrown
                    )
                }
            }
        }

        // BANNER JUDUL

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(
                    RoundedCornerShape(
                        bottomStart = 25.dp,
                        bottomEnd = 25.dp
                    )
                )
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            DataGreen,
                            DataForest
                        )
                    )
                )
        ) {

            DataLeaves(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(95.dp),

                color = DataLeaf.copy(alpha = 0.55f),

                mirrored = true
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 18.dp
                    ),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(53.dp)
                        .clip(CircleShape)
                        .border(
                            1.5.dp,
                            DataGold,
                            CircleShape
                        ),

                    contentAlignment =
                        Alignment.Center
                ) {

                    DataFarmIcon(
                        type = "animal",
                        color = DataGold,
                        modifier = Modifier.size(33.dp)
                    )
                }

                Spacer(
                    modifier = Modifier.width(13.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Data Hewan",
                        color = DataWhite,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(
                        text = "Kelola seluruh data hewan ternak Anda",

                        color = DataCream,

                        fontSize = 12.sp,

                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

// ==========================================
// DROPDOWN FILTER DAN SORTING
// ==========================================

@Composable
private fun DataDropdown(
    selected: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = DataWhite
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = modifier
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(43.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(backgroundColor)
                .border(
                    1.dp,
                    DataBorder,
                    RoundedCornerShape(22.dp)
                )
                .clickable {
                    expanded = true
                }
                .padding(horizontal = 10.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = selected,
                color = DataDark,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,

                maxLines = 1,

                overflow = TextOverflow.Ellipsis,

                modifier = Modifier.weight(1f)
            )

            Text(
                text = "▾",
                fontSize = 18.sp,
                color = DataBrown
            )
        }

        DropdownMenu(
            expanded = expanded,

            onDismissRequest = {
                expanded = false
            },

            modifier = Modifier
                .background(DataWhite)
                .heightIn(max = 320.dp)
        ) {

            options.forEach { pilihan ->

                DropdownMenuItem(
                    text = {

                        Text(
                            text = pilihan,

                            color = if (selected == pilihan) {

                                DataForest

                            } else {

                                DataMuted
                            },

                            fontWeight = if (
                                selected == pilihan
                            ) {

                                FontWeight.Bold

                            } else {

                                FontWeight.Normal
                            }
                        )
                    },

                    onClick = {

                        onSelected(pilihan)

                        expanded = false
                    }
                )
            }
        }
    }
}

// ==========================================
// KARTU DATA HEWAN
// ==========================================

@Composable
private fun DataHewanCard(
    hewan: Hewan,
    enabled: Boolean,
    onDetail: () -> Unit,
    onEdit: (() -> Unit)?,
    onDelete: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 14.dp,
                vertical = 6.dp
            ),

        shape = RoundedCornerShape(22.dp),

        colors = CardDefaults.cardColors(
            containerColor = DataWhite
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {

            DataLeaves(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(55.dp),

                color = DataLeaf.copy(alpha = 0.25f),

                mirrored = true
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(11.dp),

                verticalAlignment = Alignment.Top
            ) {

                // GAMBAR HEWAN

                Image(
                    painter = painterResource(
                        getHewanImage(hewan.jenis)
                    ),

                    contentDescription =
                        "Ilustrasi ${hewan.jenis}",

                    contentScale = ContentScale.Crop,

                    modifier = Modifier
                        .width(110.dp)
                        .height(125.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .clickable(
                            enabled = enabled
                        ) {
                            onDetail()
                        }
                )

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                // INFORMASI HEWAN

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = hewan.nama,
                        color = DataDark,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,

                        maxLines = 2,

                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(
                        modifier = Modifier.height(5.dp)
                    )

                    DataStatusBadge(
                        status = hewan.status
                    )

                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        DataFarmIcon(
                            type = "animal",
                            color = DataBrown,
                            modifier = Modifier.size(16.dp)
                        )

                        Spacer(
                            modifier = Modifier.width(6.dp)
                        )

                        Text(
                            text = hewan.jenis,
                            fontSize = 12.sp,
                            color = DataDark
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(5.dp)
                    )

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        DataFarmIcon(
                            type = "calendar",
                            color = DataBrown,
                            modifier = Modifier.size(16.dp)
                        )

                        Spacer(
                            modifier = Modifier.width(6.dp)
                        )

                        Text(
                            text = "Lahir: ${
                                formatDataTanggal(
                                    hewan.tanggal_lahir
                                )
                            }",

                            color = DataMuted,

                            fontSize = 11.sp
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )

                    Surface(
                        color = DataGold,

                        shape = RoundedCornerShape(10.dp)
                    ) {

                        Text(
                            text = formatDataRupiah(
                                hewan.harga
                            ),

                            color = DataBrown,

                            fontWeight = FontWeight.Bold,

                            fontSize = 15.sp,

                            modifier = Modifier.padding(
                                horizontal = 9.dp,
                                vertical = 5.dp
                            )
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            color = DataBorder,

            modifier = Modifier.padding(
                horizontal = 11.dp
            )
        )

        // TOMBOL AKSI

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),

            horizontalArrangement =
                Arrangement.spacedBy(7.dp)
        ) {

            DataActionButton(
                label = "Detail",

                iconType = "eye",

                background = DataSage,

                textColor = DataForest,

                enabled = enabled,

                onClick = onDetail,

                modifier = Modifier.weight(1f)
            )

            DataActionButton(
                label = "Edit",

                iconType = "edit",

                background = DataGold,

                textColor = DataBrown,

                enabled = enabled && onEdit != null,

                onClick = {
                    onEdit?.invoke()
                },

                modifier = Modifier.weight(1f)
            )

            DataActionButton(
                label = "Hapus",

                iconType = "delete",

                background = DataPink,

                textColor = DataRed,

                enabled = enabled,

                onClick = onDelete,

                modifier = Modifier.weight(1f)
            )
        }
    }
}

// ==========================================
// STATUS HEWAN
// ==========================================

@Composable
private fun DataStatusBadge(
    status: String
) {

    val tersedia = status.equals(
        "tersedia",
        ignoreCase = true
    )

    Surface(
        color = if (tersedia) {

            DataSage

        } else {

            DataGold
        },

        shape = RoundedCornerShape(20.dp)
    ) {

        Row(
            modifier = Modifier.padding(
                horizontal = 9.dp,
                vertical = 4.dp
            ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = if (tersedia) {
                    "✓"
                } else {
                    "◇"
                },

                color = if (tersedia) {
                    DataForest
                } else {
                    DataBrown
                },

                fontSize = 12.sp,

                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.width(4.dp)
            )

            Text(
                text = status.replaceFirstChar {
                    it.uppercase()
                },

                color = if (tersedia) {
                    DataForest
                } else {
                    DataBrown
                },

                fontSize = 11.sp,

                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ==========================================
// TOMBOL DETAIL, EDIT, HAPUS
// ==========================================

@Composable
private fun DataActionButton(
    label: String,
    iconType: String,
    background: Color,
    textColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val warnaTeks = if (enabled) {

        textColor

    } else {

        DataMuted.copy(alpha = 0.6f)
    }

    Row(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (enabled) {

                    background

                } else {

                    Color(0xFFECE8E0)
                }
            )
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
            .padding(5.dp),

        horizontalArrangement =
            Arrangement.Center,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        DataFarmIcon(
            type = iconType,
            color = warnaTeks,
            modifier = Modifier.size(17.dp)
        )

        Spacer(
            modifier = Modifier.width(5.dp)
        )

        Text(
            text = label,
            color = warnaTeks,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// ==========================================
// TAMPILAN DATA KOSONG
// ==========================================

@Composable
private fun DataEmptyState(
    sedangMencari: Boolean,
    onTambah: () -> Unit,
    onReset: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(25.dp),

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
                .height(115.dp)
                .clip(RoundedCornerShape(20.dp))
        )

        Spacer(
            modifier = Modifier.height(14.dp)
        )

        Text(
            text = if (sedangMencari) {

                "Hewan Tidak Ditemukan"

            } else {

                "Belum Ada Data Hewan"
            },

            color = DataForest,

            fontSize = 19.sp,

            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = if (sedangMencari) {

                "Coba ubah kata kunci atau filter pencarian."

            } else {

                "Tambahkan data ternak pertamamu di TernakKU."
            },

            color = DataMuted,

            fontSize = 13.sp,

            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(15.dp)
        )

        Button(
            onClick = if (sedangMencari) {

                onReset

            } else {

                onTambah
            },

            shape = RoundedCornerShape(18.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = DataForest,
                contentColor = DataWhite
            )
        ) {

            Text(
                text = if (sedangMencari) {

                    "Reset Filter"

                } else {

                    "+ Tambah Hewan"
                }
            )
        }
    }
}

// ==========================================
// FOOTER PETERNAKAN
// ==========================================

@Composable
private fun DataFarmFooter() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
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
                .height(45.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DataCream,
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

// ==========================================
// BOTTOM NAVIGATION
// ==========================================

@Composable
private fun DataBottomNavigation(
    onBeranda: () -> Unit,
    onTambah: () -> Unit,
    onProfil: () -> Unit,
    onDataHewan: () -> Unit
) {

    Surface(
        color = DataForest,

        shape = RoundedCornerShape(
            topStart = 25.dp,
            topEnd = 25.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal = 8.dp,
                    vertical = 9.dp
                ),

            horizontalArrangement =
                Arrangement.spacedBy(4.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            DataNavItem(
                label = "Beranda",

                iconType = "home",

                selected = false,

                onClick = onBeranda,

                modifier = Modifier.weight(1f)
            )

            DataNavItem(
                label = "Data Hewan",

                iconType = "animal",

                selected = true,

                onClick = onDataHewan,

                modifier = Modifier.weight(1f)
            )

            DataNavItem(
                label = "Tambah",

                iconType = "plus",

                selected = false,

                onClick = onTambah,

                modifier = Modifier.weight(1f)
            )

            DataNavItem(
                label = "Profil",

                iconType = "profile",

                selected = false,

                onClick = onProfil,

                modifier = Modifier.weight(1f)
            )
        }
    }
}

// ==========================================
// ITEM BOTTOM NAVIGATION
// ==========================================

@Composable
private fun DataNavItem(
    label: String,
    iconType: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val warna = if (selected) {

        DataForest

    } else {

        DataCream
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(
                if (selected) {

                    DataSage

                } else {

                    Color.Transparent
                }
            )
            .clickable {
                onClick()
            }
            .padding(
                horizontal = 3.dp,
                vertical = 8.dp
            ),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        DataFarmIcon(
            type = iconType,
            color = warna,
            modifier = Modifier.size(25.dp)
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = label,
            color = warna,
            fontSize = 11.sp,

            fontWeight = if (selected) {

                FontWeight.Bold

            } else {

                FontWeight.Medium
            },

            maxLines = 1
        )
    }
}

// ==========================================
// DEKORASI DAUN
// ==========================================

@Composable
private fun DataLeaves(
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

            moveTo(x(0.08f), h * 0.05f)

            quadraticTo(
                x(0.30f), h * 0.55f,
                x(0.92f), h * 0.88f
            )
        }

        drawPath(
            path = stem,
            color = color,
            style = Stroke(1.5.dp.toPx())
        )

        val leaf1 = Path().apply {

            moveTo(x(0.20f), h * 0.30f)

            quadraticTo(
                x(0.18f), h * 0.02f,
                x(0.62f), h * 0.03f
            )

            quadraticTo(
                x(0.55f), h * 0.33f,
                x(0.20f), h * 0.30f
            )

            close()
        }

        val leaf2 = Path().apply {

            moveTo(x(0.42f), h * 0.52f)

            quadraticTo(
                x(0.10f), h * 0.65f,
                x(0.03f), h * 0.35f
            )

            quadraticTo(
                x(0.28f), h * 0.30f,
                x(0.42f), h * 0.52f
            )

            close()
        }

        val leaf3 = Path().apply {

            moveTo(x(0.45f), h * 0.54f)

            quadraticTo(
                x(0.42f), h * 0.18f,
                x(0.90f), h * 0.18f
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
                x(0.45f), h * 0.99f,
                x(0.18f), h * 0.72f
            )

            quadraticTo(
                x(0.48f), h * 0.59f,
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
private fun DataFarmIcon(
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

            // SEARCH

            "search" -> {

                drawCircle(
                    color = color,

                    radius = w * 0.29f,

                    center = point(0.40f, 0.40f),

                    style = Stroke(stroke)
                )

                line(
                    0.60f, 0.60f,
                    0.90f, 0.90f
                )
            }

            // MENU

            "menu" -> {

                listOf(
                    0.25f,
                    0.50f,
                    0.75f
                ).forEach { y ->

                    line(
                        0.12f, y,
                        0.88f, y
                    )
                }
            }

            // FILTER

            "filter" -> {

                val path = Path().apply {

                    moveTo(w * 0.10f, h * 0.12f)

                    lineTo(w * 0.90f, h * 0.12f)

                    lineTo(w * 0.60f, h * 0.52f)

                    lineTo(w * 0.60f, h * 0.90f)

                    lineTo(w * 0.40f, h * 0.74f)

                    lineTo(w * 0.40f, h * 0.52f)

                    close()
                }

                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(stroke)
                )
            }

            // REFRESH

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

            // PROFIL

            "profile" -> {

                drawCircle(
                    color = color,

                    radius = w * 0.18f,

                    center = point(0.50f, 0.25f),

                    style = Stroke(stroke)
                )

                val path = Path().apply {

                    moveTo(w * 0.15f, h * 0.90f)

                    quadraticTo(
                        w * 0.08f, h * 0.48f,
                        w * 0.50f, h * 0.48f
                    )

                    quadraticTo(
                        w * 0.92f, h * 0.48f,
                        w * 0.85f, h * 0.90f
                    )

                    close()
                }

                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(stroke)
                )
            }

            // BERANDA

            "home" -> {

                val path = Path().apply {

                    moveTo(w * 0.06f, h * 0.43f)

                    lineTo(w * 0.50f, h * 0.05f)

                    lineTo(w * 0.94f, h * 0.43f)

                    lineTo(w * 0.80f, h * 0.43f)

                    lineTo(w * 0.80f, h * 0.94f)

                    lineTo(w * 0.20f, h * 0.94f)

                    lineTo(w * 0.20f, h * 0.43f)

                    close()
                }

                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(stroke)
                )

                line(
                    0.40f, 0.94f,
                    0.40f, 0.58f
                )

                line(
                    0.40f, 0.58f,
                    0.60f, 0.58f
                )

                line(
                    0.60f, 0.58f,
                    0.60f, 0.94f
                )
            }

            // TAMBAH

            "plus" -> {

                drawCircle(
                    color = color,

                    radius = w * 0.43f,

                    center = point(0.50f, 0.50f),

                    style = Stroke(stroke)
                )

                line(
                    0.25f, 0.50f,
                    0.75f, 0.50f
                )

                line(
                    0.50f, 0.25f,
                    0.50f, 0.75f
                )
            }

            // DETAIL

            "eye" -> {

                val path = Path().apply {

                    moveTo(w * 0.04f, h * 0.50f)

                    quadraticTo(
                        w * 0.50f, h * 0.02f,
                        w * 0.96f, h * 0.50f
                    )

                    quadraticTo(
                        w * 0.50f, h * 0.98f,
                        w * 0.04f, h * 0.50f
                    )

                    close()
                }

                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(stroke)
                )

                drawCircle(
                    color = color,

                    radius = w * 0.16f,

                    center = point(0.50f, 0.50f),

                    style = Stroke(stroke)
                )
            }

            // EDIT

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

            // HAPUS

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

            // KALENDER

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

                    cornerRadius =
                        CornerRadius(3.dp.toPx()),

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

                    center = point(0.40f, 0.48f)
                )

                drawCircle(
                    color = color,

                    radius = w * 0.035f,

                    center = point(0.60f, 0.48f)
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

private fun formatDataRupiah(
    harga: Number
): String {

    val formatter = NumberFormat.getNumberInstance(
        Locale.forLanguageTag("id-ID")
    )

    return "Rp ${formatter.format(harga)}"
}

// ==========================================
// FORMAT TANGGAL LAHIR
// ==========================================

private fun formatDataTanggal(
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
            "dd MMM yyyy",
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