package com.example.ternakku.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.security.MessageDigest

object ProfilePhotoStorage {

    private fun getPhotoFile(
        context: Context,
        userId: String
    ): File {

        val key = MessageDigest
            .getInstance("SHA-256")
            .digest(userId.toByteArray(Charsets.UTF_8))
            .joinToString("") {
                "%02x".format(it.toInt() and 0xff)
            }

        val folder = File(
            context.filesDir,
            "profile_photos"
        )

        folder.mkdirs()

        return File(folder, "$key.jpg")
    }

    fun loadPhoto(
        context: Context,
        userId: String
    ): Bitmap? {

        return BitmapFactory.decodeFile(
            getPhotoFile(context, userId).absolutePath
        )
    }

    fun savePhoto(
        context: Context,
        userId: String,
        uri: Uri
    ) {

        require(userId.isNotBlank())

        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }

        require(bounds.outWidth > 0 && bounds.outHeight > 0) {
            "Gambar tidak dapat dibaca."
        }

        var sample = 1

        while (
            bounds.outWidth / sample > 1024 ||
            bounds.outHeight / sample > 1024
        ) {
            sample *= 2
        }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
        }

        val bitmap = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: error("Gambar tidak dapat dibuka.")

        val file = getPhotoFile(context, userId)
        val temp = File(file.parentFile, "${file.name}.tmp")

        try {
            temp.outputStream().use {
                check(bitmap.compress(
                    Bitmap.CompressFormat.JPEG, 85, it
                ))
            }

            check(temp.renameTo(file)) {
                "Foto profil gagal disimpan."
            }
        } finally {
            bitmap.recycle()
            temp.delete()
        }
    }

    fun removePhoto(
        context: Context,
        userId: String
    ) {
        val file = getPhotoFile(context, userId)
        check(!file.exists() || file.delete()) {
            "Foto profil gagal dihapus."
        }
    }
}