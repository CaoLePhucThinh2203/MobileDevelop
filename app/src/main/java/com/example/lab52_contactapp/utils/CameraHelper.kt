package com.example.lab52_contactapp.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object CameraHelper {
    private const val AVATAR_FOLDER = "avatars"

    /** Thư mục riêng của app: /data/data/<package>/files/avatars (không cần quyền bộ nhớ). */
    fun avatarDir(context: Context): File = File(context.filesDir, AVATAR_FOLDER)

    /** Tạo một file rỗng có tên duy nhất để app camera ghi ảnh vào. */
    @Throws(IOException::class)
    fun createAvatarFile(context: Context): File {
        val dir = avatarDir(context)
        if (!dir.exists() && !dir.mkdirs()) throw IOException("Không tạo được thư mục avatars")
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(dir, "avatar_${stamp}_${UUID.randomUUID().toString().take(8)}.jpg")
        if (!file.createNewFile()) throw IOException("Không tạo được file ảnh")
        return file
    }

    /** content:// URI do FileProvider cấp, để app camera có quyền ghi tạm vào file. */
    fun uriFor(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    fun hasCamera(context: Context): Boolean =
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
}

/**
 * Trả về hàm "mở camera".
 * - Đường dẫn file đang chụp giữ bằng rememberSaveable, nên không mất khi Activity bị tạo lại
 *   (xoay màn hình hoặc hệ thống thu hồi bộ nhớ trong lúc mở camera).
 * - Chụp thành công: gọi [onPhotoCaptured] với đường dẫn ảnh mới (chưa lưu vào Room).
 * - Hủy / lỗi: xóa file tạm, ảnh cũ giữ nguyên.
 */
@Composable
fun rememberAvatarCamera(onPhotoCaptured: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    var capturingPath by rememberSaveable { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val path = capturingPath ?: return@rememberLauncherForActivityResult
        capturingPath = null
        val file = File(path)
        if (success && file.length() > 0) {
            onPhotoCaptured(path)
        } else {
            file.delete()
            Toast.makeText(context, "Đã hủy chụp ảnh, giữ nguyên ảnh cũ", Toast.LENGTH_SHORT).show()
        }
    }

    return launch@{
        if (!CameraHelper.hasCamera(context)) {
            Toast.makeText(context, "Thiết bị không có camera", Toast.LENGTH_SHORT).show()
            return@launch
        }
        var file: File? = null
        try {
            file = CameraHelper.createAvatarFile(context)
            capturingPath = file.absolutePath
            launcher.launch(CameraHelper.uriFor(context, file))
        } catch (e: ActivityNotFoundException) {
            file?.delete(); capturingPath = null
            Toast.makeText(context, "Không tìm thấy ứng dụng camera", Toast.LENGTH_SHORT).show()
        } catch (e: IOException) {
            file?.delete(); capturingPath = null
            Toast.makeText(context, "Lỗi bộ nhớ: không tạo được file ảnh", Toast.LENGTH_SHORT).show()
        } catch (e: IllegalArgumentException) {
            file?.delete(); capturingPath = null
            Toast.makeText(context, "Lỗi cấu hình FileProvider", Toast.LENGTH_SHORT).show()
        }
    }
}
