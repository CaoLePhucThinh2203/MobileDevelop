package com.example.lab52_contactapp.utils

data class ContactInput(
    val fullName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val address: String = "",
    val notes: String = ""
) {
    fun trimmed() = ContactInput(
        fullName = fullName.trim(),
        phoneNumber = phoneNumber.trim(),
        email = email.trim(),
        address = address.trim(),
        notes = notes.trim()
    )
}

data class FormErrors(
    val fullName: String? = null,
    val phoneNumber: String? = null,
    val email: String? = null
) {
    val isValid: Boolean get() = fullName == null && phoneNumber == null && email == null

    fun clearChanged(old: ContactInput, new: ContactInput) = FormErrors(
        fullName = if (old.fullName != new.fullName) null else fullName,
        phoneNumber = if (old.phoneNumber != new.phoneNumber) null else phoneNumber,
        email = if (old.email != new.email) null else email
    )
}

object ContactValidator {
    private val PHONE_CHARS = Regex("^\\+?[0-9 .()-]+$")
    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    const val NAME_REQUIRED = "Vui lòng nhập họ tên"
    const val PHONE_REQUIRED = "Vui lòng nhập số điện thoại"
    const val PHONE_INVALID = "Số điện thoại không hợp lệ (8–15 chữ số)"
    const val EMAIL_INVALID = "Email không hợp lệ"

    fun validate(input: ContactInput): FormErrors {
        val data = input.trimmed()
        val digitCount = data.phoneNumber.count { it.isDigit() }
        return FormErrors(
            fullName = if (data.fullName.isEmpty()) NAME_REQUIRED else null,
            phoneNumber = when {
                data.phoneNumber.isEmpty() -> PHONE_REQUIRED
                !PHONE_CHARS.matches(data.phoneNumber) || digitCount !in 8..15 -> PHONE_INVALID
                else -> null
            },
            email = if (data.email.isNotEmpty() && !EMAIL.matches(data.email)) EMAIL_INVALID else null
        )
    }
}
