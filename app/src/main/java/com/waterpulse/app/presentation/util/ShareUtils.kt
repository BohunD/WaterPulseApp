package com.waterpulse.app.presentation.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

class ShareUtils {

    companion object {
        private fun saveBitmapAndGetUri(context: Context, bitmap: Bitmap): Uri? {
            val file = File(context.cacheDir, "shared_image.jpg")
            var out: OutputStream? = null
            try {
                out = FileOutputStream(file)
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
                out.flush()
                out.close()
            } catch (e: Exception) {
                e.printStackTrace()
                return null
            }
            return FileProvider.getUriForFile(
                context, "${context.packageName}.provider", file
            )
        }

        fun shareImageToOthers(context: Context, text: String?, bitmap: Bitmap?) {
            val imageUri: Uri? = bitmap?.let { saveBitmapAndGetUri(context, it) }
            val chooserIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_TEXT, text)
                putExtra(Intent.EXTRA_STREAM, imageUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try {
                context.startActivity(Intent.createChooser(chooserIntent, "Share via"))
                imageUri?.let { deleteImageFromGallery(context, it) }
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }

        private fun deleteImageFromGallery(context: Context, imageUri: Uri) {
            val file = File(imageUri.path ?: return)
            if (file.exists()) {
                if (file.delete()) {
                    context.contentResolver.delete(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        MediaStore.Images.Media.DATA + "=?",
                        arrayOf(file.absolutePath)
                    )
                }
            }
        }
    }
}
