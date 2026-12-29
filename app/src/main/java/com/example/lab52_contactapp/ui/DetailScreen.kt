package com.example.lab52_contactapp.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.map
import com.example.lab52_contactapp.data.entity.Contact
import com.example.lab52_contactapp.ui.theme.AppBlueDark
import com.example.lab52_contactapp.ui.theme.DangerRed
import com.example.lab52_contactapp.ui.theme.FavoriteYellow
import com.example.lab52_contactapp.utils.ExternalApps
import com.example.lab52_contactapp.viewmodel.ContactViewModel
import com.example.lab52_contactapp.viewmodel.OperationState

/** Bọc kết quả để phân biệt "đang tải" (null) với "không tìm thấy" (Loaded(null)). */
private data class Loaded(val contact: Contact?)

@Composable
fun DetailScreen(
    viewModel: ContactViewModel,
    contactId: Int,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onDeleted: () -> Unit
) {
    val context = LocalContext.current
    // Chỉ nhận ID qua route, rồi quan sát getById(id) trong Room
    val loaded by remember(contactId) { viewModel.contact(contactId).map { Loaded(it) } }
        .observeAsState()
    val operation by viewModel.operation.observeAsState(OperationState.Idle)
    var askDelete by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(operation) {
        val op = operation
        if (op is OperationState.Success && op.kind == OperationState.Kind.DELETED && op.contactId == contactId) {
            viewModel.consumeOperation()
            Toast.makeText(context, "Đã xóa liên hệ", Toast.LENGTH_SHORT).show()
            onDeleted()
        } else if (op is OperationState.Error) {
            viewModel.consumeOperation()
            Toast.makeText(context, op.message, Toast.LENGTH_LONG).show()
        }
    }

    val contact = loaded?.contact
    Scaffold(
        topBar = {
            AppHeader(
                title = "Contact details",
                subtitle = "DetailScreen · ID $contactId",
                onBack = onBack,
                actions = {
                    if (contact != null) {
                        IconButton(onClick = { viewModel.toggleFavorite(contact) }) {
                            Icon(
                                if (contact.isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = "Yêu thích",
                                tint = if (contact.isFavorite) FavoriteYellow else Color.White
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding)) {
            when {
                loaded == null -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                contact == null -> Text(
                    "Liên hệ không tồn tại hoặc đã bị xóa",
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                else -> DetailContent(
                    contact = contact,
                    isDeleting = operation == OperationState.Running,
                    onCall = { ExternalApps.dial(context, contact.phoneNumber) },
                    onSms = { ExternalApps.sms(context, contact.phoneNumber) },
                    onEmail = { ExternalApps.email(context, contact.email, contact.fullName) },
                    onEdit = { onEdit(contact.id) },
                    onDelete = { askDelete = true }
                )
            }
        }
    }

    if (askDelete && contact != null) {
        ConfirmDialog(
            title = "Xóa liên hệ?",
            message = "\"${contact.fullName}\" sẽ bị xóa khỏi danh bạ.",
            onConfirm = {
                askDelete = false
                viewModel.deleteContact(contact)
            },
            onDismiss = { askDelete = false }
        )
    }
}

@Composable
private fun DetailContent(
    contact: Contact,
    isDeleting: Boolean,
    onCall: () -> Unit,
    onSms: () -> Unit,
    onEmail: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ContactAvatar(name = contact.fullName, avatarPath = contact.avatarPath, size = 112.dp)
        Spacer(Modifier.height(10.dp))
        Text(contact.fullName, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AppBlueDark)
        Text("ID: ${contact.id}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ActionButton("Call", Icons.Filled.Call, onCall)
            ActionButton("SMS", Icons.Filled.Sms, onSms)
            ActionButton("Email", Icons.Filled.Email, onEmail, enabled = contact.email.isNotBlank())
        }

        InfoField("Full name", contact.fullName)
        InfoField("Phone number", contact.phoneNumber)
        InfoField("Email", contact.email)
        InfoField("Address", contact.address)
        InfoField("Notes", contact.notes)

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onEdit,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AppBlueDark)
        ) {
            Icon(Icons.Filled.Edit, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Edit contact", fontSize = 17.sp)
        }
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = onDelete,
            enabled = !isDeleting,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
        ) {
            Icon(Icons.Filled.Delete, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Delete contact", fontSize = 17.sp)
        }
    }
}

@Composable
private fun ActionButton(label: String, icon: ImageVector, onClick: () -> Unit, enabled: Boolean = true) {
    TextButton(onClick = onClick, enabled = enabled) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null)
            Text(label, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun InfoField(label: String, value: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(2.dp))
        Text(
            text = value.ifBlank { "—" },
            fontSize = 16.sp,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}
