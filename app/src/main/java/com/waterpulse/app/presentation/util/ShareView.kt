package com.waterpulse.app.presentation.util

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.AbstractComposeView

class ShareView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AbstractComposeView(context, attrs, defStyleAttr) {

    private var composableContent: @Composable (() -> Unit)? = null
    private var viewWidth = 0
    private var viewHeight = 0


    fun setContent(content: @Composable () -> Unit) {
        this.composableContent = content
        requestLayout()
    }

    fun setDimensions(height: Int, width: Int){
        Log.e("SET_DIMS", height.toString())
        viewHeight = height
        viewWidth = width
    }

    @Composable
    override fun Content() {
        composableContent?.let {


                it()
            }

    }

    fun captureAndShare(text: String) {
        if (viewWidth > 0 && viewHeight > 0) {
            val bitmap = ImageUtils.generateShareImage(this, viewHeight)
            ShareUtils.shareImageToOthers(context, text, bitmap)
        } else {
            Log.e("ShareView", "View has zero width or height!")
        }
    }
}
