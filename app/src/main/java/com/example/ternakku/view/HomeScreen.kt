package com.example.ternakku.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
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
import java.util.Locale

// ==========================================
// WARNA MODERN FARM PREMIUM
// ==========================================

private val HomeCream = Color(0xFFFAF3E4)
private val HomeForest = Color(0xFF244B25)
private val HomeDark = Color(0xFF16391F)
private val HomeGreen = Color(0xFF54792E)
private val HomeLeaf = Color(0xFF96B63F)
private val HomeLime = Color(0xFFDFE9A6)
private val HomeBrown = Color(0xFFA66C32)
private val HomeWhite = Color(0xFFFFFCF5)
private val HomeMuted = Color(0xFF746D60)
private val HomeRed = Color(0xFFB64036)
private val HomeGold = Color(0xFFF1D69B)

// ==========================================
// HOME SCREEN
// ==========================================

@Composable
fun HomeScreen(
    username: String,
    hewanViewModel: HewanViewModel,
    onLogout: () -> Unit,
    onTambahHewan: (() -> Unit)? = null,
    onEditHewan: ((Int) -> Unit)? = null,
    onProfileClick: (() -> Unit)? = null,
    onDataHewan: (() -> Unit)? = null,
    onDetailHewan: ((Int) -> Unit)? = null
) {

    val uiState by hewanViewModel.uiState
        .collectAsStateWithLifecycle()

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val scrollStep = rememberScrollStep()
    val focusManager = LocalFocusManager.current

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    var showMenu by remember {
        mutableStateOf(false)
    }

    var showFilter by remember {
        mutableStateOf(false)
    }

    var showProfile by remember {
        mutableStateOf(false)
    }

    var logoutDialog by remember {
        mutableStateOf(false)
    }

    var detailHewan by remember {
        mutableStateOf<Hewan?>(null)
    }

    var hapusHewan by remember {
        mutableStateOf<Hewan?>(null)
    }

    // ======================================
    // FUNGSI SCROLL KE ATAS
    // ======================================

    fun scrollKeAtas() {
        focusManager.clearFocus()

        scope.launch {
            listState.scrollBertahap(-scrollStep)
        }
    }

    // ======================================
    // FUNGSI SCROLL KE BAWAH
    // ======================================

    fun scrollKeBawah() {
        focusManager.clearFocus()

        scope.launch {
            listState.scrollBertahap(scrollStep)
        }
    }

    // ======================================
    // FUNGSI NAVIGASI PROFIL
    // ======================================

    fun bukaProfil() {

        focusManager.clearFocus()

        if (onProfileClick != null) {

            onProfileClick()

        } else {

            showProfile = true
        }
    }

    // ======================================
    // FUNGSI NAVIGASI DATA HEWAN
    // ======================================

    fun bukaDataHewan() {

        focusManager.clearFocus()

        if (onDataHewan != null) {

            onDataHewan()

        } else {

            scope.launch {

                if (
                    listState.layoutInfo.totalItemsCount > 4
                ) {

                    listState.animateScrollToItem(4)
                }
            }
        }
    }

    // ======================================
    // FUNGSI NAVIGASI TAMBAH HEWAN
    // ======================================

    fun bukaTambah() {

        focusManager.clearFocus()

        if (onTambahHewan != null) {

            onTambahHewan()

        } else {

            scope.launch {

                snackbarHostState.showSnackbar(
                    "Halaman tambah hewan belum dihubungkan."
                )
            }
        }
    }

    // ======================================
    // FUNGSI NAVIGASI DETAIL HEWAN
    // ======================================

    fun bukaDetail(hewan: Hewan) {

        focusManager.clearFocus()

        if (onDetailHewan != null) {

            onDetailHewan(hewan.id)

        } else {

            detailHewan = hewan
        }
    }

    // ======================================
    // MEMUAT DATA HEWAN
    // ======================================

    LaunchedEffect(Unit) {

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

        containerColor = HomeCream,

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
                    .background(HomeCream)
            ) {

                // TOMBOL BANTU SCROLL

                HomeScrollControls(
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

                PremiumBottomNavigation(
                    onHome = {

                        scrollKeAtas()
                    },

                    onDataHewan = {

                        bukaDataHewan()
                    },

                    onTambah = {

                        bukaTambah()
                    },

                    onProfile = {

                        bukaProfil()
                    }
                )
            }
        }

    ) { innerPadding ->

        // ==================================
        // AREA DASHBOARD YANG DAPAT DI-SCROLL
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
            // ITEM 0 - HEADER
            // ==================================

            item {

                PremiumFarmHeader(
                    username = username,

                    onMenuClick = {

                        focusManager.clearFocus()

                        showMenu = true
                    },

                    onProfileClick = {

                        bukaProfil()
                    }
                )
            }

            // ==================================
            // ITEM 1 - RINGKASAN
            // ==================================

            item {

                FarmSummaryCard(
                    tersedia = uiState.totalTersedia,

                    terjual = uiState.totalTerjual,

                    isLoading = uiState.isLoading,

                    hasError = uiState.error.isNotBlank()
                )
            }

            // ==================================
            // ITEM 2 - STATISTIK
            // ==================================

            item {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 14.dp,
                            vertical = 16.dp
                        ),

                    horizontalArrangement =
                        Arrangement.spacedBy(9.dp)
                ) {

                    PremiumStatCard(
                        title = "Total Hewan",

                        amount = uiState.totalHewan,

                        iconType = "animal",

                        colors = listOf(
                            Color(0xFF527E38),
                            HomeForest
                        ),

                        textColor = HomeWhite,

                        modifier = Modifier.weight(1f)
                    )

                    PremiumStatCard(
                        title = "Tersedia",

                        amount = uiState.totalTersedia,

                        iconType = "fence",

                        colors = listOf(
                            Color(0xFFE6EDB3),
                            Color(0xFFC8DA80)
                        ),

                        textColor = HomeForest,

                        modifier = Modifier.weight(1f)
                    )

                    PremiumStatCard(
                        title = "Terjual",

                        amount = uiState.totalTerjual,

                        iconType = "cart",

                        colors = listOf(
                            Color(0xFFC28B4B),
                            Color(0xFF98602A)
                        ),

                        textColor = HomeWhite,

                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ==================================
            // ITEM 3 - SEARCH DAN FILTER
            // ==================================

            item {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    OutlinedTextField(
                        value = uiState.searchQuery,

                        onValueChange = {

                            hewanViewModel.searchHewan(it)
                        },

                        placeholder = {

                            Text(
                                text =
                                    "Cari nama atau jenis hewan...",

                                color = HomeMuted,

                                fontSize = 12.sp,

                                maxLines = 1
                            )
                        },

                        leadingIcon = {

                            PremiumFarmIcon(
                                type = "search",

                                color = HomeForest
                            )
                        },

                        trailingIcon = {

                            if (
                                uiState.searchQuery.isNotBlank()
                            ) {

                                IconButton(
                                    onClick = {

                                        hewanViewModel
                                            .searchHewan("")

                                        focusManager.clearFocus()
                                    }
                                ) {

                                    Text(
                                        text = "×",

                                        color = HomeBrown,

                                        fontSize = 24.sp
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

                        shape = RoundedCornerShape(26.dp),

                        colors =
                            OutlinedTextFieldDefaults.colors(

                                focusedBorderColor = HomeGreen,

                                unfocusedBorderColor =
                                    Color(0xFFD9D0BC),

                                focusedContainerColor = HomeWhite,

                                unfocusedContainerColor = HomeWhite,

                                focusedTextColor = HomeDark,

                                unfocusedTextColor = HomeDark,

                                cursorColor = HomeForest
                            ),

                        modifier = Modifier.weight(1f)
                    )

                    // TOMBOL FILTER

                    Surface(
                        modifier = Modifier.size(52.dp),

                        shape = RoundedCornerShape(18.dp),

                        color = HomeLime
                    ) {

                        IconButton(
                            onClick = {

                                focusManager.clearFocus()

                                showFilter = !showFilter
                            }
                        ) {

                            PremiumFarmIcon(
                                type = "filter",

                                color = HomeForest,

                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                // PILIHAN STATUS

                if (
                    showFilter ||
                    uiState.filterStatus != "semua"
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 14.dp,
                                vertical = 8.dp
                            ),

                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        listOf(
                            "semua" to "Semua",
                            "tersedia" to "Tersedia",
                            "terjual" to "Terjual"
                        ).forEach { (value, label) ->

                            FilterChip(
                                selected =
                                    uiState.filterStatus == value,

                                onClick = {

                                    focusManager.clearFocus()

                                    hewanViewModel
                                        .filterByStatus(value)
                                },

                                label = {

                                    Text(
                                        text = label,

                                        fontSize = 12.sp
                                    )
                                },

                                shape =
                                    RoundedCornerShape(20.dp),

                                colors =
                                    FilterChipDefaults
                                        .filterChipColors(

                                            selectedContainerColor =
                                                HomeForest,

                                            selectedLabelColor =
                                                HomeWhite,

                                            labelColor =
                                                HomeForest
                                        )
                            )
                        }
                    }
                }
            }

            // ==================================
            // ITEM 4 - JUDUL DATA HEWAN
            // ==================================

            item {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 16.dp,
                            vertical = 16.dp
                        ),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    PremiumLeaves(
                        modifier = Modifier.size(30.dp),

                        color = HomeGreen
                    )

                    Spacer(
                        modifier = Modifier.width(6.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Data Hewan",

                            color = HomeDark,

                            fontSize = 22.sp,

                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text =
                                "${uiState.filteredHewan.size} hewan ditemukan",

                            color = HomeMuted,

                            fontSize = 11.sp
                        )
                    }

                    TextButton(
                        enabled = !uiState.isLoading,

                        onClick = {

                            bukaDataHewan()
                        }
                    ) {

                        Text(
                            text = "Lihat Semua →",

                            color = HomeBrown,

                            fontWeight = FontWeight.Medium,

                            fontSize = 12.sp
                        )
                    }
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
                            color = HomeForest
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
                            .padding(16.dp),

                        shape = RoundedCornerShape(18.dp),

                        colors = CardDefaults.cardColors(

                            containerColor =
                                HomeRed.copy(alpha = 0.08f)
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = uiState.error,

                                color = HomeRed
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

                                    color = HomeForest
                                )
                            }
                        }
                    }
                }
            }

            // ==================================
            // KATALOG HEWAN HORIZONTAL
            // ==================================

            if (uiState.filteredHewan.isNotEmpty()) {

                item {

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),

                        userScrollEnabled = true,

                        contentPadding = PaddingValues(
                            horizontal = 16.dp
                        ),

                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        items(
                            items = uiState.filteredHewan,

                            key = { it.id }

                        ) { hewan ->

                            PremiumAnimalCard(
                                hewan = hewan,

                                onClick = {

                                    bukaDetail(hewan)
                                }
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(15.dp)
                    )

                    Text(
                        text =
                            "Geser ke samping untuk melihat hewan lainnya",

                        color = HomeMuted,

                        fontSize = 11.sp,

                        textAlign = TextAlign.Center,

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp)
                    )
                }
            }

            // ==================================
            // DATA KOSONG
            // ==================================

            if (
                !uiState.isLoading &&
                uiState.error.isBlank() &&
                uiState.filteredHewan.isEmpty()
            ) {

                item {

                    PremiumEmptyAnimal(
                        isSearching =
                            uiState.searchQuery.isNotBlank() ||
                                    uiState.filterStatus != "semua",

                        onTambah = {

                            bukaTambah()
                        },

                        onReset = {

                            focusManager.clearFocus()

                            hewanViewModel.searchHewan("")

                            hewanViewModel.filterByStatus(
                                "semua"
                            )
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

                PremiumFarmFooter()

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

            containerColor = HomeCream,

            title = {

                Text(
                    text = "Menu TernakKU",

                    color = HomeForest,

                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column {

                    TextButton(
                        onClick = {

                            showMenu = false

                            bukaDataHewan()
                        }
                    ) {

                        Text(
                            text = "Data Hewan",

                            color = HomeForest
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

                            color = HomeForest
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

                            color = HomeForest
                        )
                    }

                    TextButton(
                        onClick = {

                            showMenu = false

                            logoutDialog = true
                        }
                    ) {

                        Text(
                            text = "Keluar Akun",

                            color = HomeRed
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

                        color = HomeBrown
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

            containerColor = HomeCream,

            title = {

                Text(
                    text = "Profil Saya",

                    color = HomeForest,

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
                            .size(92.dp)
                            .clip(CircleShape)
                            .border(
                                3.dp,
                                HomeGreen,
                                CircleShape
                            )
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    Text(
                        text = username,

                        fontSize = 21.sp,

                        fontWeight = FontWeight.Bold,

                        color = HomeForest
                    )

                    Text(
                        text = "Pengguna TernakKU",

                        color = HomeMuted,

                        fontSize = 13.sp
                    )
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        showProfile = false

                        logoutDialog = true
                    }
                ) {

                    Text(
                        text = "Keluar Akun",

                        color = HomeRed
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

                        color = HomeForest
                    )
                }
            }
        )
    }

    // ==========================================
    // DETAIL HEWAN CADANGAN
    // ==========================================

    detailHewan?.let { hewan ->

        AlertDialog(
            onDismissRequest = {

                detailHewan = null
            },

            containerColor = HomeCream,

            title = {

                Text(
                    text = hewan.nama,

                    color = HomeForest,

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
                            .height(180.dp)
                            .clip(
                                RoundedCornerShape(20.dp)
                            )
                    )

                    Spacer(
                        modifier = Modifier.height(15.dp)
                    )

                    Text(
                        text = "ID Hewan: ${hewan.id}",

                        color = HomeMuted,

                        fontSize = 12.sp
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "Jenis: ${hewan.jenis}",

                        color = HomeDark
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "Tanggal lahir: ${
                            hewan.tanggal_lahir
                                ?.take(10)
                                ?: "Belum diisi"
                        }",

                        color = HomeMuted,

                        fontSize = 13.sp
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = formatHomeRupiah(hewan.harga),

                        fontSize = 22.sp,

                        color = HomeBrown,

                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "Status: ${hewan.status}",

                        color = HomeForest
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    HorizontalDivider(
                        color = Color(0xFFDDD5C6)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.SpaceEvenly
                    ) {

                        TextButton(
                            enabled =
                                onEditHewan != null &&
                                        !uiState.isLoading,

                            onClick = {

                                detailHewan = null

                                onEditHewan?.invoke(hewan.id)
                            }
                        ) {

                            Text(
                                text = "Edit",

                                color = if (
                                    onEditHewan != null
                                ) {

                                    HomeBrown

                                } else {

                                    HomeMuted
                                }
                            )
                        }

                        TextButton(
                            enabled = !uiState.isLoading,

                            onClick = {

                                detailHewan = null

                                hapusHewan = hewan
                            }
                        ) {

                            Text(
                                text = "Hapus",

                                color = HomeRed
                            )
                        }
                    }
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

                        color = HomeForest
                    )
                }
            }
        )
    }

    // ==========================================
    // KONFIRMASI HAPUS
    // ==========================================

    hapusHewan?.let { hewan ->

        AlertDialog(
            onDismissRequest = {

                hapusHewan = null
            },

            containerColor = HomeCream,

            title = {

                Text(
                    text = "Hapus Hewan?",

                    color = HomeRed,

                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(
                    text =
                        "Yakin ingin menghapus ${hewan.nama}? Data yang dihapus tidak dapat dikembalikan.",

                    color = HomeMuted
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
                        containerColor = HomeRed
                    )
                ) {

                    Text("Hapus")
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

                        color = HomeForest
                    )
                }
            }
        )
    }

    // ==========================================
    // KONFIRMASI LOGOUT
    // ==========================================

    if (logoutDialog) {

        AlertDialog(
            onDismissRequest = {

                logoutDialog = false
            },

            containerColor = HomeCream,

            title = {

                Text(
                    text = "Keluar Akun?",

                    color = HomeForest,

                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(
                    text =
                        "Apakah kamu yakin ingin keluar dari akun TernakKU?",

                    color = HomeMuted
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        logoutDialog = false

                        focusManager.clearFocus()

                        onLogout()
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = HomeBrown
                    )
                ) {

                    Text("Keluar")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {

                        logoutDialog = false
                    }
                ) {

                    Text(
                        text = "Batal",

                        color = HomeForest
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
private fun HomeScrollControls(
    canScrollUp: Boolean,
    canScrollDown: Boolean,
    onScrollUp: () -> Unit,
    onScrollDown: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 14.dp,
                vertical = 4.dp
            ),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Surface(
            color = if (canScrollUp) {

                HomeLime

            } else {

                HomeCream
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

                    color = HomeForest,

                    fontWeight = FontWeight.Bold,

                    fontSize = 17.sp
                )

                Spacer(
                    modifier = Modifier.width(5.dp)
                )

                Text(
                    text = "Atas",

                    color = if (canScrollUp) {
                        HomeForest
                    } else {
                        HomeMuted
                    },

                    fontSize = 11.sp
                )
            }
        }

        Text(
            text = "Geser halaman",

            color = HomeMuted,

            fontSize = 10.sp
        )

        Surface(
            color = if (canScrollDown) {

                HomeLime

            } else {

                HomeCream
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
                        HomeForest
                    } else {
                        HomeMuted
                    },

                    fontSize = 11.sp
                )

                Spacer(
                    modifier = Modifier.width(5.dp)
                )

                Text(
                    text = "↓",

                    color = HomeForest,

                    fontWeight = FontWeight.Bold,

                    fontSize = 17.sp
                )
            }
        }
    }
}

// ==========================================
// BENTUK HEADER LOGO MELENGKUNG
// ==========================================

private class LogoCurveShape : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {

        val w = size.width
        val h = size.height

        val path = Path().apply {

            moveTo(0f, 0f)

            lineTo(w, 0f)

            lineTo(w, h * 0.36f)

            cubicTo(
                w * 0.78f, h * 0.30f,
                w * 0.78f, h,
                w * 0.50f, h
            )

            cubicTo(
                w * 0.22f, h,
                w * 0.22f, h * 0.30f,
                0f, h * 0.36f
            )

            close()
        }

        return Outline.Generic(path)
    }
}

// ==========================================
// BENTUK GELOMBANG HIJAU
// ==========================================

private class GreetingWaveShape : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {

        val w = size.width
        val h = size.height

        val path = Path().apply {

            moveTo(0f, h * 0.25f)

            cubicTo(
                w * 0.18f, h * 0.36f,
                w * 0.30f, 0f,
                w * 0.49f, h * 0.08f
            )

            cubicTo(
                w * 0.72f, h * 0.30f,
                w * 0.80f, 0f,
                w, h * 0.03f
            )

            lineTo(w, h)

            lineTo(0f, h)

            close()
        }

        return Outline.Generic(path)
    }
}

// ==========================================
// HEADER MODERN FARM PREMIUM
// ==========================================

@Composable
private fun PremiumFarmHeader(
    username: String,
    onMenuClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(290.dp)
            .background(HomeCream)
    ) {

        // BANNER PETERNAKAN

        Image(
            painter = painterResource(
                R.drawable.dashboard_banner
            ),

            contentDescription = "Kandang peternakan",

            contentScale = ContentScale.Crop,

            modifier = Modifier
                .fillMaxWidth()
                .height(225.dp)
                .align(Alignment.TopCenter)
        )

        // LENGKUNGAN LOGO

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(LogoCurveShape())
                .background(HomeGold)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(LogoCurveShape())
                .background(HomeCream)
        )

        // DEKORASI DAUN

        PremiumLeaves(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(95.dp),

            color = HomeForest
        )

        PremiumLeaves(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(95.dp),

            color = HomeGreen,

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
                .width(165.dp)
                .height(100.dp)
        )

        // TOMBOL MENU

        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp)
                .size(43.dp),

            color = HomeCream,

            shape = CircleShape,

            shadowElevation = 3.dp
        ) {

            IconButton(
                onClick = onMenuClick
            ) {

                PremiumFarmIcon(
                    type = "menu",

                    color = HomeForest
                )
            }
        }

        // TOMBOL PROFIL

        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(14.dp)
                .size(43.dp),

            color = HomeCream,

            shape = CircleShape,

            shadowElevation = 3.dp
        ) {

            IconButton(
                onClick = onProfileClick
            ) {

                PremiumFarmIcon(
                    type = "profile",

                    color = HomeBrown
                )
            }
        }

        // GELOMBANG EMAS

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(111.dp)
                .clip(GreetingWaveShape())
                .background(HomeGold)
        )

        // GELOMBANG HIJAU MUDA

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(106.dp)
                .clip(GreetingWaveShape())
                .background(HomeLeaf)
        )

        // GELOMBANG HIJAU TUA

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(98.dp)
                .clip(GreetingWaveShape())
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            HomeGreen,
                            HomeForest
                        )
                    )
                )
        )

        PremiumLeaves(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(83.dp),

            color = HomeLeaf.copy(alpha = 0.65f),

            mirrored = true
        )

        // AVATAR DAN SAPAAN

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 16.dp
                ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Image(
                painter = painterResource(
                    R.drawable.avatar_default
                ),

                contentDescription = "Foto profil",

                contentScale = ContentScale.Crop,

                modifier = Modifier
                    .size(65.dp)
                    .clip(CircleShape)
                    .border(
                        3.dp,
                        HomeGold,
                        CircleShape
                    )
                    .clickable {

                        onProfileClick()
                    }
            )

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Halo, $username!",

                    fontSize = 23.sp,

                    fontWeight = FontWeight.Bold,

                    color = HomeWhite,

                    maxLines = 1,

                    overflow = TextOverflow.Ellipsis
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "Selamat datang di TernakKU",

                    color = HomeCream,

                    fontSize = 12.sp
                )
            }
        }
    }
}

// ==========================================
// RINGKASAN PETERNAKAN
// ==========================================

@Composable
private fun FarmSummaryCard(
    tersedia: Int,
    terjual: Int,
    isLoading: Boolean,
    hasError: Boolean
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 14.dp,
                vertical = 10.dp
            ),

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            containerColor = HomeWhite
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(45.dp)
                    .clip(
                        RoundedCornerShape(14.dp)
                    )
                    .background(HomeGold),

                contentAlignment =
                    Alignment.Center
            ) {

                PremiumFarmIcon(
                    type = "barn",

                    color = HomeBrown,

                    modifier = Modifier.size(29.dp)
                )
            }

            Spacer(
                modifier = Modifier.width(11.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Ringkasan Peternakan",

                    fontSize = 15.sp,

                    color = HomeForest,

                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(3.dp)
                )

                Text(
                    text = when {

                        isLoading ->
                            "Memuat data peternakan..."

                        hasError ->
                            "Data belum berhasil dimuat."

                        else ->
                            "$tersedia tersedia dan $terjual terjual."
                    },

                    color = HomeMuted,

                    fontSize = 11.sp
                )
            }

            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(
                        if (hasError) {

                            HomeRed.copy(alpha = 0.15f)

                        } else {

                            HomeLime
                        }
                    ),

                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    text = when {

                        isLoading -> "..."

                        hasError -> "!"

                        else -> "✓"
                    },

                    color = if (hasError) {

                        HomeRed

                    } else {

                        HomeForest
                    },

                    fontWeight = FontWeight.Bold,

                    fontSize = 19.sp
                )
            }
        }
    }
}

// ==========================================
// KARTU STATISTIK
// ==========================================

@Composable
private fun PremiumStatCard(
    title: String,
    amount: Int,
    iconType: String,
    colors: List<Color>,
    textColor: Color,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .height(98.dp)
            .clip(
                RoundedCornerShape(19.dp)
            )
            .background(
                Brush.linearGradient(colors)
            )
    ) {

        PremiumLeaves(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(52.dp),

            color = textColor.copy(alpha = 0.17f),

            mirrored = true
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),

            verticalArrangement =
                Arrangement.Center
        ) {

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                PremiumFarmIcon(
                    type = iconType,

                    color = textColor,

                    modifier = Modifier.size(21.dp)
                )

                Spacer(
                    modifier = Modifier.width(5.dp)
                )

                Text(
                    text = title,

                    color = textColor,

                    fontSize = 10.sp,

                    fontWeight = FontWeight.Medium,

                    maxLines = 1,

                    overflow =
                        TextOverflow.Ellipsis
                )
            }

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = amount.toString(),

                    fontSize = 28.sp,

                    fontWeight = FontWeight.Bold,

                    color = textColor,

                    maxLines = 1,

                    modifier = Modifier.weight(
                        1f,
                        fill = false
                    )
                )

                Spacer(
                    modifier = Modifier.width(4.dp)
                )

                Text(
                    text = "ekor",

                    fontSize = 10.sp,

                    color = textColor
                )
            }
        }
    }
}

// ==========================================
// KARTU HEWAN
// ==========================================

@Composable
private fun PremiumAnimalCard(
    hewan: Hewan,
    onClick: () -> Unit
) {

    val tersedia = hewan.status.equals(
        "tersedia",
        ignoreCase = true
    )

    Card(
        modifier = Modifier
            .width(150.dp)
            .clickable {

                onClick()
            },

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(
            containerColor = HomeWhite
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(113.dp)
                .padding(4.dp)
                .clip(
                    RoundedCornerShape(17.dp)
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
                    .padding(6.dp),

                color = if (tersedia) {

                    HomeLime

                } else {

                    HomeGold
                },

                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    text = hewan.status.replaceFirstChar {

                        it.uppercase()
                    },

                    color = if (tersedia) {

                        HomeForest

                    } else {

                        HomeBrown
                    },

                    fontWeight = FontWeight.Bold,

                    fontSize = 9.sp,

                    modifier = Modifier.padding(
                        horizontal = 8.dp,
                        vertical = 4.dp
                    )
                )
            }
        }

        Column(
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 8.dp
            )
        ) {

            Text(
                text = hewan.nama,

                color = HomeDark,

                fontSize = 15.sp,

                fontWeight = FontWeight.Bold,

                maxLines = 1,

                overflow =
                    TextOverflow.Ellipsis
            )

            Text(
                text = hewan.jenis,

                color = HomeMuted,

                fontSize = 11.sp,

                maxLines = 1
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = formatHomeRupiah(hewan.harga),

                    color = HomeBrown,

                    fontWeight = FontWeight.Bold,

                    fontSize = 12.sp,

                    modifier = Modifier.weight(1f),

                    maxLines = 2
                )

                Box(
                    modifier = Modifier
                        .size(25.dp)
                        .clip(CircleShape)
                        .background(HomeLime),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text = "›",

                        fontSize = 23.sp,

                        color = HomeForest,

                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ==========================================
// TAMPILAN DATA KOSONG
// ==========================================

@Composable
private fun PremiumEmptyAnimal(
    isSearching: Boolean,
    onTambah: () -> Unit,
    onReset: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 20.dp,
                vertical = 10.dp
            ),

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
                .width(160.dp)
                .height(95.dp)
                .clip(
                    RoundedCornerShape(20.dp)
                )
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Text(
            text = if (isSearching) {

                "Hewan Tidak Ditemukan"

            } else {

                "Belum Ada Data Hewan"
            },

            color = HomeForest,

            fontWeight = FontWeight.Bold,

            fontSize = 17.sp
        )

        Spacer(
            modifier = Modifier.height(5.dp)
        )

        Text(
            text = if (isSearching) {

                "Coba gunakan kata kunci lainnya."

            } else {

                "Tambahkan hewan ternak pertamamu."
            },

            color = HomeMuted,

            fontSize = 12.sp,

            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Button(
            onClick = if (isSearching) {

                onReset

            } else {

                onTambah
            },

            shape = RoundedCornerShape(18.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = HomeForest,

                contentColor = HomeWhite
            )
        ) {

            Text(
                text = if (isSearching) {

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
private fun PremiumFarmFooter() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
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
                .fillMaxWidth()
                .height(55.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            HomeCream,

                            HomeCream.copy(
                                alpha = 0.6f
                            ),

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
private fun PremiumBottomNavigation(
    onHome: () -> Unit,
    onDataHewan: () -> Unit,
    onTambah: () -> Unit,
    onProfile: () -> Unit
) {

    Surface(
        color = HomeForest,

        shape = RoundedCornerShape(
            topStart = 26.dp,
            topEnd = 26.dp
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

            PremiumNavItem(
                label = "Beranda",

                iconType = "home",

                selected = true,

                onClick = onHome,

                modifier = Modifier.weight(1f)
            )

            PremiumNavItem(
                label = "Data Hewan",

                iconType = "animal",

                selected = false,

                onClick = onDataHewan,

                modifier = Modifier.weight(1f)
            )

            PremiumNavItem(
                label = "Tambah",

                iconType = "plus",

                selected = false,

                onClick = onTambah,

                modifier = Modifier.weight(1f)
            )

            PremiumNavItem(
                label = "Profil",

                iconType = "profile",

                selected = false,

                onClick = onProfile,

                modifier = Modifier.weight(1f)
            )
        }
    }
}

// ==========================================
// ITEM BOTTOM NAVIGATION
// ==========================================

@Composable
private fun PremiumNavItem(
    label: String,
    iconType: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val contentColor = if (selected) {

        HomeForest

    } else {

        HomeCream
    }

    Column(
        modifier = modifier
            .clip(
                RoundedCornerShape(22.dp)
            )
            .background(
                if (selected) {

                    HomeLime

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

        PremiumFarmIcon(
            type = iconType,

            color = contentColor,

            modifier = Modifier.size(25.dp)
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = label,

            color = contentColor,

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
private fun PremiumLeaves(
    modifier: Modifier = Modifier,
    color: Color,
    mirrored: Boolean = false
) {

    Canvas(modifier = modifier) {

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

            moveTo(x(0.04f), h * 0.06f)

            quadraticTo(
                x(0.25f), h * 0.45f,
                x(0.85f), h * 0.82f
            )
        }

        drawPath(
            path = stem,

            color = color,

            style = Stroke(2.dp.toPx())
        )

        val leaf1 = Path().apply {

            moveTo(x(0.18f), h * 0.31f)

            quadraticTo(
                x(0.02f), h * 0.04f,
                x(0.48f), h * 0.02f
            )

            quadraticTo(
                x(0.45f), h * 0.28f,
                x(0.18f), h * 0.31f
            )

            close()
        }

        val leaf2 = Path().apply {

            moveTo(x(0.40f), h * 0.50f)

            quadraticTo(
                x(0.20f), h * 0.64f,
                x(0.03f), h * 0.42f
            )

            quadraticTo(
                x(0.20f), h * 0.29f,
                x(0.40f), h * 0.50f
            )

            close()
        }

        val leaf3 = Path().apply {

            moveTo(x(0.43f), h * 0.51f)

            quadraticTo(
                x(0.43f), h * 0.12f,
                x(0.86f), h * 0.18f
            )

            quadraticTo(
                x(0.84f), h * 0.50f,
                x(0.43f), h * 0.51f
            )

            close()
        }

        val leaf4 = Path().apply {

            moveTo(x(0.68f), h * 0.72f)

            quadraticTo(
                x(0.36f), h * 0.96f,
                x(0.23f), h * 0.68f
            )

            quadraticTo(
                x(0.48f), h * 0.58f,
                x(0.68f), h * 0.72f
            )

            close()
        }

        drawPath(
            path = leaf1,

            color = color.copy(alpha = 0.90f)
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
private fun PremiumFarmIcon(
    type: String,
    color: Color,
    modifier: Modifier = Modifier.size(24.dp)
) {

    Canvas(modifier = modifier) {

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

                    radius = w * 0.28f,

                    center = point(0.40f, 0.40f),

                    style = Stroke(stroke)
                )

                line(
                    0.61f, 0.61f,
                    0.88f, 0.88f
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

                    moveTo(w * 0.12f, h * 0.14f)

                    lineTo(w * 0.88f, h * 0.14f)

                    lineTo(w * 0.60f, h * 0.52f)

                    lineTo(w * 0.60f, h * 0.86f)

                    lineTo(w * 0.40f, h * 0.72f)

                    lineTo(w * 0.40f, h * 0.52f)

                    close()
                }

                drawPath(
                    path = path,

                    color = color,

                    style = Stroke(stroke)
                )
            }

            // PROFIL

            "profile" -> {

                drawCircle(
                    color = color,

                    radius = w * 0.18f,

                    center = point(0.5f, 0.25f),

                    style = Stroke(stroke)
                )

                val body = Path().apply {

                    moveTo(w * 0.13f, h * 0.92f)

                    quadraticTo(
                        w * 0.10f, h * 0.49f,
                        w * 0.50f, h * 0.49f
                    )

                    quadraticTo(
                        w * 0.90f, h * 0.49f,
                        w * 0.87f, h * 0.92f
                    )

                    close()
                }

                drawPath(
                    path = body,

                    color = color,

                    style = Stroke(stroke)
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
                    0.50f, 0.25f,
                    0.50f, 0.75f
                )

                line(
                    0.25f, 0.50f,
                    0.75f, 0.50f
                )
            }

            // BERANDA DAN KANDANG

            "home", "barn" -> {

                val house = Path().apply {

                    moveTo(w * 0.08f, h * 0.43f)

                    lineTo(w * 0.50f, h * 0.06f)

                    lineTo(w * 0.92f, h * 0.43f)

                    lineTo(w * 0.81f, h * 0.43f)

                    lineTo(w * 0.81f, h * 0.92f)

                    lineTo(w * 0.19f, h * 0.92f)

                    lineTo(w * 0.19f, h * 0.43f)

                    close()
                }

                drawPath(
                    path = house,

                    color = color,

                    style = Stroke(stroke)
                )

                drawRect(
                    color = color,

                    topLeft = point(
                        0.40f,
                        0.57f
                    ),

                    size = Size(
                        w * 0.20f,
                        h * 0.35f
                    ),

                    style = Stroke(stroke)
                )
            }

            // PAGAR

            "fence" -> {

                listOf(
                    0.18f,
                    0.50f,
                    0.82f
                ).forEach { x ->

                    drawLine(
                        color = color,

                        start = point(x, 0.10f),

                        end = point(x, 0.90f),

                        strokeWidth = stroke * 1.6f
                    )
                }

                listOf(
                    0.32f,
                    0.68f
                ).forEach { y ->

                    drawLine(
                        color = color,

                        start = point(0.06f, y),

                        end = point(0.94f, y),

                        strokeWidth = stroke * 1.6f
                    )
                }
            }

            // KERANJANG PENJUALAN

            "cart" -> {

                val cart = Path().apply {

                    moveTo(w * 0.04f, h * 0.10f)

                    lineTo(w * 0.18f, h * 0.10f)

                    lineTo(w * 0.32f, h * 0.68f)

                    lineTo(w * 0.82f, h * 0.68f)

                    lineTo(w * 0.94f, h * 0.27f)

                    lineTo(w * 0.23f, h * 0.27f)
                }

                drawPath(
                    path = cart,

                    color = color,

                    style = Stroke(stroke)
                )

                drawCircle(
                    color = color,

                    radius = w * 0.065f,

                    center = point(0.39f, 0.87f)
                )

                drawCircle(
                    color = color,

                    radius = w * 0.065f,

                    center = point(0.77f, 0.87f)
                )
            }

            // IKON HEWAN

            "animal" -> {

                val head = Path().apply {

                    moveTo(w * 0.28f, h * 0.27f)

                    quadraticTo(
                        w * 0.50f, h * 0.12f,
                        w * 0.72f, h * 0.27f
                    )

                    lineTo(w * 0.72f, h * 0.62f)

                    quadraticTo(
                        w * 0.67f, h * 0.91f,
                        w * 0.50f, h * 0.91f
                    )

                    quadraticTo(
                        w * 0.33f, h * 0.91f,
                        w * 0.28f, h * 0.62f
                    )

                    close()
                }

                drawPath(
                    path = head,

                    color = color,

                    style = Stroke(stroke)
                )

                val horns = Path().apply {

                    moveTo(w * 0.28f, h * 0.28f)

                    quadraticTo(
                        w * 0.01f, h * 0.28f,
                        w * 0.14f, h * 0.03f
                    )

                    moveTo(w * 0.72f, h * 0.28f)

                    quadraticTo(
                        w * 0.99f, h * 0.28f,
                        w * 0.86f, h * 0.03f
                    )
                }

                drawPath(
                    path = horns,

                    color = color,

                    style = Stroke(stroke)
                )

                drawRoundRect(
                    color = color,

                    topLeft = point(
                        0.35f,
                        0.66f
                    ),

                    size = Size(
                        w * 0.30f,
                        h * 0.17f
                    ),

                    cornerRadius = CornerRadius(
                        w * 0.07f
                    ),

                    style = Stroke(stroke)
                )

                drawCircle(
                    color = color,

                    radius = w * 0.032f,

                    center = point(0.40f, 0.48f)
                )

                drawCircle(
                    color = color,

                    radius = w * 0.032f,

                    center = point(0.60f, 0.48f)
                )
            }
        }
    }
}

// ==========================================
// FORMAT HARGA RUPIAH
// ==========================================

private fun formatHomeRupiah(
    harga: Number
): String {

    val formatter = NumberFormat.getNumberInstance(
        Locale.forLanguageTag("id-ID")
    )

    return "Rp ${formatter.format(harga)}"
}