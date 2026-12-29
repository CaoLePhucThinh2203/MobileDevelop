package com.example.lab52_contactapp.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab52_contactapp.ui.theme.AppBlueDark
import com.example.lab52_contactapp.ui.theme.AvatarBackground
import com.example.lab52_contactapp.utils.ImageLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** "Alex Nguyen" -> "AN", "linh" -> "L". */
fun initialsOf(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        words.isEmpty() -> "?"
        words.size == 1 -> words[0].take(1).uppercase()
        else -> (words.first().take(1) + words.last().take(1)).uppercase()
    }
}

/** Ảnh tròn: hiện ảnh đã chụp nếu có, không thì hiện chữ cái đầu của tên. */
@Composable
fun ContactAvatar(
    name: String,
    avatarPath: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    placeholder: String? = null
) {
    val targetPx = with(LocalDensity.current) { size.roundToPx() }
    // Đọc file ảnh trên luồng nền, đọc lại khi đường dẫn thay đổi
    val bitmap by produceState<Bitmap?>(initialValue = null, avatarPath, targetPx) {
        value = avatarPath?.let { withContext(Dispatchers.IO) { ImageLoader.loadAvatar(it, targetPx) } }
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(AvatarBackground),
        contentAlignment = Alignment.Center
    ) {
        val image = bitmap
        if (image != null) {
            Image(
                bitmap = image.asImageBitmap(),
                contentDescription = "Ảnh đại diện của $name",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size)
            )
        } else {
            Text(
                text = placeholder ?: initialsOf(name),
                color = AppBlueDark,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.38f).sp
            )
        }
    }
}
