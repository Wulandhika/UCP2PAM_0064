package com.example.ternakku.view

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.R
import com.example.ternakku.utils.FarmDecorativeLeaves
import com.example.ternakku.utils.FarmNavigationIcon
import com.example.ternakku.utils.ProfilePhotoStorage
import com.example.ternakku.utils.rememberScrollStep
import com.example.ternakku.utils.scrollBertahap
import com.example.ternakku.viewmodel.HewanViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val ProfileCream = Color(0xFFFAF3E4)
private val ProfileGreen = Color(0xFF244B25)
private val ProfileLeaf = Color(0xFF54792E)
private val ProfileBrown = Color(0xFF925527)
private val ProfileGold = Color(0xFFF3DEB7)
private val ProfileWhite = Color(0xFFFFFCF5)
private val ProfileSage = Color(0xFFDFE9A6)
private val ProfileBorder = Color(0xFFD8C7A5)
private val ProfileRed = Color(0xFFB3261E)

@Composable
fun ProfileScreen(
    username: String,
    userId: String,
    hewanViewModel: HewanViewModel,
    onBeranda: () -> Unit,
    onDataHewan: () -> Unit,
    onTambahHewan: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val uiState by hewanViewModel.uiState
        .collectAsStateWithLifecycle()

    val scrollState = rememberScrollState()
    val scrollStep = rememberScrollStep()
    val scope = rememberCoroutineScope()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    var profilePhoto by remember(userId) {
        mutableStateOf<Bitmap?>(null)
    }

    var photoLoading by remember {
        mutableStateOf(false)
    }

    var showPhotoDialog by remember {
        mutableStateOf(false)
    }

    var showLogoutDialog by remember {
        mutableStateOf(false)
    }

    var showAboutDialog by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(userId) {
        hewanViewModel.getAllHewan()

        if (userId.isNotBlank()) {
            profilePhoto = withContext(Dispatchers.IO) {
                ProfilePhotoStorage.loadPhoto(
                    context,
                    userId
                )
            }
        }
    }

    // MEMILIH FOTO PROFIL

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->

        if (
            uri != null &&
            userId.isNotBlank() &&
            !photoLoading
        ) {
            photoLoading = true

            scope.launch {
                try {
                    profilePhoto = withContext(Dispatchers.IO) {

                        ProfilePhotoStorage.savePhoto(
                            context,
                            userId,
                            uri
                        )

                        ProfilePhotoStorage.loadPhoto(
                            context,
                            userId
                        )
                    }

                    snackbarHostState.showSnackbar(
                        "Foto profil berhasil diperbarui."
                    )

                } catch (e: CancellationException) {
                    throw e

                } catch (e: Exception) {
                    snackbarHostState.showSnackbar(
                        "Gagal menyimpan foto profil."
                    )

                } finally {
                    photoLoading = false
                }
            }
        }
    }

    // MENGEMBALIKAN FOTO DEFAULT

    fun hapusFotoProfil() {

        if (photoLoading || userId.isBlank()) return

        photoLoading = true

        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    ProfilePhotoStorage.removePhoto(
                        context,
                        userId
                    )
                }

                profilePhoto = null

                snackbarHostState.showSnackbar(
                    "Foto profil dikembalikan ke default."
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                snackbarHostState.showSnackbar(
                    "Foto profil gagal dihapus."
                )

            } finally {
                photoLoading = false
            }
        }
    }

    Scaffold(
        containerColor = ProfileCream,

        modifier = Modifier.fillMaxSize(),

        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        },

        bottomBar = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ProfileCream)
            ) {

                // TOMBOL SCROLL

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    TextButton(
                        enabled =
                            scrollState.canScrollBackward,

                        onClick = {
                            scope.launch {
                                scrollState.scrollBertahap(
                                    -scrollStep
                                )
                            }
                        }
                    ) {
                        Text(
                            text = "\u2191 Atas",
                            color = ProfileGreen
                        )
                    }

                    Text(
                        text = "Geser halaman",
                        fontSize = 11.sp,
                        color = ProfileLeaf
                    )

                    TextButton(
                        enabled =
                            scrollState.canScrollForward,

                        onClick = {
                            scope.launch {
                                scrollState.scrollBertahap(
                                    scrollStep
                                )
                            }
                        }
                    ) {
                        Text(
                            text = "Bawah \u2193",
                            color = ProfileGreen
                        )
                    }
                }

                ProfileBottomNavigation(
                    onBeranda = onBeranda,
                    onDataHewan = onDataHewan,
                    onTambahHewan = onTambahHewan,

                    onProfile = {
                        scope.launch {
                            scrollState.animateScrollTo(0)
                        }
                    }
                )
            }
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .background(ProfileCream)
                .verticalScroll(scrollState)
        ) {

            ProfileFarmHeader()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {

                // KARTU PROFIL

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(24.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = ProfileWhite
                    ),

                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 3.dp
                    )
                ) {

                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        FarmDecorativeLeaves(
                            color = ProfileLeaf.copy(
                                alpha = 0.12f
                            ),

                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(105.dp)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),

                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            // AVATAR

                            Box(
                                contentAlignment =
                                    Alignment.Center,

                                modifier = Modifier
                                    .size(116.dp)
                            ) {

                                val photo = profilePhoto

                                val photoModifier = Modifier
                                    .size(110.dp)
                                    .clip(CircleShape)
                                    .border(
                                        3.dp,
                                        ProfileLeaf,
                                        CircleShape
                                    )
                                    .clickable(
                                        enabled =
                                            !photoLoading &&
                                                    userId.isNotBlank()
                                    ) {
                                        showPhotoDialog = true
                                    }

                                if (photo != null) {
                                    Image(
                                        bitmap =
                                            photo.asImageBitmap(),

                                        contentDescription =
                                            "Foto Profil",

                                        contentScale =
                                            ContentScale.Crop,

                                        modifier = photoModifier
                                    )

                                } else {

                                    Image(
                                        painter =
                                            painterResource(
                                                R.drawable.avatar_default
                                            ),

                                        contentDescription =
                                            "Foto Profil Default",

                                        contentScale =
                                            ContentScale.Crop,

                                        modifier = photoModifier
                                    )
                                }

                                // IKON KAMERA

                                Surface(
                                    modifier = Modifier
                                        .align(
                                            Alignment.BottomEnd
                                        )
                                        .size(36.dp)
                                        .clickable(
                                            enabled =
                                                !photoLoading &&
                                                        userId.isNotBlank()
                                        ) {
                                            showPhotoDialog = true
                                        },

                                    color = ProfileBrown,

                                    shape = CircleShape,

                                    shadowElevation = 3.dp
                                ) {

                                    Box(
                                        contentAlignment =
                                            Alignment.Center
                                    ) {

                                        FarmNavigationIcon(
                                            type = "camera",
                                            color = ProfileWhite,
                                            modifier =
                                                Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            Text(
                                text = username.ifBlank {
                                    "Pengguna TernakKU"
                                },

                                fontSize = 24.sp,

                                fontWeight =
                                    FontWeight.Bold,

                                color = ProfileGreen,

                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Pemilik Peternakan",
                                fontSize = 13.sp,
                                color = ProfileLeaf
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(10.dp)
                            )

                            // STATUS AKUN

                            Surface(
                                color = ProfileSage,
                                shape = RoundedCornerShape(20.dp)
                            ) {

                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = 13.dp,
                                        vertical = 6.dp
                                    ),

                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    FarmNavigationIcon(
                                        type = "check",
                                        color = ProfileGreen,
                                        modifier =
                                            Modifier.size(15.dp)
                                    )

                                    Spacer(
                                        modifier =
                                            Modifier.width(5.dp)
                                    )

                                    Text(
                                        text = "Akun Aktif",
                                        color = ProfileGreen,
                                        fontSize = 12.sp,
                                        fontWeight =
                                            FontWeight.Medium
                                    )
                                }
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            // GANTI FOTO PROFIL

                            Button(
                                onClick = {
                                    showPhotoDialog = true
                                },

                                enabled =
                                    !photoLoading &&
                                            userId.isNotBlank(),

                                shape =
                                    RoundedCornerShape(14.dp),

                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor =
                                            ProfileGold,

                                        contentColor =
                                            ProfileBrown
                                    )
                            ) {

                                if (photoLoading) {

                                    CircularProgressIndicator(
                                        modifier =
                                            Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = ProfileBrown
                                    )

                                } else {

                                    FarmNavigationIcon(
                                        type = "camera",
                                        color = ProfileBrown,
                                        modifier =
                                            Modifier.size(19.dp)
                                    )

                                    Spacer(
                                        modifier =
                                            Modifier.width(8.dp)
                                    )

                                    Text(
                                        text = "Ganti Foto Profil",
                                        fontWeight =
                                            FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                // RINGKASAN PETERNAKAN

                Text(
                    text = "Ringkasan Peternakan",
                    color = ProfileGreen,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Statistik hewan ternak Anda",
                    color = ProfileLeaf,
                    fontSize = 12.sp
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                if (uiState.isLoading) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = ProfileLeaf
                    )

                } else if (uiState.error.isNotBlank()) {

                    Text(
                        text = uiState.error,
                        color = ProfileRed,
                        fontSize = 12.sp
                    )

                    TextButton(
                        onClick = {
                            hewanViewModel.getAllHewan()
                        }
                    ) {
                        Text("Coba Lagi")
                    }

                } else {

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        ProfileStatCard(
                            title = "Total Hewan",
                            value = uiState.totalHewan,
                            background = ProfileGreen,
                            foreground = ProfileWhite,
                            iconType = "data",
                            modifier = Modifier.weight(1f)
                        )

                        ProfileStatCard(
                            title = "Tersedia",
                            value = uiState.totalTersedia,
                            background = ProfileSage,
                            foreground = ProfileGreen,
                            iconType = "check",
                            modifier = Modifier.weight(1f)
                        )

                        ProfileStatCard(
                            title = "Terjual",
                            value = uiState.totalTerjual,
                            background = ProfileBrown,
                            foreground = ProfileWhite,
                            iconType = "sold",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                // INFORMASI AKUN

                Text(
                    text = "Informasi Akun",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProfileGreen
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(18.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = ProfileWhite
                    ),

                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {

                        ProfileInformationRow(
                            label = "Username",
                            value = username.ifBlank {
                                "-"
                            }
                        )

                        HorizontalDivider(
                            modifier =
                                Modifier.padding(
                                    vertical = 12.dp
                                ),
                            color = ProfileBorder
                        )

                        ProfileInformationRow(
                            label = "Jenis Akun",
                            value = "Pemilik Peternakan"
                        )

                        HorizontalDivider(
                            modifier =
                                Modifier.padding(
                                    vertical = 12.dp
                                ),
                            color = ProfileBorder
                        )

                        ProfileInformationRow(
                            label = "Status Akun",
                            value = "Aktif"
                        )

                        HorizontalDivider(
                            modifier =
                                Modifier.padding(
                                    vertical = 12.dp
                                ),
                            color = ProfileBorder
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showAboutDialog = true
                                }
                                .padding(vertical = 8.dp),

                            horizontalArrangement =
                                Arrangement.SpaceBetween,

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Text(
                                text = "Tentang TernakKU",
                                color = ProfileGreen,
                                fontWeight =
                                    FontWeight.Medium
                            )

                            Text(
                                text = "\u203A",
                                fontSize = 25.sp,
                                color = ProfileBrown
                            )
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                // TOMBOL LOGOUT

                Button(
                    onClick = {
                        showLogoutDialog = true
                    },

                    enabled = !photoLoading,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),

                    shape = RoundedCornerShape(15.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF9DDD5),
                        contentColor = ProfileRed
                    )
                ) {

                    Text(
                        text = "Keluar dari Akun",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(
                    modifier = Modifier.height(18.dp)
                )
            }

            ProfileFarmFooter()
        }
    }

    // DIALOG FOTO PROFIL

    if (showPhotoDialog) {

        AlertDialog(
            onDismissRequest = {
                showPhotoDialog = false
            },

            containerColor = ProfileWhite,

            title = {
                Text(
                    text = "Foto Profil",
                    fontWeight = FontWeight.Bold,
                    color = ProfileGreen
                )
            },

            text = {

                Column {

                    Text(
                        "Pilih foto profil dari galeri perangkat."
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Button(
                        onClick = {
                            showPhotoDialog = false
                            photoPicker.launch("image/*")
                        },

                        modifier = Modifier.fillMaxWidth(),

                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = ProfileGreen
                            )
                    ) {
                        Text("Pilih dari Galeri")
                    }

                    if (profilePhoto != null) {

                        TextButton(
                            modifier = Modifier.fillMaxWidth(),

                            onClick = {
                                showPhotoDialog = false
                                hapusFotoProfil()
                            }
                        ) {
                            Text(
                                text = "Gunakan Foto Default",
                                color = ProfileRed
                            )
                        }
                    }
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showPhotoDialog = false
                    }
                ) {
                    Text(
                        text = "Batal",
                        color = ProfileBrown
                    )
                }
            }
        )
    }

    // DIALOG LOGOUT

    if (showLogoutDialog) {

        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },

            containerColor = ProfileWhite,

            title = {
                Text(
                    text = "Keluar dari Akun?",
                    fontWeight = FontWeight.Bold,
                    color = ProfileGreen
                )
            },

            text = {
                Text(
                    "Apakah Anda yakin ingin keluar dari TernakKU?"
                )
            },

            confirmButton = {

                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProfileRed
                    )
                ) {
                    Text("Ya, Keluar")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text(
                        text = "Batal",
                        color = ProfileGreen
                    )
                }
            }
        )
    }

    // DIALOG TENTANG APLIKASI

    if (showAboutDialog) {

        AlertDialog(
            onDismissRequest = {
                showAboutDialog = false
            },

            containerColor = ProfileWhite,

            title = {
                Text(
                    text = "Tentang TernakKU",
                    fontWeight = FontWeight.Bold,
                    color = ProfileGreen
                )
            },

            text = {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Image(
                        painter = painterResource(
                            R.drawable.ternak_logo
                        ),

                        contentDescription =
                            "Logo TernakKU",

                        contentScale = ContentScale.Fit,

                        modifier = Modifier.size(100.dp)
                    )

                    Text(
                        text = "TernakKU",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProfileGreen
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text =
                            "TernakKU merupakan aplikasi Android " +
                                    "untuk membantu pemilik peternakan " +
                                    "mengelola data hewan ternak, harga jual, " +
                                    "dan status ketersediaan secara digital.",

                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    Text(
                        text = "UCP 2 PAM 2026",
                        color = ProfileLeaf,
                        fontSize = 12.sp
                    )
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showAboutDialog = false
                    }
                ) {
                    Text(
                        text = "Tutup",
                        color = ProfileGreen
                    )
                }
            }
        )
    }
}

// ==========================================
// HEADER PROFIL
// ==========================================

@Composable
private fun ProfileFarmHeader() {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ProfileCream)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        ) {

            Image(
                painter = painterResource(
                    R.drawable.farm_banner
                ),
                contentDescription = "Peternakan",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(ProfileHeaderCurve())
                    .background(ProfileGold)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(ProfileHeaderCurve())
                    .background(ProfileCream)
            )

            FarmDecorativeLeaves(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(95.dp),
                color = ProfileGreen
            )

            FarmDecorativeLeaves(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(95.dp),
                color = ProfileLeaf,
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
                    .width(165.dp)
                    .height(100.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ProfileLeaf,
                            ProfileGreen
                        )
                    )
                )
        ) {

            FarmDecorativeLeaves(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(95.dp),
                color = ProfileSage.copy(alpha = 0.35f),
                mirrored = true
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .border(
                            1.dp,
                            ProfileSage,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    FarmNavigationIcon(
                        type = "profile",
                        color = ProfileWhite
                    )
                }

                Spacer(
                    modifier = Modifier.width(13.dp)
                )

                Column {

                    Text(
                        text = "Profil Saya",
                        color = ProfileWhite,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Kelola informasi akun Anda",
                        color = ProfileSage,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

// LENGKUNGAN HEADER



// ==========================================
// KARTU STATISTIK
// ==========================================

@Composable
private fun ProfileStatCard(
    title: String,
    value: Int,
    background: Color,
    foreground: Color,
    iconType: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier.height(118.dp),

        shape = RoundedCornerShape(17.dp),

        colors = CardDefaults.cardColors(
            containerColor = background
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Box(
            modifier = Modifier.fillMaxSize()
        ) {

            FarmDecorativeLeaves(
                color = foreground.copy(alpha = 0.22f),

                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(65.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),

                verticalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    FarmNavigationIcon(
                        type = iconType,
                        color = foreground,
                        modifier = Modifier.size(19.dp)
                    )

                    Spacer(
                        modifier = Modifier.width(4.dp)
                    )

                    Text(
                        text = title,
                        color = foreground,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(
                    verticalAlignment =
                        Alignment.Bottom
                ) {

                    Text(
                        text = value.toString(),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = foreground
                    )

                    Spacer(
                        modifier = Modifier.width(4.dp)
                    )

                    Text(
                        text = "ekor",
                        fontSize = 10.sp,
                        color = foreground,
                        modifier =
                            Modifier.padding(bottom = 5.dp)
                    )
                }

                Text(
                    text = "Data ternak",
                    color = foreground.copy(alpha = 0.8f),
                    fontSize = 9.sp
                )
            }
        }
    }
}

// ==========================================
// INFORMASI AKUN
// ==========================================

@Composable
private fun ProfileInformationRow(
    label: String,
    value: String
) {

    Column {

        Text(
            text = label,
            color = ProfileLeaf,
            fontSize = 12.sp
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = value,
            color = ProfileGreen,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// ==========================================
// FOOTER
// ==========================================

@Composable
private fun ProfileFarmFooter() {

    Column(
        modifier = Modifier.fillMaxWidth(),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Image(
            painter = painterResource(
                R.drawable.farm_footer
            ),

            contentDescription =
                "Ilustrasi peternakan",

            contentScale = ContentScale.Crop,

            modifier = Modifier
                .fillMaxWidth()
                .height(95.dp)
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Text(
            text = "TernakKU",
            color = ProfileGreen,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Kelola ternak dengan mudah",
            color = ProfileLeaf,
            fontSize = 11.sp
        )

        Spacer(
            modifier = Modifier.height(18.dp)
        )
    }
}

// ==========================================
// BOTTOM NAVIGATION
// ==========================================

@Composable
private fun ProfileBottomNavigation(
    onBeranda: () -> Unit,
    onDataHewan: () -> Unit,
    onTambahHewan: () -> Unit,
    onProfile: () -> Unit
) {

    Surface(
        color = ProfileGreen,

        shape = RoundedCornerShape(
            topStart = 23.dp,
            topEnd = 23.dp
        ),

        shadowElevation = 8.dp
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal = 8.dp,
                    vertical = 8.dp
                ),

            horizontalArrangement =
                Arrangement.SpaceEvenly
        ) {

            ProfileNavItem(
                label = "Beranda",
                iconType = "home",
                selected = false,
                onClick = onBeranda,
                modifier = Modifier.weight(1f)
            )

            ProfileNavItem(
                label = "Data Hewan",
                iconType = "data",
                selected = false,
                onClick = onDataHewan,
                modifier = Modifier.weight(1f)
            )

            ProfileNavItem(
                label = "Tambah",
                iconType = "add",
                selected = false,
                onClick = onTambahHewan,
                modifier = Modifier.weight(1f)
            )

            ProfileNavItem(
                label = "Profil",
                iconType = "profile",
                selected = true,
                onClick = onProfile,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ProfileNavItem(
    label: String,
    iconType: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val foreground = if (selected) {
        ProfileGreen
    } else {
        ProfileWhite
    }

    Column(
        modifier = modifier
            .padding(horizontal = 3.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(
                if (selected) {
                    ProfileSage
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

        FarmNavigationIcon(
            type = iconType,
            color = foreground
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = label,
            color = foreground,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

private class ProfileHeaderCurve : Shape {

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
