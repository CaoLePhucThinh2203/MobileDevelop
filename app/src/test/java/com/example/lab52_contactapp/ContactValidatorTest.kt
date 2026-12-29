package com.example.lab52_contactapp

import com.example.lab52_contactapp.data.entity.Contact
import com.example.lab52_contactapp.ui.initialsOf
import com.example.lab52_contactapp.utils.ContactInput
import com.example.lab52_contactapp.utils.ContactValidator
import com.example.lab52_contactapp.viewmodel.ContactViewModel
import com.example.lab52_contactapp.viewmodel.SortOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactValidatorTest {

    @Test fun validInput_hasNoErrors() {
        val e = ContactValidator.validate(ContactInput("  Alex Nguyen ", " 0901 000 101 ", "alex@example.com"))
        assertTrue(e.isValid)
    }

    @Test fun emptyName_isError() {   // TC02
        val e = ContactValidator.validate(ContactInput("   ", "0901000101"))
        assertEquals(ContactValidator.NAME_REQUIRED, e.fullName)
    }

    @Test fun emptyPhone_isError() {
        assertEquals(ContactValidator.PHONE_REQUIRED, ContactValidator.validate(ContactInput("A", " ")).phoneNumber)
    }

    @Test fun badPhone_isError() {
        assertEquals(ContactValidator.PHONE_INVALID, ContactValidator.validate(ContactInput("A", "abc123")).phoneNumber)
        assertEquals(ContactValidator.PHONE_INVALID, ContactValidator.validate(ContactInput("A", "123")).phoneNumber)
    }

    @Test fun email_isOptionalButMustBeValid() {
        assertNull(ContactValidator.validate(ContactInput("A", "0901000101", "")).email)
        assertEquals(ContactValidator.EMAIL_INVALID, ContactValidator.validate(ContactInput("A", "0901000101", "alex@")).email)
    }

    @Test fun trimmed_keepsLeadingZero() {
        assertEquals("0901 000 101", ContactInput(phoneNumber = " 0901 000 101 ").trimmed().phoneNumber)
    }

    @Test fun initials() {
        assertEquals("AN", initialsOf("Alex Nguyen"))
        assertEquals("NT", initialsOf("nguyen van  thinh"))
        assertEquals("L", initialsOf("linh"))
        assertEquals("?", initialsOf(" "))
    }

    @Test fun sortOrders() {
        val list = listOf(
            Contact(1, "bob", "1"), Contact(2, "Alice", "2"), Contact(3, "Carl", "3", isFavorite = true)
        )
        assertEquals(listOf(2, 1, 3), ContactViewModel.sortContacts(list, SortOrder.NAME_ASC).map { it.id })
        assertEquals(listOf(3, 1, 2), ContactViewModel.sortContacts(list, SortOrder.NAME_DESC).map { it.id })
        assertEquals(listOf(3, 2, 1), ContactViewModel.sortContacts(list, SortOrder.FAVORITES_FIRST).map { it.id })
    }
}
