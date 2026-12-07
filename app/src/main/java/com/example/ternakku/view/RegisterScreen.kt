package com.example.ternakku.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.R
import com.example.ternakku.ui.theme.*
import com.example.ternakku.viewmodel.AuthViewModel


// Bentuk gelombang pada banner
private class RegisterWaveShape : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {

        val width = size.width
        val height = size.height

        val path = Path().apply {

            moveTo(0f, 0f)
            lineTo(width, 0f)
            lineTo(width, height * 0.82f)

            cubicTo(
                width * 0.72f, height * 1.08f,
                width * 0.55f, height * 1.02f,
                width * 0.35f, height * 0.88f
            )

            quadraticTo(
                width * 0.15f, height * 0.73f,
                0f, height * 0.94f
            )

            close()
        }

        return Outline.Generic(path)
    }
}


@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onLoginClick: () -> Unit
) {

    val uiState by authViewModel.uiState
        .collectAsStateWithLifecycle()

    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    var confirmPasswordVisible by remember {
        mutableStateOf(false)
    }

    var localError by remember {
        mutableStateOf("")
    }

    LaunchedEffect(uiState.isRegistered) {

        if (uiState.isRegistered) {
            authViewModel.resetMessage()
            onRegisterSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // =========================
        // BANNER DAN LOGO
        // =========================

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        ) {

            // Lapisan gelombang coklat
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(184.dp)
                    .clip(RegisterWaveShape())
                    .background(EarthBrown)
            )

            // Lapisan gelombang hijau
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(177.dp)
                    .clip(RegisterWaveShape())
                    .background(LeafGreen)
            )

            // Foto rumah peternakan
            Image(
                painter = painterResource(
                    R.drawable.register_banner
                ),
                contentDescription = "Rumah peternakan",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(169.dp)
                    .clip(RegisterWaveShape())
            )

            // Tombol kembali
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp),
                shape = RoundedCornerShape(14.dp),
                color = Cream.copy(alpha = 0.94f)
            ) {

                IconButton(
                    enabled = !uiState.isLoading,
                    onClick = {
                        authViewModel.resetMessage()
                        onLoginClick()
                    }
                ) {
                    Text(
                        text = "\u2190",
                        color = DarkForest,
                        fontSize = 25.sp
                    )
                }
            }

            // Dekorasi daun kiri
            RegisterLeafDecoration(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(80.dp)
            )

            // Dekorasi daun kanan
            RegisterLeafDecoration(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(70.dp),
                mirrored = true
            )

            // Logo TernakKU
            Image(
                painter = painterResource(
                    R.drawable.ternak_logo
                ),
                contentDescription = "Logo TernakKU",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .width(220.dp)
                    .height(147.dp)
            )
        }


        // =========================
        // JUDUL REGISTRASI
        // =========================

        Text(
            text = "Buat Akun Baru",
            color = DarkForest,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Mulai perjalanan mengelola ternakmu.",
            color = TextSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(22.dp))


        // =========================
        // FORM REGISTRASI
        // =========================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Username
            ModernRegisterField(
                value = username,
                onValueChange = {
                    username = it
                    localError = ""
                    authViewModel.resetMessage()
                },
                placeholder = "Username",
                iconType = "user",
                enabled = !uiState.isLoading
            )

            // Email
            ModernRegisterField(
                value = email,
                onValueChange = {
                    email = it
                    localError = ""
                    authViewModel.resetMessage()
                },
                placeholder = "Email",
                iconType = "email",
                keyboardType = KeyboardType.Email,
                enabled = !uiState.isLoading
            )

            // Password
            ModernRegisterField(
                value = password,
                onValueChange = {
                    password = it
                    localError = ""
                    authViewModel.resetMessage()
                },
                placeholder = "Password",
                iconType = "lock",
                keyboardType = KeyboardType.Password,
                isPassword = true,
                passwordVisible = passwordVisible,
                onTogglePassword = {
                    passwordVisible = !passwordVisible
                },
                enabled = !uiState.isLoading
            )

            // Konfirmasi password
            ModernRegisterField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    localError = ""
                    authViewModel.resetMessage()
                },
                placeholder = "Konfirmasi Password",
                iconType = "lock",
                keyboardType = KeyboardType.Password,
                isPassword = true,
                passwordVisible = confirmPasswordVisible,
                onTogglePassword = {
                    confirmPasswordVisible =
                        !confirmPasswordVisible
                },
                enabled = !uiState.isLoading
            )

            // Informasi password
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "\u24D8",
                    fontSize = 18.sp,
                    color = EarthBrown
                )

                Spacer(modifier = Modifier.width(7.dp))

                Text(
                    text = "Password minimal 8 karakter.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }


            // =========================
            // PESAN ERROR
            // =========================

            val errorMessage = localError.ifBlank {
                uiState.error
            }

            if (errorMessage.isNotBlank()) {

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ErrorRed.copy(alpha = 0.08f)
                ) {

                    Text(
                        text = errorMessage,
                        color = ErrorRed,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))


            // =========================
            // TOMBOL DAFTAR
            // =========================

            Button(
                onClick = {

                    authViewModel.resetMessage()

                    when {

                        confirmPassword.isBlank() -> {
                            localError =
                                "Konfirmasi password wajib diisi"
                        }

                        password != confirmPassword -> {
                            localError =
                                "Konfirmasi password tidak sesuai"
                        }

                        else -> {

                            localError = ""

                            authViewModel.register(
                                username = username,
                                email = email,
                                password = password
                            )
                        }
                    }
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EarthBrown,
                    contentColor = PureWhite
                )
            ) {

                if (uiState.isLoading) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = PureWhite,
                        strokeWidth = 2.dp
                    )

                } else {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {

                        RegisterFieldIcon(
                            iconType = "user",
                            tint = PureWhite
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = "Daftar Akun",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }


            // =========================
            // PEMBATAS
            // =========================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = BorderColor
                )

                Text(
                    text = "atau",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(
                        horizontal = 16.dp
                    )
                )

                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = BorderColor
                )
            }


            // =========================
            // KEMBALI KE LOGIN
            // =========================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Sudah punya akun?",
                    fontSize = 14.sp,
                    color = TextSecondary
                )

                TextButton(
                    enabled = !uiState.isLoading,
                    onClick = {
                        authViewModel.resetMessage()
                        onLoginClick()
                    }
                ) {

                    Text(
                        text = "Masuk",
                        color = ForestGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }


        // =========================
        // FOOTER PETERNAKAN
        // =========================

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {

            Image(
                painter = painterResource(
                    R.drawable.register_footer
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Efek transisi agar gambar menyatu
            // dengan background krem
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(65.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Cream,
                                Cream.copy(alpha = 0.65f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}


// =========================
// KOMPONEN INPUT REGISTER
// =========================

@Composable
private fun ModernRegisterField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    iconType: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: () -> Unit = {},
    enabled: Boolean = true
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,

        placeholder = {
            Text(
                text = placeholder,
                color = TextSecondary,
                fontSize = 14.sp
            )
        },

        leadingIcon = {
            RegisterFieldIcon(
                iconType = iconType
            )
        },

        trailingIcon = if (isPassword) {
            {
                TextButton(
                    onClick = onTogglePassword,
                    enabled = enabled
                ) {

                    Text(
                        text = if (passwordVisible) {
                            "Tutup"
                        } else {
                            "Lihat"
                        },
                        color = EarthBrown,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            null
        },

        singleLine = true,
        enabled = enabled,

        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),

        visualTransformation =
            if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },

        shape = RoundedCornerShape(16.dp),

        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ForestGreen,
            unfocusedBorderColor = LeafGreen.copy(
                alpha = 0.55f
            ),
            focusedContainerColor = WarmWhite,
            unfocusedContainerColor = WarmWhite,
            focusedTextColor = TextDark,
            unfocusedTextColor = TextDark,
            cursorColor = ForestGreen
        ),

        modifier = Modifier.fillMaxWidth()
    )
}


// =========================
// IKON USER, EMAIL, PASSWORD
// =========================

@Composable
private fun RegisterFieldIcon(
    iconType: String,
    tint: Color = ForestGreen
) {

    Canvas(
        modifier = Modifier.size(22.dp)
    ) {

        val stroke = 1.8.dp.toPx()

        when (iconType) {

            "user" -> {

                drawCircle(
                    color = tint,
                    radius = size.width * 0.19f,
                    center = Offset(
                        size.width * 0.5f,
                        size.height * 0.25f
                    ),
                    style = Stroke(stroke)
                )

                val path = Path().apply {

                    moveTo(
                        size.width * 0.13f,
                        size.height * 0.91f
                    )

                    quadraticTo(
                        size.width * 0.13f,
                        size.height * 0.51f,
                        size.width * 0.5f,
                        size.height * 0.51f
                    )

                    quadraticTo(
                        size.width * 0.87f,
                        size.height * 0.51f,
                        size.width * 0.87f,
                        size.height * 0.91f
                    )

                    close()
                }

                drawPath(
                    path = path,
                    color = tint,
                    style = Stroke(stroke)
                )
            }

            "email" -> {

                drawRoundRect(
                    color = tint,
                    topLeft = Offset(
                        stroke,
                        size.height * 0.18f
                    ),
                    size = Size(
                        size.width - stroke * 2,
                        size.height * 0.65f
                    ),
                    cornerRadius = CornerRadius(
                        3.dp.toPx()
                    ),
                    style = Stroke(stroke)
                )

                val path = Path().apply {

                    moveTo(
                        stroke,
                        size.height * 0.24f
                    )

                    lineTo(
                        size.width / 2,
                        size.height * 0.56f
                    )

                    lineTo(
                        size.width - stroke,
                        size.height * 0.24f
                    )
                }

                drawPath(
                    path = path,
                    color = tint,
                    style = Stroke(stroke)
                )
            }

            "lock" -> {

                drawRoundRect(
                    color = tint,
                    topLeft = Offset(
                        size.width * 0.15f,
                        size.height * 0.43f
                    ),
                    size = Size(
                        size.width * 0.7f,
                        size.height * 0.49f
                    ),
                    cornerRadius = CornerRadius(
                        3.dp.toPx()
                    ),
                    style = Stroke(stroke)
                )

                val path = Path().apply {

                    moveTo(
                        size.width * 0.3f,
                        size.height * 0.43f
                    )

                    lineTo(
                        size.width * 0.3f,
                        size.height * 0.24f
                    )

                    quadraticTo(
                        size.width * 0.5f,
                        -size.height * 0.08f,
                        size.width * 0.7f,
                        size.height * 0.24f
                    )

                    lineTo(
                        size.width * 0.7f,
                        size.height * 0.43f
                    )
                }

                drawPath(
                    path = path,
                    color = tint,
                    style = Stroke(stroke)
                )
            }
        }
    }
}


// =========================
// DEKORASI DAUN
// =========================

@Composable
private fun RegisterLeafDecoration(
    modifier: Modifier = Modifier,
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

            moveTo(x(0.05f), h)

            quadraticTo(
                x(0.25f), h * 0.45f,
                x(0.8f), h * 0.08f
            )
        }

        drawPath(
            path = stem,
            color = LeafGreen.copy(alpha = 0.32f),
            style = Stroke(2.dp.toPx())
        )

        val leaf1 = Path().apply {

            moveTo(x(0.25f), h * 0.65f)

            quadraticTo(
                x(0.02f), h * 0.15f,
                x(0.36f), h * 0.05f
            )

            quadraticTo(
                x(0.48f), h * 0.4f,
                x(0.25f), h * 0.65f
            )

            close()
        }

        val leaf2 = Path().apply {

            moveTo(x(0.4f), h * 0.43f)

            quadraticTo(
                x(0.7f), h * 0.05f,
                x(0.97f), h * 0.2f
            )

            quadraticTo(
                x(0.8f), h * 0.62f,
                x(0.4f), h * 0.43f
            )

            close()
        }

        val leaf3 = Path().apply {

            moveTo(x(0.17f), h * 0.8f)

            quadraticTo(
                x(0.48f), h * 0.5f,
                x(0.7f), h * 0.73f
            )

            quadraticTo(
                x(0.45f), h * 0.95f,
                x(0.17f), h * 0.8f
            )

            close()
        }

        drawPath(
            path = leaf1,
            color = LeafGreen.copy(alpha = 0.24f)
        )

        drawPath(
            path = leaf2,
            color = LeafGreen.copy(alpha = 0.20f)
        )

        drawPath(
            path = leaf3,
            color = LeafGreen.copy(alpha = 0.18f)
        )
    }
}