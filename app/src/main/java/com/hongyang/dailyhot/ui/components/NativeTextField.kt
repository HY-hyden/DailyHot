package com.hongyang.dailyhot.ui.components

import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.text.method.PasswordTransformationMethod
import android.view.Gravity
import android.widget.EditText
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun NativeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    password: Boolean = false,
    numeric: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val surface = MaterialTheme.colorScheme.surface.toArgb()
    val textColor = MaterialTheme.colorScheme.onSurface.toArgb()
    val hintColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val outline = MaterialTheme.colorScheme.outline.toArgb()
    var suppressCallback by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            modifier = Modifier.padding(start = 4.dp, bottom = 5.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = if (singleLine) 52.dp else 96.dp),
            factory = {
                EditText(context).apply {
                    gravity = Gravity.TOP or Gravity.START
                    setTextColor(textColor)
                    setHintTextColor(hintColor)
                    hint = label
                    importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_YES
                    textSize = 16f
                    setPadding(28, 16, 28, 16)
                    isSingleLine = singleLine
                    setMinLines(if (singleLine) 1 else minLines)
                    maxLines = if (singleLine) 1 else Int.MAX_VALUE
                    inputType = when {
                        password -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                        numeric -> InputType.TYPE_CLASS_NUMBER
                        singleLine -> InputType.TYPE_CLASS_TEXT
                        else -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    }
                    transformationMethod = if (password) PasswordTransformationMethod.getInstance() else null
                    setText(value)
                    setSelection(text.length)
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = with(density) { 10.dp.toPx() }
                        setColor(surface)
                        setStroke(with(density) { 1.dp.toPx().toInt() }, outline)
                    }
                    addTextChangedListener(object : android.text.TextWatcher {
                        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                        override fun afterTextChanged(s: android.text.Editable?) {
                            if (!suppressCallback) latestOnValueChange(s?.toString().orEmpty())
                        }
                    })
                }
            },
            update = { editText ->
                if (editText.text.toString() != value) {
                    suppressCallback = true
                    editText.setText(value)
                    editText.setSelection(editText.text.length)
                    suppressCallback = false
                }
                editText.setTextColor(textColor)
                editText.setHintTextColor(hintColor)
                editText.background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = with(density) { 10.dp.toPx() }
                    setColor(surface)
                    setStroke(with(density) { 1.dp.toPx().toInt() }, outline)
                }
            }
        )
    }
}