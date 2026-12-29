package com.example.lab52_contactapp

import android.app.Application
import com.example.lab52_contactapp.data.database.ContactDatabase
import com.example.lab52_contactapp.data.repository.ContactRepository
import com.example.lab52_contactapp.utils.CameraHelper

/**
 * Singleton theo phạm vi ứng dụng: chỉ có một Database và một Repository cho cả app.
 * `by lazy` nên database chỉ được mở khi cần lần đầu.
 */
class ContactApplication : Application() {
    val database: ContactDatabase by lazy { ContactDatabase.getDatabase(this) }
    val repository: ContactRepository by lazy {
        ContactRepository(database.contactDao(), CameraHelper.avatarDir(this))
    }
}
