package com.example.lab52_contactapp

import android.app.Application
import com.example.lab52_contactapp.data.database.ContactDatabase
import com.example.lab52_contactapp.data.repository.ContactRepository
import com.example.lab52_contactapp.utils.CameraHelper

class ContactApplication : Application() {
    val database: ContactDatabase by lazy { ContactDatabase.getDatabase(this) }
    val repository: ContactRepository by lazy {
        ContactRepository(database.contactDao(), CameraHelper.avatarDir(this))
    }
}
