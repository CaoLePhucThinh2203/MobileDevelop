package com.example.lab52_contactapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab52_contactapp.ui.theme.AppBlueDark
import com.example.lab52_contactapp.utils.ContactInput
import com.example.lab52_contactapp.utils.FormErrors

/**
 * Form Thêm / Sửa liên hệ. Không giữ state riêng: mọi giá trị và sự kiện do màn hình cha truyền vào.
 * [avatarPath] là ảnh đang hiển thị (ảnh vừa chụp, hoặc ảnh cũ trong database).
 */
@Composable
fun ContactForm(
    input: ContactInput,
    onInputChange: (ContactInput) -> Unit,
    errors: FormErrors,
    avatarPath: String?,
    photoLabel: String,
    onTakePhoto: () -> Unit,
    saveLabel: String,
    isSaving: Boolean,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            ContactAvatar(
                name = input.fullName,
                avatarPath = avatarPath,
                size = 104.dp,
                placeholder = if (input.fullName.isBlank() && avatarPath == null) "+" else null,
                modifier = Modifier.clickable(onClick = onTakePhoto)
            )
            TextButton(onClick = onTakePhoto) {
                Text(photoLabel, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        FormField(
            label = "Full name *",
            value = input.fullName,
            onValueChange = { onInputChange(input.copy(fullName = it)) },
            error = errors.fullName,
            placeholder = "Enter full name",
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            )
        )
        FormField(
            label = "Phone number *",
            value = input.phoneNumber,
            onValueChange = { onInputChange(input.copy(phoneNumber = it)) },
            error = errors.phoneNumber,
            placeholder = "Enter phone number",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next)
        )
        FormField(
            label = "Email",
            value = input.email,
            onValueChange = { onInputChange(input.copy(email = it)) },
            error = errors.email,
            placeholder = "Enter email",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
        )
        FormField(
            label = "Address",
            value = input.address,
            onValueChange = { onInputChange(input.copy(address = it)) },
            placeholder = "Enter address",
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )
        FormField(
            label = "Notes",
            value = input.notes,
            onValueChange = { onInputChange(input.copy(notes = it)) },
            placeholder = "Enter notes",
            singleLine = false
        )

        Spacer(Modifier.height(6.dp))
        Button(
            onClick = onSave,
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AppBlueDark)
        ) {
            if (isSaving) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.height(22.dp))
            } else {
                Text(saveLabel, fontSize = 17.sp)
            }
        }
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    error: String? = null,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        keyboardOptions = keyboardOptions,
        modifier = Modifier.fillMaxWidth()
    )
}

/** Lưu / khôi phục nội dung form khi xoay màn hình (dùng với rememberSaveable). */
val ContactInputSaver = androidx.compose.runtime.saveable.listSaver<ContactInput, String>(
    save = { listOf(it.fullName, it.phoneNumber, it.email, it.address, it.notes) },
    restore = { ContactInput(it[0], it[1], it[2], it[3], it[4]) }
)
