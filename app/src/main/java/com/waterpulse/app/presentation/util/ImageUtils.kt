package com.waterpulse.app.presentation.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.Log
import android.view.View

class ImageUtils {

    companion object{
        fun generateShareImage(view: View, height: Int): Bitmap {

            Log.e("HEIGHT_BITMAP", height.toString())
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