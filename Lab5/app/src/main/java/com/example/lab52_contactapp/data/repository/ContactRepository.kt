package com.example.lab52_contactapp.data.repository

import androidx.lifecycle.LiveData
import com.example.lab52_contactapp.data.dao.ContactDao
import com.example.lab52_contactapp.data.entity.Contact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class ContactRepository(
    private val dao: ContactDao,
    private val avatarDir: File
) {
    val allContacts: LiveData<List<Contact>> = dao.getAllContacts()

    fun getById(id: Int): LiveData<Contact?> = dao.getById(id)

    fun search(query: String): LiveData<List<Contact>> {
        val trimmed = query.trim()
        return dao.search(trimmed, trimmed.filterNot { it.isWhitespace() })
    }

    suspend fun insert(contact: Contact): Long = dao.insert(contact)

    suspend fun update(contact: Contact): Int = dao.update(contact)

    suspend fun delete(contact: Contact): Int = dao.delete(contact)

    suspend fun setFavorite(id: Int, favorite: Boolean): Int = dao.setFavorite(id, favorite)

    suspend fun deleteAvatarFile(path: String?) = withContext(Dispatchers.IO) {
        if (path == null) return@withContext
        val file = File(path)
        if (file.parentFile?.canonicalPath == avatarDir.canonicalPath) file.delete()
    }

    suspend fun cleanUpUnusedAvatars(minAgeMillis: Long = 60 * 60 * 1000L): Int =
        withContext(Dispatchers.IO) {
            val used = dao.getAvatarPaths().toSet()
            val now = System.currentTimeMillis()
            avatarDir.listFiles().orEmpty()
                .filter { it.isFile && it.absolutePath !in used && now - it.lastModified() > minAgeMillis }
                .count { it.delete() }
        }
}
