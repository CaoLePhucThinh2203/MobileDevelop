package com.example.lab52_contactapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Một dòng trong bảng `contacts`.
 * Số điện thoại lưu dạng String để giữ số 0 ở đầu (0901...).
 */
@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val phoneNumber: String,
    val email: String = "",
    val address: String = "",
    val notes: String = "",
    /** Đường dẫn tuyệt đối tới ảnh trong filesDir/avatars, null nếu chưa có ảnh */
    val avatarPath: String? = null,
    /** Chức năng mở rộng: đánh dấu liên hệ yêu thích */
    val isFavorite: Boolean = false
)
