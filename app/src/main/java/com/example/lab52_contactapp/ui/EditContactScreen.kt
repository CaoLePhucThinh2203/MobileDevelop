package com.example.lab52_contactapp.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.lab52_contactapp.utils.ContactInput
import com.example.lab52_contactapp.utils.FormErrors
import com.example.lab52_contactapp.utils.rememberAvatarCamera
import com.example.lab52_contactapp.viewmodel.ContactViewModel
import com.example.lab52_contactapp.viewmodel.OperationState

@Composable
fun EditContactScreen(
    viewModel: ContactViewModel,
    contactId: Int,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val original by remember(contactId) { viewModel.contact(contactId) }.observeAsState()
    val operation by viewModel.operation.observeAsState(OperationState.Idle)

    var input by rememberSaveable(stateSaver = ContactInputSaver) { mutableStateOf(ContactInput()) }
    // Chỉ nạp dữ liệu từ database vào form một lần (không ghi đè chữ người dùng đang sửa)
    var initialized by rememberSaveable { mutableStateOf(false) }
    var pendingAvatar by rememberSaveable { mutableStateOf<String?>(null) }
    var errors by remember { mutableStateOf(FormErrors()) }

    LaunchedEffect(original) {
        val c = original
        if (c != null && !initialized) {
            input = ContactInput(c.fullName, c.phoneNumber, c.email, c.address, c.notes)
            initialized = true
        }
    }

    val takePhoto = rememberAvatarCamera { newPath ->
        viewModel.discardPendingAvatar(pendingAvatar)
        pendingAvatar = newPath
    }

    LaunchedEffect(operation) {
        val op = operation
        if (op is OperationState.Success && op.kind == OperationState.Kind.UPDATED && op.contactId == contactId) {
            viewModel.consumeOperation()
            Toast.makeText(context, "Đã lưu thay đổi", Toast.LENGTH_SHORT).show()
            onSaved()
        } else if (op is OperationState.Error) {
            viewModel.consumeOperation()
            Toast.makeText(context, op.message, Toast.LENGTH_LONG).show()
        }
    }

    val cancel = {
        // Hủy sửa: bỏ ảnh vừa chụp, ảnh cũ trong database giữ nguyên
        viewModel.discardPendingAvatar(pendingAvatar)
        pendingAvatar = null
        onBack()
    }
    BackHandler(onBack = cancel)

    Scaffold(
        topBar = {
            AppHeader(title = "Edit contact", subtitle = "EditContactScreen · ID $contactId", onBack = cancel)
        }
    ) { innerPadding ->
        val contact = original
        if (contact == null || !initialized) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                if (contact == null && initialized) Text("Liên hệ không tồn tại") else CircularProgressIndicator()
            }
        } else {
            ContactForm(
                input = input,
                onInputChange = { new -> errors = errors.clearChanged(input, new); input = new },
                errors = errors,
                avatarPath = pendingAvatar ?: contact.avatarPath,
                photoLabel = "Change photo",
                onTakePhoto = takePhoto,
                saveLabel = "Save changes",
                isSaving = operation == OperationState.Running,
                onSave = { errors = viewModel.updateContact(contact, input, pendingAvatar) },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
