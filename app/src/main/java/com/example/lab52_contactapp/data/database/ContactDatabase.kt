package com.example.lab52_contactapp.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.lab52_contactapp.data.dao.ContactDao
import com.example.lab52_contactapp.data.entity.Contact

@Database(entities = [Contact::class], version = 1, exportSchema = true)
abstract class ContactDatabase : RoomDatabase() {

    abstract fun contactDao(): ContactDao

    companion object {
        const val DATABASE_NAME = "contact_database"

        @Volatile
        private var INSTANCE: ContactDatabase? = null

        /** Chỉ tạo một instance cho cả app, luôn dùng applicationContext. */
        fun getDatabase(context: Context): ContactDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ContactDatabase::class.java,
                    DATABASE_NAME
                )
                    .addCallback(SeedCallback)
                    .build()
                    .also { INSTANCE = it }
            }
    }

    /**
     * Thêm vài liên hệ giả lập (không phải dữ liệu thật) khi database được tạo lần đầu.
     * Callback này chạy trên luồng mở database (luồng nền của Room), không chạy trên main thread.
     */
    private object SeedCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            val samples = listOf(
                arrayOf("Alex Nguyen", "0901 000 101", "alex@example.com", "Da Nang", "Classmate"),
                arrayOf("Anna Tran", "0901 000 102", "anna@example.com", "Hue", "Project team"),
                arrayOf("David Le", "0901 000 103", "", "Ha Noi", ""),
                arrayOf("Linh Pham", "0901 000 104", "linh@example.com", "", "Gym"),
                arrayOf("Minh Hoang", "0901 000 105", "", "Ho Chi Minh City", "Neighbor")
            )
            samples.forEach { s ->
                db.execSQL(
                    "INSERT INTO contacts (fullName, phoneNumber, email, address, notes, avatarPath, isFavorite) " +
                        "VALUES (?, ?, ?, ?, ?, NULL, 0)",
                    s
                )
            }
        }
    }
}
