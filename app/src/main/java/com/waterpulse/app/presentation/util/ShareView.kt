package com.waterpulse.app.presentation.util

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.AbstractComposeView

class ShareView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AbstractComposeView(context, attrs, defStyleAttr) {

    private var composableContent: @Composable (() -> Unit)? = null
    private var viewWidth = 0
    private var viewHeight = 0

    init {
        visibility = View.INVISIBLE
        alpha = 0f
    }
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
        Box(
            modifier = Modifier.fillMaxSize().background(Color.Transparent)
        ) {
            composableContent?.let {
                it()
            }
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
