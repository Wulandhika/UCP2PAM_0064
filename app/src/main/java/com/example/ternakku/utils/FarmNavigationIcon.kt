package com.example.ternakku.utils

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

// ==========================================
// FARM NAVIGATION ICON
// ==========================================

@Composable
fun FarmNavigationIcon(
    type: String,
    color: Color,
    modifier: Modifier = Modifier
) {

    Canvas(
        modifier = modifier.size(25.dp)
    ) {

        val w = size.width
        val h = size.height
        val line = 1.6.dp.toPx()

        when (type) {

            // ==================================
            // IKON BERANDA
            // ==================================

            "home" -> {

                val path = Path().apply {

                    moveTo(w * 0.08f, h * 0.44f)
                    lineTo(w * 0.50f, h * 0.08f)
                    lineTo(w * 0.92f, h * 0.44f)

                    moveTo(w * 0.22f, h * 0.37f)
                    lineTo(w * 0.22f, h * 0.91f)
                    lineTo(w * 0.78f, h * 0.91f)
                    lineTo(w * 0.78f, h * 0.37f)

                    moveTo(w * 0.42f, h * 0.91f)
                    lineTo(w * 0.42f, h * 0.63f)
                    lineTo(w * 0.58f, h * 0.63f)
                    lineTo(w * 0.58f, h * 0.91f)
                }

                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(
                        width = line,
                        cap = StrokeCap.Round
                    )
                )
            }

            // ==================================
            // IKON DATA HEWAN
            // ==================================

            "data" -> {

                // Kepala hewan

                drawOval(
                    color = color,
                    topLeft = Offset(
                        w * 0.23f,
                        h * 0.22f
                    ),
                    size = Size(
                        w * 0.54f,
                        h * 0.67f
                    ),
                    style = Stroke(line)
                )

                // Telinga kiri

                drawOval(
                    color = color,
                    topLeft = Offset(
                        w * 0.03f,
                        h * 0.17f
                    ),
                    size = Size(
                        w * 0.25f,
                        h * 0.20f
                    ),
                    style = Stroke(line)
                )

                // Telinga kanan

                drawOval(
                    color = color,
                    topLeft = Offset(
                        w * 0.72f,
                        h * 0.17f
                    ),
                    size = Size(
                        w * 0.25f,
                        h * 0.20f
                    ),
                    style = Stroke(line)
                )

                // Mata kiri

                drawCircle(
                    color = color,
                    radius = w * 0.035f,
                    center = Offset(
                        w * 0.39f,
                        h * 0.44f
                    )
                )

                // Mata kanan

                drawCircle(
                    color = color,
                    radius = w * 0.035f,
                    center = Offset(
                        w * 0.61f,
                        h * 0.44f
                    )
                )

                // Moncong

                drawOval(
                    color = color,
                    topLeft = Offset(
                        w * 0.34f,
                        h * 0.60f
                    ),
                    size = Size(
                        w * 0.32f,
                        h * 0.19f
                    ),
                    style = Stroke(line)
                )
            }

            // ==================================
            // IKON TAMBAH
            // ==================================

            "add" -> {

                drawCircle(
                    color = color,
                    radius = w * 0.40f,
                    style = Stroke(line)
                )

                drawLine(
                    color = color,
                    start = Offset(
                        w * 0.30f,
                        h * 0.50f
                    ),
                    end = Offset(
                        w * 0.70f,
                        h * 0.50f
                    ),
                    strokeWidth = line,
                    cap = StrokeCap.Round
                )

                drawLine(
                    color = color,
                    start = Offset(
                        w * 0.50f,
                        h * 0.30f
                    ),
                    end = Offset(
                        w * 0.50f,
                        h * 0.70f
                    ),
                    strokeWidth = line,
                    cap = StrokeCap.Round
                )
            }

            // ==================================
            // IKON PROFIL
            // ==================================

            "profile" -> {

                drawCircle(
                    color = color,
                    radius = w * 0.17f,
                    center = Offset(
                        w * 0.50f,
                        h * 0.27f
                    ),
                    style = Stroke(line)
                )

                val body = Path().apply {

                    moveTo(
                        w * 0.15f,
                        h * 0.88f
                    )

                    cubicTo(
                        w * 0.15f,
                        h * 0.48f,
                        w * 0.85f,
                        h * 0.48f,
                        w * 0.85f,
                        h * 0.88f
                    )

                    close()
                }

                drawPath(
                    path = body,
                    color = color,
                    style = Stroke(line)
                )
            }

            // ==================================
            // IKON CHECK / TERSEDIA
            // ==================================

            "check" -> {

                drawCircle(
                    color = color,
                    radius = w * 0.40f,
                    style = Stroke(line)
                )

                drawLine(
                    color = color,
                    start = Offset(
                        w * 0.30f,
                        h * 0.50f
                    ),
                    end = Offset(
                        w * 0.45f,
                        h * 0.65f
                    ),
                    strokeWidth = line,
                    cap = StrokeCap.Round
                )

                drawLine(
                    color = color,
                    start = Offset(
                        w * 0.45f,
                        h * 0.65f
                    ),
                    end = Offset(
                        w * 0.72f,
                        h * 0.36f
                    ),
                    strokeWidth = line,
                    cap = StrokeCap.Round
                )
            }

            // ==================================
            // IKON TERJUAL
            // ==================================

            "sold" -> {

                val cart = Path().apply {

                    moveTo(w * 0.04f, h * 0.12f)
                    lineTo(w * 0.18f, h * 0.12f)
                    lineTo(w * 0.32f, h * 0.68f)
                    lineTo(w * 0.78f, h * 0.68f)
                    lineTo(w * 0.92f, h * 0.30f)
                    lineTo(w * 0.23f, h * 0.30f)
                }

                drawPath(
                    path = cart,
                    color = color,
                    style = Stroke(
                        width = line,
                        cap = StrokeCap.Round
                    )
                )

                drawCircle(
                    color = color,
                    radius = w * 0.06f,
                    center = Offset(
                        w * 0.38f,
                        h * 0.87f
                    )
                )

                drawCircle(
                    color = color,
                    radius = w * 0.06f,
                    center = Offset(
                        w * 0.73f,
                        h * 0.87f
                    )
                )
            }

            // ==================================
            // IKON KAMERA
            // ==================================

            "camera" -> {

                val camera = Path().apply {

                    moveTo(w * 0.08f, h * 0.30f)
                    lineTo(w * 0.30f, h * 0.30f)
                    lineTo(w * 0.38f, h * 0.17f)
                    lineTo(w * 0.62f, h * 0.17f)
                    lineTo(w * 0.70f, h * 0.30f)
                    lineTo(w * 0.92f, h * 0.30f)
                    lineTo(w * 0.92f, h * 0.85f)
                    lineTo(w * 0.08f, h * 0.85f)

                    close()
                }

                drawPath(
                    path = camera,
                    color = color,
                    style = Stroke(line)
                )

                drawCircle(
                    color = color,
                    radius = w * 0.18f,
                    center = Offset(
                        w * 0.50f,
                        h * 0.56f
                    ),
                    style = Stroke(line)
                )
            }
        }
    }
}

// ==========================================
// ORNAMEN DAUN MODERN FARM PREMIUM
// ==========================================

@Composable
fun FarmDecorativeLeaves(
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
