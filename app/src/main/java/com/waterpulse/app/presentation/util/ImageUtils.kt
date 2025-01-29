package com.waterpulse.app.presentation.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View

class ImageUtils {

    companion object{
        fun generateShareImage(view: View, height: Int): Bitmap {

            val width = view.width
            val b = Bitmap.createBitmap(
                width,
                height,
                Bitmap.Config.ARGB_8888
            )
            val c = Canvas(b)
            view.layout(
                view.left,
                view.top,
                view.right,
                view.bottom
            )
            view.draw(c)
            return b
        }

    }
}