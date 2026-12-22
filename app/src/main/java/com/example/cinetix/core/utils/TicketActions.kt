package com.example.cinetix.core.utils

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream

object TicketActions {

    fun shareTicket(context: Context, payload: String, bookingRef: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "CineTix Ticket ($bookingRef)")
            putExtra(Intent.EXTRA_TEXT, payload)
        }
        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, "Share CineTix Ticket"))
        }.onFailure {
            Toast.makeText(context, "Unable to open share sheet.", Toast.LENGTH_SHORT).show()
        }
    }

    fun saveTicketQr(context: Context, bitmap: Bitmap?, bookingRef: String) {
        if (bitmap == null) {
            Toast.makeText(context, "QR code not ready yet.", Toast.LENGTH_SHORT).show()
            return
        }
        val fileName = "CineTix_${bookingRef.replace(Regex("[^A-Za-z0-9_-]"), "_")}.png"
        val saved = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/CineTix")
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    true
                } else {
                    false
                }
            } else {
                val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "CineTix").apply { mkdirs() }
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                true
            }
        }.getOrDefault(false)

        val message = if (saved) "Ticket QR saved to Pictures/CineTix" else "Could not save QR image"
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
