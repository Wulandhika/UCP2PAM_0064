package com.example.ternakku.utils

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ternakku.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val LocalProfileUserId = compositionLocalOf { "" }

@Composable
fun ProfileAvatar(
    modifier: Modifier = Modifier,
    userId: String = LocalProfileUserId.current,
    contentDescription: String? = "Foto profil pengguna",
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var photo by remember(userId) {
        mutableStateOf<Bitmap?>(null)
    }

    var refreshKey by remember {
        mutableIntStateOf(0)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshKey++
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(userId, refreshKey) {
        photo = if (userId.isNotBlank()) {
            withContext(Dispatchers.IO) {
                ProfilePhotoStorage.loadPhoto(
                    context,
                    userId
                )
            }
        } else {
            null
        }
    }

    val bitmap = photo

    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier.clip(CircleShape)
        )
    } else {
        Image(
            painter = painterResource(
                R.drawable.avatar_default
            ),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier.clip(CircleShape)
        )
    }
}