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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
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

private class FarmWaveShape : Shape {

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
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit
) {

    val uiState by authViewModel.uiState
        .collectAsStateWithLifecycle()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) {
            onLoginSuccess()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .safeDrawingPadding()
            .imePadding()
    ) {

        val screenHeight = maxHeight

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = screenHeight),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Banner dan logo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(205.dp)
                        .clip(FarmWaveShape())
                        .background(EarthBrown)
                ) {

                    Image(
                        painter = painterResource(
                            R.drawable.farm_banner
                        ),
                        contentDescription = "Peternakan",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(198.dp)
                            .clip(FarmWaveShape())
                    )
                }

                // Dekorasi daun kiri
                Canvas(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .size(78.dp)
                ) {

                    val leaf = Path().apply {
                        moveTo(0f, size.height)

                        quadraticTo(
                            size.width * 0.1f,
                            size.height * 0.2f,
                            size.width * 0.9f,
                            0f
                        )

                        quadraticTo(
                            size.width,
                            size.height * 0.7f,
                            0f,
                            size.height
                        )

                        close()
                    }

                    drawPath(
                        path = leaf,
                        color = LeafGreen.copy(alpha = 0.18f)
                    )
                }

                // Dekorasi daun kanan
                Canvas(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(65.dp)
                ) {

                    val leaf = Path().apply {
                        moveTo(size.width, size.height)

                        quadraticTo(
                            size.width * 0.9f,
                            size.height * 0.2f,
                            0f,
                            0f
                        )

                        quadraticTo(
                            0f,
                            size.height * 0.7f,
                            size.width,
                            size.height
                        )

                        close()
                    }

                    drawPath(
                        path = leaf,
                        color = LeafGreen.copy(alpha = 0.18f)
                    )
                }

                // Logo berada di antara banner dan form
                Image(
                    painter = painterResource(
                        R.drawable.ternak_logo
                    ),
                    contentDescription = "Logo TernakKU",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .width(240.dp)
                        .height(160.dp)
                )
            }

            // Form login
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Selamat Datang Kembali",
                    color = DarkForest,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Masuk ke akun TernakKU untuk mengelola data ternak dengan lebih mudah.",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(26.dp))

                // Input email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = {
                        Text("Masukkan email")
                    },
                    leadingIcon = {
                        FarmEmailIcon()
                    },
                    singleLine = true,
                    enabled = !uiState.isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = SoftBrown.copy(
                            alpha = 0.55f
                        ),
                        focusedContainerColor = WarmWhite,
                        unfocusedContainerColor = WarmWhite,
                        cursorColor = ForestGreen,
                        focusedTextColor = TextDark,
                        unfocusedTextColor = TextDark
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Input password
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = {
                        Text("Masukkan password")
                    },
                    leadingIcon = {
                        FarmLockIcon()
                    },
                    singleLine = true,
                    enabled = !uiState.isLoading,
                    visualTransformation =
                        if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    trailingIcon = {
                        TextButton(
                            onClick = {
                                passwordVisible =
                                    !passwordVisible
                            }
                        ) {
                            Text(
                                text = if (passwordVisible) {
                                    "Tutup"
                                } else {
                                    "Lihat"
                                },
                                color = EarthBrown,
                                fontSize = 12.sp
                            )
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = SoftBrown.copy(
                            alpha = 0.55f
                        ),
                        focusedContainerColor = WarmWhite,
                        unfocusedContainerColor = WarmWhite,
                        cursorColor = ForestGreen,
                        focusedTextColor = TextDark,
                        unfocusedTextColor = TextDark
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Pesan kesalahan
                if (uiState.error.isNotBlank()) {

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        color = ErrorRed.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = uiState.error,
                            color = ErrorRed,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Tombol masuk
                Button(
                    onClick = {
                        authViewModel.login(email, password)
                    },
                    enabled = !uiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreen,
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

                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                text = "Masuk",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(
                                    Alignment.Center
                                )
                            )

                            Text(
                                text = "\u2192",
                                fontSize = 25.sp,
                                modifier = Modifier.align(
                                    Alignment.CenterEnd
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Pembatas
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

                Spacer(modifier = Modifier.height(18.dp))

                // Tombol daftar akun
                OutlinedButton(
                    onClick = {
                        authViewModel.resetMessage()
                        onRegisterClick()
                    },
                    enabled = !uiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.5.dp,
                        color = EarthBrown
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = EarthBrown
                    )
                ) {

                    Text(
                        text = "Daftar Akun Baru",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 12.dp)
            )

            // Ilustrasi peternakan di bawah
            Image(
                painter = painterResource(
                    R.drawable.farm_footer
                ),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f)
            )
        }
    }
}

@Composable
private fun FarmEmailIcon() {

    Canvas(
        modifier = Modifier.size(22.dp)
    ) {

        val stroke = 1.8.dp.toPx()

        drawRoundRect(
            color = ForestGreen,
            topLeft = androidx.compose.ui.geometry.Offset(
                stroke,
                size.height * 0.18f
            ),
            size = Size(
                size.width - stroke * 2,
                size.height * 0.65f
            ),
            cornerRadius =
                androidx.compose.ui.geometry.CornerRadius(
                    3.dp.toPx()
                ),
            style =
                androidx.compose.ui.graphics.drawscope.Stroke(
                    stroke
                )
        )

        val path = Path().apply {
            moveTo(stroke, size.height * 0.24f)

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
            color = ForestGreen,
            style =
                androidx.compose.ui.graphics.drawscope.Stroke(
                    stroke
                )
        )
    }
}

@Composable
private fun FarmLockIcon() {

    Canvas(
        modifier = Modifier.size(22.dp)
    ) {

        val stroke = 1.8.dp.toPx()

        drawRoundRect(
            color = ForestGreen,
            topLeft = androidx.compose.ui.geometry.Offset(
                size.width * 0.15f,
                size.height * 0.43f
            ),
            size = Size(
                size.width * 0.7f,
                size.height * 0.49f
            ),
            cornerRadius =
                androidx.compose.ui.geometry.CornerRadius(
                    3.dp.toPx()
                ),
            style =
                androidx.compose.ui.graphics.drawscope.Stroke(
                    stroke
                )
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
            color = ForestGreen,
            style =
                androidx.compose.ui.graphics.drawscope.Stroke(
                    stroke
                )
        )
    }
}