package com.example.playlistmaker.misc

import android.content.Context
import android.view.MotionEvent
import android.widget.EditText
import android.widget.Toast

fun Context.toastLong(text: String) {
    Toast.makeText(this, text, Toast.LENGTH_LONG).show()
}

fun EditText.isTouchInDrawableEnd(event: MotionEvent): Boolean {
    val drawableEnd = this.compoundDrawables[2] ?: return false
    val iconX = this.right - this.compoundPaddingEnd - drawableEnd.intrinsicWidth
    return event.x >= iconX
}
