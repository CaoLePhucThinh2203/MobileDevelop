package com.example.lab52_contactapp.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.lab52_contactapp.utils.ContactInput
import com.example.lab52_contactapp.utils.FormErrors
import com.example.lab52_contactapp.utils.rememberAvatarCamera
import com.example.lab52_contactapp.viewmodel.ContactViewModel
import com.example.lab52_contactapp.viewmodel.OperationState

@Composable
fun AddContactScreen(
    viewModel: ContactViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    // State của form được nâng lên màn hình này và giữ qua xoay màn hình
    var input by rememberSaveable(stateSaver = ContactInputSaver) { mutableStateOf(ContactInput()) }
    var pendingAvatar by rememberSaveable { mutableStateOf<String?>(null) }
    var errors by remember { mutableStateOf(FormErrors()) }
    val operation by viewModel.operation.observeAsState(OperationState.Idle)

    val takePhoto = rememberAvatarCamera { newPath ->
        // Chụp lại lần nữa: ảnh chờ trước đó không dùng nữa nên xóa đi
        viewModel.discardPendingAvatar(pendingAvatar)
        pendingAvatar = newPath
    }

    // Chỉ quay về Main khi Room đã lưu xong
    LaunchedEffect(operation) {
        val op = operation
        if (op is OperationState.Success && op.kind == OperationState.Kind.ADDED) {
            viewModel.consumeOperation()
            Toast.makeText(context, "Đã thêm liên hệ (ID ${op.contactId})", Toast.LENGTH_SHORT).show()
            onSaved()
        } else if (op is OperationState.Error) {
            viewModel.consumeOperation()
            Toast.makeText(context, op.message, Toast.LENGTH_LONG).show()
        }
    }

    val cancel = {
        viewModel.discardPendingAvatar(pendingAvatar)
        pendingAvatar = null
        onBack()
    }
    BackHandler(onBack = cancel)

    Scaffold(
        topBar = { AppHeader(title = "New contact", subtitle = "AddContactScreen", onBack = cancel) }
    ) { innerPadding ->
        ContactForm(
            input = input,
            onInputChange = { new -> errors = errors.clearChanged(input, new); input = new },
            errors = errors,
            avatarPath = pendingAvatar,
            photoLabel = if (pendingAvatar == null) "Take photo" else "Retake photo",
            onTakePhoto = takePhoto,
            saveLabel = "Add contact",
            isSaving = operation == OperationState.Running,
            onSave = { errors = viewModel.addContact(input, pendingAvatar) },
            modifier = Modifier.padding(innerPadding)
        )
    }
}
