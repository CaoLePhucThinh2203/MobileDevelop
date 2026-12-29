package com.example.lab52_contactapp.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/** Mở ứng dụng ngoài bằng dữ liệu thật của liên hệ. Không có app phù hợp thì báo Toast, không crash. */
object ExternalApps {

    /** Mở trình quay số (ACTION_DIAL), không tự gọi nên không cần quyền CALL_PHONE. */
    fun dial(context: Context, phone: String) = start(
        context,
        Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null)),
        "Không tìm thấy ứng dụng gọi điện"
    )

    fun sms(context: Context, phone: String) = start(
        context,
        Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", phone, null)),
        "Không tìm thấy ứng dụng nhắn tin"
    )

    fun email(context: Context, address: String, name: String) {
        if (address.isBlank()) {
            Toast.makeText(context, "Liên hệ này chưa có email", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", address, null))
            .putExtra(Intent.EXTRA_SUBJECT, "Xin chào $name")
        start(context, intent, "Không tìm thấy ứng dụng email")
    }

    private fun start(context: Context, intent: Intent, errorMessage: String) {
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
        }
    }
}
