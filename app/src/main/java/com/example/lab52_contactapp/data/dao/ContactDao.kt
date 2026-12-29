package com.example.lab52_contactapp.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.lab52_contactapp.data.entity.Contact

@Dao
interface ContactDao {

    @Insert
    suspend fun insert(contact: Contact): Long

    /** Cập nhật theo khóa chính (id), không tạo bản ghi mới. Trả về số dòng bị ảnh hưởng. */
    @Update
    suspend fun update(contact: Contact): Int

    @Delete
    suspend fun delete(contact: Contact): Int

    @Query("SELECT * FROM contacts ORDER BY fullName COLLATE NOCASE")
    fun getAllContacts(): LiveData<List<Contact>>

    @Query("SELECT * FROM contacts WHERE id = :id")
    fun getById(id: Int): LiveData<Contact?>

    /**
     * Tìm theo tên hoặc số điện thoại, dùng tham số ràng buộc (:query) nên không bị SQL injection.
     * [compactQuery] là chuỗi đã bỏ khoảng trắng, để "0901000" vẫn khớp với "0901 000 101".
     */
    @Query(
        """
        SELECT * FROM contacts
        WHERE fullName LIKE '%' || :query || '%'
           OR phoneNumber LIKE '%' || :query || '%'
           OR REPLACE(phoneNumber, ' ', '') LIKE '%' || :compactQuery || '%'
        ORDER BY fullName COLLATE NOCASE
        """
    )
    fun search(query: String, compactQuery: String): LiveData<List<Contact>>

    @Query("UPDATE contacts SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Int, favorite: Boolean): Int

    @Query("SELECT avatarPath FROM contacts WHERE avatarPath IS NOT NULL")
    suspend fun getAvatarPaths(): List<String>
}
