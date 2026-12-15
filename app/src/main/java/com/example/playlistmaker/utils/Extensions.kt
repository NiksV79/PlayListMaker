package com.example.playlistmaker.utils

import android.R
import android.content.Context
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

fun Context.toastLong(text: String) {
    Toast.makeText(this, text, Toast.LENGTH_LONG).show()
}

fun Context.dpToPx(dp: Float): Int {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        dp,
        this.resources.displayMetrics
    ).toInt()
}


fun AppCompatActivity.activateEdgeToEdge(root: View) {
    this.enableEdgeToEdge()
    ViewCompat.setOnApplyWindowInsetsListener(root)
    { view, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
        view.updatePadding(top = bars.top,bottom = bars.bottom)
        insets
    }
}

fun EditText.isTouchInDrawableEnd(event: MotionEvent): Boolean {
    val drawableEnd = this.compoundDrawables[2] ?: return false
    val iconX = this.right - this.compoundPaddingEnd - drawableEnd.intrinsicWidth
    return event.x >= iconX
}

fun EditText.showDrawableEnd(visible:Boolean,drawableStart:Int,drawableEnd: Int) {
    val currentEnd = this.compoundDrawables[2]
    if (visible && currentEnd == null) {
        this.setCompoundDrawablesWithIntrinsicBounds(drawableStart,0,drawableEnd,0)
    }
    else if (!visible && currentEnd != null) {
        this.setCompoundDrawablesWithIntrinsicBounds(drawableStart,0,0,0)
    }
}