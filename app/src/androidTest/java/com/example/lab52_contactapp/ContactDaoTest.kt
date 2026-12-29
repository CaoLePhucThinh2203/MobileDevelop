package com.example.lab52_contactapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.lab52_contactapp.data.dao.ContactDao
import com.example.lab52_contactapp.data.database.ContactDatabase
import com.example.lab52_contactapp.data.entity.Contact
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Kiểm thử DAO trên database tạm trong bộ nhớ (không đụng database thật của app). */
@RunWith(AndroidJUnit4::class)
class ContactDaoTest {
    @get:Rule val instantTask = InstantTaskExecutorRule()

    private lateinit var db: ContactDatabase
    private lateinit var dao: ContactDao

    @Before fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), ContactDatabase::class.java)
            .allowMainThreadQueries() // chỉ dùng trong test
            .build()
        dao = db.contactDao()
    }

    @After fun tearDown() = db.close()

    private fun <T> LiveData<T>.await(): T {
        var result: T? = null
        val latch = CountDownLatch(1)
        val observer = object : Observer<T> {
            override fun onChanged(value: T) {
                result = value; latch.countDown(); removeObserver(this)
            }
        }
        observeForever(observer)
        assertTrue("LiveData không trả dữ liệu", latch.await(3, TimeUnit.SECONDS))
        @Suppress("UNCHECKED_CAST")
        return result as T
    }

    @Test fun insertAndRead_keepsLeadingZero() = runBlocking {          // TC01
        val id = dao.insert(Contact(fullName = "Test User", phoneNumber = "0901 234 567")).toInt()
        val saved = dao.getById(id).await()!!
        assertEquals("0901 234 567", saved.phoneNumber)
        assertEquals(1, dao.getAllContacts().await().size)
    }

    @Test fun update_keepsSameId() = runBlocking {                       // TC04
        val id = dao.insert(Contact(fullName = "Old", phoneNumber = "0900000001")).toInt()
        val rows = dao.update(Contact(id = id, fullName = "New", phoneNumber = "0900000002"))
        assertEquals(1, rows)
        val all = dao.getAllContacts().await()
        assertEquals(1, all.size)
        assertEquals(id, all[0].id)
        assertEquals("New", all[0].fullName)
    }

    @Test fun delete_removesRow() = runBlocking {                        // TC05
        val id = dao.insert(Contact(fullName = "Bye", phoneNumber = "0900000003")).toInt()
        dao.delete(dao.getById(id).await()!!)
        assertNull(dao.getById(id).await())
        assertTrue(dao.getAllContacts().await().isEmpty())
    }

    @Test fun search_byNameOrPhone() = runBlocking {                     // TC07, TC08
        dao.insert(Contact(fullName = "Alex Nguyen", phoneNumber = "0901 000 101"))
        dao.insert(Contact(fullName = "Linh Pham", phoneNumber = "0902 555 777"))
        assertEquals(listOf("Alex Nguyen"), dao.search("alex", "alex").await().map { it.fullName })
        assertEquals(listOf("Linh Pham"), dao.search("555 7", "5557").await().map { it.fullName })
        assertEquals(listOf("Alex Nguyen"), dao.search("0901000", "0901000").await().map { it.fullName })
        // Ký tự đặc biệt chỉ là dữ liệu, không phá câu SQL
        assertTrue(dao.search("' OR 1=1 --", "'OR1=1--").await().isEmpty())
    }

    @Test fun favorite_toggle() = runBlocking {
        val id = dao.insert(Contact(fullName = "Fav", phoneNumber = "0900000004")).toInt()
        dao.setFavorite(id, true)
        assertTrue(dao.getById(id).await()!!.isFavorite)
    }
}
